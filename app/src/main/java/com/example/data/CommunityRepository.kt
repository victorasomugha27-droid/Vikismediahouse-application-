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

enum class ArticleReaction(val label: String) {
    LIKE("Like"),
    INSIGHTFUL("Insightful"),
    IMPORTANT("Important"),
    SUPPORT("Support")
}

enum class MatchPick(val label: String) {
    HOME("Home"),
    DRAW("Draw"),
    AWAY("Away")
}

data class CommunityPoll(
    val id: String,
    val question: String,
    val topic: String,
    val options: List<String>
)

data class PollVoteTally(
    val pollId: String,
    val counts: Map<Int, Int> = emptyMap(),
    val myOptionIndex: Int? = null
) {
    val totalVotes: Int get() = counts.values.sum()
    fun percentFor(index: Int): Int {
        if (totalVotes == 0) return 0
        return ((counts[index] ?: 0) * 100) / totalVotes
    }
}

data class MatchPredictionTally(
    val matchId: String,
    val counts: Map<MatchPick, Int> = emptyMap(),
    val myPick: MatchPick? = null
) {
    val totalVotes: Int get() = counts.values.sum()
    fun percentFor(pick: MatchPick): Int {
        if (totalVotes == 0) return 0
        return ((counts[pick] ?: 0) * 100) / totalVotes
    }
}

data class NewsTipRecord(
    val id: String = "",
    val userId: String = "",
    val headline: String = "",
    val location: String = "",
    val category: String = "",
    val details: String = "",
    val contactPhone: String? = null,
    val hasPhoto: Boolean = false,
    val photoFileName: String? = null,
    val status: String = "SUBMITTED_PENDING_REVIEW",
    val createdAt: Timestamp? = null
)

object CommunityPollsCatalog {
    val activePolls: List<CommunityPoll> = listOf(
        CommunityPoll(
            id = "poll_abia_priority_2027",
            question = "Which Abia State upgrade matters most to your community right now?",
            topic = "Abia State",
            options = listOf(
                "Roads & drainage",
                "Power & water supply",
                "Healthcare & schools",
                "Jobs & Aba trade support"
            )
        ),
        CommunityPoll(
            id = "poll_super_eagles_focus",
            question = "What should the Super Eagles prioritize ahead of the next qualifier?",
            topic = "Sports",
            options = listOf(
                "Home-based NPFL talent",
                "Stronger midfield defense",
                "More attacking pressing"
            )
        ),
        CommunityPoll(
            id = "poll_vikis_show_format",
            question = "Which morning show language do you listen to most on Viki’s Media?",
            topic = "Radio & News",
            options = listOf(
                "English",
                "Igbo (Asụsụ Igbo)",
                "Nigerian Pidgin",
                "Mix of all three"
            )
        )
    )
}

/**
 * Firestore-backed repository for community polls, match predictions,
 * article reactions, and citizen news tip submissions.
 */
class CommunityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifEmpty { "id_${System.currentTimeMillis()}" }

    fun observeNewsTips(userId: String): Flow<List<NewsTipRecord>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("news_tips")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        runCatching {
                            NewsTipRecord(
                                id = doc.id,
                                userId = doc.getString("userId").orEmpty(),
                                headline = doc.getString("headline").orEmpty(),
                                location = doc.getString("location").orEmpty(),
                                category = doc.getString("category").orEmpty(),
                                details = doc.getString("details").orEmpty(),
                                contactPhone = doc.getString("contactPhone"),
                                hasPhoto = doc.getBoolean("hasPhoto") ?: false,
                                photoFileName = doc.getString("photoFileName"),
                                status = doc.getString("status") ?: "SUBMITTED_PENDING_REVIEW",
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

    fun observeMyArticleReactions(userId: String): Flow<Map<String, ArticleReaction>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("article_reactions")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val raw = doc.getString("reaction") ?: return@mapNotNull null
                        val reaction = ArticleReaction.entries.firstOrNull { it.name == raw }
                            ?: return@mapNotNull null
                        doc.id to reaction
                    }.toMap()
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(emptyMap())
                }
        )
    }

    suspend fun toggleArticleReaction(
        articleId: String,
        reaction: ArticleReaction,
        currentReaction: ArticleReaction?
    ): Result<Unit> {
        return try {
            val uid = requireUid()
            val cleanId = safeId(articleId)
            val ref = db.collection("users").document(uid)
                .collection("article_reactions").document(cleanId)
            if (currentReaction == reaction) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "articleId" to cleanId,
                        "reaction" to reaction.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitNewsTip(
        headline: String,
        location: String,
        category: String,
        details: String,
        contactPhone: String?,
        photoFileName: String?
    ): Result<Unit> {
        return try {
            val uid = requireUid()
            val ref = db.collection("users").document(uid)
                .collection("news_tips").document()
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("headline", headline.trim().take(160))
                put("location", location.trim().take(100))
                put("category", category.trim().take(60))
                put("details", details.trim().take(2000))
                val phone = contactPhone?.trim().orEmpty()
                if (phone.isNotEmpty()) put("contactPhone", phone.take(32))
                put("hasPhoto", !photoFileName.isNullOrBlank())
                if (!photoFileName.isNullOrBlank()) put("photoFileName", photoFileName.take(160))
                put("status", "SUBMITTED_PENDING_REVIEW")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteNewsTip(tipId: String): Result<Unit> {
        return try {
            val uid = requireUid()
            db.collection("users").document(uid)
                .collection("news_tips").document(safeId(tipId))
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observePollTally(pollId: String): Flow<PollVoteTally> = flow {
        val cleanPoll = safeId(pollId)
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("community_polls").document(cleanPoll).collection("votes")
                .snapshots()
                .map { snap ->
                    val counts = mutableMapOf<Int, Int>()
                    var mine: Int? = null
                    snap.documents.forEach { doc ->
                        val idx = doc.getLong("optionIndex")?.toInt() ?: return@forEach
                        counts[idx] = (counts[idx] ?: 0) + 1
                        if (uid != null && doc.id == uid) mine = idx
                    }
                    PollVoteTally(pollId = cleanPoll, counts = counts, myOptionIndex = mine)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(PollVoteTally(pollId = cleanPoll))
                }
        )
    }

    suspend fun voteOnPoll(pollId: String, optionIndex: Int): Result<Unit> {
        return try {
            val uid = requireUid()
            val cleanPoll = safeId(pollId)
            db.collection("community_polls").document(cleanPoll)
                .collection("votes").document(uid)
                .set(
                    mapOf(
                        "userId" to uid,
                        "pollId" to cleanPoll,
                        "optionIndex" to optionIndex.coerceIn(0, 5),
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

    fun observeMatchPrediction(matchId: String): Flow<MatchPredictionTally> = flow {
        val cleanMatch = safeId(matchId)
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("match_predictions").document(cleanMatch).collection("votes")
                .snapshots()
                .map { snap ->
                    val counts = mutableMapOf<MatchPick, Int>()
                    var mine: MatchPick? = null
                    snap.documents.forEach { doc ->
                        val raw = doc.getString("pick") ?: return@forEach
                        val pick = MatchPick.entries.firstOrNull { it.name == raw } ?: return@forEach
                        counts[pick] = (counts[pick] ?: 0) + 1
                        if (uid != null && doc.id == uid) mine = pick
                    }
                    MatchPredictionTally(matchId = cleanMatch, counts = counts, myPick = mine)
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(MatchPredictionTally(matchId = cleanMatch))
                }
        )
    }

    suspend fun submitMatchPrediction(matchId: String, pick: MatchPick): Result<Unit> {
        return try {
            val uid = requireUid()
            val cleanMatch = safeId(matchId)
            db.collection("match_predictions").document(cleanMatch)
                .collection("votes").document(uid)
                .set(
                    mapOf(
                        "userId" to uid,
                        "matchId" to cleanMatch,
                        "pick" to pick.name,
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
}
