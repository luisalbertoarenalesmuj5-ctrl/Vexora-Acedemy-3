package com.example.data

import com.example.model.InteractiveQuestion
import com.example.model.QuestionType

/**
 * Generates a deterministic 3-question interactive challenge strictly scoped
 * to the lesson's own track/subject so XP is NEVER awarded without passing a challenge
 * and options never mix unrelated subjects.
 */
object MassiveLessonChallengeBank {

    const val MIN_PASS_CORRECT = 2

    fun challengeFor(lesson: MassiveLesson, track: CurriculumTrack): List<InteractiveQuestion> {
        val targetSubject = track.fallbackSubjectId
        val subjectPool = buildSubjectPool(targetSubject)
        val picked = mutableListOf<InteractiveQuestion>()

        // Deterministically pick 2 distinct real questions strictly from this subject
        if (subjectPool.isNotEmpty()) {
            val idx1 = ((lesson.number - 1) * 3 + lesson.moduleNumber) % subjectPool.size
            val q1 = subjectPool[idx1]
            picked.add(q1)
            if (subjectPool.size >= 2) {
                val offset = 1 + ((lesson.number + lesson.moduleNumber * 2) % (subjectPool.size - 1))
                val idx2 = (idx1 + offset) % subjectPool.size
                picked.add(subjectPool[idx2])
            }
        }

        // Fill remaining slot(s) with lesson-specific comprehension questions from THIS track only
        val needed = 3 - picked.size
        repeat(needed) { slot ->
            picked.add(buildLessonConceptQuestion(lesson, track, slot))
        }
        return picked.take(3)
    }

    private fun buildSubjectPool(subjectId: String): List<InteractiveQuestion> {
        val combined = LinkedHashMap<String, InteractiveQuestion>()
        AcademyContent.questionsForSubject(subjectId).forEach { q ->
            if (q.subjectId == subjectId && q.type != QuestionType.WRITTEN && q.options.isNotEmpty()) {
                combined[q.id] = q
            }
        }
        ExamBank.allQuestions.forEach { q ->
            if (q.subjectId == subjectId && q.type != QuestionType.WRITTEN && q.options.isNotEmpty()) {
                combined[q.id] = q
            }
        }
        return combined.values.toList()
    }

    private fun buildLessonConceptQuestion(
        lesson: MassiveLesson,
        track: CurriculumTrack,
        slot: Int,
    ): InteractiveQuestion {
        val otherModules = track.modules.filter { it != lesson.moduleName }
        val distractor1 = otherModules.getOrNull((lesson.number + slot) % otherModules.size.coerceAtLeast(1))
            ?: "Repaso general no relacionado"
        val distractor2 = otherModules.getOrNull((lesson.number + slot + 4) % otherModules.size.coerceAtLeast(1))
            ?: "Tema de otro módulo distinto"
        val distractor3 = otherModules.getOrNull((lesson.number + slot + 9) % otherModules.size.coerceAtLeast(1))
            ?: "Práctica fuera de contexto"

        val baseOptions = listOf(
            lesson.moduleName,
            distractor1,
            distractor2,
            distractor3,
        ).distinct().let { list ->
            if (list.size == 4) list
            else list + listOf("Ningún módulo", "Solo memorización", "Omitir la práctica").take(4 - list.size)
        }

        // Rotate correct answer deterministically based on lesson number
        val shift = (lesson.number + slot) % 4
        val rotated = (0 until 4).map { i -> baseOptions[(i + (4 - shift)) % 4] }
        val correctIndex = rotated.indexOf(lesson.moduleName).coerceAtLeast(0)

        return if (slot % 2 == 0) {
            InteractiveQuestion(
                id = "${lesson.uniqueKey}_concept_$slot",
                subjectId = track.fallbackSubjectId,
                prompt = "En esta lección #${lesson.number} de ${track.name} (${lesson.formatLabel}), ¿qué módulo estás dominando?",
                type = QuestionType.MULTIPLE_CHOICE,
                options = rotated,
                correctIndex = correctIndex,
                explanation = "La lección #${lesson.number} pertenece al módulo ${lesson.moduleNumber}: \"${lesson.moduleName}\" en ${track.name}.",
                hint = "Revisa el título y el objetivo de la lección antes de responder.",
                difficulty = lesson.difficulty,
            )
        } else {
            val diffOptions = listOf("Básico", "Intermedio", "Avanzado", "Experto", "Maestro")
                .filter { it != lesson.difficulty }
                .take(3) + lesson.difficulty
            val dShift = (lesson.number + 2) % 4
            val dRotated = (0 until 4).map { i -> diffOptions[(i + (4 - dShift)) % 4] }
            val dCorrect = dRotated.indexOf(lesson.difficulty).coerceAtLeast(0)
            InteractiveQuestion(
                id = "${lesson.uniqueKey}_level_$slot",
                subjectId = track.fallbackSubjectId,
                prompt = "¿Cuál es el nivel de dificultad de la lección #${lesson.number} de ${track.name}?",
                type = QuestionType.MULTIPLE_CHOICE,
                options = dRotated,
                correctIndex = dCorrect,
                explanation = "El rango de la lección #${lesson.number} corresponde al nivel ${lesson.difficulty}.",
                hint = "Cada bloque de 4,000 lecciones sube de nivel.",
                difficulty = lesson.difficulty,
            )
        }
    }
}
