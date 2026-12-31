package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.SoundManager
import com.example.data.AcademyContent
import com.example.data.VexoraRepository
import com.example.model.ADMIN_EMAIL
import com.example.model.Announcement
import com.example.model.Certificate
import com.example.model.CustomLesson
import com.example.model.CustomQuestion
import com.example.model.ExamResult
import com.example.model.LeaderboardEntry
import com.example.model.LevelCalculator
import com.example.model.MissionItem
import com.example.model.ModerationReport
import com.example.model.ShopItem
import com.example.model.StudentProfile
import com.example.model.StudyRoom
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "VexoraVM"
private const val STOP_TIMEOUT_MS = 5000L

class VexoraViewModel(
    private val repository: VexoraRepository,
    val currentUserId: String,
    val userEmail: String?,
    val initialDisplayName: String?,
    val emailVerified: Boolean,
    val soundManager: SoundManager = SoundManager(),
) : ViewModel() {

    val isAdmin: Boolean = emailVerified && userEmail.equals(ADMIN_EMAIL, ignoreCase = true)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _levelUpBanner = MutableStateFlow<Int?>(null)
    val levelUpBanner: StateFlow<Int?> = _levelUpBanner.asStateFlow()

    private fun <T> Flow<T>.toUiState(defaultError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, defaultError, rootError)
                emit(UiState.Error(rootError.message ?: defaultError))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val profileState: StateFlow<UiState<StudentProfile>> =
        repository.observeProfile(currentUserId)
            .map { profile ->
                profile ?: StudentProfile(
                    userId = currentUserId,
                    displayName = initialDisplayName?.ifBlank { "Estudiante" } ?: "Estudiante",
                )
            }
            .map { profile ->
                soundManager.soundEnabled = profile.soundEnabled
                soundManager.musicEnabled = profile.musicEnabled
                profile
            }
            .toUiState("No se pudo cargar tu perfil.")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId).toUiState("No se pudo cargar el ranking.")

    val examResultsState: StateFlow<UiState<List<ExamResult>>> =
        repository.observeExamResults(currentUserId).toUiState("No se pudo cargar tu historial.")

    val certificatesState: StateFlow<UiState<List<Certificate>>> =
        repository.observeCertificates(currentUserId).toUiState("No se pudieron cargar tus certificados.")

    val customLessonsState: StateFlow<UiState<List<CustomLesson>>> =
        repository.observeCustomLessons(currentUserId).toUiState("No se pudieron cargar lecciones extra.")

    val customQuestionsState: StateFlow<UiState<List<CustomQuestion>>> =
        repository.observeCustomQuestions(currentUserId).toUiState("No se pudieron cargar preguntas extra.")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements(currentUserId).toUiState("No se pudieron cargar anuncios.")

    val studyRoomsState: StateFlow<UiState<List<StudyRoom>>> =
        repository.observeStudyRooms(currentUserId).toUiState("No se pudieron cargar salas.")

    val reportsState: StateFlow<UiState<List<ModerationReport>>> =
        if (isAdmin) {
            repository.observeReports(currentUserId).toUiState("No se pudieron cargar reportes.")
        } else {
            flowOf<UiState<List<ModerationReport>>>(UiState.Success(emptyList()))
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))
        }

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, initialDisplayName)
                .onFailure { _toastMessage.value = "Error al inicializar cuenta: ${it.localizedMessage}" }
        }
    }

    private fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun currentProfile(): StudentProfile? =
        (profileState.value as? UiState.Success)?.data

    fun clearToast() {
        _toastMessage.value = null
    }

    fun dismissLevelUp() {
        _levelUpBanner.value = null
    }

    private fun computeAchievementUnlocks(profile: StudentProfile): List<String> {
        val current = profile.unlockedAchievements.toMutableSet()
        AcademyContent.achievements.forEach { ach ->
            if (ach.condition(profile)) current.add(ach.id)
        }
        return current.toList().take(60)
    }

    private fun updateWithLevelCheck(
        profile: StudentProfile,
        updates: MutableMap<String, Any>,
        successToast: String? = null,
    ) {
        val oldLevel = LevelCalculator.levelFromXp(profile.xp.toInt())
        val newXp = ((updates["xp"] as? Number)?.toLong() ?: profile.xp).toInt()
        val newLevel = LevelCalculator.levelFromXp(newXp)
        val preview = profile.copy(
            xp = newXp.toLong(),
            coins = (updates["coins"] as? Number)?.toLong() ?: profile.coins,
            gems = (updates["gems"] as? Number)?.toLong() ?: profile.gems,
            streakDays = (updates["streakDays"] as? Number)?.toLong() ?: profile.streakDays,
            completedLessonIds = (updates["completedLessonIds"] as? List<*>)?.filterIsInstance<String>() ?: profile.completedLessonIds,
            examsCompleted = (updates["examsCompleted"] as? Number)?.toLong() ?: profile.examsCompleted,
            codeChallengesCompleted = (updates["codeChallengesCompleted"] as? Number)?.toLong() ?: profile.codeChallengesCompleted,
        )
        updates["unlockedAchievements"] = computeAchievementUnlocks(preview)

        viewModelScope.launch {
            repository.updateProfileFields(profile, updates)
                .onSuccess {
                    if (newLevel > oldLevel) {
                        soundManager.playLevelUp()
                        _levelUpBanner.value = newLevel
                    } else if (successToast != null) {
                        soundManager.playSuccess()
                        _toastMessage.value = successToast
                    }
                }
                .onFailure {
                    soundManager.playError()
                    _toastMessage.value = "Error al guardar progreso: ${it.localizedMessage}"
                }
        }
    }

    fun claimDailyReward() {
        val profile = currentProfile() ?: return
        val today = todayIso()
        if (profile.lastDailyClaimDate == today) {
            _toastMessage.value = "Ya reclamaste tu recompensa diaria de hoy."
            return
        }
        val bonusStreak = if (profile.lastStudyDate == today) profile.streakDays else profile.streakDays + 1L
        val rewardCoins = 250L + (bonusStreak.coerceAtMost(14L) * 25L)
        val rewardGems = if (bonusStreak % 7L == 0L) 20L else 5L
        val updates = mutableMapOf<String, Any>(
            "coins" to (profile.coins + rewardCoins),
            "gems" to (profile.gems + rewardGems),
            "streakDays" to bonusStreak,
            "lastStudyDate" to today,
            "lastDailyClaimDate" to today,
        )
        soundManager.playCoin()
        updateWithLevelCheck(profile, updates, "¡+$rewardCoins monedas y +$rewardGems gemas! El XP solo se gana superando desafíos.")
    }

    fun earnPracticeReward(xp: Int, coins: Int, message: String) {
        val profile = currentProfile() ?: return
        val safeXp = xp.coerceIn(0, 150).toLong()
        val safeCoins = coins.coerceIn(0, 100).toLong()
        if (safeXp == 0L && safeCoins == 0L) {
            soundManager.playError()
            _toastMessage.value = message
            return
        }
        val updates = mutableMapOf<String, Any>(
            "xp" to (profile.xp + safeXp),
            "weeklyXp" to (profile.weeklyXp + safeXp),
            "coins" to (profile.coins + safeCoins),
            "lastStudyDate" to todayIso(),
        )
        updateWithLevelCheck(profile, updates, message)
    }

    fun completeLesson(
        lessonId: String,
        subjectId: String,
        xpReward: Int,
        coinsReward: Int,
        isPython: Boolean,
        correctCount: Int = 3,
        totalCount: Int = 3,
    ) {
        val profile = currentProfile() ?: return
        val safeTotal = totalCount.coerceAtLeast(1)
        val passed = correctCount * 100 >= safeTotal * 60
        if (!passed) {
            soundManager.playError()
            _toastMessage.value = "No alcanzaste el puntaje mínimo ($correctCount/$safeTotal). ¡Repasa e inténtalo de nuevo!"
            return
        }

        val already = profile.completedLessonIds.contains(lessonId)
        val nextLessons = if (already) profile.completedLessonIds else (profile.completedLessonIds + lessonId).take(200)
        val perfect = correctCount >= safeTotal
        val earnedXp = when {
            already -> if (perfect) 35L else 20L
            perfect -> xpReward.toLong() + 25L
            else -> (xpReward * 0.75).toLong().coerceAtLeast(40L)
        }
        val earnedCoins = when {
            already -> if (perfect) 20L else 10L
            perfect -> coinsReward.toLong() + 15L
            else -> (coinsReward * 0.75).toLong().coerceAtLeast(25L)
        }
        val mathCount = if (!already && subjectId == "matematicas") profile.mathLessonsCompleted + 1L else profile.mathLessonsCompleted
        val pyCount = if (!already && isPython) profile.pythonLessonsCompleted + 1L else profile.pythonLessonsCompleted

        val updates = mutableMapOf<String, Any>(
            "completedLessonIds" to nextLessons,
            "xp" to (profile.xp + earnedXp),
            "weeklyXp" to (profile.weeklyXp + earnedXp),
            "coins" to (profile.coins + earnedCoins),
            "mathLessonsCompleted" to mathCount,
            "pythonLessonsCompleted" to pyCount,
            "lastStudyDate" to todayIso(),
        )
        updateWithLevelCheck(
            profile,
            updates,
            when {
                already -> "¡Repaso superado ($correctCount/$safeTotal)! +$earnedXp XP y +$earnedCoins monedas"
                perfect -> "¡Lección perfecta ($correctCount/$safeTotal)! +$earnedXp XP y +$earnedCoins monedas"
                else -> "¡Lección superada ($correctCount/$safeTotal)! +$earnedXp XP y +$earnedCoins monedas"
            },
        )

        // Check if subject certificate is unlocked
        if (!already) {
            val subjectLessons = AcademyContent.lessonsForSubject(subjectId)
            val allDone = subjectLessons.isNotEmpty() && subjectLessons.all { it.id in nextLessons }
            if (allDone) {
                val subject = AcademyContent.subjectById(subjectId)
                val level = LevelCalculator.levelFromXp((profile.xp + earnedXp).toInt())
                issueCertificateIfMissing(profile.displayName, subject.id, subject.name, level)
            }
        }
    }

    private fun issueCertificateIfMissing(
        studentName: String,
        subjectId: String,
        subjectName: String,
        levelReached: Int,
    ) {
        val existing = (certificatesState.value as? UiState.Success)?.data.orEmpty()
        if (existing.any { it.id == "cert_$subjectId" || it.subjectId == subjectId }) return
        viewModelScope.launch {
            repository.issueCertificate(studentName, subjectId, subjectName, levelReached)
                .onSuccess { cert ->
                    soundManager.playLevelUp()
                    _toastMessage.value = "¡Diploma PDF desbloqueado: ${cert.subjectName} (${cert.certificateCode})!"
                }
        }
    }

    fun completeCodeChallenge(challengeId: String, xpReward: Int, coinsReward: Int) {
        val profile = currentProfile() ?: return
        val key = "code_$challengeId"
        val already = profile.completedLessonIds.contains(key)
        val nextIds = if (already) profile.completedLessonIds else (profile.completedLessonIds + key).take(200)
        val earnedXp = if (already) 40L else xpReward.toLong()
        val earnedCoins = if (already) 25L else coinsReward.toLong()
        val updates = mutableMapOf<String, Any>(
            "completedLessonIds" to nextIds,
            "codeChallengesCompleted" to (if (already) profile.codeChallengesCompleted else profile.codeChallengesCompleted + 1L),
            "xp" to (profile.xp + earnedXp),
            "weeklyXp" to (profile.weeklyXp + earnedXp),
            "coins" to (profile.coins + earnedCoins),
            "lastStudyDate" to todayIso(),
        )
        updateWithLevelCheck(profile, updates, "¡Reto de código superado! +$earnedXp XP y +$earnedCoins monedas")

        val allChallengesDone = AcademyContent.codeChallenges.isNotEmpty() &&
            AcademyContent.codeChallenges.all { "code_${it.id}" in nextIds }
        if (allChallengesDone) {
            val level = LevelCalculator.levelFromXp((profile.xp + earnedXp).toInt())
            issueCertificateIfMissing(
                studentName = profile.displayName,
                subjectId = "codelab",
                subjectName = "Desafíos de Programación (Code Lab)",
                levelReached = level,
            )
        }
    }

    fun recordExamResult(
        subjectId: String,
        title: String,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int,
    ) {
        val profile = currentProfile() ?: return
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val pct = (score * 100) / safeTotal
        val passBonusXp = if (pct >= 60) 50 else 0
        val passBonusCoins = if (pct >= 60) 35 else 0
        // Zero free XP: score 0 earns 0 XP and 0 coins!
        val xpEarned = if (score <= 0) 0 else (score * 60 + passBonusXp)
        val coinsEarned = if (score <= 0) 0 else (score * 45 + passBonusCoins)
        viewModelScope.launch {
            repository.saveExamResult(subjectId, title, score, safeTotal, xpEarned, coinsEarned, durationSeconds)
        }
        val updates = mutableMapOf<String, Any>(
            "xp" to (profile.xp + xpEarned.toLong()),
            "weeklyXp" to (profile.weeklyXp + xpEarned.toLong()),
            "coins" to (profile.coins + coinsEarned.toLong()),
            "examsCompleted" to (if (pct >= 60) profile.examsCompleted + 1L else profile.examsCompleted),
            "lastStudyDate" to todayIso(),
        )
        updateWithLevelCheck(
            profile,
            updates,
            if (score <= 0) "0 aciertos: 0 XP ganado. ¡Repasa con Prof. Vexor y vuelve a intentarlo!"
            else if (pct >= 60) "¡Examen aprobado ($score/$safeTotal)! +$xpEarned XP y +$coinsEarned monedas"
            else "Examen finalizado ($score/$safeTotal): +$xpEarned XP por tus aciertos. ¡Llega al 60% para el bono!",
        )

        if (subjectId != "all" && pct >= 80) {
            val subject = AcademyContent.subjectById(subjectId)
            val level = LevelCalculator.levelFromXp((profile.xp + xpEarned.toLong()).toInt())
            issueCertificateIfMissing(
                studentName = profile.displayName,
                subjectId = "exam_${subject.id}",
                subjectName = subject.name,
                levelReached = level,
            )
        }
    }

    fun claimMission(mission: MissionItem) {
        val profile = currentProfile() ?: return
        if (mission.id in profile.claimedMissionIds) return
        val progress = mission.progressSelector(profile)
        if (progress < mission.target) {
            _toastMessage.value = "Aún te falta completar esta misión ($progress/${mission.target})."
            return
        }
        val nextClaimed = (profile.claimedMissionIds + mission.id).take(60)
        val updates = mutableMapOf<String, Any>(
            "claimedMissionIds" to nextClaimed,
            "xp" to (profile.xp + mission.xpReward.toLong()),
            "weeklyXp" to (profile.weeklyXp + mission.xpReward.toLong()),
            "coins" to (profile.coins + mission.coinsReward.toLong()),
            "gems" to (profile.gems + mission.gemsReward.toLong()),
        )
        soundManager.playCoin()
        updateWithLevelCheck(profile, updates, "¡Misión completada! +${mission.coinsReward} monedas y +${mission.xpReward} XP")
    }

    fun buyOrEquipShopItem(item: ShopItem) {
        val profile = currentProfile() ?: return
        val owned = item.id in profile.ownedItemIds
        if (!owned) {
            if (profile.coins < item.coinPrice || profile.gems < item.gemPrice) {
                soundManager.playError()
                _toastMessage.value = "No tienes suficientes monedas o gemas virtuales."
                return
            }
            val nextOwned = (profile.ownedItemIds + item.id).take(100)
            val updates = mutableMapOf<String, Any>(
                "ownedItemIds" to nextOwned,
                "coins" to (profile.coins - item.coinPrice.toLong()),
                "gems" to (profile.gems - item.gemPrice.toLong()),
            )
            applyEquipField(updates, item)
            soundManager.playCoin()
            updateWithLevelCheck(profile, updates, "¡Desbloqueaste y equipaste ${item.name}!")
        } else {
            val updates = mutableMapOf<String, Any>()
            applyEquipField(updates, item)
            if (updates.isNotEmpty()) {
                soundManager.playClick()
                updateWithLevelCheck(profile, updates, "${item.name} equipado.")
            }
        }
    }

    private fun applyEquipField(updates: MutableMap<String, Any>, item: ShopItem) {
        when (item.category) {
            com.example.model.ShopCategory.AVATAR -> updates["avatarId"] = item.id
            com.example.model.ShopCategory.FRAME -> updates["equippedFrame"] = item.id
            com.example.model.ShopCategory.PET -> updates["equippedPet"] = item.id
            com.example.model.ShopCategory.EFFECT -> updates["equippedFrame"] = item.id
        }
    }

    fun updateDisplayName(newName: String) {
        val profile = currentProfile() ?: return
        val clean = newName.trim().take(40)
        if (clean.length < 2) {
            _toastMessage.value = "El nombre debe tener al menos 2 caracteres."
            return
        }
        updateWithLevelCheck(profile, mutableMapOf("displayName" to clean), "Nombre actualizado.")
    }

    fun toggleFavoriteSubject(subjectId: String) {
        val profile = currentProfile() ?: return
        val current = profile.favoriteSubjects.toMutableList()
        if (subjectId in current) {
            current.remove(subjectId)
        } else if (current.size < 7) {
            current.add(subjectId)
        } else {
            _toastMessage.value = "Puedes elegir hasta 7 materias favoritas."
            return
        }
        updateWithLevelCheck(profile, mutableMapOf("favoriteSubjects" to current))
    }

    fun toggleSound(enabled: Boolean) {
        val profile = currentProfile() ?: return
        soundManager.soundEnabled = enabled
        updateWithLevelCheck(profile, mutableMapOf("soundEnabled" to enabled))
    }

    fun toggleMusic(enabled: Boolean) {
        val profile = currentProfile() ?: return
        soundManager.musicEnabled = enabled
        updateWithLevelCheck(profile, mutableMapOf("musicEnabled" to enabled))
    }

    // --- Multiplayer Rooms & Safety ---
    fun createStudyRoom(title: String, subjectId: String, difficulty: String) {
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            repository.createStudyRoom(title, subjectId, profile.displayName, difficulty)
                .onSuccess { _toastMessage.value = "Sala de aprendizaje creada." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "No se pudo crear la sala." }
        }
    }

    fun joinStudyRoom(room: StudyRoom) {
        viewModelScope.launch {
            repository.joinStudyRoom(room)
                .onSuccess { _toastMessage.value = "Te uniste a ${room.title}." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "No se pudo unir a la sala." }
        }
    }

    fun submitReport(targetType: String, targetId: String, reason: String) {
        viewModelScope.launch {
            repository.submitReport(targetType, targetId, reason)
                .onSuccess { _toastMessage.value = "Reporte enviado para revisión de seguridad." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "No se pudo enviar el reporte." }
        }
    }

    // --- Admin Actions ---
    fun adminCreateLesson(
        subjectId: String,
        title: String,
        summary: String,
        content: String,
        difficulty: String,
        xpReward: Int,
        coinsReward: Int,
    ) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.adminCreateLesson(subjectId, title, summary, content, difficulty, xpReward, coinsReward)
                .onSuccess { _toastMessage.value = "Lección publicada en Firestore." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Error al crear lección." }
        }
    }

    fun adminDeleteLesson(lessonId: String) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.adminDeleteLesson(lessonId)
                .onSuccess { _toastMessage.value = "Lección eliminada." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Error al eliminar lección." }
        }
    }

    fun adminPublishAnnouncement(title: String, body: String) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.adminCreateAnnouncement(title, body)
                .onSuccess { _toastMessage.value = "Actualización publicada." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Error al publicar." }
        }
    }

    fun adminCreateQuestion(
        subjectId: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        hint: String,
    ) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.adminCreateQuestion(subjectId, prompt, options, correctIndex, explanation, hint)
                .onSuccess { _toastMessage.value = "Pregunta creada en el banco." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Error al crear pregunta." }
        }
    }

    fun adminResolveReport(reportId: String) {
        if (!isAdmin) return
        viewModelScope.launch {
            repository.adminResolveReport(reportId)
                .onSuccess { _toastMessage.value = "Reporte marcado como resuelto." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Error al actualizar reporte." }
        }
    }
}
