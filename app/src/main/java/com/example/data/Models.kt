package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val studyStreakDays: Long = 0L,
    val totalFocusMinutes: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Question(
    @DocumentId val id: String = "",
    val userId: String = "",
    val stem: String = "",
    val options: List<String> = emptyList(),
    val answerIndex: Long = 0L,
    val explanation: String = "",
    val subject: String = "Anatomy",
    val topic: String = "",
    val difficulty: String = "medium",
    val premium: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val date: String = "",
    val time: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val front: String = "",
    val back: String = "",
    val subject: String = "Anatomy",
    val mastered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val accuracyPercent: Int
        get() = if (totalQuestions > 0L) ((score * 100.0) / totalQuestions).toInt() else 0
}

@Keep
@IgnoreExtraProperties
data class FocusLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = "Focus",
    val durationMinutes: Long = 25L,
    val objective: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class QuestionDifficulty(val key: String, val label: String) {
    EASY("easy", "Easy"),
    MEDIUM("medium", "Medium"),
    HARD("hard", "Hard");

    companion object {
        fun fromKey(raw: String): QuestionDifficulty =
            entries.firstOrNull { it.key == raw } ?: MEDIUM
    }
}

enum class TimerMode(val key: String, val defaultMinutes: Int) {
    FOCUS("Focus", 25),
    SHORT_BREAK("Short break", 5),
    LONG_BREAK("Long break", 15);

    companion object {
        fun fromKey(raw: String): TimerMode =
            entries.firstOrNull { it.key == raw } ?: FOCUS
    }
}
