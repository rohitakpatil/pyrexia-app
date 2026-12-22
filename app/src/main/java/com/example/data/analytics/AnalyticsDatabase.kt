package com.example.data.analytics

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "daily_study_logs")
data class DailyStudyEntity(
    @PrimaryKey val dateEpochDay: Long,
    val questionsSolved: Int = 0,
    val questionsCorrect: Int = 0,
    val studyMinutes: Int = 0,
    val testsCompleted: Int = 0
)

@Entity(tableName = "subject_performance")
data class SubjectPerformanceEntity(
    @PrimaryKey val subject: String,
    val attempted: Int = 0,
    val correct: Int = 0,
    val weaknessScore: Float = 0f
) {
    val accuracyPercent: Int
        get() = if (attempted <= 0) 0 else ((correct.toFloat() / attempted.toFloat()) * 100f).toInt()
}

@Entity(tableName = "test_history")
data class TestHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val testId: String,
    val testTitle: String,
    val subject: String,
    val accuracyPercent: Float,
    val marksObtained: Float,
    val maxMarks: Float,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val takenAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcard_mastery")
data class FlashcardMasteryEntity(
    @PrimaryKey val cardId: String,
    val category: String,
    val mastered: Boolean = false,
    val reviewCount: Int = 0,
    val lastReviewedMillis: Long = System.currentTimeMillis()
)

@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM daily_study_logs ORDER BY dateEpochDay ASC")
    fun observeDailyLogs(): Flow<List<DailyStudyEntity>>

    @Query("SELECT * FROM daily_study_logs WHERE dateEpochDay = :epochDay LIMIT 1")
    suspend fun getDailyLog(epochDay: Long): DailyStudyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(entity: DailyStudyEntity)

    @Query("SELECT * FROM subject_performance ORDER BY weaknessScore DESC")
    fun observeSubjectPerformance(): Flow<List<SubjectPerformanceEntity>>

    @Query("SELECT * FROM subject_performance WHERE subject = :subject LIMIT 1")
    suspend fun getSubjectPerformance(subject: String): SubjectPerformanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubjectPerformance(entity: SubjectPerformanceEntity)

    @Query("SELECT * FROM test_history ORDER BY takenAtMillis ASC")
    fun observeTestHistory(): Flow<List<TestHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestHistory(entity: TestHistoryEntity)

    @Query("SELECT * FROM flashcard_mastery")
    fun observeFlashcardMastery(): Flow<List<FlashcardMasteryEntity>>

    @Query("SELECT * FROM flashcard_mastery WHERE cardId = :cardId LIMIT 1")
    suspend fun getFlashcardMastery(cardId: String): FlashcardMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcardMastery(entity: FlashcardMasteryEntity)

    @Query("DELETE FROM daily_study_logs")
    suspend fun clearDailyLogs()

    @Query("DELETE FROM subject_performance")
    suspend fun clearSubjectPerformance()

    @Query("DELETE FROM test_history")
    suspend fun clearTestHistory()
}

@Database(
    entities = [
        DailyStudyEntity::class,
        SubjectPerformanceEntity::class,
        TestHistoryEntity::class,
        FlashcardMasteryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PyrexiaAnalyticsDatabase : RoomDatabase() {
    abstract fun analyticsDao(): AnalyticsDao

    companion object {
        @Volatile
        private var INSTANCE: PyrexiaAnalyticsDatabase? = null

        fun getInstance(context: Context): PyrexiaAnalyticsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PyrexiaAnalyticsDatabase::class.java,
                    "pyrexia_analytics.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
