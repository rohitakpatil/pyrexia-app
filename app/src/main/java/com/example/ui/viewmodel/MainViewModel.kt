package com.example.ui.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PyrexiaRepository
import com.example.data.SampleCurriculum
import com.example.data.analytics.AnalyticsRepository
import com.example.data.analytics.DailyStudyEntity
import com.example.data.analytics.FlashcardMasteryEntity
import com.example.data.analytics.SubjectPerformanceEntity
import com.example.data.analytics.TestHistoryEntity
import com.example.data.billing.BillingRepository
import com.example.data.billing.BillingStatus
import com.example.data.billing.ProPlanOption
import com.example.model.AccessTiers
import com.example.model.Bookmark
import com.example.model.Flashcard
import com.example.model.MockTest
import com.example.model.Question
import com.example.model.StudyNote
import com.example.model.TestAttempt
import com.example.model.TestResultSummary
import com.example.model.UserProfile
import com.example.model.VideoLecture
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: PyrexiaRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val billingRepository: BillingRepository,
    val currentUserId: String
) : ViewModel() {

    private val _selectedExamFilter = MutableStateFlow("ALL")
    val selectedExamFilter: StateFlow<String> = _selectedExamFilter.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _lastTestResult = MutableStateFlow<TestResultSummary?>(null)
    val lastTestResult: StateFlow<TestResultSummary?> = _lastTestResult.asStateFlow()

    val billingStatus: StateFlow<BillingStatus> = billingRepository.status
    val billingPlans: StateFlow<List<ProPlanOption>> = billingRepository.plans

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { handleStreamError(it, "profile"); emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val isPro: StateFlow<Boolean> = userProfile
        .map { it?.planTier.equals(AccessTiers.PRO, ignoreCase = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    // Real-time curriculum from Firestore, falling back smoothly to bundled sample curriculum
    // when Firestore has not yet been seeded by an admin.
    val questions: StateFlow<List<Question>> = repository.observeQuestions(isAdmin = false)
        .map { remote -> if (remote.isEmpty()) SampleCurriculum.questions else remote }
        .catch {
            handleStreamError(it, "questions")
            emit(SampleCurriculum.questions)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleCurriculum.questions)

    val mockTests: StateFlow<List<MockTest>> = repository.observeTests(isAdmin = false)
        .map { remote -> if (remote.isEmpty()) SampleCurriculum.mockTests else remote }
        .catch {
            handleStreamError(it, "tests")
            emit(SampleCurriculum.mockTests)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleCurriculum.mockTests)

    val notes: StateFlow<List<StudyNote>> = repository.observeNotes(isAdmin = false)
        .map { remote -> if (remote.isEmpty()) SampleCurriculum.notes else remote }
        .catch {
            handleStreamError(it, "notes")
            emit(SampleCurriculum.notes)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleCurriculum.notes)

    val videos: StateFlow<List<VideoLecture>> = repository.observeVideos(isAdmin = false)
        .map { remote -> if (remote.isEmpty()) SampleCurriculum.videos else remote }
        .catch {
            handleStreamError(it, "videos")
            emit(SampleCurriculum.videos)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleCurriculum.videos)

    val flashcards: StateFlow<List<Flashcard>> = repository.observeFlashcards(isAdmin = false)
        .map { remote -> if (remote.isEmpty()) SampleCurriculum.flashcards else remote }
        .catch {
            handleStreamError(it, "flashcards")
            emit(SampleCurriculum.flashcards)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleCurriculum.flashcards)

    val bookmarks: StateFlow<List<Bookmark>> = repository.observeBookmarks(currentUserId)
        .catch { handleStreamError(it, "bookmarks"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val testAttempts: StateFlow<List<TestAttempt>> = repository.observeTestAttempts(currentUserId)
        .catch { handleStreamError(it, "test_attempts"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Local Room analytics streams for MPAndroidChart & Weakness Heatmap
    val dailyLogs: StateFlow<List<DailyStudyEntity>> = analyticsRepository.dailyLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val subjectPerformance: StateFlow<List<SubjectPerformanceEntity>> = analyticsRepository.subjectPerformance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val localTestHistory: StateFlow<List<TestHistoryEntity>> = analyticsRepository.testHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val flashcardMastery: StateFlow<List<FlashcardMasteryEntity>> = analyticsRepository.flashcardMastery
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            _isAdmin.value = repository.checkIsAdmin()
        }
        billingRepository.connect()
    }

    fun selectExamFilter(tag: String) {
        _selectedExamFilter.value = tag
        if (tag != "ALL") {
            viewModelScope.launch { repository.updateTargetExam(tag) }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun toggleBookmark(question: Question) {
        val isBookmarked = bookmarks.value.any { it.questionId == question.id }
        viewModelScope.launch {
            val result = repository.toggleBookmark(question, isBookmarked)
            if (result.isSuccess) {
                _statusMessage.value = if (isBookmarked) "Removed bookmark" else "Saved to bookmarks"
            } else {
                _statusMessage.value = "Could not update bookmark. Check connection."
            }
        }
    }

    fun recordPracticeAnswer(question: Question, selectedIndex: Int) {
        val correct = selectedIndex == question.correctOptionIndex
        viewModelScope.launch {
            analyticsRepository.recordQuestionAnswer(question.subject, correct)
            repository.incrementPracticeStats(
                solvedDelta = 1L,
                correctDelta = if (correct) 1L else 0L
            )
        }
    }

    fun submitMockTest(
        test: MockTest,
        testQuestions: List<Question>,
        selectedAnswers: Map<String, Int>,
        durationSeconds: Long
    ) {
        var correctCount = 0
        var wrongCount = 0
        var skippedCount = 0

        testQuestions.forEach { q ->
            val picked = selectedAnswers[q.id]
            when {
                picked == null -> skippedCount++
                picked == q.correctOptionIndex -> correctCount++
                else -> wrongCount++
            }
        }

        val penalty = if (test.negativeMarking) wrongCount * (1.0 / 3.0) else 0.0
        val marksObtained = (correctCount.toDouble() - penalty)
        val maxMarks = testQuestions.size.toDouble().coerceAtLeast(1.0)
        val attempted = correctCount + wrongCount
        val accuracy = if (attempted == 0) 0.0 else (correctCount.toDouble() / attempted.toDouble()) * 100.0

        val summary = TestResultSummary(
            testTitle = test.title,
            subject = test.subject,
            questions = testQuestions,
            selectedAnswers = selectedAnswers,
            correctCount = correctCount,
            wrongCount = wrongCount,
            skippedCount = skippedCount,
            marksObtained = marksObtained,
            maxMarks = maxMarks,
            accuracyPercent = accuracy,
            negativeMarking = test.negativeMarking,
            durationSeconds = durationSeconds
        )
        _lastTestResult.value = summary

        viewModelScope.launch {
            // 1. Save to local Room analytics database for MPAndroidChart trends & weakness heatmap
            analyticsRepository.recordCompletedTest(
                testId = test.id,
                testTitle = test.title,
                subject = test.subject,
                correctCount = correctCount,
                wrongCount = wrongCount,
                skippedCount = skippedCount,
                marksObtained = marksObtained,
                maxMarks = maxMarks,
                accuracyPercent = accuracy,
                durationSeconds = durationSeconds
            )
            testQuestions.forEach { q ->
                val picked = selectedAnswers[q.id]
                if (picked != null) {
                    analyticsRepository.recordQuestionAnswer(q.subject, picked == q.correctOptionIndex)
                }
            }
            // 2. Sync to Firestore for cross-device history
            repository.saveTestAttempt(
                testId = test.id,
                testTitle = test.title,
                subject = test.subject,
                totalQuestions = testQuestions.size,
                correctCount = correctCount,
                wrongCount = wrongCount,
                skippedCount = skippedCount,
                marksObtained = marksObtained,
                maxMarks = maxMarks,
                accuracyPercent = accuracy,
                negativeMarking = test.negativeMarking,
                durationSeconds = durationSeconds
            )
            repository.incrementPracticeStats(
                solvedDelta = attempted.toLong(),
                correctDelta = correctCount.toLong(),
                testDelta = 1L
            )
        }
    }

    fun recordFlashcardMastery(card: Flashcard, mastered: Boolean) {
        viewModelScope.launch {
            analyticsRepository.recordFlashcardReview(card.id, card.category, mastered)
            _statusMessage.value = if (mastered) "Marked as mastered" else "Added back to review"
        }
    }

    // --- Billing ---
    fun purchasePlan(activity: Activity, productId: String) {
        billingRepository.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
        _statusMessage.value = "Checking Google Play purchases..."
    }

    // --- Admin CRUD ---
    fun saveQuestion(question: Question) {
        viewModelScope.launch {
            val result = repository.saveQuestion(question)
            _statusMessage.value = if (result.isSuccess) {
                "Question saved live to Firestore"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Admin access required to save MCQs"
            }
        }
    }

    fun deleteQuestion(questionId: String) {
        viewModelScope.launch {
            val result = repository.deleteQuestion(questionId)
            _statusMessage.value = if (result.isSuccess) {
                "Question deleted"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not delete question"
            }
        }
    }

    fun saveNote(note: StudyNote) {
        viewModelScope.launch {
            val result = repository.saveNote(note)
            _statusMessage.value = if (result.isSuccess) {
                "Study note saved live to Firestore"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Admin access required to save notes"
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val result = repository.deleteNote(noteId)
            _statusMessage.value = if (result.isSuccess) {
                "Note deleted"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not delete note"
            }
        }
    }

    fun saveVideo(video: VideoLecture) {
        viewModelScope.launch {
            val result = repository.saveVideo(video)
            _statusMessage.value = if (result.isSuccess) {
                "Video lecture saved live to Firestore"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Admin access required to save videos"
            }
        }
    }

    fun deleteVideo(videoId: String) {
        viewModelScope.launch {
            val result = repository.deleteVideo(videoId)
            _statusMessage.value = if (result.isSuccess) {
                "Video deleted"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not delete video"
            }
        }
    }

    fun seedSampleCurriculum() {
        viewModelScope.launch {
            _statusMessage.value = "Syncing sample curriculum to Firestore..."
            val result = repository.seedSampleCurriculumToFirestore()
            _statusMessage.value = if (result.isSuccess) {
                "Synced ${result.getOrNull() ?: 0} nursing items live to Firestore!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Admin privileges required to seed Firestore."
            }
        }
    }

    private fun handleStreamError(error: Throwable, stream: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Stream error on $stream", firestoreError ?: error)
    }

    override fun onCleared() {
        super.onCleared()
        billingRepository.disconnect()
    }

    companion object {
        private const val TAG = "MainViewModel"
    }
}
