package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Announcement
import com.example.model.Certificate
import com.example.model.CustomLesson
import com.example.model.CustomQuestion
import com.example.model.ExamResult
import com.example.model.LeaderboardEntry
import com.example.model.LevelCalculator
import com.example.model.ModerationReport
import com.example.model.StudentProfile
import com.example.model.StudyRoom
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class VexoraRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Debes iniciar sesión con Google.")

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun <T> Flow<T>.handleErrors(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Real-time observations ---
    fun observeProfile(uid: String): Flow<StudentProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap -> snap.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleErrors(uid, OperationType.GET, "users/$uid")

    fun observeLeaderboard(uid: String): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboard")
            .whereEqualTo("isPublic", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.xp }
            }
            .handleErrors(uid, OperationType.LIST, "leaderboard")

    fun observeExamResults(uid: String): Flow<List<ExamResult>> =
        db.collection("users").document(uid).collection("examResults")
            .snapshots()
            .map { snap ->
                snap.toObjects(ExamResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleErrors(uid, OperationType.LIST, "users/$uid/examResults")

    fun observeCertificates(uid: String): Flow<List<Certificate>> =
        db.collection("users").document(uid).collection("certificates")
            .snapshots()
            .map { snap ->
                snap.toObjects(Certificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleErrors(uid, OperationType.LIST, "users/$uid/certificates")

    fun observeCustomLessons(uid: String): Flow<List<CustomLesson>> =
        db.collection("customLessons")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(CustomLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .handleErrors(uid, OperationType.LIST, "customLessons")

    fun observeAnnouncements(uid: String): Flow<List<Announcement>> =
        db.collection("announcements")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .handleErrors(uid, OperationType.LIST, "announcements")

    fun observeCustomQuestions(uid: String): Flow<List<CustomQuestion>> =
        db.collection("customQuestions")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(CustomQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .handleErrors(uid, OperationType.LIST, "customQuestions")

    fun observeStudyRooms(uid: String): Flow<List<StudyRoom>> =
        db.collection("studyRooms")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(StudyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .handleErrors(uid, OperationType.LIST, "studyRooms")

    fun observeReports(uid: String): Flow<List<ModerationReport>> =
        db.collection("reports")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .handleErrors(uid, OperationType.LIST, "reports")

    // --- Profile initialization & updates ---
    suspend fun ensureProfileExists(userId: String, rawDisplayName: String?): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val safeName = rawDisplayName?.trim()?.take(40)?.ifBlank { "Estudiante" } ?: "Estudiante"
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "avatarId" to "hero_blue",
                    "equippedFrame" to "frame_default",
                    "equippedPet" to "pet_none",
                    "xp" to 0L,
                    "weeklyXp" to 0L,
                    "coins" to 500L,
                    "gems" to 25L,
                    "streakDays" to 1L,
                    "lastStudyDate" to todayIso(),
                    "lastDailyClaimDate" to "",
                    "soundEnabled" to true,
                    "musicEnabled" to false,
                    "favoriteSubjects" to listOf("programacion", "matematicas"),
                    "completedLessonIds" to emptyList<String>(),
                    "ownedItemIds" to listOf("hero_blue", "frame_default", "pet_none"),
                    "unlockedAchievements" to emptyList<String>(),
                    "claimedMissionIds" to emptyList<String>(),
                    "mathLessonsCompleted" to 0L,
                    "pythonLessonsCompleted" to 0L,
                    "examsCompleted" to 0L,
                    "codeChallengesCompleted" to 0L,
                    "role" to "student",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                syncLeaderboard(uid, safeName, "hero_blue", 0L, 0L, 1L)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId")
            Result.failure(e)
        }

    private suspend fun syncLeaderboard(
        uid: String,
        displayName: String,
        avatarId: String,
        xp: Long,
        weeklyXp: Long,
        streakDays: Long,
    ) {
        val level = LevelCalculator.levelFromXp(xp.toInt()).toLong()
        val ref = db.collection("leaderboard").document(uid)
        val payload = mapOf(
            "userId" to uid,
            "displayName" to displayName.take(40).ifBlank { "Estudiante" },
            "avatarId" to avatarId.take(32).ifBlank { "hero_blue" },
            "xp" to xp.coerceAtLeast(0L),
            "weeklyXp" to weeklyXp.coerceAtLeast(0L),
            "level" to level.coerceIn(1L, 100L),
            "streakDays" to streakDays.coerceAtLeast(0L),
            "isPublic" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        ref.set(payload).await()
    }

    suspend fun updateProfileFields(
        profile: StudentProfile,
        updates: Map<String, Any>,
    ): Result<Unit> =
        try {
            val uid = requireUserId()
            val payload = updates.toMutableMap().apply {
                this["updatedAt"] = FieldValue.serverTimestamp()
            }
            db.collection("users").document(uid).update(payload).await()

            val nextName = (updates["displayName"] as? String) ?: profile.displayName
            val nextAvatar = (updates["avatarId"] as? String) ?: profile.avatarId
            val nextXp = (updates["xp"] as? Number)?.toLong() ?: profile.xp
            val nextWeekly = (updates["weeklyXp"] as? Number)?.toLong() ?: profile.weeklyXp
            val nextStreak = (updates["streakDays"] as? Number)?.toLong() ?: profile.streakDays
            syncLeaderboard(uid, nextName, nextAvatar, nextXp, nextWeekly, nextStreak)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }

    suspend fun saveExamResult(
        subjectId: String,
        title: String,
        score: Int,
        totalQuestions: Int,
        xpEarned: Int,
        coinsEarned: Int,
        durationSeconds: Int,
    ): Result<Unit> =
        try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("examResults").document()
            val payload = mapOf(
                "subjectId" to subjectId.take(40),
                "title" to title.take(100),
                "score" to score.toLong(),
                "totalQuestions" to totalQuestions.coerceAtLeast(1).toLong(),
                "xpEarned" to xpEarned.toLong(),
                "coinsEarned" to coinsEarned.toLong(),
                "durationSeconds" to durationSeconds.coerceAtLeast(0).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/examResults")
            Result.failure(e)
        }

    suspend fun issueCertificate(
        studentName: String,
        subjectId: String,
        subjectName: String,
        levelReached: Int,
    ): Result<Certificate> =
        try {
            val uid = requireUserId()
            val code = "VX-${subjectId.take(4).uppercase(Locale.US)}-${UUID.randomUUID().toString().take(6).uppercase(Locale.US)}"
            val date = todayIso()
            val ref = db.collection("users").document(uid).collection("certificates").document("cert_$subjectId")
            val payload = mapOf(
                "certificateCode" to code,
                "studentName" to studentName.take(60).ifBlank { "Estudiante" },
                "subjectId" to subjectId.take(40),
                "subjectName" to subjectName.take(60),
                "levelReached" to levelReached.coerceIn(1, 100).toLong(),
                "completedDate" to date,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            Result.success(
                Certificate(
                    id = ref.id,
                    certificateCode = code,
                    studentName = studentName,
                    subjectId = subjectId,
                    subjectName = subjectName,
                    levelReached = levelReached.toLong(),
                    completedDate = date,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/certificates")
            Result.failure(e)
        }

    // --- Study Rooms & Moderation ---
    suspend fun createStudyRoom(title: String, subjectId: String, hostName: String, difficulty: String): Result<Unit> =
        try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.length >= 3) { "El nombre de la sala debe tener al menos 3 caracteres." }
            val ref = db.collection("studyRooms").document()
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "subjectId" to subjectId,
                    "hostUid" to uid,
                    "hostName" to hostName.take(40).ifBlank { "Estudiante" },
                    "difficulty" to difficulty.take(30),
                    "memberCount" to 1L,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "studyRooms")
            Result.failure(e)
        }

    suspend fun joinStudyRoom(room: StudyRoom): Result<Unit> =
        try {
            requireUserId()
            val ref = db.collection("studyRooms").document(room.id)
            ref.update(
                mapOf(
                    "memberCount" to (room.memberCount + 1L).coerceAtMost(50L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "studyRooms/${room.id}")
            Result.failure(e)
        }

    suspend fun submitReport(targetType: String, targetId: String, reason: String): Result<Unit> =
        try {
            val uid = requireUserId()
            val cleanReason = reason.trim().take(400)
            require(cleanReason.length >= 4) { "Describe brevemente el motivo (mínimo 4 caracteres)." }
            val ref = db.collection("reports").document()
            ref.set(
                mapOf(
                    "reporterUid" to uid,
                    "targetType" to targetType.take(40),
                    "targetId" to targetId.take(128),
                    "reason" to cleanReason,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }

    // --- Admin Actions ---
    suspend fun adminCreateLesson(
        subjectId: String,
        title: String,
        summary: String,
        content: String,
        difficulty: String,
        xpReward: Int,
        coinsReward: Int,
    ): Result<Unit> =
        try {
            val uid = requireUserId()
            val ref = db.collection("customLessons").document()
            ref.set(
                mapOf(
                    "subjectId" to subjectId,
                    "title" to title.trim().take(100),
                    "summary" to summary.trim().take(280),
                    "content" to content.trim().take(4000),
                    "difficulty" to difficulty,
                    "xpReward" to xpReward.coerceIn(10, 2000).toLong(),
                    "coinsReward" to coinsReward.coerceIn(5, 2000).toLong(),
                    "active" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "customLessons")
            Result.failure(e)
        }

    suspend fun adminDeleteLesson(lessonId: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("customLessons").document(lessonId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "customLessons/$lessonId")
            Result.failure(e)
        }

    suspend fun adminCreateAnnouncement(title: String, body: String): Result<Unit> =
        try {
            val uid = requireUserId()
            val ref = db.collection("announcements").document()
            ref.set(
                mapOf(
                    "title" to title.trim().take(100),
                    "body" to body.trim().take(1000),
                    "active" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "announcements")
            Result.failure(e)
        }

    suspend fun adminResolveReport(reportId: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("reports").document(reportId).update("status", "resolved").await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
            Result.failure(e)
        }

    suspend fun adminCreateQuestion(
        subjectId: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        hint: String,
    ): Result<Unit> =
        try {
            val uid = requireUserId()
            val ref = db.collection("customQuestions").document()
            ref.set(
                mapOf(
                    "subjectId" to subjectId,
                    "prompt" to prompt.trim().take(500),
                    "questionType" to "multiple_choice",
                    "options" to options.take(4),
                    "correctIndex" to correctIndex.coerceIn(0, 3).toLong(),
                    "explanation" to explanation.trim().take(800),
                    "hint" to hint.trim().take(300),
                    "active" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "customQuestions")
            Result.failure(e)
        }
}
