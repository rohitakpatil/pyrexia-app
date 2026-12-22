package com.example.model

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

object NursingSubjects {
    const val FUNDAMENTALS = "Fundamentals of Nursing"
    const val MED_SURG = "Medical-Surgical Nursing"
    const val OBG = "OBG & Midwifery"
    const val PEDIATRICS = "Pediatric Nursing"
    const val COMMUNITY = "Community Health Nursing"
    const val PHARMACOLOGY = "Pharmacology"
    const val PSYCHIATRY = "Psychiatric Nursing"

    val all: List<String> = listOf(
        FUNDAMENTALS,
        MED_SURG,
        OBG,
        PEDIATRICS,
        COMMUNITY,
        PHARMACOLOGY,
        PSYCHIATRY
    )

    fun shortLabel(subject: String): String = when (subject) {
        FUNDAMENTALS -> "FON"
        MED_SURG -> "MSN"
        OBG -> "OBG"
        PEDIATRICS -> "Peds"
        COMMUNITY -> "CHN"
        PHARMACOLOGY -> "Pharma"
        PSYCHIATRY -> "Psych"
        else -> subject.take(6)
    }
}

object ExamTags {
    val all: List<String> = listOf("ALL", "NORCET", "RRB", "ESIC", "DSSSB", "CHO")
}

object AccessTiers {
    const val FREE = "FREE"
    const val PRO = "PRO"
}

object FlashcardCategories {
    const val ALL = "All"
    const val NORMAL_LAB_VALUES = "Normal Lab Values"
    const val EMERGENCY_DRUGS = "Emergency Drugs"
    const val BIOMEDICAL_WASTE = "Biomedical Waste Guidelines"
    const val ANTIDOTES = "Antidotes & Toxins"

    val all: List<String> = listOf(
        ALL,
        NORMAL_LAB_VALUES,
        EMERGENCY_DRUGS,
        BIOMEDICAL_WASTE,
        ANTIDOTES
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val targetExam: String = "NORCET",
    val planTier: String = AccessTiers.FREE,
    val totalSolved: Long = 0L,
    val totalCorrect: Long = 0L,
    val testsTaken: Long = 0L,
    val studyStreakDays: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val accuracyPercent: Int
        get() = if (totalSolved <= 0L) 0 else ((totalCorrect.toDouble() / totalSolved.toDouble()) * 100.0).toInt()
}

@Keep
@IgnoreExtraProperties
data class Question(
    @DocumentId val id: String = "",
    val subject: String = NursingSubjects.FUNDAMENTALS,
    val examTag: String = "NORCET",
    val questionText: String = "",
    val options: List<String> = listOf("", "", "", ""),
    val correctIndex: Long = 0L,
    val rationale: String = "",
    val accessTier: String = AccessTiers.FREE,
    val testId: String = "",
    val difficulty: String = "MEDIUM",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val correctOptionIndex: Int get() = correctIndex.toInt().coerceIn(0, 3)
    val proOnly: Boolean get() = accessTier.equals(AccessTiers.PRO, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class MockTest(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "Full Syllabus",
    val examTag: String = "NORCET",
    val durationMinutes: Long = 20L,
    val questionCount: Long = 10L,
    val negativeMarking: Boolean = true,
    val accessTier: String = AccessTiers.FREE,
    val description: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val proOnly: Boolean get() = accessTier.equals(AccessTiers.PRO, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = NursingSubjects.FUNDAMENTALS,
    val examTag: String = "ALL",
    val summary: String = "",
    val content: String = "",
    val accessTier: String = AccessTiers.FREE,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val proOnly: Boolean get() = accessTier.equals(AccessTiers.PRO, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class VideoLecture(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = NursingSubjects.FUNDAMENTALS,
    val examTag: String = "ALL",
    val durationLabel: String = "15 min",
    val videoUrl: String = "",
    val description: String = "",
    val accessTier: String = AccessTiers.FREE,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val proOnly: Boolean get() = accessTier.equals(AccessTiers.PRO, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val category: String = FlashcardCategories.NORMAL_LAB_VALUES,
    val front: String = "",
    val back: String = "",
    val keyPoint: String = "",
    val accessTier: String = AccessTiers.FREE,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val proOnly: Boolean get() = accessTier.equals(AccessTiers.PRO, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val subject: String = "",
    val questionPreview: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val subject: String = "",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val skippedCount: Long = 0L,
    val marksObtained: Double = 0.0,
    val maxMarks: Double = 0.0,
    val accuracyPercent: Double = 0.0,
    val negativeMarking: Boolean = true,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class TestResultSummary(
    val testTitle: String,
    val subject: String,
    val questions: List<Question>,
    val selectedAnswers: Map<String, Int>,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val marksObtained: Double,
    val maxMarks: Double,
    val accuracyPercent: Double,
    val negativeMarking: Boolean,
    val durationSeconds: Long
)
