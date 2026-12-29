package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "luisalbertoarenalesmuj5@gmail.com"

// --- Progression Math (Level 1 to 100) ---
object LevelCalculator {
    fun xpForLevel(level: Int): Int {
        val clamped = level.coerceIn(1, 100)
        return (clamped - 1) * 500 + ((clamped - 1) * (clamped - 2) / 2) * 80
    }

    fun levelFromXp(totalXp: Int): Int {
        var lvl = 1
        while (lvl < 100 && totalXp >= xpForLevel(lvl + 1)) {
            lvl++
        }
        return lvl
    }

    fun currentLevelProgress(totalXp: Int): Triple<Int, Int, Int> {
        val lvl = levelFromXp(totalXp)
        if (lvl >= 100) return Triple(100, 1500, 1500)
        val start = xpForLevel(lvl)
        val next = xpForLevel(lvl + 1)
        val into = (totalXp - start).coerceAtLeast(0)
        val needed = (next - start).coerceAtLeast(1)
        return Triple(lvl, into, needed)
    }
}

// --- Firestore Entities (matching firestore.rules 1:1) ---
@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Estudiante",
    val avatarId: String = "hero_blue",
    val equippedFrame: String = "frame_default",
    val equippedPet: String = "pet_none",
    val xp: Long = 0L,
    val weeklyXp: Long = 0L,
    val coins: Long = 500L,
    val gems: Long = 20L,
    val streakDays: Long = 1L,
    val lastStudyDate: String = "",
    val lastDailyClaimDate: String = "",
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val favoriteSubjects: List<String> = emptyList(),
    val completedLessonIds: List<String> = emptyList(),
    val ownedItemIds: List<String> = listOf("hero_blue", "frame_default", "pet_none"),
    val unlockedAchievements: List<String> = emptyList(),
    val claimedMissionIds: List<String> = emptyList(),
    val mathLessonsCompleted: Long = 0L,
    val pythonLessonsCompleted: Long = 0L,
    val examsCompleted: Long = 0L,
    val codeChallengesCompleted: Long = 0L,
    val role: String = "student",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Estudiante",
    val avatarId: String = "hero_blue",
    val xp: Long = 0L,
    val weeklyXp: Long = 0L,
    val level: Long = 1L,
    val streakDays: Long = 1L,
    @get:PropertyName("isPublic") @PropertyName("isPublic") val isPublic: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ExamResult(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val title: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val xpEarned: Long = 0L,
    val coinsEarned: Long = 0L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Certificate(
    @DocumentId val id: String = "",
    val certificateCode: String = "",
    val studentName: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val levelReached: Long = 1L,
    val completedDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomLesson(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val difficulty: String = "Básico",
    val xpReward: Long = 100L,
    val coinsReward: Long = 50L,
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CustomQuestion(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val prompt: String = "",
    val questionType: String = "multiple_choice",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val correctText: String = "",
    val explanation: String = "",
    val hint: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudyRoom(
    @DocumentId val id: String = "",
    val title: String = "",
    val subjectId: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val difficulty: String = "Intermedio",
    val memberCount: Long = 1L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val reason: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

// --- Local Curriculum & Game Models ---
enum class QuestionType(val wire: String) {
    MULTIPLE_CHOICE("multiple_choice"),
    TRUE_FALSE("true_false"),
    WRITTEN("written"),
}

data class AcademySubject(
    val id: String,
    val name: String,
    val shortName: String,
    val description: String,
    val color: Color,
    val accentColor: Color,
    val iconKey: String,
    val topics: List<String>,
    val worldZoneName: String,
    val worldNpcName: String,
    val unlockLevel: Int,
)

data class LessonContent(
    val id: String,
    val subjectId: String,
    val title: String,
    val topic: String,
    val summary: String,
    val content: String,
    val keyPoints: List<String>,
    val difficulty: String,
    val xpReward: Int,
    val coinsReward: Int,
    val isPythonLesson: Boolean = false,
)

data class InteractiveQuestion(
    val id: String,
    val subjectId: String,
    val prompt: String,
    val type: QuestionType,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val correctText: String = "",
    val explanation: String,
    val hint: String,
    val difficulty: String = "Intermedio",
)

data class CodeChallenge(
    val id: String,
    val title: String,
    val language: String,
    val description: String,
    val starterCode: String,
    val requiredTokens: List<String>,
    val expectedOutputHint: String,
    val xpReward: Int,
    val coinsReward: Int,
    val difficulty: String,
)

enum class MissionPeriod { DIARIA, SEMANAL, ESPECIAL }

data class MissionItem(
    val id: String,
    val title: String,
    val description: String,
    val period: MissionPeriod,
    val target: Int,
    val xpReward: Int,
    val coinsReward: Int,
    val gemsReward: Int = 0,
    val progressSelector: (StudentProfile) -> Int,
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val badgeIcon: String,
    val color: Color,
    val requirementText: String,
    val condition: (StudentProfile) -> Boolean,
)

enum class ShopCategory(val label: String) {
    AVATAR("Avatares"),
    FRAME("Marcos y Ropa"),
    PET("Mascotas"),
    EFFECT("Efectos"),
}

data class ShopItem(
    val id: String,
    val name: String,
    val description: String,
    val category: ShopCategory,
    val coinPrice: Int,
    val gemPrice: Int = 0,
    val primaryColor: Color,
    val secondaryColor: Color,
    val symbol: String,
)

data class WorldZone(
    val subjectId: String,
    val name: String,
    val buildingName: String,
    val npcName: String,
    val npcGreeting: String,
    val unlockLevel: Int,
    val xFraction: Float,
    val yFraction: Float,
    val color: Color,
)

data class AiChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
