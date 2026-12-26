package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExamAttempt
import com.example.data.Flashcard
import com.example.data.FocusLog
import com.example.data.MedicoreRepository
import com.example.data.Question
import com.example.data.QuestionDifficulty
import com.example.data.StudySession
import com.example.data.TimerMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicoreViewModel(
    private val repository: MedicoreRepository,
    val currentUserId: String,
    val initialDisplayName: String,
    val initialEmail: String?
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow("profile")

    val questionsState: StateFlow<UiState<List<Question>>> =
        repository.observeQuestions(currentUserId).toUiStateFlow("questions")

    val sessionsState: StateFlow<UiState<List<StudySession>>> =
        repository.observeSessions(currentUserId).toUiStateFlow("sessions")

    val flashcardsState: StateFlow<UiState<List<Flashcard>>> =
        repository.observeFlashcards(currentUserId).toUiStateFlow("flashcards")

    val attemptsState: StateFlow<UiState<List<ExamAttempt>>> =
        repository.observeAttempts(currentUserId).toUiStateFlow("attempts")

    val focusLogsState: StateFlow<UiState<List<FocusLog>>> =
        repository.observeFocusLogs(currentUserId).toUiStateFlow("focusLogs")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName, initialEmail)
                .onFailure { Log.w(TAG, "Profile sync warning: ${it.message}") }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    fun clearToast() {
        _toastMessage.value = null
    }

    fun addQuestion(
        stem: String,
        options: List<String>,
        answerIndex: Int,
        explanation: String,
        subject: String,
        topic: String,
        difficulty: QuestionDifficulty,
        premium: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        launchMutation("Question added to your bank.", onSuccess) {
            repository.addQuestion(stem, options, answerIndex, explanation, subject, topic, difficulty, premium)
        }
    }

    fun deleteQuestion(questionId: String) {
        launchMutation("Question removed.") {
            repository.deleteQuestion(questionId)
        }
    }

    fun addSession(title: String, date: String, time: String, onSuccess: () -> Unit = {}) {
        launchMutation("Study session scheduled.", onSuccess) {
            repository.addStudySession(title, date, time)
        }
    }

    fun toggleSession(session: StudySession) {
        viewModelScope.launch {
            repository.toggleStudySession(session.id, !session.completed)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not update session." }
        }
    }

    fun deleteSession(sessionId: String) {
        launchMutation("Session deleted.") {
            repository.deleteStudySession(sessionId)
        }
    }

    fun addFlashcard(front: String, back: String, subject: String, onSuccess: () -> Unit = {}) {
        launchMutation("Flashcard created.", onSuccess) {
            repository.addFlashcard(front, back, subject)
        }
    }

    fun toggleFlashcardMastered(card: Flashcard) {
        viewModelScope.launch {
            repository.toggleFlashcardMastered(card.id, !card.mastered)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not update flashcard." }
        }
    }

    fun deleteFlashcard(cardId: String) {
        launchMutation("Flashcard deleted.") {
            repository.deleteFlashcard(cardId)
        }
    }

    fun recordExamAttempt(score: Int, totalQuestions: Int, durationSeconds: Int) {
        viewModelScope.launch {
            repository.recordExamAttempt(score, totalQuestions, durationSeconds)
                .onSuccess { _toastMessage.value = "Exam attempt saved to your analytics." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save attempt." }
        }
    }

    fun recordFocusLog(mode: TimerMode, durationMinutes: Int, objective: String) {
        viewModelScope.launch {
            repository.recordFocusLog(mode, durationMinutes, objective)
                .onSuccess { _toastMessage.value = "${mode.key} session logged ($durationMinutes min)." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not log session." }
        }
    }

    fun loadStarterMedicalDeck() {
        launchMutation("Loaded 6 starter MCQs & 5 flashcards.") {
            repository.loadStarterMedicalDeck()
        }
    }

    private fun launchMutation(
        successMessage: String,
        onSuccess: () -> Unit = {},
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result
                .onSuccess {
                    _toastMessage.value = successMessage
                    onSuccess()
                }
                .onFailure { error ->
                    _toastMessage.value = error.localizedMessage ?: "Operation failed. Please try again."
                }
        }
    }

    private companion object {
        const val TAG = "MedicoreVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
