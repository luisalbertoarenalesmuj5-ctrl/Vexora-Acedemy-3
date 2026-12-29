package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.VexoraAiRepository
import com.example.model.AiChatMessage
import com.example.model.InteractiveQuestion
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "VexoraAiVM"

sealed interface AiQuizState {
    data object Idle : AiQuizState
    data object Loading : AiQuizState
    data class Ready(val question: InteractiveQuestion) : AiQuizState
    data class Error(val message: String) : AiQuizState
}

class VexoraAiViewModel(
    private val aiRepository: VexoraAiRepository = VexoraAiRepository(),
) : ViewModel() {

    private val conversationHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome",
                fromUser = false,
                text = "¡Hola! Soy **VEXORA AI**, tu tutor inteligente. Pídeme explicaciones paso a paso de matemáticas, ayuda para corregir código, ejercicios de gramática o retos personalizados.",
            )
        )
    )
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _selectedLevel = MutableStateFlow("Básico")
    val selectedLevel: StateFlow<String> = _selectedLevel.asStateFlow()

    private val _quizState = MutableStateFlow<AiQuizState>(AiQuizState.Idle)
    val quizState: StateFlow<AiQuizState> = _quizState.asStateFlow()

    fun setDifficulty(level: String) {
        _selectedLevel.value = level
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearQuiz() {
        _quizState.value = AiQuizState.Idle
    }

    fun sendMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isBlank() || _isStreaming.value) return

        val userMsgId = UUID.randomUUID().toString()
        val aiMsgId = UUID.randomUUID().toString()
        _errorMessage.value = null
        _isStreaming.value = true
        _messages.value = _messages.value +
            AiChatMessage(userMsgId, fromUser = true, text = text) +
            AiChatMessage(aiMsgId, fromUser = false, text = "")

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamTutorReply(
                    history = conversationHistory.toList(),
                    userMessage = text,
                    studentLevelLabel = _selectedLevel.value,
                    onPartial = { partial ->
                        _messages.value = _messages.value.map { msg ->
                            if (msg.id == aiMsgId) msg.copy(text = partial) else msg
                        }
                    },
                )
                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(text) })
                    conversationHistory.add(content("model") { text(reply) })
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == aiMsgId) msg.copy(text = reply) else msg
                    }
                } else {
                    _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                    _errorMessage.value = "VEXORA AI devolvió una respuesta vacía. Intenta nuevamente."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI tutor timed out", e)
                _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                _errorMessage.value = "La respuesta tardó demasiado. Intenta con una pregunta más corta."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor failed", e)
                _messages.value = _messages.value.filterNot { it.id == aiMsgId }
                _errorMessage.value = e.localizedMessage ?: "No se pudo conectar con VEXORA AI."
            } finally {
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
                _quizState.value = AiQuizState.Error(e.localizedMessage ?: "No se pudo generar el ejercicio.")
            }
        }
    }
}
