package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraOrange
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraViolet

/**
 * Prestige mastery tier insignia ladder displayed on the student's Profile
 * and across Vexora Academy (Principiante -> Básico -> Intermedio -> Avanzado
 * -> Experto -> Ultra Experto -> Maestro Supremo).
 */
data class MasteryInsignia(
    val id: String,
    val title: String,
    val shortTitle: String,
    val minLevel: Int,
    val stars: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val description: String,
)

object MasteryRanks {
    val tiers: List<MasteryInsignia> = listOf(
        MasteryInsignia(
            id = "principiante",
            title = "Principiante",
            shortTitle = "Inic.",
            minLevel = 1,
            stars = 1,
            primaryColor = VexoraCyan,
            accentColor = VexoraElectricBlue,
            description = "Primeros pasos en Vexora Academy.",
        ),
        MasteryInsignia(
            id = "basico",
            title = "Básico",
            shortTitle = "Básico",
            minLevel = 3,
            stars = 2,
            primaryColor = VexoraEmerald,
            accentColor = VexoraCyan,
            description = "Bases sólidas en tus primeras academias.",
        ),
        MasteryInsignia(
            id = "intermedio",
            title = "Intermedio",
            shortTitle = "Interm.",
            minLevel = 6,
            stars = 3,
            primaryColor = VexoraElectricBlue,
            accentColor = VexoraPurple,
            description = "Dominio constante en retos y exámenes.",
        ),
        MasteryInsignia(
            id = "avanzado",
            title = "Avanzado",
            shortTitle = "Avanz.",
            minLevel = 10,
            stars = 4,
            primaryColor = VexoraViolet,
            accentColor = VexoraPurple,
            description = "Resuelves desafíos complejos con soltura.",
        ),
        MasteryInsignia(
            id = "experto",
            title = "Experto",
            shortTitle = "Experto",
            minLevel = 15,
            stars = 5,
            primaryColor = VexoraOrange,
            accentColor = VexoraAmber,
            description = "Alto dominio académico y técnico comprobado.",
        ),
        MasteryInsignia(
            id = "ultra_experto",
            title = "Ultra Experto",
            shortTitle = "Ultra",
            minLevel = 22,
            stars = 5,
            primaryColor = VexoraGold,
            accentColor = VexoraOrange,
            description = "Élite de Vexora: disciplina y maestría superior.",
        ),
        MasteryInsignia(
            id = "maestro_supremo",
            title = "Maestro Supremo",
            shortTitle = "Supremo",
            minLevel = 30,
            stars = 5,
            primaryColor = VexoraRose,
            accentColor = VexoraGold,
            description = "Rango legendario máximo de Vexora Academy.",
        ),
    )

    fun forLevel(level: Int): MasteryInsignia =
        tiers.lastOrNull { level >= it.minLevel } ?: tiers.first()

    fun nextForLevel(level: Int): MasteryInsignia? =
        tiers.firstOrNull { level < it.minLevel }

    fun subjectTier(completed: Int, total: Int): Pair<String, Color> {
        if (total <= 0 || completed <= 0) return "Básico" to VexoraCyan
        val pct = (completed * 100) / total
        return when {
            pct >= 100 -> "Ultra Experto" to VexoraGold
            pct >= 75 -> "Experto" to VexoraOrange
            pct >= 50 -> "Avanzado" to VexoraPurple
            pct >= 25 -> "Intermedio" to VexoraEmerald
            else -> "Básico" to VexoraCyan
        }
    }
}
