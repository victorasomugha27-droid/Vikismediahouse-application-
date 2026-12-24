package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VikisRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access your account.")
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        return cleaned.ifEmpty { "item_${System.currentTimeMillis()}" }
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeBookmarks(userId: String): Flow<List<MediaBookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MediaBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeEnquiries(userId: String): Flow<List<ServiceEnquiry>> = flow {
        val path = "users/$userId/enquiries"
        emitAll(
            db.collection("users").document(userId).collection("enquiries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ServiceEnquiry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeNotifications(userId: String): Flow<List<UserNotification>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        photoUrl: String?
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifEmpty { "Viki Member" }.take(100)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) put("email", email.trim().take(150))
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl.trim().take(500))
                    put("membershipStatus", MembershipStatus.FREE.name)
                    put("prefTvAlerts", true)
                    put("prefNewsAlerts", true)
                    put("prefRadioAlerts", true)
                    put("prefMembershipAlerts", true)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()

                // Seed a single welcoming in-app inbox item for new accounts
                val welcomeRef = docRef.collection("notifications").document("welcome_001")
                welcomeRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome to Viki’s Media House",
                        "body" to "Inform. Educate. Entertain. Activate your 1-month free trial inside Account anytime.",
                        "category" to NotificationCategory.SYSTEM.name,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAlertPreferences(
        prefTvAlerts: Boolean,
        prefNewsAlerts: Boolean,
        prefRadioAlerts: Boolean,
        prefMembershipAlerts: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "prefTvAlerts" to prefTvAlerts,
                    "prefNewsAlerts" to prefNewsAlerts,
                    "prefRadioAlerts" to prefRadioAlerts,
                    "prefMembershipAlerts" to prefMembershipAlerts,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startOneMonthFreeTrial(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "membershipStatus" to MembershipStatus.TRIAL_ACTIVE.name,
                    "trialStartedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val notifRef = docRef.collection("notifications").document("trial_started")
            notifRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to "1-Month Free Trial Activated",
                    "body" to "Your trial request is active on your profile. Renewals are ₦2,000/month after the trial via verified payment.",
                    "category" to NotificationCategory.MEMBERSHIP.name,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logPaymentEnquiry(
        note: String,
        contactPhone: String?
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/enquiries"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val enqRef = userRef.collection("enquiries").document()
            path = enqRef.path
            val safeNote = note.trim().ifEmpty {
                "Requesting payment instructions for Viki’s Media House Premium Membership (₦2,000/month)."
            }.take(1000)

            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("category", EnquiryCategory.MEMBERSHIP_PAYMENT.name)
                put("title", "Premium Membership Enquiry (₦2,000/mo)")
                put("details", safeNote)
                val phone = contactPhone?.trim().orEmpty()
                if (phone.isNotEmpty()) put("contactPhone", phone.take(32))
                put("status", "SUBMITTED_PENDING_REVIEW")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            enqRef.set(payload).await()

            userRef.update(
                mapOf(
                    "membershipStatus" to MembershipStatus.PAYMENT_ENQUIRY_SENT.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val notifRef = userRef.collection("notifications").document()
            notifRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to "Payment Enquiry Logged (Unverified)",
                    "body" to "Your ₦2,000/month enquiry was saved. Payment is NOT confirmed until verified by an authorized provider.",
                    "category" to NotificationCategory.MEMBERSHIP.name,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        mediaId: String,
        mediaType: MediaType,
        title: String,
        subtitle: String,
        currentlySaved: Boolean
    ): Result<Unit> {
        val safeId = sanitizeDocId(mediaId)
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("bookmarks").document(safeId)
            path = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                val safeTitle = title.trim().ifEmpty { "Saved Item" }.take(120)
                val safeSubtitle = subtitle.trim().take(200)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "mediaId" to mediaId.take(80),
                        "mediaType" to mediaType.name,
                        "title" to safeTitle,
                        "subtitle" to safeSubtitle,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeBookmark(bookmarkId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$bookmarkId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("bookmarks").document(bookmarkId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitServiceEnquiry(
        category: EnquiryCategory,
        title: String,
        details: String,
        contactPhone: String?
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanDetails = details.trim()
        val cleanPhone = contactPhone?.trim().orEmpty()
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter a subject of at least 2 characters."))
        }
        if (cleanDetails.length < 4) {
            return Result.failure(IllegalArgumentException("Please include a brief message (at least 4 characters)."))
        }
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/enquiries"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val docRef = userRef.collection("enquiries").document()
            path = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("category", category.name)
                put("title", cleanTitle.take(120))
                put("details", cleanDetails.take(1000))
                if (cleanPhone.isNotEmpty()) put("contactPhone", cleanPhone.take(32))
                put("status", "SUBMITTED_PENDING_REVIEW")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()

            val notifRef = userRef.collection("notifications").document()
            notifRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to "Enquiry Saved: ${cleanTitle.take(60)}",
                    "body" to "Your ${category.label} request is saved pending desk review.",
                    "category" to NotificationCategory.MARKETPLACE.name,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String, read: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "read" to read,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun loadLatestDigestNotifications(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notifications"
        return try {
            val uid = requireUserId()
            val notifCol = db.collection("users").document(uid).collection("notifications")
            val digests = listOf(
                Triple(
                    "digest_news_aba",
                    "Abia News Preview: Aba Artisans Spotlight",
                    "New editorial preview stories with pictures are ready inside Abia State Newsroom."
                ) to NotificationCategory.NEWS,
                Triple(
                    "digest_movies_slate",
                    "Movies & Videos: 8 Titles Updated",
                    "Behind-the-scenes features, documentaries, and short dramas are now listed for bookmarking."
                ) to NotificationCategory.TV,
                Triple(
                    "digest_music_picks",
                    "Music Lounge: Fresh Songs Added",
                    "Explore 8 newly added Highlife, Afrobeats, Acoustic & Gospel track highlights."
                ) to NotificationCategory.SYSTEM,
                Triple(
                    "digest_marketplace_new",
                    "Marketplace: New Studio & Reels Services",
                    "Podcast & Voice-Over Studio Booking plus Social Reels Packs are open for enquiry."
                ) to NotificationCategory.MARKETPLACE
            )
            digests.forEach { (content, cat) ->
                val (docId, title, body) = content
                val docRef = notifCol.document(docId)
                path = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to title,
                        "body" to body,
                        "category" to cat.name,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
