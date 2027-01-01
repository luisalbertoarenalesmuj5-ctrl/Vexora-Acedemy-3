package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyContent
import com.example.data.TeacherMode
import com.example.data.VexoraAiRepository
import com.example.model.AiChatMessage
import com.example.model.InteractiveQuestion
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.UnknownHostException
import java.util.UUID

private const val TAG = "VexoraAiVM"
private const val MAX_HISTORY_ENTRIES = 12

sealed interface AiQuizState {
    data object Idle : AiQuizState
    data object Loading : AiQuizState
    data class Ready(val question: InteractiveQuestion) : AiQuizState
    data class Error(val message: String) : AiQuizState
}

sealed interface AiExamState {
    data object Idle : AiExamState
    data object Loading : AiExamState
    data class Ready(val subjectId: String, val questions: List<InteractiveQuestion>) : AiExamState
    data class Error(val message: String) : AiExamState
}

class VexoraAiViewModel(
    private val aiRepository: VexoraAiRepository = VexoraAiRepository(),
) : ViewModel() {

    private val conversationHistory = mutableListOf<Content>()
    private var streamJob: Job? = null
    private var activeAiMsgId: String? = null
    private var lastFailedPrompt: String? = null

    private fun welcomeMessage() = AiChatMessage(
        id = "welcome_${UUID.randomUUID().toString().take(6)}",
        fromUser = false,
        text = "¡Hola! Soy el **Profesor Vexor**, tu Maestro Virtual en VEXORA ACADEMY.\n\nElige una **academia**, un **modo pedagógico** (`Explicar`, `Socrático`, `Resumen`, `Corregir` o `Reto`) y pregúntame lo que necesites. ¡También puedo leer mis respuestas en voz alta o crear un examen de 5 preguntas para ti!",
    )

    private val _messages = MutableStateFlow(listOf(welcomeMessage()))
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _canRetryLast = MutableStateFlow(false)
    val canRetryLast: StateFlow<Boolean> = _canRetryLast.asStateFlow()

    private val _selectedLevel = MutableStateFlow("Básico")
    val selectedLevel: StateFlow<String> = _selectedLevel.asStateFlow()

    private val _teacherMode = MutableStateFlow(TeacherMode.EXPLICAR)
    val teacherMode: StateFlow<TeacherMode> = _teacherMode.asStateFlow()

    private val _selectedSubjectId = MutableStateFlow(AcademyContent.subjects.first().id)
    val selectedSubjectId: StateFlow<String> = _selectedSubjectId.asStateFlow()

    private val _quizState = MutableStateFlow<AiQuizState>(AiQuizState.Idle)
    val quizState: StateFlow<AiQuizState> = _quizState.asStateFlow()

    private val _aiExamState = MutableStateFlow<AiExamState>(AiExamState.Idle)
    val aiExamState: StateFlow<AiExamState> = _aiExamState.asStateFlow()

    fun setDifficulty(level: String) {
        _selectedLevel.value = level
    }

    fun setTeacherMode(mode: TeacherMode) {
        _teacherMode.value = mode
    }

    fun setSubject(subjectId: String) {
        _selectedSubjectId.value = subjectId
    }

    fun clearError() {
        _errorMessage.value = null
        _canRetryLast.value = false
    }

    fun clearQuiz() {
        _quizState.value = AiQuizState.Idle
    }

    fun clearAiExam() {
        _aiExamState.value = AiExamState.Idle
    }

    fun cancelStreaming() {
        streamJob?.cancel()
        streamJob = null
        val targetId = activeAiMsgId
        activeAiMsgId = null
        if (targetId != null) {
            _messages.value = _messages.value.filterNot { it.id == targetId && it.text.isBlank() }
        }
        _isStreaming.value = false
    }

    fun retryLastMessage() {
        val retryText = lastFailedPrompt ?: return
        if (_isStreaming.value) return
        _errorMessage.value = null
        _canRetryLast.value = false
        sendMessage(retryText, appendUserBubble = false)
    }

    fun resetChat() {
        cancelStreaming()
        conversationHistory.clear()
        lastFailedPrompt = null
        _errorMessage.value = null
        _canRetryLast.value = false
        _quizState.value = AiQuizState.Idle
        _aiExamState.value = AiExamState.Idle
        _messages.value = listOf(welcomeMessage())
    }

    private fun formatFriendlyError(e: Exception): String {
        if (e is UnknownHostException) {
            return "Sin conexión a Internet. Verifica tu WiFi o datos móviles e intenta de nuevo."
        }
        val raw = e.message.orEmpty().lowercase()
        return when {
            "app check" in raw || "403" in raw || "permission_denied" in raw ->
                "Error de verificación de seguridad (App Check / HTTP 403). Verifica tu conexión o la configuración del servidor Firebase."
            "429" in raw || "quota" in raw || "resource_exhausted" in raw ->
                "Se alcanzó temporalmente el límite de consultas IA. Espera unos segundos y reintenta."
            "unable to resolve host" in raw || "failed to connect" in raw || "network" in raw ->
                "No hay conexión con el servidor IA. Revisa tu red e intenta nuevamente."
            "503" in raw || "unavailable" in raw || "overloaded" in raw ->
                "El servidor IA está saturado en este momento. Reintenta en unos segundos."
            else -> e.localizedMessage?.take(180) ?: "No se pudo conectar con el Maestro Virtual."
        }
    }

    private fun trimHistoryIfNeeded() {
        while (conversationHistory.size > MAX_HISTORY_ENTRIES) {
            conversationHistory.removeAt(0)
            if (conversationHistory.isNotEmpty() && conversationHistory.first().role != "user") {
                conversationHistory.removeAt(0)
            }
        }
    }

    fun sendMessage(rawText: String, overrideSubjectName: String? = null, appendUserBubble: Boolean = true) {
        val text = rawText.trim()
        if (text.isBlank() || _isStreaming.value) return

        val subjectName = overrideSubjectName ?: AcademyContent.subjectById(_selectedSubjectId.value).name
        val mode = _teacherMode.value
        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()
        activeAiMsgId = aiMsgId
        _errorMessage.value = null
        _canRetryLast.value = false
        _isStreaming.value = true
        _messages.value = if (appendUserBubble) {
            _messages.value +
                AiChatMessage(userMsgId, fromUser = true, text = text) +
                AiChatMessage(aiMsgId, fromUser = false, text = "")
        } else {
            _messages.value + AiChatMessage(aiMsgId, fromUser = false, text = "")
        }

        streamJob = viewModelScope.launch {
            try {
                val reply = aiRepository.streamTutorReply(
                    history = conversationHistory.toList(),
                    userMessage = text,
                    studentLevelLabel = _selectedLevel.value,
                    teacherMode = mode,
                    subjectName = subjectName,
                    onPartial = { partial ->
                        _messages.value = _messages.value.map { msg ->
                            if (msg.id == aiMsgId) msg.copy(text = partial) else msg
                        }
                    },
                )
                if (reply.isNotBlank()) {
                    lastFailedPrompt = null
                    conversationHistory.add(content("user") { text(text) })
                    conversationHistory.add(content("model") { text(reply) })
                    trimHistoryIfNeeded()
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == aiMsgId) msg.copy(text = reply) else msg
                    }
                } else {
                    lastFailedPrompt = text
                    _canRetryLast.value = true
                    _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                    _errorMessage.value = "El Maestro Virtual devolvió una respuesta vacía. Intenta nuevamente."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI tutor timed out", e)
                lastFailedPrompt = text
                _canRetryLast.value = true
                _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                _errorMessage.value = "La respuesta tardó demasiado. Toca Reintentar o haz una pregunta más corta."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor failed", e)
                lastFailedPrompt = text
                _canRetryLast.value = true
                _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                _errorMessage.value = formatFriendlyError(e)
            } finally {
                if (activeAiMsgId == aiMsgId) activeAiMsgId = null
                _isStreaming.value = false
            }
        }
    }

    fun generateCustomExercise(subjectId: String, subjectName: String) {
        if (_quizState.value is AiQuizState.Loading) return
        _quizState.value = AiQuizState.Loading
        viewModelScope.launch {
            try {
                val q = aiRepository.generateCustomQuestion(subjectId, subjectName, _selectedLevel.value)
                _quizState.value = AiQuizState.Ready(q)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Custom quiz timed out", e)
                _quizState.value = AiQuizState.Error("Tiempo agotado al crear el ejercicio. Intenta de nuevo.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Custom quiz generation failed", e)
                _quizState.value = AiQuizState.Error(formatFriendlyError(e))
            }
        }
    }

    fun generateAiExam(subjectId: String, subjectName: String, difficulty: String = _selectedLevel.value) {
        if (_aiExamState.value is AiExamState.Loading) return
        _aiExamState.value = AiExamState.Loading
        viewModelScope.launch {
            try {
                val list = aiRepository.generateAiExam(subjectId, subjectName, difficulty, count = 5)
                if (list.isEmpty()) {
                    _aiExamState.value = AiExamState.Error("No se pudieron generar preguntas. Intenta de nuevo.")
                } else {
                    _aiExamState.value = AiExamState.Ready(subjectId, list)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI exam timed out", e)
                _aiExamState.value = AiExamState.Error("Tiempo agotado al generar el examen IA. Intenta nuevamente.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI exam generation failed", e)
                _aiExamState.value = AiExamState.Error(formatFriendlyError(e))
            }
        }
    }
}
