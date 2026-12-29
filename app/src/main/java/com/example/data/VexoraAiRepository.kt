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

class VexoraAiRepository {

    private val systemPrompt = content {
        text(
            "Eres VEXORA AI, el tutor inteligente oficial de VEXORA ACADEMY. " +
                "Respondes siempre en español claro, motivador y paso a paso. " +
                "Ayudas a estudiantes con matemáticas (explicando cada paso), programación (corrigiendo errores y explicando código), " +
                "gramática, ciencias, historia (incluyendo Guatemala) e inglés. " +
                "Adapta tu explicación al nivel indicado por el estudiante. Usa respuestas bien estructuradas y breves."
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

    private val primaryQuizModel by lazy {
        createQuizModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        history: List<Content>,
        userMessage: String,
        studentLevelLabel: String,
        onPartial: (String) -> Unit,
    ): String {
        val adaptedMessage = "[Nivel del estudiante: $studentLevelLabel]\n$userMessage"
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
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
        require(jsonText.isNotBlank()) { "VEXORA AI devolvió una respuesta vacía." }
        val json = JSONObject(jsonText)
        val optionsArr = json.getJSONArray("options")
        val options = (0 until optionsArr.length()).map { optionsArr.getString(it) }
        return InteractiveQuestion(
            id = "ai_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            prompt = json.getString("prompt"),
            type = QuestionType.MULTIPLE_CHOICE,
            options = options,
            correctIndex = json.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0)),
            explanation = json.getString("explanation"),
            hint = json.optString("hint", "Analiza cada opción paso a paso."),
            difficulty = difficulty,
        )
    }
}
