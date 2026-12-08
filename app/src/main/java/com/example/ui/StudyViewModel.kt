package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.StudyRepository
import com.example.data.local.LocalOfflineBankStore
import com.example.data.local.LocalStudyProgressStore
import com.example.data.local.OfflineBankStatus
import com.example.model.MthChapter
import com.example.model.MthQuestion
import com.example.model.PracticeMode
import com.example.model.QuestionRecord
import com.example.model.UiState
import com.example.model.UserProgress
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChapterSummary(
    val chapter: MthChapter,
    val totalCount: Int,
    val answeredCount: Int,
    val correctCount: Int,
    val startIndex: Int
)

data class StudyDashboardData(
    val progress: UserProgress,
    val recordsById: Map<String, QuestionRecord>,
    val allQuestions: List<MthQuestion>,
    val totalQuestions: Int,
    val sampleExpansionCount: Int,
    val resumeIndex: Int,
    val answeredCount: Int,
    val correctCount: Int,
    val wrongQuestions: List<MthQuestion>,
    val flaggedQuestions: List<MthQuestion>,
    val chapterSummaries: List<ChapterSummary>
)

data class PracticeSessionState(
    val mode: PracticeMode = PracticeMode.SEQUENTIAL,
    val questionIds: List<String> = emptyList(),
    val currentPos: Int = 0,
    val sessionAnswers: Map<String, Int> = emptyMap(),
    val masteredInSession: Set<String> = emptySet()
)

class StudyViewModel(
    private val repository: StudyRepository?,
    private val localProgressStore: LocalStudyProgressStore,
    private val localOfflineBankStore: LocalOfflineBankStore,
    private val currentUserId: String,
    private val displayName: String?,
    val isOfflineMode: Boolean
) : ViewModel() {

    val questionsState: StateFlow<List<MthQuestion>> = localOfflineBankStore.questions
    val offlineBankStatus: StateFlow<OfflineBankStatus> = localOfflineBankStore.status

    private val _sessionState = MutableStateFlow(PracticeSessionState())
    val sessionState: StateFlow<PracticeSessionState> = _sessionState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    init {
        if (!isOfflineMode && repository != null) {
            viewModelScope.launch {
                repository.ensureUserProgressInitialized(currentUserId, displayName)
                    .onFailure { err ->
                        Log.w(TAG, "Cloud init deferred (offline fallback active)", err)
                    }
            }
        }
    }

    private val effectiveProgressFlow = if (isOfflineMode || repository == null) {
        localProgressStore.observeUserProgress()
    } else {
        repository.observeUserProgress(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Firestore progress fallback to local cache", firestoreError ?: error)
                emit(null)
            }
            .combine(localProgressStore.observeUserProgress()) { remote, local ->
                if (remote != null && remote.totalAttempts >= local.totalAttempts) remote else local
            }
    }

    private val effectiveRecordsFlow = if (isOfflineMode || repository == null) {
        localProgressStore.observeQuestionRecords()
    } else {
        repository.observeQuestionRecords(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Firestore records fallback to local cache", firestoreError ?: error)
                emit(emptyMap())
            }
            .combine(localProgressStore.observeQuestionRecords()) { remote, local ->
                if (remote.size >= local.size && remote.isNotEmpty()) remote else local
            }
    }

    val dashboardState: StateFlow<UiState<StudyDashboardData>> = combine(
        effectiveProgressFlow,
        effectiveRecordsFlow,
        questionsState
    ) { userProgress, recordsMap, questions ->
        if (!isOfflineMode && repository != null && (userProgress != null || recordsMap.isNotEmpty())) {
            localProgressStore.cacheRemoteState(userProgress, recordsMap)
        }

        val progress = userProgress ?: UserProgress(
            id = currentUserId,
            userId = currentUserId,
            displayName = displayName ?: ""
        )
        val resumeIdx = progress.currentQuestionIndex.toInt()
            .coerceIn(0, (questions.size - 1).coerceAtLeast(0))

        val answeredDistinct = recordsMap.values.count { it.selectedIndex >= 0L }
        val correctDistinct = recordsMap.values.count { it.selectedIndex >= 0L && it.correct }
        val wrongList = questions.filter { recordsMap[it.id]?.inWrongBank == true }
        val flaggedList = questions.filter { recordsMap[it.id]?.flagged == true }

        val chapters = MthChapter.entries.sortedBy { it.order }.map { ch ->
            val chQuestions = questions.filter { it.chapter == ch }
            val chAnswered = chQuestions.count { (recordsMap[it.id]?.selectedIndex ?: -1L) >= 0L }
            val chCorrect = chQuestions.count {
                val rec = recordsMap[it.id]
                rec != null && rec.selectedIndex >= 0L && rec.correct
            }
            val firstIdx = questions.indexOfFirst { it.chapter == ch }.coerceAtLeast(0)
            ChapterSummary(
                chapter = ch,
                totalCount = chQuestions.size,
                answeredCount = chAnswered,
                correctCount = chCorrect,
                startIndex = firstIdx
            )
        }

        UiState.Success(
            StudyDashboardData(
                progress = progress,
                recordsById = recordsMap,
                allQuestions = questions,
                totalQuestions = questions.size,
                sampleExpansionCount = questions.count { it.isSampleExpansion },
                resumeIndex = resumeIdx,
                answeredCount = answeredDistinct,
                correctCount = correctDistinct,
                wrongQuestions = wrongList,
                flaggedQuestions = flaggedList,
                chapterSummaries = chapters
            )
        ) as UiState<StudyDashboardData>
    }.catch { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Error observing study progress", error)
        emit(UiState.Error(error.localizedMessage ?: "加载学习进度失败"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    fun getQuestionById(id: String): MthQuestion? =
        questionsState.value.firstOrNull { it.id == id }

    fun indexById(id: String): Int {
        val idx = questionsState.value.indexOfFirst { it.id == id }
        return if (idx >= 0) idx else 0
    }

    fun downloadQuestionBankToLocal() {
        if (offlineBankStatus.value.isDownloading) return
        viewModelScope.launch {
            localOfflineBankStore.downloadBankToLocal()
                .onSuccess { status ->
                    _actionMessage.value =
                        "已下载全部 ${status.questionCount} 题到本地（${status.fileSizeKb} KB），无网络也能随时刷题"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "下载本地题库失败"
                }
        }
    }

    fun startSequentialPractice(startIndex: Int? = null) {
        val questions = questionsState.value
        val currentDashboard = (dashboardState.value as? UiState.Success)?.data
        val targetIndex = (startIndex ?: currentDashboard?.resumeIndex ?: 0)
            .coerceIn(0, (questions.size - 1).coerceAtLeast(0))

        _sessionState.value = PracticeSessionState(
            mode = PracticeMode.SEQUENTIAL,
            questionIds = questions.map { it.id },
            currentPos = targetIndex,
            sessionAnswers = emptyMap(),
            masteredInSession = emptySet()
        )
        if (startIndex != null) {
            saveSequentialCursor(targetIndex)
        }
    }

    fun startWrongBankPractice(startQuestionId: String? = null) {
        val currentDashboard = (dashboardState.value as? UiState.Success)?.data ?: return
        val wrongIds = currentDashboard.wrongQuestions.map { it.id }
        if (wrongIds.isEmpty()) {
            _actionMessage.value = "错题库当前为空"
            return
        }
        val pos = if (startQuestionId != null) {
            wrongIds.indexOf(startQuestionId).coerceAtLeast(0)
        } else 0
        _sessionState.value = PracticeSessionState(
            mode = PracticeMode.WRONG_BANK,
            questionIds = wrongIds,
            currentPos = pos,
            sessionAnswers = emptyMap(),
            masteredInSession = emptySet()
        )
    }

    fun startDoubtBankPractice(startQuestionId: String? = null) {
        val currentDashboard = (dashboardState.value as? UiState.Success)?.data ?: return
        val flaggedIds = currentDashboard.flaggedQuestions.map { it.id }
        if (flaggedIds.isEmpty()) {
            _actionMessage.value = "疑问本当前为空"
            return
        }
        val pos = if (startQuestionId != null) {
            flaggedIds.indexOf(startQuestionId).coerceAtLeast(0)
        } else 0
        _sessionState.value = PracticeSessionState(
            mode = PracticeMode.DOUBT_BANK,
            questionIds = flaggedIds,
            currentPos = pos,
            sessionAnswers = emptyMap(),
            masteredInSession = emptySet()
        )
    }

    fun selectAnswer(question: MthQuestion, selectedIndex: Int) {
        val session = _sessionState.value
        if (session.sessionAnswers.containsKey(question.id)) return

        val questions = questionsState.value
        val isCorrect = selectedIndex == question.correctIndex
        _sessionState.update {
            it.copy(sessionAnswers = it.sessionAnswers + (question.id to selectedIndex))
        }

        val currentDashboard = (dashboardState.value as? UiState.Success)?.data
        val existingRecords = currentDashboard?.recordsById ?: emptyMap()
        val simulatedUpdated = existingRecords.toMutableMap()
        val prev = simulatedUpdated[question.id]
        simulatedUpdated[question.id] = (prev ?: QuestionRecord(
            userId = currentUserId,
            questionId = question.id
        )).copy(
            selectedIndex = selectedIndex.toLong(),
            correct = isCorrect
        )
        val newAnsweredCount = simulatedUpdated.values.count { it.selectedIndex >= 0L }
        val newCorrectCount = simulatedUpdated.values.count { it.selectedIndex >= 0L && it.correct }

        val cursorToSave = if (session.mode == PracticeMode.SEQUENTIAL) {
            (session.currentPos + 1).coerceAtMost((questions.size - 1).coerceAtLeast(0))
        } else {
            currentDashboard?.resumeIndex ?: 0
        }

        viewModelScope.launch {
            localProgressStore.submitAnswer(
                displayName = displayName,
                questionId = question.id,
                selectedIndex = selectedIndex,
                isCorrect = isCorrect,
                nextCursorIndex = cursorToSave,
                totalAnsweredCount = newAnsweredCount,
                totalCorrectCount = newCorrectCount
            )
            if (!isOfflineMode && repository != null) {
                repository.submitAnswer(
                    userId = currentUserId,
                    displayName = displayName,
                    questionId = question.id,
                    selectedIndex = selectedIndex,
                    isCorrect = isCorrect,
                    nextCursorIndex = cursorToSave,
                    totalAnsweredCount = newAnsweredCount,
                    totalCorrectCount = newCorrectCount
                ).onFailure { err ->
                    Log.w(TAG, "Cloud sync submitAnswer deferred (saved locally)", err)
                }
            }
        }
    }

    fun moveToNextQuestion(): Boolean {
        val session = _sessionState.value
        if (session.currentPos >= session.questionIds.lastIndex) {
            if (session.mode == PracticeMode.SEQUENTIAL) {
                saveSequentialCursor(session.currentPos)
            }
            return false
        }
        val nextPos = session.currentPos + 1
        _sessionState.update { it.copy(currentPos = nextPos) }
        if (session.mode == PracticeMode.SEQUENTIAL) {
            saveSequentialCursor(nextPos)
        }
        return true
    }

    fun moveToPreviousQuestion() {
        val session = _sessionState.value
        if (session.currentPos <= 0) return
        val prevPos = session.currentPos - 1
        _sessionState.update { it.copy(currentPos = prevPos) }
        if (session.mode == PracticeMode.SEQUENTIAL) {
            saveSequentialCursor(prevPos)
        }
    }

    fun toggleFlag(questionId: String, currentFlagged: Boolean) {
        val nextFlagged = !currentFlagged
        viewModelScope.launch {
            localProgressStore.toggleFlag(questionId, nextFlagged)
                .onSuccess {
                    _actionMessage.value = if (nextFlagged) "已加入疑问本" else "已取消疑问标记"
                }
            if (!isOfflineMode && repository != null) {
                repository.toggleFlag(currentUserId, questionId, nextFlagged)
                    .onFailure { err ->
                        Log.w(TAG, "Cloud sync toggleFlag deferred (saved locally)", err)
                    }
            }
        }
    }

    fun markWrongQuestionMastered(questionId: String) {
        _sessionState.update { it.copy(masteredInSession = it.masteredInSession + questionId) }
        viewModelScope.launch {
            localProgressStore.removeFromWrongBank(questionId)
                .onSuccess { _actionMessage.value = "已从错题库移出" }
            if (!isOfflineMode && repository != null) {
                repository.removeFromWrongBank(currentUserId, questionId)
                    .onFailure { err ->
                        Log.w(TAG, "Cloud sync removeFromWrongBank deferred (saved locally)", err)
                    }
            }
        }
    }

    fun resetSequentialProgressToStart() {
        saveSequentialCursor(0)
        _actionMessage.value = "已将顺序刷题进度重置到第 1 题"
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    private fun saveSequentialCursor(index: Int) {
        val questions = questionsState.value
        val clamped = index.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
        viewModelScope.launch {
            localProgressStore.updateSequentialCursor(clamped)
            if (!isOfflineMode && repository != null) {
                repository.updateSequentialCursor(currentUserId, displayName, clamped)
                    .onFailure { err ->
                        Log.w(TAG, "Cloud sync cursor deferred (saved locally)", err)
                    }
            }
        }
    }

    private companion object {
        const val TAG = "StudyViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
