package com.example.data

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

class MedicoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error -> logFlowError(error, OperationType.GET, path, userId) }
        )
    }

    fun observeQuestions(userId: String): Flow<List<Question>> = flow {
        val path = "users/$userId/questions"
        emitAll(
            userDoc(userId).collection("questions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Question::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeSessions(userId: String): Flow<List<StudySession>> = flow {
        val path = "users/$userId/sessions"
        emitAll(
            userDoc(userId).collection("sessions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudySession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { "${it.date} ${it.time}" }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
        val path = "users/$userId/flashcards"
        emitAll(
            userDoc(userId).collection("flashcards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Flashcard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeAttempts(userId: String): Flow<List<ExamAttempt>> = flow {
        val path = "users/$userId/attempts"
        emitAll(
            userDoc(userId).collection("attempts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ExamAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeFocusLogs(userId: String): Flow<List<FocusLog>> = flow {
        val path = "users/$userId/focusLogs"
        emitAll(
            userDoc(userId).collection("focusLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FocusLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun ensureUserProfile(displayName: String, email: String?): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snap = ref.get().await()
            val safeName = displayName.trim().ifEmpty { "Medical Student" }.take(80)
            val safeEmail = email?.trim()?.takeIf { it.isNotEmpty() }?.take(120)
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "studyStreakDays" to 1L,
                    "totalFocusMinutes" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addQuestion(
        stem: String,
        options: List<String>,
        answerIndex: Int,
        explanation: String,
        subject: String,
        topic: String,
        difficulty: QuestionDifficulty,
        premium: Boolean
    ): Result<Unit> {
        var path = "users/questions"
        return try {
            val uid = requireUserId()
            val trimmedStem = stem.trim().take(1500)
            val cleanOptions = options.map { it.trim().take(400) }.filter { it.isNotEmpty() }
            require(trimmedStem.isNotEmpty()) { "Question stem is required." }
            require(cleanOptions.size in 2..6) { "Provide between 2 and 6 answer options." }
            require(answerIndex in cleanOptions.indices) { "Select a valid correct answer." }
            val safeSubject = subject.trim().ifEmpty { "General" }.take(80)
            val ref = userDoc(uid).collection("questions").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "stem" to trimmedStem,
                "options" to cleanOptions,
                "answerIndex" to answerIndex.toLong(),
                "explanation" to explanation.trim().take(2000),
                "subject" to safeSubject,
                "topic" to topic.trim().take(120),
                "difficulty" to difficulty.key,
                "premium" to premium,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(questionId: String): Result<Unit> {
        var path = "users/questions/$questionId"
        return try {
            val uid = requireUserId()
            require(questionId.isNotBlank()) { "Invalid question ID." }
            val ref = userDoc(uid).collection("questions").document(questionId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudySession(title: String, date: String, time: String): Result<Unit> {
        var path = "users/sessions"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotEmpty()) { "Session title is required." }
            require(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(date)) { "Date must be YYYY-MM-DD." }
            require(Regex("^[0-9]{2}:[0-9]{2}$").matches(time)) { "Time must be HH:mm." }
            val ref = userDoc(uid).collection("sessions").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "date" to date,
                "time" to time,
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStudySession(sessionId: String, completed: Boolean): Result<Unit> {
        var path = "users/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            require(sessionId.isNotBlank())
            val ref = userDoc(uid).collection("sessions").document(sessionId)
            path = ref.path
            ref.update(
                mapOf(
                    "completed" to completed,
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

    suspend fun deleteStudySession(sessionId: String): Result<Unit> {
        var path = "users/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("sessions").document(sessionId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addFlashcard(front: String, back: String, subject: String): Result<Unit> {
        var path = "users/flashcards"
        return try {
            val uid = requireUserId()
            val cleanFront = front.trim().take(1000)
            val cleanBack = back.trim().take(2000)
            require(cleanFront.isNotEmpty() && cleanBack.isNotEmpty()) {
                "Both question and answer are required."
            }
            val ref = userDoc(uid).collection("flashcards").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "front" to cleanFront,
                "back" to cleanBack,
                "subject" to subject.trim().ifEmpty { "Anatomy" }.take(80),
                "mastered" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFlashcardMastered(cardId: String, mastered: Boolean): Result<Unit> {
        var path = "users/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("flashcards").document(cardId)
            path = ref.path
            ref.update(
                mapOf(
                    "mastered" to mastered,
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

    suspend fun deleteFlashcard(cardId: String): Result<Unit> {
        var path = "users/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("flashcards").document(cardId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordExamAttempt(score: Int, totalQuestions: Int, durationSeconds: Int): Result<Unit> {
        var path = "users/attempts"
        return try {
            val uid = requireUserId()
            val safeTotal = totalQuestions.coerceIn(1, 500)
            val safeScore = score.coerceIn(0, safeTotal)
            val safeDuration = durationSeconds.coerceIn(0, 14400)
            val ref = userDoc(uid).collection("attempts").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "score" to safeScore.toLong(),
                "totalQuestions" to safeTotal.toLong(),
                "durationSeconds" to safeDuration.toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordFocusLog(mode: TimerMode, durationMinutes: Int, objective: String): Result<Unit> {
        var path = "users/focusLogs"
        return try {
            val uid = requireUserId()
            val safeMinutes = durationMinutes.coerceIn(1, 180)
            val ref = userDoc(uid).collection("focusLogs").document()
            path = ref.path
            val batch = db.batch()
            batch.set(
                ref,
                mapOf(
                    "userId" to uid,
                    "mode" to mode.key,
                    "durationMinutes" to safeMinutes.toLong(),
                    "objective" to objective.trim().take(160),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (mode == TimerMode.FOCUS) {
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "totalFocusMinutes" to FieldValue.increment(safeMinutes.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun loadStarterMedicalDeck(): Result<Unit> {
        var path = "users/starterDeck"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val questions = starterQuestions(uid)
            questions.forEach { q ->
                val docRef = userDoc(uid).collection("questions").document()
                batch.set(docRef, q)
            }
            val cards = starterFlashcards(uid)
            cards.forEach { c ->
                val docRef = userDoc(uid).collection("flashcards").document()
                batch.set(docRef, c)
            }
            path = "users/$uid/questions"
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun starterQuestions(uid: String): List<Map<String, Any>> {
        val ts = FieldValue.serverTimestamp()
        return listOf(
            mapOf(
                "userId" to uid,
                "stem" to "Which nerve is most commonly injured during axillary lymph node dissection, resulting in winging of the scapula?",
                "options" to listOf("Long thoracic nerve", "Thoracodorsal nerve", "Axillary nerve", "Suprascapular nerve"),
                "answerIndex" to 0L,
                "explanation" to "Injury to the long thoracic nerve (C5–C7) paralyzes serratus anterior, causing medial scapular winging.",
                "subject" to "Anatomy",
                "topic" to "Upper limb",
                "difficulty" to "medium",
                "premium" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "stem" to "Which structure passes directly through the clavipectoral fascia?",
                "options" to listOf("Basilic vein", "Cephalic vein", "Axillary artery", "Long thoracic nerve"),
                "answerIndex" to 1L,
                "explanation" to "The cephalic vein, thoracoacromial vessels, lateral pectoral nerve, and lymphatics pierce the clavipectoral fascia.",
                "subject" to "Anatomy",
                "topic" to "Pectoral region",
                "difficulty" to "easy",
                "premium" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "stem" to "During the cardiac cycle, the first heart sound (S1) corresponds primarily to closure of which valves?",
                "options" to listOf("Aortic and pulmonary", "Mitral and tricuspid", "Mitral and aortic", "Tricuspid and pulmonary"),
                "answerIndex" to 1L,
                "explanation" to "S1 ('lub') occurs at the onset of ventricular systole due to closure of the AV (mitral and tricuspid) valves.",
                "subject" to "Physiology",
                "topic" to "Cardiovascular",
                "difficulty" to "easy",
                "premium" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "stem" to "A patient on ACE inhibitor therapy develops a persistent dry cough. Which mediator is primarily responsible?",
                "options" to listOf("Histamine", "Bradykinin", "Angiotensin II", "Aldosterone"),
                "answerIndex" to 1L,
                "explanation" to "ACE normally degrades bradykinin; inhibiting ACE causes bradykinin accumulation in the airways, triggering cough.",
                "subject" to "Pharmacology",
                "topic" to "Antihypertensives",
                "difficulty" to "medium",
                "premium" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "stem" to "Reed-Sternberg cells ('owl-eye' appearance) are the hallmark histologic finding in which condition?",
                "options" to listOf("Burkitt lymphoma", "Hodgkin lymphoma", "Multiple myeloma", "Mantle cell lymphoma"),
                "answerIndex" to 1L,
                "explanation" to "Binucleated CD15+/CD30+ Reed-Sternberg cells define classic Hodgkin lymphoma.",
                "subject" to "Pathology",
                "topic" to "Hematology",
                "difficulty" to "medium",
                "premium" to true,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "stem" to "Which enzyme is the rate-limiting step of hepatic gluconeogenesis inhibited by fructose-2,6-bisphosphate?",
                "options" to listOf("Phosphofructokinase-1", "Fructose-1,6-bisphosphatase", "Hexokinase", "Pyruvate kinase"),
                "answerIndex" to 1L,
                "explanation" to "Fructose-2,6-bisphosphate activates PFK-1 (glycolysis) and inhibits fructose-1,6-bisphosphatase (gluconeogenesis).",
                "subject" to "Biochemistry",
                "topic" to "Carbohydrate metabolism",
                "difficulty" to "hard",
                "premium" to true,
                "createdAt" to ts,
                "updatedAt" to ts
            )
        )
    }

    private fun starterFlashcards(uid: String): List<Map<String, Any>> {
        val ts = FieldValue.serverTimestamp()
        return listOf(
            mapOf(
                "userId" to uid,
                "front" to "What is the primary nerve supply of serratus anterior?",
                "back" to "Long thoracic nerve (C5–C7). Injury may cause winging of the scapula.",
                "subject" to "Anatomy",
                "mastered" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "front" to "Which structure passes through the clavipectoral fascia?",
                "back" to "The cephalic vein, thoracoacromial vessels, lateral pectoral nerve, and lymphatics.",
                "subject" to "Anatomy",
                "mastered" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "front" to "What is the insertion of pectoralis minor?",
                "back" to "The medial border and superior surface of the coracoid process of the scapula.",
                "subject" to "Anatomy",
                "mastered" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "front" to "What causes the S2 heart sound ('dub')?",
                "back" to "Closure of the semilunar (aortic and pulmonary) valves at the end of ventricular systole.",
                "subject" to "Physiology",
                "mastered" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            ),
            mapOf(
                "userId" to uid,
                "front" to "Why are loop diuretics sometimes combined with ACE inhibitors in heart failure?",
                "back" to "Loops relieve congestion/edema while ACE inhibitors reduce afterload, preload, and maladaptive remodeling.",
                "subject" to "Pharmacology",
                "mastered" to false,
                "createdAt" to ts,
                "updatedAt" to ts
            )
        )
    }
}
