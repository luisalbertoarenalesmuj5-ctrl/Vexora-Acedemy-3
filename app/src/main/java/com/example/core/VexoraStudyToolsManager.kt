package com.example.core

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class StudyNote(
    val id: String,
    val title: String,
    val body: String,
    val subjectId: String,
    val pinned: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

data class StudyTask(
    val id: String,
    val title: String,
    val subjectId: String,
    val dayLabel: String = "Hoy",
    val priority: String = "Media", // Alta, Media, Baja
    val done: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

data class DayFocusStat(
    val dateKey: String,
    val shortLabel: String,
    val minutes: Int,
    val isToday: Boolean,
)

data class StudyHabit(
    val id: String,
    val title: String,
    val category: String = "Estudio",
    val completedDateKeys: Set<String> = emptySet(),
    val createdAtMs: Long = System.currentTimeMillis(),
) {
    fun isDoneToday(todayKey: String): Boolean = todayKey in completedDateKeys

    fun currentStreak(todayKey: String): Int {
        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        if (todayKey !in completedDateKeys) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        var streak = 0
        while (fmt.format(cal.time) in completedDateKeys && streak < 365) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun last7Completed(): List<Pair<String, Boolean>> {
        val cal = Calendar.getInstance()
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.forLanguageTag("es-GT"))
        cal.add(Calendar.DAY_OF_YEAR, -6)
        val list = mutableListOf<Pair<String, Boolean>>()
        repeat(7) {
            val k = keyFmt.format(cal.time)
            val lbl = dayFmt.format(cal.time).replace(".", "").take(2).replaceFirstChar { c -> c.uppercase() }
            list.add(lbl to (k in completedDateKeys))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return list
    }
}

data class GradeEntry(
    val id: String,
    val subject: String,
    val score: Double, // 0..100
    val weight: Double, // relative credits/percentage
)

data class StudyToolsState(
    val masteredCardIds: Set<String> = emptySet(),
    val dailyGoalMinutes: Int = 25,
    val focusMinutesByDay: Map<String, Int> = emptyMap(),
    val totalFocusSessions: Int = 0,
    val bestSpeedScore: Int = 0,
    val totalSpeedGames: Int = 0,
    val bestMemoryMoves: Int = 0,
    val bestWordStreak: Int = 0,
    val learnedVocabIds: Set<String> = emptySet(),
    val breathingSessions: Int = 0,
    val intervalSessions: Int = 0,
    val bestPeriodicScore: Int = 0,
    val bestMathSprintScore: Int = 0,
    val bestReadingWpm: Int = 0,
    val bestTypingWpm: Int = 0,
    val favoriteAtlasIds: Set<String> = emptySet(),
    val habits: List<StudyHabit> = emptyList(),
    val habitXpClaimedKeys: Set<String> = emptySet(),
    val grades: List<GradeEntry> = emptyList(),
    val massiveCompletedBySubject: Map<String, Set<Int>> = emptyMap(),
    val lessonBestScores: Map<String, Int> = emptyMap(),
    val tasks: List<StudyTask> = emptyList(),
    val notes: List<StudyNote> = emptyList(),
) {
    val totalMassiveCompleted: Int get() = massiveCompletedBySubject.values.sumOf { it.size }
    val todayKey: String get() = VexoraStudyToolsManager.todayKey()
    val todayFocusMinutes: Int get() = focusMinutesByDay[todayKey] ?: 0
    val goalProgress: Float
        get() = if (dailyGoalMinutes <= 0) 0f else (todayFocusMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)

    fun last7Days(): List<DayFocusStat> {
        val cal = Calendar.getInstance()
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.forLanguageTag("es-GT"))
        val today = keyFmt.format(Date())
        val items = mutableListOf<DayFocusStat>()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        repeat(7) {
            val k = keyFmt.format(cal.time)
            val rawLabel = dayFmt.format(cal.time).replace(".", "").take(3)
            val label = rawLabel.replaceFirstChar { it.uppercase() }
            items.add(
                DayFocusStat(
                    dateKey = k,
                    shortLabel = label,
                    minutes = focusMinutesByDay[k] ?: 0,
                    isToday = k == today,
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return items
    }
}

/**
 * Persistent per-user local storage for Vexora Pro Study Tools:
 * - Flashcard mastery tracking
 * - Pomodoro focus minutes, daily goal, and 7-day history
 * - Personal study notebook (CRUD + pinning + subject tag)
 *
 * Intentionally stored in per-user SharedPreferences so it works 100% offline
 * without requiring Firestore schema or security rule changes.
 */
object VexoraStudyToolsManager {
    private const val PREFS_NAME = "vexora_study_tools_prefs"

    private var loadedUserId: String? = null
    private val _state = MutableStateFlow(StudyToolsState())
    val state: StateFlow<StudyToolsState> = _state.asStateFlow()

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun keyPrefix(uid: String): String = "u_${uid.ifBlank { "guest" }}_"

    fun ensureLoaded(context: Context, userId: String) {
        if (loadedUserId == userId) return
        loadedUserId = userId
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val p = keyPrefix(userId)

        val mastered = prefs.getStringSet("${p}mastered_cards", emptySet())?.toSet().orEmpty()
        val goal = prefs.getInt("${p}daily_goal_min", 25).coerceIn(5, 180)
        val totalSessions = prefs.getInt("${p}focus_sessions", 0).coerceAtLeast(0)
        val bestSpeed = prefs.getInt("${p}speed_best", 0).coerceAtLeast(0)
        val totalSpeed = prefs.getInt("${p}speed_games", 0).coerceAtLeast(0)
        val bestMem = prefs.getInt("${p}memory_best_moves", 0).coerceAtLeast(0)
        val bestWord = prefs.getInt("${p}word_best_streak", 0).coerceAtLeast(0)
        val learnedVocab = prefs.getStringSet("${p}learned_vocab", emptySet())?.toSet().orEmpty()
        val breathingSessions = prefs.getInt("${p}breathing_sessions", 0).coerceAtLeast(0)
        val intervalSessions = prefs.getInt("${p}interval_sessions", 0).coerceAtLeast(0)
        val bestPeriodic = prefs.getInt("${p}periodic_best_score", 0).coerceAtLeast(0)
        val bestMathSprint = prefs.getInt("${p}math_sprint_best", 0).coerceAtLeast(0)
        val bestReadingWpm = prefs.getInt("${p}reading_best_wpm", 0).coerceAtLeast(0)
        val bestTypingWpm = prefs.getInt("${p}typing_best_wpm", 0).coerceAtLeast(0)
        val favoriteAtlas = prefs.getStringSet("${p}favorite_atlas", emptySet())?.toSet().orEmpty()
        val habitXpClaimed = prefs.getStringSet("${p}habit_xp_claimed", emptySet())?.toSet().orEmpty()
        val gradesJson = prefs.getString("${p}grades_json", "[]") ?: "[]"
        val parsedGrades = mutableListOf<GradeEntry>()
        try {
            val arr = JSONArray(gradesJson)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val subj = o.optString("subject")
                if (subj.isBlank()) continue
                parsedGrades.add(
                    GradeEntry(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        subject = subj,
                        score = o.optDouble("score", 0.0).coerceIn(0.0, 100.0),
                        weight = o.optDouble("weight", 1.0).coerceIn(0.1, 100.0),
                    )
                )
            }
        } catch (_: Exception) {
        }

        val massiveMap = mutableMapOf<String, Set<Int>>()
        com.example.data.MassiveCurriculumEngine.allTrackIds().forEach { sid ->
            val rawSet = prefs.getStringSet("${p}massive_done_$sid", emptySet()).orEmpty()
            val nums = rawSet.mapNotNull { it.toIntOrNull() }.toSet()
            if (nums.isNotEmpty()) massiveMap[sid] = nums
        }

        val bestScoresMap = mutableMapOf<String, Int>()
        try {
            val sObj = JSONObject(prefs.getString("${p}lesson_best_scores_json", "{}") ?: "{}")
            val sKeys = sObj.keys()
            while (sKeys.hasNext()) {
                val k = sKeys.next()
                val v = sObj.optInt(k, 0).coerceIn(0, 3)
                if (v > 0) bestScoresMap[k] = v
            }
        } catch (_: Exception) {
        }

        val daysJson = prefs.getString("${p}focus_days_json", "{}") ?: "{}"
        val daysMap = mutableMapOf<String, Int>()
        try {
            val obj = JSONObject(daysJson)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                daysMap[k] = obj.optInt(k, 0).coerceAtLeast(0)
            }
        } catch (_: Exception) {
        }

        val notesJson = prefs.getString("${p}notes_json", "[]") ?: "[]"
        val parsedNotes = mutableListOf<StudyNote>()
        try {
            val arr = JSONArray(notesJson)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").ifBlank { UUID.randomUUID().toString() }
                val title = o.optString("title")
                val body = o.optString("body")
                if (title.isBlank() && body.isBlank()) continue
                parsedNotes.add(
                    StudyNote(
                        id = id,
                        title = title,
                        body = body,
                        subjectId = o.optString("subjectId", "programacion"),
                        pinned = o.optBoolean("pinned", false),
                        updatedAtMs = o.optLong("updatedAtMs", System.currentTimeMillis()),
                    )
                )
            }
        } catch (_: Exception) {
        }

        val tasksJson = prefs.getString("${p}tasks_json", "[]") ?: "[]"
        val parsedTasks = mutableListOf<StudyTask>()
        try {
            val arr = JSONArray(tasksJson)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title")
                if (title.isBlank()) continue
                parsedTasks.add(
                    StudyTask(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        title = title,
                        subjectId = o.optString("subjectId", "programacion"),
                        dayLabel = o.optString("dayLabel", "Hoy"),
                        priority = o.optString("priority", "Media"),
                        done = o.optBoolean("done", false),
                        createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
                    )
                )
            }
        } catch (_: Exception) {
        }

        val habitsInitialized = prefs.getBoolean("${p}habits_initialized", false)
        val habitsJson = prefs.getString("${p}habits_json", "[]") ?: "[]"
        val parsedHabits = mutableListOf<StudyHabit>()
        try {
            val arr = JSONArray(habitsJson)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title")
                if (title.isBlank()) continue
                val datesArr = o.optJSONArray("completedDateKeys")
                val dates = mutableSetOf<String>()
                if (datesArr != null) {
                    for (j in 0 until datesArr.length()) {
                        val dk = datesArr.optString(j)
                        if (dk.isNotBlank()) dates.add(dk)
                    }
                }
                parsedHabits.add(
                    StudyHabit(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        title = title,
                        category = o.optString("category", "Estudio"),
                        completedDateKeys = dates,
                        createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
                    )
                )
            }
        } catch (_: Exception) {
        }

        val initialHabits = if (!habitsInitialized && parsedHabits.isEmpty()) {
            val defaults = listOf(
                StudyHabit(id = "h_read", title = "Leer 15 minutos", category = "Lectura"),
                StudyHabit(id = "h_math", title = "Practicar ejercicios de lógica o mate", category = "Ciencia"),
                StudyHabit(id = "h_english", title = "Repasar 5 frases de inglés", category = "Idiomas"),
                StudyHabit(id = "h_review", title = "Revisar apuntes y agenda", category = "Estudio"),
            )
            val arr = serializeHabits(defaults)
            prefs.edit()
                .putBoolean("${p}habits_initialized", true)
                .putString("${p}habits_json", arr.toString())
                .apply()
            defaults
        } else {
            parsedHabits
        }

        _state.value = StudyToolsState(
            masteredCardIds = mastered,
            dailyGoalMinutes = goal,
            focusMinutesByDay = daysMap,
            totalFocusSessions = totalSessions,
            bestSpeedScore = bestSpeed,
            totalSpeedGames = totalSpeed,
            bestMemoryMoves = bestMem,
            bestWordStreak = bestWord,
            learnedVocabIds = learnedVocab,
            breathingSessions = breathingSessions,
            intervalSessions = intervalSessions,
            bestPeriodicScore = bestPeriodic,
            bestMathSprintScore = bestMathSprint,
            bestReadingWpm = bestReadingWpm,
            bestTypingWpm = bestTypingWpm,
            favoriteAtlasIds = favoriteAtlas,
            habits = initialHabits,
            habitXpClaimedKeys = habitXpClaimed,
            grades = parsedGrades,
            massiveCompletedBySubject = massiveMap,
            lessonBestScores = bestScoresMap,
            tasks = parsedTasks.sortedWith(compareBy<StudyTask> { it.done }.thenByDescending { it.createdAtMs }),
            notes = parsedNotes.sortedWith(compareByDescending<StudyNote> { it.pinned }.thenByDescending { it.updatedAtMs }),
        )
    }

    private fun activeUid(): String = loadedUserId ?: "guest"

    fun toggleMasteredCard(context: Context, cardId: String): Boolean {
        val current = _state.value
        val next = current.masteredCardIds.toMutableSet()
        val nowMastered = if (cardId in next) {
            next.remove(cardId)
            false
        } else {
            next.add(cardId)
            true
        }
        _state.value = current.copy(masteredCardIds = next)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("${p}mastered_cards", next)
            .apply()
        return nowMastered
    }

    fun markCardMastered(context: Context, cardId: String) {
        val current = _state.value
        if (cardId in current.masteredCardIds) return
        val next = current.masteredCardIds + cardId
        _state.value = current.copy(masteredCardIds = next)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("${p}mastered_cards", next)
            .apply()
    }

    fun setDailyGoalMinutes(context: Context, minutes: Int) {
        val clamped = minutes.coerceIn(5, 180)
        _state.value = _state.value.copy(dailyGoalMinutes = clamped)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${p}daily_goal_min", clamped)
            .apply()
    }

    fun recordFocusSession(context: Context, minutes: Int) {
        val safeMin = minutes.coerceIn(1, 120)
        val current = _state.value
        val key = todayKey()
        val updatedDays = current.focusMinutesByDay.toMutableMap()
        updatedDays[key] = (updatedDays[key] ?: 0) + safeMin
        // Keep only latest 30 entries to stay lightweight
        val trimmed = updatedDays.entries
            .sortedByDescending { it.key }
            .take(30)
            .associate { it.key to it.value }
        val nextSessions = current.totalFocusSessions + 1

        _state.value = current.copy(
            focusMinutesByDay = trimmed,
            totalFocusSessions = nextSessions,
        )
        val obj = JSONObject()
        trimmed.forEach { (k, v) -> obj.put(k, v) }
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${p}focus_days_json", obj.toString())
            .putInt("${p}focus_sessions", nextSessions)
            .apply()
    }

    /** Records a Speed Quiz 60s arcade round and returns true if it beat the personal record. */
    fun recordSpeedQuizResult(context: Context, score: Int): Boolean {
        val safeScore = score.coerceAtLeast(0)
        val current = _state.value
        val isNewBest = safeScore > current.bestSpeedScore
        val nextBest = if (isNewBest) safeScore else current.bestSpeedScore
        val nextGames = current.totalSpeedGames + 1
        _state.value = current.copy(
            bestSpeedScore = nextBest,
            totalSpeedGames = nextGames,
        )
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${p}speed_best", nextBest)
            .putInt("${p}speed_games", nextGames)
            .apply()
        return isNewBest
    }

    /** Records a completed Memory Match board and returns true if it set a new lowest-moves record. */
    fun recordMemoryWin(context: Context, moves: Int): Boolean {
        val safeMoves = moves.coerceAtLeast(1)
        val current = _state.value
        val isNewBest = current.bestMemoryMoves == 0 || safeMoves < current.bestMemoryMoves
        val nextBest = if (isNewBest) safeMoves else current.bestMemoryMoves
        _state.value = current.copy(bestMemoryMoves = nextBest)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${p}memory_best_moves", nextBest)
            .apply()
        return isNewBest
    }

    /** Records a won Word Guess streak and returns true if it beat the personal record. */
    fun recordWordGameWin(context: Context, currentStreak: Int): Boolean {
        val safe = currentStreak.coerceAtLeast(1)
        val current = _state.value
        val isNewBest = safe > current.bestWordStreak
        if (isNewBest) {
            _state.value = current.copy(bestWordStreak = safe)
            val p = keyPrefix(activeUid())
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("${p}word_best_streak", safe)
                .apply()
        }
        return isNewBest
    }

    fun toggleVocabLearned(context: Context, vocabId: String) {
        val current = _state.value
        val next = current.learnedVocabIds.toMutableSet()
        if (vocabId in next) next.remove(vocabId) else next.add(vocabId)
        _state.value = current.copy(learnedVocabIds = next)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("${p}learned_vocab", next)
            .apply()
    }

    fun recordBreathingSession(context: Context) {
        val next = _state.value.breathingSessions + 1
        _state.value = _state.value.copy(breathingSessions = next)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${p}breathing_sessions", next)
            .apply()
    }

    fun recordPeriodicScore(context: Context, score: Int): Boolean {
        val safe = score.coerceAtLeast(0)
        val current = _state.value
        val isBest = safe > current.bestPeriodicScore
        if (isBest) {
            _state.value = current.copy(bestPeriodicScore = safe)
            val p = keyPrefix(activeUid())
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("${p}periodic_best_score", safe)
                .apply()
        }
        return isBest
    }

    private fun serializeHabits(habits: List<StudyHabit>): JSONArray {
        val arr = JSONArray()
        habits.forEach { h ->
            val datesArr = JSONArray()
            h.completedDateKeys.sortedDescending().take(120).forEach { datesArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", h.id)
                    put("title", h.title)
                    put("category", h.category)
                    put("completedDateKeys", datesArr)
                    put("createdAtMs", h.createdAtMs)
                }
            )
        }
        return arr
    }

    private fun persistHabits(context: Context, habits: List<StudyHabit>, claimedKeys: Set<String> = _state.value.habitXpClaimedKeys) {
        _state.value = _state.value.copy(habits = habits, habitXpClaimedKeys = claimedKeys)
        val p = keyPrefix(activeUid())
        val trimmedClaimed = claimedKeys.sortedDescending().take(120).toSet()
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("${p}habits_initialized", true)
            .putString("${p}habits_json", serializeHabits(habits).toString())
            .putStringSet("${p}habit_xp_claimed", trimmedClaimed)
            .apply()
    }

    fun addHabit(context: Context, title: String, category: String) {
        val clean = title.trim().take(60)
        if (clean.isBlank()) return
        val next = _state.value.habits + StudyHabit(
            id = UUID.randomUUID().toString(),
            title = clean,
            category = category.ifBlank { "Estudio" },
        )
        persistHabits(context, next)
    }

    /**
     * Toggles a habit for today. Returns true if XP should be awarded (first completion today).
     */
    fun toggleHabitToday(context: Context, habitId: String): Boolean {
        val today = todayKey()
        val claimKey = "${habitId}_${today}"
        var newlyCompletedForXp = false
        val current = _state.value
        val nextClaimed = current.habitXpClaimedKeys.toMutableSet()
        val nextHabits = current.habits.map { h ->
            if (h.id != habitId) return@map h
            val dates = h.completedDateKeys.toMutableSet()
            if (today in dates) {
                dates.remove(today)
            } else {
                dates.add(today)
                if (claimKey !in nextClaimed) {
                    nextClaimed.add(claimKey)
                    newlyCompletedForXp = true
                }
            }
            h.copy(completedDateKeys = dates)
        }
        persistHabits(context, nextHabits, nextClaimed)
        return newlyCompletedForXp
    }

    fun deleteHabit(context: Context, habitId: String) {
        persistHabits(context, _state.value.habits.filterNot { it.id == habitId })
    }

    fun recordMathSprintScore(context: Context, score: Int): Boolean {
        val safe = score.coerceAtLeast(0)
        val current = _state.value
        val isBest = safe > current.bestMathSprintScore
        if (isBest) {
            _state.value = current.copy(bestMathSprintScore = safe)
            val p = keyPrefix(activeUid())
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("${p}math_sprint_best", safe)
                .apply()
        }
        return isBest
    }

    fun toggleAtlasFavorite(context: Context, atlasId: String): Boolean {
        val current = _state.value
        val next = current.favoriteAtlasIds.toMutableSet()
        val isFav = if (atlasId in next) {
            next.remove(atlasId)
            false
        } else {
            next.add(atlasId)
            true
        }
        _state.value = current.copy(favoriteAtlasIds = next)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("${p}favorite_atlas", next)
            .apply()
        return isFav
    }

    fun recordReadingWpm(context: Context, wpm: Int): Boolean {
        val safe = wpm.coerceIn(50, 1200)
        val current = _state.value
        val isBest = safe > current.bestReadingWpm
        if (isBest) {
            _state.value = current.copy(bestReadingWpm = safe)
            val p = keyPrefix(activeUid())
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("${p}reading_best_wpm", safe)
                .apply()
        }
        return isBest
    }

    fun recordTypingWpm(context: Context, wpm: Int): Boolean {
        val safe = wpm.coerceIn(1, 300)
        val current = _state.value
        val isBest = safe > current.bestTypingWpm
        if (isBest) {
            _state.value = current.copy(bestTypingWpm = safe)
            val p = keyPrefix(activeUid())
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt("${p}typing_best_wpm", safe)
                .apply()
        }
        return isBest
    }

    fun recordIntervalSession(context: Context) {
        val next = _state.value.intervalSessions + 1
        _state.value = _state.value.copy(intervalSessions = next)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("${p}interval_sessions", next)
            .apply()
    }

    private fun persistGrades(context: Context, grades: List<GradeEntry>) {
        _state.value = _state.value.copy(grades = grades)
        val arr = JSONArray()
        grades.forEach { g ->
            arr.put(
                JSONObject().apply {
                    put("id", g.id)
                    put("subject", g.subject)
                    put("score", g.score)
                    put("weight", g.weight)
                }
            )
        }
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${p}grades_json", arr.toString())
            .apply()
    }

    fun addGrade(context: Context, subject: String, score: Double, weight: Double) {
        val clean = subject.trim().take(50)
        if (clean.isBlank()) return
        val next = _state.value.grades + GradeEntry(
            id = UUID.randomUUID().toString(),
            subject = clean,
            score = score.coerceIn(0.0, 100.0),
            weight = weight.coerceIn(0.1, 100.0),
        )
        persistGrades(context, next)
    }

    fun deleteGrade(context: Context, gradeId: String) {
        persistGrades(context, _state.value.grades.filterNot { it.id == gradeId })
    }

    /**
     * Marks a massive curriculum lesson (1..5000) completed offline for this user.
     * Returns true if newly completed (so XP is granted strictly once per lesson).
     */
    fun markMassiveLessonDone(context: Context, subjectId: String, lessonNumber: Int): Boolean {
        val current = _state.value
        val existing = current.massiveCompletedBySubject[subjectId].orEmpty()
        if (lessonNumber in existing) return false
        val updatedSet = existing + lessonNumber
        val updatedMap = current.massiveCompletedBySubject.toMutableMap().apply { put(subjectId, updatedSet) }
        _state.value = current.copy(massiveCompletedBySubject = updatedMap)
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("${p}massive_done_$subjectId", updatedSet.map { it.toString() }.toSet())
            .apply()
        return true
    }

    /**
     * Records the best quiz score (0..3) achieved on an academy lesson offline.
     * Used to display YELLOW (2/3) and GREEN (3/3) mastery colors and unlock the next lesson.
     */
    fun recordLessonBestScore(context: Context, lessonId: String, correct: Int) {
        val clamped = correct.coerceIn(0, 3)
        if (clamped <= 0) return
        val current = _state.value
        val prev = current.lessonBestScores[lessonId] ?: 0
        if (clamped <= prev) return
        val updated = current.lessonBestScores.toMutableMap().apply { put(lessonId, clamped) }
        _state.value = current.copy(lessonBestScores = updated)
        val obj = JSONObject()
        updated.forEach { (k, v) -> obj.put(k, v) }
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${p}lesson_best_scores_json", obj.toString())
            .apply()
    }

    private fun persistTasks(context: Context, tasks: List<StudyTask>) {
        val sorted = tasks.sortedWith(compareBy<StudyTask> { it.done }.thenByDescending { it.createdAtMs })
        _state.value = _state.value.copy(tasks = sorted)
        val arr = JSONArray()
        sorted.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("subjectId", t.subjectId)
                    put("dayLabel", t.dayLabel)
                    put("priority", t.priority)
                    put("done", t.done)
                    put("createdAtMs", t.createdAtMs)
                }
            )
        }
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${p}tasks_json", arr.toString())
            .apply()
    }

    fun addTask(context: Context, title: String, subjectId: String, dayLabel: String, priority: String) {
        val clean = title.trim().take(100)
        if (clean.isBlank()) return
        val next = _state.value.tasks + StudyTask(
            id = UUID.randomUUID().toString(),
            title = clean,
            subjectId = subjectId,
            dayLabel = dayLabel,
            priority = priority,
            done = false,
            createdAtMs = System.currentTimeMillis(),
        )
        persistTasks(context, next)
    }

    fun toggleTaskDone(context: Context, taskId: String) {
        val next = _state.value.tasks.map { t ->
            if (t.id == taskId) t.copy(done = !t.done) else t
        }
        persistTasks(context, next)
    }

    fun deleteTask(context: Context, taskId: String) {
        persistTasks(context, _state.value.tasks.filterNot { it.id == taskId })
    }

    private fun persistNotes(context: Context, notes: List<StudyNote>) {
        val sorted = notes.sortedWith(compareByDescending<StudyNote> { it.pinned }.thenByDescending { it.updatedAtMs })
        _state.value = _state.value.copy(notes = sorted)
        val arr = JSONArray()
        sorted.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("body", n.body)
                    put("subjectId", n.subjectId)
                    put("pinned", n.pinned)
                    put("updatedAtMs", n.updatedAtMs)
                }
            )
        }
        val p = keyPrefix(activeUid())
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("${p}notes_json", arr.toString())
            .apply()
    }

    fun upsertNote(
        context: Context,
        id: String?,
        title: String,
        body: String,
        subjectId: String,
        pinned: Boolean = false,
    ) {
        val cleanTitle = title.trim().take(80)
        val cleanBody = body.trim().take(2000)
        if (cleanTitle.isBlank() && cleanBody.isBlank()) return
        val existing = _state.value.notes
        val targetId = id ?: UUID.randomUUID().toString()
        val prev = existing.firstOrNull { it.id == targetId }
        val updated = StudyNote(
            id = targetId,
            title = cleanTitle.ifBlank { cleanBody.take(36) },
            body = cleanBody,
            subjectId = subjectId,
            pinned = prev?.pinned ?: pinned,
            updatedAtMs = System.currentTimeMillis(),
        )
        val next = existing.filterNot { it.id == targetId } + updated
        persistNotes(context, next)
    }

    fun togglePinNote(context: Context, noteId: String) {
        val next = _state.value.notes.map { n ->
            if (n.id == noteId) n.copy(pinned = !n.pinned) else n
        }
        persistNotes(context, next)
    }

    fun deleteNote(context: Context, noteId: String) {
        val next = _state.value.notes.filterNot { it.id == noteId }
        persistNotes(context, next)
    }
}

@Composable
fun rememberStudyToolsState(): StudyToolsState {
    val context = LocalContext.current
    val state = VexoraStudyToolsManager.state.collectAsStateWithLifecycle()
    remember(context) { state.value }
    return state.value
}
