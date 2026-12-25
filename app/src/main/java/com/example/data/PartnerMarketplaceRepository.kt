package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

data class CachedPartnerProducts(
    val products: List<MarketplaceProduct>,
    val lastUpdatedMs: Long
)

class PartnerMarketplaceRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val cacheFile = File(context.applicationContext.filesDir, CACHE_FILENAME)

    suspend fun loadCached(): CachedPartnerProducts = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) return@withContext CachedPartnerProducts(emptyList(), 0L)
        try {
            val root = JSONObject(cacheFile.readText())
            val updatedMs = root.optLong("lastUpdatedMs", 0L)
            val arr = root.optJSONArray("products") ?: JSONArray()
            val list = ArrayList<MarketplaceProduct>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val store = runCatching { PartnerStore.valueOf(obj.optString("store")) }.getOrNull() ?: continue
                val name = obj.optString("name").trim()
                val imgUrl = obj.optString("imageUrl").trim()
                if (name.isEmpty() || !isHttpsUrl(imgUrl)) continue
                val sizesArr = obj.optJSONArray("sizes") ?: JSONArray()
                val sizes = buildList {
                    for (j in 0 until sizesArr.length()) add(sizesArr.optInt(j))
                }
                list.add(
                    MarketplaceProduct(
                        id = obj.optString("id"),
                        store = store,
                        name = name,
                        category = obj.optString("category", "General"),
                        priceNgn = obj.optLong("priceNgn", 0L),
                        imageUrl = imgUrl,
                        sizes = sizes,
                        storeUrl = obj.optString("storeUrl", store.baseUrl).takeIf { isHttpsUrl(it) } ?: store.baseUrl
                    )
                )
            }
            CachedPartnerProducts(list, updatedMs)
        } catch (_: Exception) {
            CachedPartnerProducts(emptyList(), 0L)
        }
    }

    suspend fun syncAllStores(): CachedPartnerProducts = withContext(Dispatchers.IO) {
        val (ugojuli, janey) = coroutineScope {
            val ugoDeferred = async { fetchUgoJuliProducts() }
            val janeyDeferred = async { fetchJaneyRoyalProducts() }
            ugoDeferred.await() to janeyDeferred.await()
        }

        // Interleave both stores smoothly so "All Stores" displays variety immediately
        val combined = interleaveLists(ugojuli, janey)
        val now = System.currentTimeMillis()
        if (combined.isNotEmpty()) {
            saveCache(combined, now)
            CachedPartnerProducts(combined, now)
        } else {
            val existing = loadCached()
            if (existing.products.isNotEmpty()) {
                existing
            } else {
                throw IllegalStateException("Could not reach UgoJuli Shoe Hub or Janey Royal Collections right now.")
            }
        }
    }

    private fun fetchUgoJuliProducts(): List<MarketplaceProduct> {
        return try {
            val req = Request.Builder()
                .url("${PartnerStore.UGOJULI.baseUrl}/products.js")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val raw = resp.body?.string().orEmpty()
                val startIdx = raw.indexOf('[')
                val endIdx = raw.lastIndexOf(']')
                if (startIdx < 0 || endIdx <= startIdx) return emptyList()
                val arr = JSONArray(raw.substring(startIdx, endIdx + 1))
                // Match live store pricing rule: Math.round(reference * 0.30)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val idNum = obj.optInt("id", i + 1)
                        val name = obj.optString("name").trim()
                        val relImg = obj.optString("image").trim().trimStart('/')
                        if (name.isEmpty() || relImg.isEmpty()) continue
                        val imgUrl = "${PartnerStore.UGOJULI.baseUrl}/$relImg"
                        if (!isHttpsUrl(imgUrl)) continue
                        val refPrice = obj.optDouble("reference", 0.0)
                        val rawPriceNgn = if (obj.has("price")) {
                            obj.optLong("price", 0L)
                        } else {
                            (refPrice * 0.30).roundToLong()
                        }
                        val priceNgn = applyPlatformMarkup(rawPriceNgn)
                        val sizesArr = obj.optJSONArray("sizes") ?: JSONArray()
                        val sizes = buildList {
                            for (j in 0 until sizesArr.length()) {
                                val sz = sizesArr.optInt(j)
                                if (sz > 0) add(sz)
                            }
                        }
                        add(
                            MarketplaceProduct(
                                id = "ugojuli_$idNum",
                                store = PartnerStore.UGOJULI,
                                name = name,
                                category = "Shoes • ${obj.optString("category", "Footwear").trim().ifEmpty { "Footwear" }}",
                                priceNgn = priceNgn,
                                imageUrl = imgUrl,
                                sizes = sizes,
                                storeUrl = PartnerStore.UGOJULI.baseUrl
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchJaneyRoyalProducts(): List<MarketplaceProduct> {
        return try {
            val req = Request.Builder()
                .url("${PartnerStore.JANEY_ROYAL.baseUrl}/catalog.json")
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val raw = resp.body?.string().orEmpty()
                val arr = JSONArray(raw)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val rawId = obj.optString("id", "jrc_$i").trim()
                        val name = obj.optString("name").trim()
                        val relImg = obj.optString("image").trim().trimStart('/')
                        if (name.isEmpty() || relImg.isEmpty()) continue
                        val imgUrl = "${PartnerStore.JANEY_ROYAL.baseUrl}/$relImg"
                        if (!isHttpsUrl(imgUrl)) continue
                        val rawCat = obj.optString("category", "Collection").trim().ifEmpty { "Collection" }
                        val normalizedCat = when {
                            rawCat.contains("phone", true) -> "Phones • $rawCat"
                            rawCat.contains("laptop", true) -> "Laptops • $rawCat"
                            rawCat.contains("shoe", true) -> "Shoes • $rawCat"
                            else -> rawCat
                        }
                        add(
                            MarketplaceProduct(
                                id = "janey_$rawId",
                                store = PartnerStore.JANEY_ROYAL,
                                name = name,
                                category = normalizedCat,
                                priceNgn = applyPlatformMarkup(obj.optLong("price", 0L)),
                                imageUrl = imgUrl,
                                storeUrl = PartnerStore.JANEY_ROYAL.baseUrl
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun applyPlatformMarkup(basePriceNgn: Long): Long {
        if (basePriceNgn <= 0L) return 0L
        return (basePriceNgn * PLATFORM_MARKUP_MULTIPLIER).roundToLong()
    }

    private fun interleaveLists(
        a: List<MarketplaceProduct>,
        b: List<MarketplaceProduct>
    ): List<MarketplaceProduct> {
        val result = ArrayList<MarketplaceProduct>(a.size + b.size)
        val maxLen = maxOf(a.size, b.size)
        for (i in 0 until maxLen) {
            if (i < a.size) result.add(a[i])
            if (i < b.size) result.add(b[i])
        }
        return result.distinctBy { it.id }
    }

    private fun saveCache(products: List<MarketplaceProduct>, updatedMs: Long) {
        try {
            val arr = JSONArray()
            products.forEach { p ->
                arr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("store", p.store.name)
                        put("name", p.name)
                        put("category", p.category)
                        put("priceNgn", p.priceNgn)
                        put("imageUrl", p.imageUrl)
                        put("storeUrl", p.storeUrl)
                        put("sizes", JSONArray(p.sizes))
                    }
                )
            }
            val root = JSONObject().apply {
                put("lastUpdatedMs", updatedMs)
                put("products", arr)
            }
            cacheFile.writeText(root.toString())
        } catch (_: Exception) {
            // Ignore cache errors gracefully
        }
    }

    companion object {
        private const val CACHE_FILENAME = "partner_market_cache_v2_20pct.json"
        const val PLATFORM_MARKUP_MULTIPLIER = 1.20
        private const val USER_AGENT = "VikisMediaHouseApp/5.0 (https://vikis-media-house-2cf.pages.dev)"

        fun isHttpsUrl(url: String?): Boolean {
            return !url.isNullOrBlank() && url.trim().lowercase(Locale.US).startsWith("https://")
        }

        fun formatNaira(amount: Long): String {
            val formatter = NumberFormat.getNumberInstance(Locale("en", "NG"))
            return "₦${formatter.format(amount)}"
        }

        fun buildStoreWhatsAppUrl(product: MarketplaceProduct, selectedSize: Int? = null): String {
            val sizeNote = if (selectedSize != null) " (Size EU $selectedSize)" else ""
            val msg = "Hello Viki's Media House / ${product.store.displayName}, I want to order \"${product.name}\"$sizeNote listed at ${formatNaira(product.priceNgn)} on Viki's Marketplace. Is it available?"
            return "https://wa.me/${product.store.whatsappDigits}?text=${Uri.encode(msg)}"
        }
    }
}
