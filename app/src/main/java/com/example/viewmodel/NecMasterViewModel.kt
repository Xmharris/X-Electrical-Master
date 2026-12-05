package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.CodeBookmark
import com.example.data.firebase.ExamGoal
import com.example.data.firebase.ExamMode
import com.example.data.firebase.FeedbackCategory
import com.example.data.firebase.FeedbackReport
import com.example.data.firebase.FlashcardProgress
import com.example.data.firebase.MasteryLevel
import com.example.data.firebase.NecAiRepository
import com.example.data.firebase.QuizAttempt
import com.example.data.firebase.StudyRepository
import com.example.data.firebase.UserProfile
import com.example.data.nec.NecArticle
import com.example.data.nec.NecArticleDatabase
import com.example.data.nec.NecCategory
import com.example.data.nec.NecFlashcard
import com.example.data.nec.NecFlashcardBank
import com.example.data.nec.NecQuizBank
import com.example.data.nec.NecQuizQuestion
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val VM_TAG = "NecMasterVM"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ActiveQuizSession(
    val title: String,
    val categoryLabel: String,
    val articleFocus: String,
    val mode: ExamMode,
    val questions: List<NecQuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val correctCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val completed: Boolean = false,
    val savingResult: Boolean = false,
    val saveError: String? = null
) {
    val currentQuestion: NecQuizQuestion? get() = questions.getOrNull(currentIndex)
    val scorePercent: Int
        get() = if (questions.isEmpty()) 0 else (correctCount * 100) / questions.size
}

data class TutorChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val streaming: Boolean = false
)

data class ArticleAiExplanationState(
    val articleId: String? = null,
    val loading: Boolean = false,
    val content: String = "",
    val error: String? = null
)

class NecMasterViewModel(
    private val studyRepository: StudyRepository,
    private val aiRepository: NecAiRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = studyRepository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFlowError(error, "Failed to load profile")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val attemptsState: StateFlow<UiState<List<QuizAttempt>>> = studyRepository.observeQuizAttempts(currentUserId)
        .map<List<QuizAttempt>, UiState<List<QuizAttempt>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFlowError(error, "Failed to load quiz history")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val flashcardProgressState: StateFlow<UiState<List<FlashcardProgress>>> =
        studyRepository.observeFlashcardProgress(currentUserId)
            .map<List<FlashcardProgress>, UiState<List<FlashcardProgress>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFlowError(error, "Failed to load flashcard progress")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val bookmarksState: StateFlow<UiState<List<CodeBookmark>>> = studyRepository.observeBookmarks(currentUserId)
        .map<List<CodeBookmark>, UiState<List<CodeBookmark>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFlowError(error, "Failed to load bookmarks")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val feedbackReportsState: StateFlow<UiState<List<FeedbackReport>>> =
        studyRepository.observeUserFeedbackReports(currentUserId)
            .map<List<FeedbackReport>, UiState<List<FeedbackReport>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFlowError(error, "Failed to load feedback history")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private val _quizSession = MutableStateFlow<ActiveQuizSession?>(null)
    val quizSession: StateFlow<ActiveQuizSession?> = _quizSession.asStateFlow()

    private val _aiDrillLoading = MutableStateFlow(false)
    val aiDrillLoading: StateFlow<Boolean> = _aiDrillLoading.asStateFlow()

    private val _aiDrillError = MutableStateFlow<String?>(null)
    val aiDrillError: StateFlow<String?> = _aiDrillError.asStateFlow()

    private val _tutorMessages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                fromUser = false,
                text = "Welcome to NEC X-PLORER AI Tutor. Ask any National Electrical Code question — I'll break down the electrical theory and safety intent (Mike Holt style), give you the exact NEC Keyword Index lookup path, and walk through step-by-step calculations (Tom Henry style)."
            )
        )
    )
    val tutorMessages: StateFlow<List<TutorChatMessage>> = _tutorMessages.asStateFlow()

    private val _tutorBusy = MutableStateFlow(false)
    val tutorBusy: StateFlow<Boolean> = _tutorBusy.asStateFlow()

    private val _tutorError = MutableStateFlow<String?>(null)
    val tutorError: StateFlow<String?> = _tutorError.asStateFlow()

    private val _articleAiState = MutableStateFlow(ArticleAiExplanationState())
    val articleAiState: StateFlow<ArticleAiExplanationState> = _articleAiState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _deletingAccount = MutableStateFlow(false)
    val deletingAccount: StateFlow<Boolean> = _deletingAccount.asStateFlow()

    private val _submittingFeedback = MutableStateFlow(false)
    val submittingFeedback: StateFlow<Boolean> = _submittingFeedback.asStateFlow()

    private var timerJob: Job? = null
    private var articleAiJob: Job? = null

    init {
        viewModelScope.launch {
            studyRepository.ensureUserProfile(currentUserId, initialDisplayName)
                .onFailure { e ->
                    Log.w(VM_TAG, "Profile initialization warning: ${e.message}")
                }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun updateExamPreferences(
        displayName: String,
        examGoal: ExamGoal,
        necEdition: String,
        targetScorePercent: Int
    ) {
        viewModelScope.launch {
            studyRepository.updateExamPreferences(
                userId = currentUserId,
                displayName = displayName,
                examGoal = examGoal,
                necEdition = necEdition,
                targetScorePercent = targetScorePercent
            ).onSuccess {
                _snackbarMessage.value = "Exam goal updated to ${examGoal.label} ($necEdition NEC)"
            }.onFailure { e ->
                _snackbarMessage.value = e.localizedMessage ?: "Failed to update preferences"
            }
        }
    }

    fun submitFeedbackReport(
        category: FeedbackCategory,
        subject: String,
        message: String,
        screenContext: String,
        appVersion: String,
        deviceInfo: String,
        contactEmail: String?,
        onSubmitted: () -> Unit
    ) {
        if (_submittingFeedback.value) return
        val reporterName = (profileState.value as? UiState.Success)?.data?.displayName
            ?: initialDisplayName
            ?: "Beta Tester"
        viewModelScope.launch {
            _submittingFeedback.value = true
            studyRepository.submitFeedbackReport(
                userId = currentUserId,
                reporterName = reporterName,
                category = category,
                subject = subject,
                message = message,
                screenContext = screenContext,
                appVersion = appVersion,
                deviceInfo = deviceInfo,
                contactEmail = contactEmail
            ).onSuccess {
                _submittingFeedback.value = false
                _snackbarMessage.value = "Thank you! Your ${category.label.lowercase()} was sent to the NEC X-PLORER dev team."
                onSubmitted()
            }.onFailure { e ->
                _submittingFeedback.value = false
                _snackbarMessage.value = e.localizedMessage
                    ?: "Could not send feedback report. Please try again."
            }
        }
    }

    fun deleteAccountAndData(onDeleted: () -> Unit) {
        if (_deletingAccount.value) return
        viewModelScope.launch {
            _deletingAccount.value = true
            studyRepository.deleteUserAccountAndData(currentUserId)
                .onSuccess {
                    _deletingAccount.value = false
                    onDeleted()
                }
                .onFailure { e ->
                    _deletingAccount.value = false
                    _snackbarMessage.value = e.localizedMessage
                        ?: "Could not complete account deletion. Please try again."
                }
        }
    }

    // --- QUIZ & TIMED EXAM ENGINE ---

    fun startCategoryQuiz(category: NecCategory?, mode: ExamMode) {
        val pool = NecQuizBank.questionsForCategory(category).shuffled()
        val selected = if (mode == ExamMode.TIMED_EXAM) pool.take(10) else pool.take(7)
        if (selected.isEmpty()) return

        _aiDrillError.value = null
        val catLabel = category?.displayName ?: "Full Practice Exam"
        val focusLabel = category?.shortLabel ?: "Mixed NEC Articles"
        startQuizSession(
            title = if (mode == ExamMode.TIMED_EXAM) "Timed Mock Exam" else catLabel,
            categoryLabel = catLabel,
            articleFocus = focusLabel,
            mode = mode,
            questions = selected
        )
    }

    fun startAiCustomDrill(topicPrompt: String) {
        val trimmed = topicPrompt.trim()
        if (trimmed.isEmpty() || _aiDrillLoading.value) return
        val edition = (profileState.value as? UiState.Success)?.data?.necEdition ?: "2023"

        viewModelScope.launch {
            _aiDrillLoading.value = true
            _aiDrillError.value = null
            aiRepository.generateCustomDrill(trimmed, edition, questionCount = 5)
                .onSuccess { generated ->
                    _aiDrillLoading.value = false
                    startQuizSession(
                        title = "AI Drill: ${trimmed.take(36)}",
                        categoryLabel = "AI Custom Drill",
                        articleFocus = trimmed.take(48),
                        mode = ExamMode.AI_DRILL,
                        questions = generated
                    )
                }
                .onFailure { err ->
                    _aiDrillLoading.value = false
                    _aiDrillError.value = err.localizedMessage ?: "Could not generate AI drill."
                }
        }
    }

    private fun startQuizSession(
        title: String,
        categoryLabel: String,
        articleFocus: String,
        mode: ExamMode,
        questions: List<NecQuizQuestion>
    ) {
        timerJob?.cancel()
        _quizSession.value = ActiveQuizSession(
            title = title,
            categoryLabel = categoryLabel,
            articleFocus = articleFocus,
            mode = mode,
            questions = questions
        )
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _quizSession.value ?: break
                if (current.completed) break
                _quizSession.update { it?.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        _quizSession.update { session ->
            if (session == null || session.completed || session.selectedOptionIndex != null) return@update session
            val question = session.currentQuestion ?: return@update session
            val isCorrect = optionIndex == question.correctIndex
            session.copy(
                selectedOptionIndex = optionIndex,
                correctCount = if (isCorrect) session.correctCount + 1 else session.correctCount
            )
        }
    }

    fun advanceQuizQuestion() {
        val session = _quizSession.value ?: return
        if (session.selectedOptionIndex == null) return

        if (session.currentIndex + 1 < session.questions.size) {
            _quizSession.update {
                it?.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOptionIndex = null
                )
            }
        } else {
            timerJob?.cancel()
            _quizSession.update { it?.copy(completed = true, savingResult = true, saveError = null) }
            val completed = _quizSession.value ?: return
            val currentProfile = (profileState.value as? UiState.Success)?.data
            viewModelScope.launch {
                studyRepository.recordQuizAttempt(
                    userId = currentUserId,
                    category = completed.categoryLabel,
                    articleFocus = completed.articleFocus,
                    totalQuestions = completed.questions.size,
                    correctCount = completed.correctCount,
                    durationSeconds = completed.elapsedSeconds,
                    examMode = completed.mode,
                    currentProfile = currentProfile
                ).onSuccess {
                    _quizSession.update { it?.copy(savingResult = false, saveError = null) }
                }.onFailure { err ->
                    _quizSession.update {
                        it?.copy(
                            savingResult = false,
                            saveError = err.localizedMessage ?: "Failed to sync quiz score."
                        )
                    }
                }
            }
        }
    }

    fun dismissQuizSession() {
        timerJob?.cancel()
        _quizSession.value = null
    }

    // --- FLASHCARD PROGRESS ---

    fun recordFlashcardResult(card: NecFlashcard, knewIt: Boolean) {
        val currentMap = (flashcardProgressState.value as? UiState.Success)?.data.orEmpty()
            .associateBy { it.id }
        val existing = currentMap[card.id]
        viewModelScope.launch {
            studyRepository.recordFlashcardReview(
                userId = currentUserId,
                cardId = card.id,
                articleRef = card.articleRef,
                category = card.category.displayName,
                knewIt = knewIt,
                existingProgress = existing
            ).onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Could not save flashcard progress"
            }
        }
    }

    fun toggleFlashcardBookmark(card: NecFlashcard) {
        val currentMap = (flashcardProgressState.value as? UiState.Success)?.data.orEmpty()
            .associateBy { it.id }
        val existing = currentMap[card.id]
        viewModelScope.launch {
            studyRepository.toggleFlashcardBookmark(
                userId = currentUserId,
                cardId = card.id,
                articleRef = card.articleRef,
                category = card.category.displayName,
                existingProgress = existing
            ).onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Could not update card bookmark"
            }
        }
    }

    // --- CODE BOOKMARKS & AI ARTICLE DEEP-DIVE ---

    fun toggleArticleBookmark(article: NecArticle) {
        val existing = (bookmarksState.value as? UiState.Success)?.data.orEmpty()
            .firstOrNull { it.id == article.id }
        viewModelScope.launch {
            if (existing != null) {
                studyRepository.deleteBookmark(currentUserId, article.id)
                    .onSuccess { _snackbarMessage.value = "Removed NEC ${article.articleNumber} bookmark" }
                    .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to remove bookmark" }
            } else {
                studyRepository.saveCodeBookmark(
                    userId = currentUserId,
                    articleId = article.id,
                    articleNumber = article.articleNumber,
                    title = article.title,
                    category = article.category.displayName
                ).onSuccess {
                    _snackbarMessage.value = "Bookmarked NEC ${article.articleNumber}"
                }.onFailure {
                    _snackbarMessage.value = it.localizedMessage ?: "Failed to save bookmark"
                }
            }
        }
    }

    fun saveArticleNote(article: NecArticle, noteText: String) {
        val existing = (bookmarksState.value as? UiState.Success)?.data.orEmpty()
            .firstOrNull { it.id == article.id }
        viewModelScope.launch {
            val result = if (existing == null) {
                studyRepository.saveCodeBookmark(
                    userId = currentUserId,
                    articleId = article.id,
                    articleNumber = article.articleNumber,
                    title = article.title,
                    category = article.category.displayName,
                    personalNote = noteText
                )
            } else {
                studyRepository.updateBookmarkNote(currentUserId, article.id, noteText)
            }
            result.onSuccess {
                _snackbarMessage.value = "Saved field note for NEC ${article.articleNumber}"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not save note"
            }
        }
    }

    fun requestArticleAiDeepDive(article: NecArticle) {
        articleAiJob?.cancel()
        val edition = (profileState.value as? UiState.Success)?.data?.necEdition ?: "2023"
        articleAiJob = viewModelScope.launch {
            _articleAiState.value = ArticleAiExplanationState(
                articleId = article.id,
                loading = true,
                content = "",
                error = null
            )
            val sb = StringBuilder()
            try {
                aiRepository.explainArticleStream(article.articleNumber, article.title, edition)
                    .collect { chunk ->
                        sb.append(chunk)
                        _articleAiState.value = ArticleAiExplanationState(
                            articleId = article.id,
                            loading = true,
                            content = sb.toString(),
                            error = null
                        )
                    }
                if (sb.isNotBlank()) {
                    _articleAiState.value = ArticleAiExplanationState(
                        articleId = article.id,
                        loading = false,
                        content = sb.toString(),
                        error = null
                    )
                } else {
                    _articleAiState.value = ArticleAiExplanationState(
                        articleId = article.id,
                        loading = false,
                        content = "",
                        error = "AI returned an empty explanation."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Article AI deep dive timed out", e)
                _articleAiState.value = ArticleAiExplanationState(
                    articleId = article.id,
                    loading = false,
                    content = sb.toString(),
                    error = "Request timed out after 60 seconds. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Article AI deep dive failed", e)
                _articleAiState.value = ArticleAiExplanationState(
                    articleId = article.id,
                    loading = false,
                    content = sb.toString(),
                    error = e.localizedMessage ?: "AI breakdown failed."
                )
            }
        }
    }

    // --- MULTI-TURN STREAMING AI TUTOR ---

    fun sendTutorMessage(rawMessage: String) {
        val text = rawMessage.trim()
        if (text.isEmpty() || _tutorBusy.value) return
        val edition = (profileState.value as? UiState.Success)?.data?.necEdition ?: "2023"

        val userMsg = TutorChatMessage(
            id = "u_${System.currentTimeMillis()}",
            fromUser = true,
            text = text
        )
        val botId = "b_${System.currentTimeMillis() + 1}"
        val botPlaceholder = TutorChatMessage(
            id = botId,
            fromUser = false,
            text = "",
            streaming = true
        )

        _tutorMessages.update { it + userMsg + botPlaceholder }
        _tutorBusy.value = true
        _tutorError.value = null

        viewModelScope.launch {
            val sb = StringBuilder()
            try {
                aiRepository.sendTutorMessageStream(text, edition).collect { chunk ->
                    sb.append(chunk)
                    _tutorMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == botId) msg.copy(text = sb.toString(), streaming = true)
                            else msg
                        }
                    }
                }
                if (sb.isBlank()) {
                    _tutorError.value = "Gemini returned an empty response. Please try again."
                    _tutorMessages.update { list -> list.filterNot { it.id == botId } }
                } else {
                    _tutorMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == botId) msg.copy(text = sb.toString(), streaming = false)
                            else msg
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Tutor chat timed out", e)
                _tutorError.value = "Response timed out after 60 seconds. Please retry."
                _tutorMessages.update { list ->
                    list.mapNotNull { msg ->
                        if (msg.id == botId) {
                            if (sb.isBlank()) null else msg.copy(streaming = false)
                        } else msg
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Tutor chat failed", e)
                _tutorError.value = e.localizedMessage ?: "Failed to reach NEC AI Tutor."
                _tutorMessages.update { list ->
                    list.mapNotNull { msg ->
                        if (msg.id == botId) {
                            if (sb.isBlank()) null else msg.copy(streaming = false)
                        } else msg
                    }
                }
            } finally {
                _tutorBusy.value = false
            }
        }
    }

    fun resetTutorChat() {
        aiRepository.resetChat()
        _tutorError.value = null
        _tutorMessages.value = listOf(
            TutorChatMessage(
                id = "welcome_${System.currentTimeMillis()}",
                fromUser = false,
                text = "New session started. Ask about any 2023 NEC article, calculation, grounding scenario, or exam strategy!"
            )
        )
    }

    fun computeCategoryReadiness(
        attempts: List<QuizAttempt>,
        flashcards: List<FlashcardProgress>
    ): Map<NecCategory, Int> {
        val progressByCardId = flashcards.associateBy { it.id }
        return NecCategory.entries.associateWith { category ->
            val catAttempts = attempts.filter { it.category == category.displayName }
            val quizAvg = if (catAttempts.isNotEmpty()) {
                catAttempts.map { it.scorePercent.toInt() }.average().toInt()
            } else null

            val catCards = NecFlashcardBank.cardsForCategory(category)
            val cardPct = if (catCards.isNotEmpty()) {
                val points = catCards.sumOf { card ->
                    when (progressByCardId[card.id]?.parsedMastery) {
                        MasteryLevel.MASTERED -> 100
                        MasteryLevel.REVIEWING -> 65
                        MasteryLevel.LEARNING -> 30
                        else -> 0
                    }
                }
                points / catCards.size
            } else null

            when {
                quizAvg != null && cardPct != null -> ((quizAvg * 0.65) + (cardPct * 0.35)).toInt()
                quizAvg != null -> quizAvg
                cardPct != null -> cardPct
                else -> 0
            }.coerceIn(0, 100)
        }
    }

    private fun unwrapFlowError(error: Throwable, fallbackMessage: String): UiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(VM_TAG, fallbackMessage, rootError)
        return UiState.Error(rootError.localizedMessage ?: fallbackMessage)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        articleAiJob?.cancel()
    }
}
