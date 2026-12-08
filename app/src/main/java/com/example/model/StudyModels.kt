package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val currentQuestionIndex: Long = 0L,
    val answeredCount: Long = 0L,
    val correctCount: Long = 0L,
    val totalAttempts: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val selectedIndex: Long = -1L,
    val correct: Boolean = false,
    val inWrongBank: Boolean = false,
    val wrongCount: Long = 0L,
    val flagged: Boolean = false,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class PracticeMode {
    SEQUENTIAL,
    WRONG_BANK,
    DOUBT_BANK
}
