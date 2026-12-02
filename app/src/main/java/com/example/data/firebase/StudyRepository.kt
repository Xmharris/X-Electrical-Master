package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudyRepository(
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
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun requireMatchingUserId(expectedUserId: String): String {
        val uid = requireUserId()
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireMatchingUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val uid = requireMatchingUserId(userId)
        val path = "users/$uid/quizAttempts"
        emitAll(
            db.collection("users").document(uid).collection("quizAttempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFlashcardProgress(userId: String): Flow<List<FlashcardProgress>> = flow {
        val uid = requireMatchingUserId(userId)
        val path = "users/$uid/flashcardProgress"
        emitAll(
            db.collection("users").document(uid).collection("flashcardProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FlashcardProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookmarks(userId: String): Flow<List<CodeBookmark>> = flow {
        val uid = requireMatchingUserId(userId)
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CodeBookmark::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, rawDisplayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = rawDisplayName?.trim()?.take(80).takeUnless { it.isNullOrBlank() }
                    ?: "Electrician"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "examGoal" to ExamGoal.JOURNEYMAN.name,
                    "necEdition" to "2023",
                    "targetScorePercent" to 80,
                    "studyStreakDays" to 1,
                    "totalQuestionsAnswered" to 0,
                    "totalCorrectAnswers" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateExamPreferences(
        userId: String,
        displayName: String,
        examGoal: ExamGoal,
        necEdition: String,
        targetScorePercent: Int
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUserId(userId)
            val safeName = displayName.trim().take(80).ifBlank { "Electrician" }
            val safeEdition = if (necEdition in listOf("2020", "2023", "2026")) necEdition else "2023"
            val safeTarget = targetScorePercent.coerceIn(50, 100)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to safeName,
                    "examGoal" to examGoal.name,
                    "necEdition" to safeEdition,
                    "targetScorePercent" to safeTarget,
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

    suspend fun recordQuizAttempt(
        userId: String,
        category: String,
        articleFocus: String,
        totalQuestions: Int,
        correctCount: Int,
        durationSeconds: Int,
        examMode: ExamMode,
        currentProfile: UserProfile?
    ): Result<Unit> {
        var path = "users/$userId/quizAttempts"
        return try {
            val uid = requireMatchingUserId(userId)
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val safeScore = ((safeCorrect * 100) / safeTotal).coerceIn(0, 100)
            val safeDuration = durationSeconds.coerceIn(0, 86400)
            val safeCategory = category.trim().take(60).ifBlank { "General NEC" }
            val safeFocus = articleFocus.trim().take(60).ifBlank { "Mixed Articles" }

            val attemptRef = db.collection("users").document(uid)
                .collection("quizAttempts").document()
            path = attemptRef.path

            val attemptPayload = mapOf(
                "userId" to uid,
                "category" to safeCategory,
                "articleFocus" to safeFocus,
                "totalQuestions" to safeTotal,
                "correctCount" to safeCorrect,
                "scorePercent" to safeScore,
                "durationSeconds" to safeDuration,
                "examMode" to examMode.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            attemptRef.set(attemptPayload).await()

            // Also update aggregate metrics on UserProfile if it exists
            val profileRef = db.collection("users").document(uid)
            val prevTotal = (currentProfile?.totalQuestionsAnswered ?: 0L).toInt()
            val prevCorrect = (currentProfile?.totalCorrectAnswers ?: 0L).toInt()
            val prevStreak = (currentProfile?.studyStreakDays ?: 1L).toInt().coerceAtLeast(1)
            val newTotal = (prevTotal + safeTotal).coerceAtMost(100000)
            val newCorrect = (prevCorrect + safeCorrect).coerceAtMost(newTotal)
            path = profileRef.path
            profileRef.update(
                mapOf(
                    "studyStreakDays" to prevStreak,
                    "totalQuestionsAnswered" to newTotal,
                    "totalCorrectAnswers" to newCorrect,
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

    suspend fun recordFlashcardReview(
        userId: String,
        cardId: String,
        articleRef: String,
        category: String,
        knewIt: Boolean,
        existingProgress: FlashcardProgress?
    ): Result<Unit> {
        val safeCardId = sanitizeDocId(cardId)
        val path = "users/$userId/flashcardProgress/$safeCardId"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("flashcardProgress").document(safeCardId)

            val prevStreak = (existingProgress?.correctStreak ?: 0L).toInt()
            val prevCount = (existingProgress?.reviewCount ?: 0L).toInt()
            val newStreak = if (knewIt) (prevStreak + 1).coerceAtMost(1000) else 0
            val newCount = (prevCount + 1).coerceAtMost(10000)
            val newMastery = when {
                !knewIt -> MasteryLevel.LEARNING
                newStreak >= 3 -> MasteryLevel.MASTERED
                newStreak == 2 -> MasteryLevel.REVIEWING
                else -> MasteryLevel.LEARNING
            }

            if (existingProgress == null) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "articleRef" to articleRef.trim().take(40).ifBlank { "NEC" },
                        "category" to category.trim().take(60).ifBlank { "General" },
                        "masteryLevel" to newMastery.name,
                        "correctStreak" to newStreak,
                        "reviewCount" to newCount,
                        "bookmarked" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "masteryLevel" to newMastery.name,
                        "correctStreak" to newStreak,
                        "reviewCount" to newCount,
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

    suspend fun toggleFlashcardBookmark(
        userId: String,
        cardId: String,
        articleRef: String,
        category: String,
        existingProgress: FlashcardProgress?
    ): Result<Unit> {
        val safeCardId = sanitizeDocId(cardId)
        val path = "users/$userId/flashcardProgress/$safeCardId"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("flashcardProgress").document(safeCardId)

            if (existingProgress == null) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "articleRef" to articleRef.trim().take(40).ifBlank { "NEC" },
                        "category" to category.trim().take(60).ifBlank { "General" },
                        "masteryLevel" to MasteryLevel.NEW.name,
                        "correctStreak" to 0,
                        "reviewCount" to 0,
                        "bookmarked" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "bookmarked" to !existingProgress.bookmarked,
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

    suspend fun saveCodeBookmark(
        userId: String,
        articleId: String,
        articleNumber: String,
        title: String,
        category: String,
        personalNote: String? = null
    ): Result<Unit> {
        val safeId = sanitizeDocId(articleId)
        val path = "users/$userId/bookmarks/$safeId"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("bookmarks").document(safeId)

            val trimmedNote = personalNote?.trim()?.take(1000)?.takeIf { it.isNotEmpty() }
            val payload = mapOf(
                "userId" to uid,
                "articleNumber" to articleNumber.trim().take(40).ifBlank { "NEC" },
                "title" to title.trim().take(140).ifBlank { "NEC Reference" },
                "category" to category.trim().take(60).ifBlank { "General" },
                "personalNote" to trimmedNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBookmarkNote(
        userId: String,
        bookmarkId: String,
        personalNote: String
    ): Result<Unit> {
        val safeId = sanitizeDocId(bookmarkId)
        val path = "users/$userId/bookmarks/$safeId"
        return try {
            val uid = requireMatchingUserId(userId)
            db.collection("users").document(uid)
                .collection("bookmarks").document(safeId)
                .update(
                    mapOf(
                        "personalNote" to personalNote.trim().take(1000),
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

    suspend fun deleteBookmark(userId: String, bookmarkId: String): Result<Unit> {
        val safeId = sanitizeDocId(bookmarkId)
        val path = "users/$userId/bookmarks/$safeId"
        return try {
            val uid = requireMatchingUserId(userId)
            db.collection("users").document(uid)
                .collection("bookmarks").document(safeId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128).ifBlank { "doc_item" }
}
