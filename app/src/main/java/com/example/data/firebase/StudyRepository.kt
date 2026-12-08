package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.model.QuestionRecord
import com.example.model.UserProgress
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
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

    private fun requireVerifiedUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("必须先使用 Google 账号登录")
        check(uid == expectedUserId) { "登录账号已切换，拒绝跨账号写入" }
        return uid
    }

    fun observeUserProgress(userId: String): Flow<UserProgress?> {
        require(userId.isNotBlank()) { "userId must not be blank" }
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    UserProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    fun observeQuestionRecords(userId: String): Flow<Map<String, QuestionRecord>> {
        require(userId.isNotBlank()) { "userId must not be blank" }
        return db.collection("users").document(userId)
            .collection("records")
            .snapshots()
            .map { querySnapshot ->
                querySnapshot
                    .toObjects(
                        QuestionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    .associateBy { it.questionId.ifBlank { it.id } }
            }
    }

    suspend fun ensureUserProgressInitialized(
        userId: String,
        displayName: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireVerifiedUserId(userId)
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val safeName = (displayName ?: "").trim().take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "currentQuestionIndex" to 0L,
                    "answeredCount" to 0L,
                    "correctCount" to 0L,
                    "totalAttempts" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitAnswer(
        userId: String,
        displayName: String?,
        questionId: String,
        selectedIndex: Int,
        isCorrect: Boolean,
        nextCursorIndex: Int,
        totalAnsweredCount: Int,
        totalCorrectCount: Int
    ): Result<Unit> {
        val path = "users/$userId/records/$questionId"
        return try {
            val uid = requireVerifiedUserId(userId)
            require(questionId.matches(VALID_ID_REGEX) && questionId.length <= 64) {
                "Invalid questionId"
            }
            require(selectedIndex in 0..10) { "Invalid selectedIndex" }

            val userRef = db.collection("users").document(uid)
            val recRef = userRef.collection("records").document(questionId)
            val userSnap = userRef.get().await()
            val recSnap = recRef.get().await()

            val clampedCursor = nextCursorIndex.coerceIn(0, 1000).toLong()
            val clampedAnswered = totalAnsweredCount.coerceIn(0, 1000).toLong()
            val clampedCorrect = totalCorrectCount.coerceIn(0, 1000).toLong()
            val safeName = (displayName ?: "").trim().take(80)

            val batch = db.batch()
            if (!recSnap.exists()) {
                val createRecord = mapOf(
                    "userId" to uid,
                    "questionId" to questionId,
                    "selectedIndex" to selectedIndex.toLong(),
                    "correct" to isCorrect,
                    "inWrongBank" to !isCorrect,
                    "wrongCount" to if (isCorrect) 0L else 1L,
                    "flagged" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(recRef, createRecord)
            } else {
                val existingWrong = recSnap.getBoolean("inWrongBank") ?: false
                val existingWrongCount = (recSnap.getLong("wrongCount") ?: 0L).coerceIn(0L, 999L)
                val updateRecord = mapOf(
                    "selectedIndex" to selectedIndex.toLong(),
                    "correct" to isCorrect,
                    "inWrongBank" to if (!isCorrect) true else existingWrong,
                    "wrongCount" to if (!isCorrect) existingWrongCount + 1L else existingWrongCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.update(recRef, updateRecord)
            }

            if (!userSnap.exists()) {
                val createUser = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "currentQuestionIndex" to clampedCursor,
                    "answeredCount" to clampedAnswered,
                    "correctCount" to clampedCorrect,
                    "totalAttempts" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(userRef, createUser)
            } else {
                val updateUser = mapOf(
                    "currentQuestionIndex" to clampedCursor,
                    "answeredCount" to clampedAnswered,
                    "correctCount" to clampedCorrect,
                    "totalAttempts" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.update(userRef, updateUser)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSequentialCursor(
        userId: String,
        displayName: String?,
        newIndex: Int
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireVerifiedUserId(userId)
            val userRef = db.collection("users").document(uid)
            val clamped = newIndex.coerceIn(0, 1000).toLong()
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val safeName = (displayName ?: "").trim().take(80)
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "currentQuestionIndex" to clamped,
                        "answeredCount" to 0L,
                        "correctCount" to 0L,
                        "totalAttempts" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.update(
                    mapOf(
                        "currentQuestionIndex" to clamped,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFlag(
        userId: String,
        questionId: String,
        newFlagged: Boolean
    ): Result<Unit> {
        val path = "users/$userId/records/$questionId"
        return try {
            val uid = requireVerifiedUserId(userId)
            require(questionId.matches(VALID_ID_REGEX) && questionId.length <= 64) {
                "Invalid questionId"
            }
            val recRef = db.collection("users").document(uid)
                .collection("records").document(questionId)
            val snap = recRef.get().await()
            if (!snap.exists()) {
                recRef.set(
                    mapOf(
                        "userId" to uid,
                        "questionId" to questionId,
                        "selectedIndex" to -1L,
                        "correct" to false,
                        "inWrongBank" to false,
                        "wrongCount" to 0L,
                        "flagged" to newFlagged,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                recRef.update(
                    mapOf(
                        "flagged" to newFlagged,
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

    suspend fun removeFromWrongBank(
        userId: String,
        questionId: String
    ): Result<Unit> {
        val path = "users/$userId/records/$questionId"
        return try {
            val uid = requireVerifiedUserId(userId)
            require(questionId.matches(VALID_ID_REGEX) && questionId.length <= 64) {
                "Invalid questionId"
            }
            val recRef = db.collection("users").document(uid)
                .collection("records").document(questionId)
            val snap = recRef.get().await()
            if (snap.exists()) {
                recRef.update(
                    mapOf(
                        "inWrongBank" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private companion object {
        val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
    }
}
