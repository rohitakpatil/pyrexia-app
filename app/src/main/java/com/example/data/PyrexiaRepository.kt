package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AccessTiers
import com.example.model.Bookmark
import com.example.model.Flashcard
import com.example.model.MockTest
import com.example.model.Question
import com.example.model.StudyNote
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.example.model.VideoLecture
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
import java.util.UUID

class PyrexiaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        return cleaned.ifBlank { "id_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
    }

    // --- Real-time Curriculum Streams (Always aligned with published == true rule) ---

    fun observeQuestions(isAdmin: Boolean = false): Flow<List<Question>> = flow {
        val uid = requireUserId()
        val base = db.collection("questions")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(Question::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveFirestoreError(error, uid, OperationType.LIST, "questions")
                    throw error
                }
        )
    }

    fun observeTests(isAdmin: Boolean = false): Flow<List<MockTest>> = flow {
        val uid = requireUserId()
        val base = db.collection("tests")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(MockTest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveFirestoreError(error, uid, OperationType.LIST, "tests")
                    throw error
                }
        )
    }

    fun observeNotes(isAdmin: Boolean = false): Flow<List<StudyNote>> = flow {
        val uid = requireUserId()
        val base = db.collection("notes")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveFirestoreError(error, uid, OperationType.LIST, "notes")
                    throw error
                }
        )
    }

    fun observeVideos(isAdmin: Boolean = false): Flow<List<VideoLecture>> = flow {
        val uid = requireUserId()
        val base = db.collection("videos")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(VideoLecture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveFirestoreError(error, uid, OperationType.LIST, "videos")
                    throw error
                }
        )
    }

    fun observeFlashcards(isAdmin: Boolean = false): Flow<List<Flashcard>> = flow {
        val uid = requireUserId()
        val base = db.collection("flashcards")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { it.toObjects(Flashcard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveFirestoreError(error, uid, OperationType.LIST, "flashcards")
                    throw error
                }
        )
    }

    // --- User Profile, Bookmarks & Attempts ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logIfActiveFirestoreError(error, userId, OperationType.GET, docRef.path)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.take(100)?.ifBlank { "Nursing Aspirant" } ?: "Nursing Aspirant"),
                    "planTier" to AccessTiers.FREE,
                    "totalSolved" to 0L,
                    "totalCorrect" to 0L,
                    "testsTaken" to 0L,
                    "studyStreakDays" to 1L,
                    "targetExam" to "NORCET",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                user.email?.take(200)?.takeIf { it.isNotBlank() }?.let { payload["email"] = it }
                user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }?.let { payload["photoUrl"] = it }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementPracticeStats(solvedDelta: Long, correctDelta: Long, testDelta: Long = 0L): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val updates = mutableMapOf<String, Any>(
                "totalSolved" to FieldValue.increment(solvedDelta),
                "totalCorrect" to FieldValue.increment(correctDelta),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (testDelta > 0L) {
                updates["testsTaken"] = FieldValue.increment(testDelta)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTargetExam(examTag: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "targetExam" to examTag,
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

    fun observeBookmarks(userId: String): Flow<List<Bookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { it.toObjects(Bookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveFirestoreError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun toggleBookmark(question: Question, currentlyBookmarked: Boolean): Result<Unit> {
        var path = "users/unknown/bookmarks"
        return try {
            val uid = requireUserId()
            val qId = sanitizeId(question.id)
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(qId)
            path = docRef.path
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "questionId" to qId,
                    "subject" to question.subject.take(100).ifBlank { "Nursing" },
                    "questionPreview" to question.questionText.take(400).ifBlank { "Saved MCQ" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        val path = "users/$userId/test_attempts"
        emitAll(
            db.collection("users").document(userId).collection("test_attempts")
                .snapshots()
                .map { it.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveFirestoreError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveTestAttempt(
        testId: String,
        testTitle: String,
        subject: String,
        totalQuestions: Int,
        correctCount: Int,
        wrongCount: Int,
        skippedCount: Int,
        marksObtained: Double,
        maxMarks: Double,
        accuracyPercent: Double,
        negativeMarking: Boolean,
        durationSeconds: Long
    ): Result<Unit> {
        var path = "users/unknown/test_attempts"
        return try {
            val uid = requireUserId()
            val attemptId = "att_${System.currentTimeMillis()}"
            val docRef = db.collection("users").document(uid).collection("test_attempts").document(attemptId)
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "testId" to sanitizeId(testId),
                "testTitle" to testTitle.take(200).ifBlank { "Mock Test" },
                "subject" to subject.take(100).ifBlank { "Full Syllabus" },
                "totalQuestions" to totalQuestions.toLong(),
                "correctCount" to correctCount.toLong(),
                "wrongCount" to wrongCount.toLong(),
                "skippedCount" to skippedCount.toLong(),
                "marksObtained" to marksObtained,
                "maxMarks" to maxMarks.coerceAtLeast(1.0),
                "accuracyPercent" to accuracyPercent.coerceIn(0.0, 100.0),
                "negativeMarking" to negativeMarking,
                "durationSeconds" to durationSeconds.coerceIn(0L, 36000L),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Verification & Live Content CRUD ---

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun saveQuestion(question: Question): Result<Unit> {
        val isEdit = question.id.isNotBlank()
        val qId = if (isEdit) sanitizeId(question.id) else "q_${System.currentTimeMillis()}"
        val path = "questions/$qId"
        return try {
            requireUserId()
            val trimmedOptions = question.options.map { it.trim().take(400) }
            require(question.questionText.trim().length >= 5) { "Question text must be at least 5 characters." }
            require(trimmedOptions.size == 4 && trimmedOptions.all { it.isNotEmpty() }) { "All 4 options are required." }
            require(question.rationale.trim().length >= 5) { "Clinical rationale must be at least 5 characters." }

            val docRef = db.collection("questions").document(qId)
            val fields = mutableMapOf<String, Any>(
                "subject" to question.subject.take(100),
                "examTag" to question.examTag,
                "questionText" to question.questionText.trim().take(1200),
                "options" to trimmedOptions,
                "correctIndex" to question.correctOptionIndex.toLong(),
                "rationale" to question.rationale.trim().take(2500),
                "accessTier" to question.accessTier,
                "published" to question.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (question.testId.isNotBlank()) fields["testId"] = sanitizeId(question.testId)
            if (question.difficulty in listOf("EASY", "MEDIUM", "HARD")) fields["difficulty"] = question.difficulty

            if (isEdit) {
                docRef.update(fields).await()
            } else {
                fields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(questionId: String): Result<Unit> =
        deleteDoc("questions", questionId)

    suspend fun saveNote(note: StudyNote): Result<Unit> {
        val isEdit = note.id.isNotBlank()
        val nId = if (isEdit) sanitizeId(note.id) else "note_${System.currentTimeMillis()}"
        val path = "notes/$nId"
        return try {
            requireUserId()
            require(note.title.trim().length >= 3) { "Note title must be at least 3 characters." }
            require(note.summary.trim().length >= 3) { "Summary must be at least 3 characters." }
            require(note.content.trim().length >= 5) { "Content must be at least 5 characters." }

            val docRef = db.collection("notes").document(nId)
            val fields = mutableMapOf<String, Any>(
                "title" to note.title.trim().take(160),
                "subject" to note.subject.take(100),
                "examTag" to note.examTag,
                "summary" to note.summary.trim().take(400),
                "content" to note.content.trim().take(20000),
                "accessTier" to note.accessTier,
                "published" to note.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isEdit) {
                docRef.update(fields).await()
            } else {
                fields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> =
        deleteDoc("notes", noteId)

    suspend fun saveVideo(video: VideoLecture): Result<Unit> {
        val isEdit = video.id.isNotBlank()
        val vId = if (isEdit) sanitizeId(video.id) else "vid_${System.currentTimeMillis()}"
        val path = "videos/$vId"
        return try {
            requireUserId()
            val url = video.videoUrl.trim()
            require(video.title.trim().length >= 3) { "Video title must be at least 3 characters." }
            require(url.startsWith("http://") || url.startsWith("https://")) { "Video URL must start with https://" }

            val docRef = db.collection("videos").document(vId)
            val fields = mutableMapOf<String, Any>(
                "title" to video.title.trim().take(160),
                "subject" to video.subject.take(100),
                "examTag" to video.examTag,
                "durationLabel" to video.durationLabel.trim().take(30).ifBlank { "10 min" },
                "videoUrl" to url.take(500),
                "description" to video.description.trim().take(1200),
                "accessTier" to video.accessTier,
                "published" to video.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isEdit) {
                docRef.update(fields).await()
            } else {
                fields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVideo(videoId: String): Result<Unit> =
        deleteDoc("videos", videoId)

    suspend fun seedSampleCurriculumToFirestore(): Result<Int> {
        return try {
            requireUserId()
            var count = 0
            val batch = db.batch()

            SampleCurriculum.questions.forEach { q ->
                val ref = db.collection("questions").document(sanitizeId(q.id))
                batch.set(
                    ref,
                    mapOf(
                        "subject" to q.subject,
                        "examTag" to q.examTag,
                        "questionText" to q.questionText,
                        "options" to q.options,
                        "correctIndex" to q.correctIndex,
                        "rationale" to q.rationale,
                        "accessTier" to q.accessTier,
                        "testId" to q.testId,
                        "difficulty" to q.difficulty,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SampleCurriculum.mockTests.forEach { t ->
                val ref = db.collection("tests").document(sanitizeId(t.id))
                batch.set(
                    ref,
                    mapOf(
                        "title" to t.title,
                        "subject" to t.subject,
                        "examTag" to t.examTag,
                        "durationMinutes" to t.durationMinutes,
                        "questionCount" to t.questionCount,
                        "negativeMarking" to t.negativeMarking,
                        "accessTier" to t.accessTier,
                        "description" to t.description,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SampleCurriculum.notes.forEach { n ->
                val ref = db.collection("notes").document(sanitizeId(n.id))
                batch.set(
                    ref,
                    mapOf(
                        "title" to n.title,
                        "subject" to n.subject,
                        "examTag" to n.examTag,
                        "summary" to n.summary,
                        "content" to n.content,
                        "accessTier" to n.accessTier,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SampleCurriculum.videos.forEach { v ->
                val ref = db.collection("videos").document(sanitizeId(v.id))
                batch.set(
                    ref,
                    mapOf(
                        "title" to v.title,
                        "subject" to v.subject,
                        "examTag" to v.examTag,
                        "durationLabel" to v.durationLabel,
                        "videoUrl" to v.videoUrl,
                        "description" to v.description,
                        "accessTier" to v.accessTier,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            SampleCurriculum.flashcards.forEach { c ->
                val ref = db.collection("flashcards").document(sanitizeId(c.id))
                batch.set(
                    ref,
                    mapOf(
                        "category" to c.category,
                        "front" to c.front,
                        "back" to c.back,
                        "keyPoint" to c.keyPoint,
                        "accessTier" to c.accessTier,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            batch.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "curriculum_seed_batch")
            Result.failure(e)
        }
    }

    private suspend fun deleteDoc(collection: String, docId: String): Result<Unit> {
        val id = sanitizeId(docId)
        val path = "$collection/$id"
        return try {
            requireUserId()
            db.collection(collection).document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun logIfActiveFirestoreError(
        error: Throwable,
        uid: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "rohitakpatil@gmail.com"
    }
}
