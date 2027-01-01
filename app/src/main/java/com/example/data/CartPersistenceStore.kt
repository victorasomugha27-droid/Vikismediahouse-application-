package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Persists the Marketplace shopping bag locally in private app storage so items survive
 * app restarts with zero extra permissions.
 */
class CartPersistenceStore(context: Context) {
    private val file = File(context.applicationContext.filesDir, "shopping_cart.json")

    suspend fun load(): List<CartItem> = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(file.readText())
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val store = runCatching { PartnerStore.valueOf(obj.optString("store")) }.getOrNull() ?: continue
                    val sizesArr = obj.optJSONArray("sizes") ?: JSONArray()
                    val sizes = buildList {
                        for (j in 0 until sizesArr.length()) add(sizesArr.optInt(j))
                    }
                    val product = MarketplaceProduct(
                        id = obj.optString("id"),
                        store = store,
                        name = obj.optString("name"),
                        category = obj.optString("category", "General"),
                        priceNgn = obj.optLong("priceNgn", 0L),
                        imageUrl = obj.optString("imageUrl"),
                        sizes = sizes,
                        storeUrl = obj.optString("storeUrl", store.baseUrl)
                    )
                    val selectedSize = if (obj.has("selectedSize") && !obj.isNull("selectedSize")) {
                        obj.optInt("selectedSize")
                    } else null
                    val qty = obj.optInt("quantity", 1).coerceIn(1, 20)
                    if (product.id.isNotBlank() && product.name.isNotBlank()) {
                        add(CartItem(product = product, selectedSize = selectedSize, quantity = qty))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun save(items: List<CartItem>) = withContext(Dispatchers.IO) {
        runCatching {
            if (items.isEmpty()) {
                if (file.exists()) file.delete()
                return@runCatching
            }
            val arr = JSONArray()
            items.forEach { item ->
                val p = item.product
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
                        if (item.selectedSize != null) put("selectedSize", item.selectedSize)
                        put("quantity", item.quantity)
                    }
                )
            }
            file.writeText(arr.toString())
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        runCatching { if (file.exists()) file.delete() }
    }
}
