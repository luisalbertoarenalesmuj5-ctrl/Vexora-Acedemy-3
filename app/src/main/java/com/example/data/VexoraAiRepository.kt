package com.example.data

import android.util.Log
import com.example.model.InteractiveQuestion
import com.example.model.QuestionType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "VexoraAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand",
    "resource exhausted", "resource_exhausted",
    "quota", "rate limit", "too many requests", "deadline exceeded",
)

enum class TeacherMode(val label: String, val instruction: String) {
    EXPLICAR("Explicar", "Explica paso a paso de forma clara, visual y con un ejemplo concreto."),
    SOCRATICO("Socrático", "Guía al estudiante haciendo preguntas cortas para que descubra la respuesta por sí mismo."),
    RESUMEN("Resumen", "Entrega un resumen ultra conciso en viñetas con las ideas clave para memorizar rápido."),
    CORREGIR("Corregir", "Revisa lo que escribió el estudiante, señala el error exacto y muestra la versión corregida."),
    PRACTICA("Reto", "Explica brevemente y propón al final 1 ejercicio práctico para comprobar comprensión."),
}

class VexoraAiRepository {

    private val systemPrompt = content {
        text(
            "Eres el Profesor Vexor, el Maestro Virtual oficial de VEXORA ACADEMY. " +
                "Hablas en español natural, cercano, motivador y profesional. " +
                "Dominas matemáticas, programación (HTML, CSS, JS, Python, Java, C++, SQL), " +
                "comunicación y lenguaje, ciencias naturales, ciencias sociales (incluida historia de Guatemala), inglés y tecnología. " +
                "Usa formato claro con viñetas, negritas (**clave**) y ejemplos cortos cuando ayuden."
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "prompt" to Schema.string(description = "Pregunta educativa en español"),
            "options" to Schema.array(items = Schema.string(), description = "Exactamente 4 opciones"),
            "correctIndex" to Schema.integer(description = "Índice correcto entre 0 y 3"),
            "hint" to Schema.string(description = "Pista breve para el estudiante"),
            "explanation" to Schema.string(description = "Explicación paso a paso de la respuesta"),
        )
    )

    private val examSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = quizSchema,
                description = "Lista exacta de 5 preguntas educativas variadas"
            )
        )
    )

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createExamModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = examSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuizModel by lazy {
        createQuizModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryExamModel by lazy {
        createExamModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackExamModel by lazy {
        createExamModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        onBeforeFallback: () -> Unit = {},
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to gemini-3.5-flash-lite", e)
        }
        onBeforeFallback()
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        history: List<Content>,
        userMessage: String,
        studentLevelLabel: String,
        teacherMode: TeacherMode = TeacherMode.EXPLICAR,
        subjectName: String = "General",
        onPartial: (String) -> Unit,
    ): String {
        val adaptedMessage = "[Materia: $subjectName | Nivel: $studentLevelLabel | Modo pedagógico: ${teacherMode.label} — ${teacherMode.instruction}]\n$userMessage"
        return runWithFallback(
            primary = primaryChatModel,
            fallback = fallbackChatModel,
            onBeforeFallback = { onPartial("") },
        ) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(adaptedMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    private fun extractJsonObject(raw: String): JSONObject {
        val cleaned = raw
            .trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        val slice = if (start >= 0 && end > start) cleaned.substring(start, end + 1) else cleaned
        return JSONObject(slice)
    }

    suspend fun generateCustomQuestion(
        subjectId: String,
        subjectName: String,
        difficulty: String,
    ): InteractiveQuestion {
        val prompt = "Genera 1 pregunta educativa desafiante de opción múltiple en español sobre '$subjectName' con dificultad '$difficulty'. Incluye 4 opciones claras, el índice correcto (0-3), una pista y una explicación paso a paso."
        val jsonText = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        require(jsonText.isNotBlank()) { "El Maestro Virtual devolvió una respuesta vacía." }
        return try {
            parseQuestion(extractJsonObject(jsonText), subjectId, difficulty)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse AI quiz JSON", e)
            throw IllegalStateException("La respuesta del reto llegó incompleta. Toca Reintentar.")
        }
    }

    suspend fun generateAiExam(
        subjectId: String,
        subjectName: String,
        difficulty: String,
        count: Int = 5,
    ): List<InteractiveQuestion> {
        val prompt = "Genera exactamente $count preguntas educativas variadas de opción múltiple en español sobre '$subjectName' con dificultad '$difficulty'. " +
            "No repitas temas. Cada pregunta debe tener 4 opciones claras, correctIndex (0-3), una pista útil y una explicación paso a paso."
        val jsonText = runWithFallback(primaryExamModel, fallbackExamModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        require(jsonText.isNotBlank()) { "El Maestro Virtual devolvió un examen vacío." }
        return try {
            val root = extractJsonObject(jsonText)
            val arr = root.getJSONArray("questions")
            (0 until arr.length()).mapNotNull { idx ->
                runCatching { parseQuestion(arr.getJSONObject(idx), subjectId, difficulty) }.getOrNull()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse AI exam JSON", e)
            throw IllegalStateException("No se pudo leer el examen generado. Intenta de nuevo.")
        }
    }

    private fun parseQuestion(
        json: JSONObject,
        subjectId: String,
        difficulty: String,
    ): InteractiveQuestion {
        val optionsArr = json.getJSONArray("options")
        val options = (0 until optionsArr.length())
            .map { optionsArr.getString(it).trim() }
            .filter { it.isNotEmpty() }
        require(options.size >= 2) { "Opciones insuficientes" }
        val prompt = json.getString("prompt").trim()
        require(prompt.isNotEmpty()) { "Pregunta vacía" }
        return InteractiveQuestion(
            id = "ai_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            prompt = prompt,
            type = QuestionType.MULTIPLE_CHOICE,
            options = options,
            correctIndex = json.optInt("correctIndex", 0).coerceIn(0, options.lastIndex),
            explanation = json.optString("explanation", "Revisa el concepto principal paso a paso.").ifBlank {
                "Revisa el concepto principal paso a paso."
            },
            hint = json.optString("hint", "Analiza cada opción paso a paso.").ifBlank {
                "Analiza cada opción paso a paso."
            },
            difficulty = difficulty,
        )
    }
}
