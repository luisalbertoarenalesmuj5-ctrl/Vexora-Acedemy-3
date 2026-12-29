package com.example.core

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Locale

private val CODE_FENCE_REGEX = Regex("```[\\s\\S]*?```")
private val URL_REGEX = Regex("https?://\\S+")
private val MARKDOWN_SYMBOLS_REGEX = Regex("[*_~>]")
private val WHITESPACE_REGEX = Regex("\\s+")

/**
 * Strips markdown formatting, code fences, and URLs so Spanish TTS reads naturally.
 */
fun sanitizeTextForSpeech(raw: String): String =
    raw
        .replace(CODE_FENCE_REGEX, " Ejemplo de código en pantalla. ")
        .replace(URL_REGEX, " enlace ")
        .replace("**", "")
        .replace("`", "")
        .replace("#", "")
        .replace("•", ". ")
        .replace(MARKDOWN_SYMBOLS_REGEX, " ")
        .replace(WHITESPACE_REGEX, " ")
        .trim()

fun hasRecordAudioPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

class VexoraSpeakerState(
    val isReady: Boolean,
    val speakingId: String?,
    private val speakAction: (id: String, raw: String) -> Unit,
    private val stopAction: () -> Unit,
) {
    val isSpeaking: Boolean get() = speakingId != null

    fun speak(utteranceId: String, rawText: String) = speakAction(utteranceId, rawText)
    fun stop() = stopAction()
}

/**
 * Thread-safe on-device Spanish TextToSpeech controller for Compose.
 * Automatically picks the best available Spanish voice and dispatches callbacks on the main thread.
 */
@Composable
fun rememberVexoraSpeaker(): VexoraSpeakerState {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var ttsReady by remember { mutableStateOf(false) }
    var speakingId by remember { mutableStateOf<String?>(null) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    var pendingUtterance by remember { mutableStateOf<Pair<String, String>?>(null) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val locales = listOf(
                        Locale.forLanguageTag("es-GT"),
                        Locale.forLanguageTag("es-MX"),
                        Locale.forLanguageTag("es-US"),
                        Locale.forLanguageTag("es-ES"),
                        Locale.forLanguageTag("es"),
                    )
                    var selected = false
                    for (loc in locales) {
                        val res = engine?.setLanguage(loc)
                        if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                            selected = true
                            break
                        }
                    }
                    engine?.setSpeechRate(1.0f)
                    engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post { speakingId = utteranceId }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (speakingId == utteranceId) speakingId = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                if (speakingId == utteranceId) speakingId = null
                            }
                        }
                    })
                    mainHandler.post {
                        ttsReady = selected
                        val queued = pendingUtterance
                        if (selected && queued != null) {
                            pendingUtterance = null
                            val clean = sanitizeTextForSpeech(queued.second)
                            if (clean.isNotBlank()) {
                                engine?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, queued.first)
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
        ttsInstance = engine
        onDispose {
            pendingUtterance = null
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) {
            }
            ttsInstance = null
        }
    }

    return remember(ttsReady, speakingId, ttsInstance) {
        VexoraSpeakerState(
            isReady = ttsReady,
            speakingId = speakingId,
            speakAction = { id, raw ->
                val clean = sanitizeTextForSpeech(raw)
                if (clean.isBlank()) return@VexoraSpeakerState
                val engine = ttsInstance
                if (engine == null || !ttsReady) {
                    // Queue so the Virtual Maestro speaks as soon as TTS initializes
                    pendingUtterance = id to clean
                    return@VexoraSpeakerState
                }
                if (speakingId == id) {
                    engine.stop()
                    speakingId = null
                } else {
                    engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, id)
                }
            },
            stopAction = {
                pendingUtterance = null
                try {
                    ttsInstance?.stop()
                } catch (_: Exception) {
                }
                speakingId = null
            },
        )
    }
}

class VexoraVoiceInputState(
    val hasPermission: Boolean,
    val isListening: Boolean,
    val statusMessage: String?,
    val isAvailable: Boolean,
    private val toggleAction: () -> Unit,
    private val requestPermissionAction: () -> Unit,
    private val clearStatusAction: () -> Unit,
) {
    fun toggleListening() = toggleAction()
    fun requestPermission() = requestPermissionAction()
    fun clearStatus() = clearStatusAction()
}

/**
 * Reusable Android voice input (RECORD_AUDIO + SpeechRecognizer) helper for Compose.
 * Automatically requests runtime permission before accessing the microphone and handles
 * granted/denied states gracefully.
 */
@Composable
fun rememberVexoraVoiceInput(
    onResult: (String) -> Unit,
): VexoraVoiceInputState {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    val available = remember(context) {
        try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (_: Exception) {
            false
        }
    }
    var hasPermission by remember(context) { mutableStateOf(hasRecordAudioPermission(context)) }
    var isListening by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var recognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    fun startRecognitionInternal() {
        if (!available) {
            statusMessage = "El reconocimiento de voz no está disponible en este dispositivo."
            return
        }
        try {
            val sr = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also { created ->
                created.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        statusMessage = "Escuchando tu voz..."
                    }

                    override fun onBeginningOfSpeech() {
                        isListening = true
                    }

                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() {
                        isListening = false
                    }

                    override fun onError(error: Int) {
                        isListening = false
                        statusMessage = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH,
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No se escuchó voz. Toca el micrófono e intenta de nuevo."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permiso de micrófono necesario para hablar."
                            SpeechRecognizer.ERROR_NETWORK,
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Sin conexión para reconocer voz."
                            else -> "No se pudo capturar la voz. Intenta nuevamente."
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        statusMessage = null
                        val text = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                            .orEmpty()
                        if (text.isNotBlank()) {
                            currentOnResult(text)
                        } else {
                            statusMessage = "No se entendió lo que dijiste."
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) = Unit
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
                recognizer = created
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-GT")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con el Prof. Vexor")
            }
            sr.startListening(intent)
        } catch (_: Exception) {
            isListening = false
            statusMessage = "No se pudo iniciar el micrófono."
        }
    }

    var startAfterGrant by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (granted) {
            statusMessage = "Permiso de voz permitido."
            if (startAfterGrant) {
                startAfterGrant = false
                startRecognitionInternal()
            }
        } else {
            startAfterGrant = false
            statusMessage = "Permiso de micrófono denegado. Actívalo en Ajustes de Android para hablar."
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                recognizer?.stopListening()
                recognizer?.destroy()
            } catch (_: Exception) {
            }
            recognizer = null
        }
    }

    return remember(hasPermission, isListening, statusMessage, available) {
        VexoraVoiceInputState(
            hasPermission = hasPermission,
            isListening = isListening,
            statusMessage = statusMessage,
            isAvailable = available,
            toggleAction = {
                if (isListening) {
                    try {
                        recognizer?.stopListening()
                    } catch (_: Exception) {
                    }
                    isListening = false
                    statusMessage = null
                } else if (hasRecordAudioPermission(context)) {
                    hasPermission = true
                    startRecognitionInternal()
                } else {
                    startAfterGrant = true
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            requestPermissionAction = {
                if (hasRecordAudioPermission(context)) {
                    hasPermission = true
                    statusMessage = "Permiso de voz ya está permitido."
                } else {
                    startAfterGrant = false
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            clearStatusAction = { statusMessage = null },
        )
    }
}
