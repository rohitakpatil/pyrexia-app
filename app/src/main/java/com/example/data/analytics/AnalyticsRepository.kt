package com.example.data.analytics

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class AnalyticsRepository(private val dao: AnalyticsDao) {

    constructor(context: Context) : this(
        PyrexiaAnalyticsDatabase.getInstance(context.applicationContext).analyticsDao()
    )

    val dailyLogs: Flow<List<DailyStudyEntity>> = dao.observeDailyLogs()
    val subjectPerformance: Flow<List<SubjectPerformanceEntity>> = dao.observeSubjectPerformance()
    val testHistory: Flow<List<TestHistoryEntity>> = dao.observeTestHistory()
    val flashcardMastery: Flow<List<FlashcardMasteryEntity>> = dao.observeFlashcardMastery()

    suspend fun recordQuestionAnswer(subject: String, isCorrect: Boolean) {
        val today = currentEpochDay()
        val existingDay = dao.getDailyLog(today)
        dao.upsertDailyLog(
            DailyStudyEntity(
                dateEpochDay = today,
                questionsSolved = (existingDay?.questionsSolved ?: 0) + 1,
                questionsCorrect = (existingDay?.questionsCorrect ?: 0) + if (isCorrect) 1 else 0,
                studyMinutes = (existingDay?.studyMinutes ?: 0) + 1,
                testsCompleted = existingDay?.testsCompleted ?: 0
            )
        )

        val existingSubject = dao.getSubjectPerformance(subject)
        val attempted = (existingSubject?.attempted ?: 0) + 1
        val correct = (existingSubject?.correct ?: 0) + if (isCorrect) 1 else 0
        val weakness = computeWeaknessScore(attempted, correct)
        dao.upsertSubjectPerformance(
            SubjectPerformanceEntity(
                subject = subject,
                attempted = attempted,
                correct = correct,
                weaknessScore = weakness
            )
        )
    }

    suspend fun recordCompletedTest(
        testId: String,
        testTitle: String,
        subject: String,
        correctCount: Int,
        wrongCount: Int,
        skippedCount: Int,
        marksObtained: Double,
        maxMarks: Double,
        accuracyPercent: Double,
        durationSeconds: Long
    ) {
        val today = currentEpochDay()
        val existingDay = dao.getDailyLog(today)
        val minutes = (durationSeconds / 60L).toInt().coerceAtLeast(1)
        dao.upsertDailyLog(
            DailyStudyEntity(
                dateEpochDay = today,
                questionsSolved = (existingDay?.questionsSolved ?: 0) + (correctCount + wrongCount),
                questionsCorrect = (existingDay?.questionsCorrect ?: 0) + correctCount,
                studyMinutes = (existingDay?.studyMinutes ?: 0) + minutes,
                testsCompleted = (existingDay?.testsCompleted ?: 0) + 1
            )
        )

        dao.insertTestHistory(
            TestHistoryEntity(
                testId = testId,
                testTitle = testTitle,
                subject = subject,
                accuracyPercent = accuracyPercent.toFloat(),
                marksObtained = marksObtained.toFloat(),
                maxMarks = maxMarks.toFloat(),
                correctCount = correctCount,
                wrongCount = wrongCount,
                skippedCount = skippedCount,
                takenAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordFlashcardReview(cardId: String, category: String, mastered: Boolean) {
        val existing = dao.getFlashcardMastery(cardId)
        dao.upsertFlashcardMastery(
            FlashcardMasteryEntity(
                cardId = cardId,
                category = category,
                mastered = mastered,
                reviewCount = (existing?.reviewCount ?: 0) + 1,
                lastReviewedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearAllLocalAnalytics() {
        dao.clearDailyLogs()
        dao.clearSubjectPerformance()
        dao.clearTestHistory()
    }

    private fun computeWeaknessScore(attempted: Int, correct: Int): Float {
        if (attempted <= 0) return 0f
        val errorRate = 1f - (correct.toFloat() / attempted.toFloat())
        // Weight slightly by sample size so repeated missed questions surface higher
        val confidence = (attempted.toFloat() / 5f).coerceAtMost(1f)
        return (errorRate * 100f * (0.65f + 0.35f * confidence)).coerceIn(0f, 100f)
    }

    companion object {
        fun currentEpochDay(): Long =
            TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
    }
}
