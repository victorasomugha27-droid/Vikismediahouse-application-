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

data class BlockedUserRecord(
    val blockedUserId: String = "",
    val displayName: String = "",
    val createdAt: Timestamp? = null
)

data class PredictorLeaderboardEntry(
    val userId: String = "",
    val displayName: String = "",
    val totalPredictions: Int = 0,
    val streakCount: Int = 0,
    val badge: String = "Rookie Fan",
    val updatedAt: Timestamp? = null
) {
    companion object {
        fun computeBadge(total: Int): String = when {
            total >= 25 -> "Matchday Legend"
            total >= 12 -> "Sharp Pundit"
            total >= 5 -> "Rising Tipster"
            else -> "Rookie Fan"
        }
    }
}

/**
 * Firestore repository handling Google Play UGC safety controls (content reporting & user blocking)
 * and the community sports prediction leaderboard.
 */
class SafetyAndLeaderboardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifEmpty { "id_${System.currentTimeMillis()}" }

    // --- Blocked Users ---
    fun observeBlockedUsers(userId: String): Flow<List<BlockedUserRecord>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("blocked_users")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            BlockedUserRecord(
                                blockedUserId = doc.getString("blockedUserId") ?: doc.id,
                                displayName = doc.getString("displayName").orEmpty().ifBlank { "Member" },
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

    suspend fun blockUser(blockedUserId: String, displayName: String): Result<Unit> = try {
        val uid = requireUid()
        if (blockedUserId == uid) throw IllegalArgumentException("You cannot block yourself.")
        val docId = safeId(blockedUserId)
        db.collection("users").document(uid).collection("blocked_users").document(docId)
            .set(
                mapOf(
                    "userId" to uid,
                    "blockedUserId" to blockedUserId.take(120),
                    "displayName" to displayName.trim().ifBlank { "Member" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun unblockUser(blockedUserId: String): Result<Unit> = try {
        val uid = requireUid()
        db.collection("users").document(uid).collection("blocked_users")
            .document(safeId(blockedUserId)).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- UGC Content Reporting ---
    suspend fun submitContentReport(
        targetType: String,
        targetId: String,
        reportedUserId: String,
        reason: String,
        snippet: String
    ): Result<Unit> = try {
        val uid = requireUid()
        val safeType = targetType.takeIf { it in setOf("COMMENT", "SHOUTOUT", "EDITORIAL_TIP") } ?: "COMMENT"
        db.collection("content_reports").document()
            .set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to safeType,
                    "targetId" to safeId(targetId),
                    "reportedUserId" to reportedUserId.take(120),
                    "reason" to reason.trim().ifBlank { "Inappropriate content" }.take(120),
                    "snippet" to snippet.trim().take(200),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Prediction Leaderboard ---
    fun observeLeaderboard(): Flow<List<PredictorLeaderboardEntry>> = flow {
        emitAll(
            db.collection("prediction_leaderboard")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            val total = doc.getLong("totalPredictions")?.toInt() ?: 0
                            PredictorLeaderboardEntry(
                                userId = doc.getString("userId") ?: doc.id,
                                displayName = doc.getString("displayName").orEmpty().ifBlank { "Fan" },
                                totalPredictions = total,
                                streakCount = doc.getLong("streakCount")?.toInt() ?: 1,
                                badge = doc.getString("badge") ?: PredictorLeaderboardEntry.computeBadge(total),
                                updatedAt = doc.getTimestamp("updatedAt")
                            )
                        }.getOrNull()
                    }.sortedWith(compareByDescending<PredictorLeaderboardEntry> { it.totalPredictions }.thenByDescending { it.streakCount })
                        .take(15)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyList())
                }
        )
    }

    suspend fun recordPredictionActivity(displayName: String): Result<Unit> = try {
        val uid = requireUid()
        val ref = db.collection("prediction_leaderboard").document(uid)
        val snap = ref.get().await()
        val nextTotal = if (snap.exists()) (snap.getLong("totalPredictions")?.toInt() ?: 0) + 1 else 1
        val nextStreak = if (snap.exists()) (snap.getLong("streakCount")?.toInt() ?: 0) + 1 else 1
        val safeName = displayName.trim().ifBlank { "Fan" }.take(80)
        val badge = PredictorLeaderboardEntry.computeBadge(nextTotal)
        ref.set(
            mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "totalPredictions" to nextTotal,
                "streakCount" to nextStreak,
                "badge" to badge,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
