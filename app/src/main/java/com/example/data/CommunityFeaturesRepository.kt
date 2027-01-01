package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class ArticleComment(
    val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val articleId: String = "",
    val body: String = "",
    val createdAt: Timestamp? = null
)

data class RadioShoutout(
    val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val requestType: String = "SHOUTOUT", // SHOUTOUT | SONG_REQUEST
    val stationName: String = "",
    val message: String = "",
    val createdAt: Timestamp? = null
)

data class EditorialTipQueueItem(
    val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val headline: String = "",
    val location: String = "",
    val category: String = "",
    val details: String = "",
    val hasPhoto: Boolean = false,
    val status: String = "PENDING", // PENDING | APPROVED | REJECTED
    val reviewedBy: String? = null,
    val createdAt: Timestamp? = null
)

data class FuelPriceReport(
    val id: String = "",
    val userId: String = "",
    val reporterName: String = "",
    val city: String = "",
    val stationName: String = "",
    val pmsPriceNgn: Int = 0,
    val dieselPriceNgn: Int? = null,
    val createdAt: Timestamp? = null
)

data class CartItem(
    val product: MarketplaceProduct,
    val selectedSize: Int? = null,
    val quantity: Int = 1
) {
    val lineKey: String get() = "${product.id}_${selectedSize ?: 0}"
    val subtotalNgn: Long get() = product.priceNgn * quantity
}

data class OrderRecord(
    val id: String = "",
    val userId: String = "",
    val itemsSummary: String = "",
    val itemCount: Int = 1,
    val totalNgn: Long = 0L,
    val customerName: String = "",
    val phone: String = "",
    val deliveryAddress: String = "",
    val paymentMethod: String = "WHATSAPP", // PAYSTACK | BANK_TRANSFER | WHATSAPP
    val status: String = "PENDING_CONFIRMATION",
    val createdAt: Timestamp? = null
)

/**
 * Firestore repository powering reader comments, live radio shoutouts/song requests,
 * the editorial news-tip moderation queue, crowd fuel price reports, and marketplace orders.
 */
class CommunityFeaturesRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifEmpty { "id_${System.currentTimeMillis()}" }

    // --- Article Comments ---
    fun observeArticleComments(articleId: String): Flow<List<ArticleComment>> = flow {
        val cleanId = safeId(articleId)
        emitAll(
            db.collection("article_comments").document(cleanId).collection("comments")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            ArticleComment(
                                id = doc.id,
                                userId = doc.getString("userId").orEmpty(),
                                authorName = doc.getString("authorName").orEmpty(),
                                articleId = doc.getString("articleId").orEmpty(),
                                body = doc.getString("body").orEmpty(),
                                createdAt = doc.getTimestamp("createdAt")
                            )
                        }.getOrNull()
                    }.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyList())
                }
        )
    }

    suspend fun postArticleComment(articleId: String, authorName: String, body: String): Result<Unit> = try {
        val uid = requireUid()
        val cleanArticle = safeId(articleId)
        val cleanBody = body.trim()
        if (cleanBody.length < 2) throw IllegalArgumentException("Comment is too short.")
        db.collection("article_comments").document(cleanArticle).collection("comments").document()
            .set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Reader" }.take(80),
                    "articleId" to cleanArticle,
                    "body" to cleanBody.take(600),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteArticleComment(articleId: String, commentId: String): Result<Unit> = try {
        requireUid()
        db.collection("article_comments").document(safeId(articleId))
            .collection("comments").document(safeId(commentId))
            .delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Live Radio Shoutouts & Song Requests ---
    fun observeRadioShoutouts(): Flow<List<RadioShoutout>> = flow {
        emitAll(
            db.collection("radio_requests")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            RadioShoutout(
                                id = doc.id,
                                userId = doc.getString("userId").orEmpty(),
                                senderName = doc.getString("senderName").orEmpty(),
                                requestType = doc.getString("requestType") ?: "SHOUTOUT",
                                stationName = doc.getString("stationName").orEmpty(),
                                message = doc.getString("message").orEmpty(),
                                createdAt = doc.getTimestamp("createdAt")
                            )
                        }.getOrNull()
                    }.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(30)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyList())
                }
        )
    }

    suspend fun submitRadioShoutout(
        senderName: String,
        requestType: String,
        stationName: String,
        message: String
    ): Result<Unit> = try {
        val uid = requireUid()
        val safeType = if (requestType == "SONG_REQUEST") "SONG_REQUEST" else "SHOUTOUT"
        db.collection("radio_requests").document()
            .set(
                mapOf(
                    "userId" to uid,
                    "senderName" to senderName.trim().ifBlank { "Listener" }.take(80),
                    "requestType" to safeType,
                    "stationName" to stationName.trim().ifBlank { "Viki’s Radio" }.take(100),
                    "message" to message.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteRadioShoutout(requestId: String): Result<Unit> = try {
        requireUid()
        db.collection("radio_requests").document(safeId(requestId)).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Editorial News Tip Queue ---
    fun observeEditorialTipQueue(): Flow<List<EditorialTipQueueItem>> = flow {
        emitAll(
            db.collection("editorial_tips")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            EditorialTipQueueItem(
                                id = doc.id,
                                userId = doc.getString("userId").orEmpty(),
                                authorName = doc.getString("authorName").orEmpty(),
                                headline = doc.getString("headline").orEmpty(),
                                location = doc.getString("location").orEmpty(),
                                category = doc.getString("category").orEmpty(),
                                details = doc.getString("details").orEmpty(),
                                hasPhoto = doc.getBoolean("hasPhoto") ?: false,
                                status = doc.getString("status") ?: "PENDING",
                                reviewedBy = doc.getString("reviewedBy"),
                                createdAt = doc.getTimestamp("createdAt")
                            )
                        }.getOrNull()
                    }.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(40)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyList())
                }
        )
    }

    suspend fun submitToEditorialQueue(
        authorName: String,
        headline: String,
        location: String,
        category: String,
        details: String,
        hasPhoto: Boolean
    ): Result<Unit> = try {
        val uid = requireUid()
        db.collection("editorial_tips").document()
            .set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Citizen Reporter" }.take(80),
                    "headline" to headline.trim().take(160),
                    "location" to location.trim().take(100),
                    "category" to category.trim().take(60),
                    "details" to details.trim().take(2000),
                    "hasPhoto" to hasPhoto,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateEditorialTipStatus(
        tipId: String,
        newStatus: String,
        reviewerName: String
    ): Result<Unit> = try {
        requireUid()
        val safeStatus = newStatus.takeIf { it in setOf("PENDING", "APPROVED", "REJECTED") } ?: "PENDING"
        db.collection("editorial_tips").document(safeId(tipId))
            .update(
                mapOf(
                    "status" to safeStatus,
                    "reviewedBy" to reviewerName.trim().ifBlank { "Editor" }.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Crowd-Reported Fuel Prices ---
    fun observeFuelReports(): Flow<List<FuelPriceReport>> = flow {
        emitAll(
            db.collection("fuel_reports")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            FuelPriceReport(
                                id = doc.id,
                                userId = doc.getString("userId").orEmpty(),
                                reporterName = doc.getString("reporterName").orEmpty(),
                                city = doc.getString("city").orEmpty(),
                                stationName = doc.getString("stationName").orEmpty(),
                                pmsPriceNgn = doc.getLong("pmsPriceNgn")?.toInt() ?: 0,
                                dieselPriceNgn = doc.getLong("dieselPriceNgn")?.toInt(),
                                createdAt = doc.getTimestamp("createdAt")
                            )
                        }.getOrNull()
                    }.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(25)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyList())
                }
        )
    }

    suspend fun submitFuelReport(
        reporterName: String,
        city: String,
        stationName: String,
        pmsPriceNgn: Int,
        dieselPriceNgn: Int?
    ): Result<Unit> = try {
        val uid = requireUid()
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("reporterName", reporterName.trim().ifBlank { "Member" }.take(80))
            put("city", city.trim().take(60))
            put("stationName", stationName.trim().take(100))
            put("pmsPriceNgn", pmsPriceNgn.coerceIn(200, 5000))
            if (dieselPriceNgn != null && dieselPriceNgn in 200..6000) {
                put("dieselPriceNgn", dieselPriceNgn)
            }
            put("createdAt", FieldValue.serverTimestamp())
        }
        db.collection("fuel_reports").document().set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteFuelReport(reportId: String): Result<Unit> = try {
        requireUid()
        db.collection("fuel_reports").document(safeId(reportId)).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Marketplace Orders ---
    fun observeOrders(userId: String): Flow<List<OrderRecord>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("orders")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            OrderRecord(
                                id = doc.id,
                                userId = doc.getString("userId").orEmpty(),
                                itemsSummary = doc.getString("itemsSummary").orEmpty(),
                                itemCount = doc.getLong("itemCount")?.toInt() ?: 1,
                                totalNgn = doc.getLong("totalNgn") ?: 0L,
                                customerName = doc.getString("customerName").orEmpty(),
                                phone = doc.getString("phone").orEmpty(),
                                deliveryAddress = doc.getString("deliveryAddress").orEmpty(),
                                paymentMethod = doc.getString("paymentMethod") ?: "WHATSAPP",
                                status = doc.getString("status") ?: "PENDING_CONFIRMATION",
                                createdAt = doc.getTimestamp("createdAt")
                            )
                        }.getOrNull()
                    }.sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyList())
                }
        )
    }

    suspend fun placeOrder(
        items: List<CartItem>,
        customerName: String,
        phone: String,
        deliveryAddress: String,
        paymentMethod: String
    ): Result<Unit> = try {
        val uid = requireUid()
        if (items.isEmpty()) throw IllegalArgumentException("Your cart is empty.")
        val safePayment = paymentMethod.takeIf { it in setOf("PAYSTACK", "BANK_TRANSFER", "WHATSAPP") } ?: "WHATSAPP"
        val summary = items.joinToString("; ") {
            val sz = if (it.selectedSize != null) " (EU ${it.selectedSize})" else ""
            "${it.quantity}x ${it.product.name}$sz"
        }.take(1000)
        val total = items.sumOf { it.subtotalNgn }
        val count = items.sumOf { it.quantity }.coerceIn(1, 50)
        db.collection("users").document(uid).collection("orders").document()
            .set(
                mapOf(
                    "userId" to uid,
                    "itemsSummary" to summary,
                    "itemCount" to count,
                    "totalNgn" to total,
                    "customerName" to customerName.trim().take(100),
                    "phone" to phone.trim().take(32),
                    "deliveryAddress" to deliveryAddress.trim().take(300),
                    "paymentMethod" to safePayment,
                    "status" to "PENDING_CONFIRMATION",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteOrder(orderId: String): Result<Unit> = try {
        val uid = requireUid()
        db.collection("users").document(uid).collection("orders")
            .document(safeId(orderId)).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
