package com.example.core

import android.Manifest
import android.app.Activity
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
import android.speech.tts.Voice
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private val CODE_FENCE_REGEX = Regex("```[\\s\\S]*?```")
private val URL_REGEX = Regex("https?://\\S+")
private val MARKDOWN_SYMBOLS_REGEX = Regex("[*_~>]")
private val WHITESPACE_REGEX = Regex("\\s+")

private const val PREFS_NAME = "vexora_voice_prefs"
private const val KEY_PRESET = "voice_preset"
private const val KEY_SPEED = "voice_speed"

/**
 * Selectable Spanish voice presets for the Virtual Maestro.
 * Combines real Android TTS Voice matching (when multiple Spanish voices are installed)
 * with finely tuned pitch & cadence so every preset sounds unmistakably distinct.
 */
enum class MaestroVoicePreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val personaName: String,
    val prefersFemale: Boolean?,
    val pitch: Float,
    val rateFactor: Float,
    val accentColor: Color,
    val sampleText: String,
) {
    HOMBRE(
        id = "hombre",
        label = "Hombre",
        shortLabel = "Hombre",
        personaName = "Prof. Vexor",
        prefersFemale = false,
        pitch = 0.85f,
        rateFactor = 0.98f,
        accentColor = VexoraCyan,
        sampleText = "Hola, soy el profesor Vexor. Te acompañaré en cada lección para que superes todos tus límites.",
    ),
    MUJER(
        id = "mujer",
        label = "Mujer",
        shortLabel = "Mujer",
        personaName = "Prof. Vexora",
        prefersFemale = true,
        pitch = 1.16f,
        rateFactor = 1.00f,
        accentColor = VexoraPurple,
        sampleText = "Hola, soy la profesora Vexora. Estoy siempre lista para guiarte y ayudarte a ganar mucha experiencia.",
    ),
    JOVEN(
        id = "joven",
        label = "Joven",
        shortLabel = "Joven",
        personaName = "Mentor Vex",
        prefersFemale = false,
        pitch = 1.08f,
        rateFactor = 1.12f,
        accentColor = VexoraEmerald,
        sampleText = "¡Qué onda! Soy Mentor Vex. Vamos a aprender rápido, jugar y dominar cada desafío juntos.",
    ),
    SABIO(
        id = "sabio",
        label = "Sabio",
        shortLabel = "Sabio",
        personaName = "Maestro Vex",
        prefersFemale = false,
        pitch = 0.76f,
        rateFactor = 0.88f,
        accentColor = VexoraGold,
        sampleText = "Saludos, estudiante. Soy el Maestro Vex. Con calma, práctica y sabiduría dominarás cada academia.",
    ),
    ROBOT(
        id = "robot",
        label = "Futurista",
        shortLabel = "IA",
        personaName = "Vexor-9 IA",
        prefersFemale = true,
        pitch = 1.28f,
        rateFactor = 1.05f,
        accentColor = VexoraElectricBlue,
        sampleText = "Sistema Vexor nueve en línea. Voz neuronal activada y lista para impulsar tu aprendizaje.",
    );

    companion object {
        fun fromId(id: String?): MaestroVoicePreset =
            entries.firstOrNull { it.id == id } ?: HOMBRE
    }
}

enum class MaestroSpeed(
    val id: String,
    val label: String,
    val multiplier: Float,
) {
    SLOW("slow", "0.85x", 0.85f),
    NORMAL("normal", "1.0x", 1.0f),
    FAST("fast", "1.2x", 1.2f);

    companion object {
        fun fromId(id: String?): MaestroSpeed =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

/**
 * Process-wide reactive preferences backed by SharedPreferences so switching
 * voice gender/style or speed in Settings, Lessons, or Chat updates everywhere immediately.
 */
object VexoraVoicePrefs {
    private var loaded = false
    private val _preset = MutableStateFlow(MaestroVoicePreset.HOMBRE)
    val preset: StateFlow<MaestroVoicePreset> = _preset.asStateFlow()

    private val _speed = MutableStateFlow(MaestroSpeed.NORMAL)
    val speed: StateFlow<MaestroSpeed> = _speed.asStateFlow()

    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _preset.value = MaestroVoicePreset.fromId(prefs.getString(KEY_PRESET, null))
        _speed.value = MaestroSpeed.fromId(prefs.getString(KEY_SPEED, null))
    }

    fun setPreset(context: Context, value: MaestroVoicePreset) {
        _preset.value = value
        loaded = true
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PRESET, value.id)
            .apply()
    }

    fun setSpeed(context: Context, value: MaestroSpeed) {
        _speed.value = value
        loaded = true
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SPEED, value.id)
            .apply()
    }
}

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

private val FEMALE_HINTS = listOf(
    "female", "mujer", "femen", "woman",
    "sfb", "sfa", "eef", "ena", "esd", "isd", "lucia", "helena", "sabina", "paulina", "monica",
)
private val MALE_HINTS = listOf(
    "male", "hombre", "mascul", "man",
    "sfd", "sfc", "eed", "eee", "enc", "jorge", "diego", "pablo", "raul", "miguel", "carlos",
)

private fun applyVoiceProfile(
    engine: TextToSpeech,
    preset: MaestroVoicePreset,
    speed: MaestroSpeed,
): Pair<Boolean, Int> {
    val preferredLocales = listOf(
        Locale.forLanguageTag("es-GT"),
        Locale.forLanguageTag("es-MX"),
        Locale.forLanguageTag("es-US"),
        Locale.forLanguageTag("es-ES"),
        Locale.forLanguageTag("es"),
    )
    var langOk = false
    for (loc in preferredLocales) {
        val res = engine.setLanguage(loc)
        if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
            langOk = true
            break
        }
    }

    var spanishCount = 0
    try {
        val allVoices = engine.voices.orEmpty()
        val spanishVoices = allVoices
            .filter { v -> v.locale.language.equals("es", ignoreCase = true) && !v.isNetworkConnectionRequired }
            .sortedBy { it.name }
            .ifEmpty { allVoices.filter { v -> v.locale.language.equals("es", ignoreCase = true) }.sortedBy { it.name } }
        spanishCount = spanishVoices.size

        if (spanishVoices.isNotEmpty()) {
            val wantFemale = preset.prefersFemale
            val chosen: Voice = when {
                wantFemale == true -> {
                    spanishVoices.firstOrNull { v ->
                        val n = v.name.lowercase(Locale.ROOT)
                        FEMALE_HINTS.any { n.contains(it) } && !n.contains("male")
                    } ?: spanishVoices.firstOrNull { v ->
                        val n = v.name.lowercase(Locale.ROOT)
                        FEMALE_HINTS.any { n.contains(it) }
                    } ?: spanishVoices.last()
                }
                wantFemale == false -> {
                    spanishVoices.firstOrNull { v ->
                        val n = v.name.lowercase(Locale.ROOT)
                        MALE_HINTS.any { n.contains(it) }
                    } ?: spanishVoices.first()
                }
                else -> spanishVoices.first()
            }
            engine.voice = chosen
            langOk = true
        }
    } catch (_: Exception) {
    }

    val safeRate = (preset.rateFactor * speed.multiplier).coerceIn(0.65f, 1.55f)
    engine.setPitch(preset.pitch.coerceIn(0.6f, 1.5f))
    engine.setSpeechRate(safeRate)
    return langOk to spanishCount
}

class VexoraSpeakerState(
    val isReady: Boolean,
    val speakingId: String?,
    val preset: MaestroVoicePreset,
    val speed: MaestroSpeed,
    val spanishVoicesCount: Int,
    private val speakAction: (id: String, raw: String) -> Unit,
    private val stopAction: () -> Unit,
    private val setPresetAction: (preset: MaestroVoicePreset, preview: Boolean) -> Unit,
    private val setSpeedAction: (speed: MaestroSpeed, preview: Boolean) -> Unit,
) {
    val isSpeaking: Boolean get() = speakingId != null
    val personaName: String get() = preset.personaName

    fun speak(utteranceId: String, rawText: String) = speakAction(utteranceId, rawText)
    fun stop() = stopAction()
    fun selectPreset(newPreset: MaestroVoicePreset, preview: Boolean = true) = setPresetAction(newPreset, preview)
    fun selectSpeed(newSpeed: MaestroSpeed, preview: Boolean = false) = setSpeedAction(newSpeed, preview)
}

/**
 * Thread-safe on-device Spanish TextToSpeech controller with selectable
 * Hombre / Mujer / Joven / Sabio / Futurista voices and speed control.
 */
@Composable
fun rememberVexoraSpeaker(): VexoraSpeakerState {
    val context = LocalContext.current
    LaunchedEffect(context) { VexoraVoicePrefs.ensureLoaded(context) }
    val preset by VexoraVoicePrefs.preset.collectAsStateWithLifecycle()
    val speed by VexoraVoicePrefs.speed.collectAsStateWithLifecycle()

    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var ttsReady by remember { mutableStateOf(false) }
    var spanishVoicesCount by remember { mutableIntStateOf(0) }
    var speakingId by remember { mutableStateOf<String?>(null) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    var pendingUtterance by remember { mutableStateOf<Pair<String, String>?>(null) }

    DisposableEffect(context) {
        var disposed = false
        var engine: TextToSpeech? = null
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status != TextToSpeech.SUCCESS) return@TextToSpeech
                mainHandler.post {
                    if (disposed) return@post
                    val activeEngine = engine ?: return@post
                    val (selected, count) = applyVoiceProfile(
                        activeEngine,
                        VexoraVoicePrefs.preset.value,
                        VexoraVoicePrefs.speed.value,
                    )
                    activeEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post {
                                if (!disposed) speakingId = utteranceId
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (!disposed && speakingId == utteranceId) speakingId = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                if (!disposed && speakingId == utteranceId) speakingId = null
                            }
                        }
                    })
                    ttsReady = selected
                    spanishVoicesCount = count
                    val queued = pendingUtterance
                    if (selected && queued != null) {
                        pendingUtterance = null
                        val clean = sanitizeTextForSpeech(queued.second)
                        if (clean.isNotBlank()) {
                            activeEngine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, queued.first)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
        ttsInstance = engine
        onDispose {
            disposed = true
            pendingUtterance = null
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) {
            }
            ttsInstance = null
        }
    }

    // Re-apply voice profile whenever user picks a different voice or speed from ANY screen
    LaunchedEffect(ttsInstance, ttsReady, preset, speed) {
        val engine = ttsInstance
        if (engine != null && ttsReady) {
            val (_, count) = applyVoiceProfile(engine, preset, speed)
            spanishVoicesCount = count
        }
    }

    return remember(ttsReady, speakingId, ttsInstance, preset, speed, spanishVoicesCount) {
        VexoraSpeakerState(
            isReady = ttsReady,
            speakingId = speakingId,
            preset = preset,
            speed = speed,
            spanishVoicesCount = spanishVoicesCount,
            speakAction = { id, raw ->
                val clean = sanitizeTextForSpeech(raw)
                if (clean.isBlank()) return@VexoraSpeakerState
                val engine = ttsInstance
                if (engine == null || !ttsReady) {
                    pendingUtterance = id to clean
                    return@VexoraSpeakerState
                }
                if (speakingId == id) {
                    engine.stop()
                    speakingId = null
                } else {
                    applyVoiceProfile(engine, preset, speed)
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
            setPresetAction = { newPreset, preview ->
                VexoraVoicePrefs.setPreset(context, newPreset)
                val engine = ttsInstance
                if (engine != null && ttsReady) {
                    applyVoiceProfile(engine, newPreset, VexoraVoicePrefs.speed.value)
                    if (preview) {
                        engine.speak(
                            sanitizeTextForSpeech(newPreset.sampleText),
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "preview_${newPreset.id}",
                        )
                    }
                } else if (preview) {
                    pendingUtterance = "preview_${newPreset.id}" to newPreset.sampleText
                }
            },
            setSpeedAction = { newSpeed, preview ->
                VexoraVoicePrefs.setSpeed(context, newSpeed)
                val engine = ttsInstance
                val curPreset = VexoraVoicePrefs.preset.value
                if (engine != null && ttsReady) {
                    applyVoiceProfile(engine, curPreset, newSpeed)
                    if (preview) {
                        engine.speak(
                            "Velocidad ${newSpeed.label} activada.",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "speed_${newSpeed.id}",
                        )
                    }
                }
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
    val recognizerServiceAvailable = remember(context) {
        try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (_: Exception) {
            false
        }
    }
    val intentAvailable = remember(context) {
        try {
            val probe = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            probe.resolveActivity(context.packageManager) != null
        } catch (_: Exception) {
            false
        }
    }
    val available = recognizerServiceAvailable || intentAvailable
    var hasPermission by remember(context) { mutableStateOf(hasRecordAudioPermission(context)) }
    var isListening by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var recognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    fun buildSpeechIntent(): Intent {
        val deviceLang = Locale.getDefault().language
        val langTag = if (deviceLang.equals("es", ignoreCase = true)) {
            Locale.getDefault().toLanguageTag()
        } else {
            "es-ES"
        }
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con el Maestro Virtual")
        }
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        isListening = false
        if (result.resultCode == Activity.RESULT_OK) {
            val text = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (text.isNotBlank()) {
                statusMessage = null
                currentOnResult(text)
            } else {
                statusMessage = "No se entendió lo que dijiste. Intenta de nuevo."
            }
        } else {
            statusMessage = null
        }
    }

    fun launchSystemVoiceDialog(): Boolean {
        return try {
            statusMessage = "Abriendo micrófono del sistema..."
            systemVoiceLauncher.launch(buildSpeechIntent())
            true
        } catch (_: Exception) {
            isListening = false
            statusMessage = "Este dispositivo no tiene servicio de dictado por voz activo."
            false
        }
    }

    fun resetRecognizer() {
        try {
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }

    fun startRecognitionInternal() {
        if (!available) {
            statusMessage = "El dictado por voz no está disponible en este dispositivo. Puedes escribir tu pregunta."
            return
        }
        // If inline SpeechRecognizer service is missing, go straight to the system dialog
        if (!recognizerServiceAvailable) {
            launchSystemVoiceDialog()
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
                        val fatalNeedsFallback = error == SpeechRecognizer.ERROR_CLIENT ||
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == SpeechRecognizer.ERROR_SERVER ||
                            error == SpeechRecognizer.ERROR_AUDIO ||
                            error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                            error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE
                        if (fatalNeedsFallback) {
                            resetRecognizer()
                            if (intentAvailable && launchSystemVoiceDialog()) {
                                return
                            }
                        }
                        statusMessage = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH,
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No se escuchó voz. Habla más cerca del micrófono."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permiso de micrófono necesario para hablar."
                            SpeechRecognizer.ERROR_NETWORK,
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Sin conexión para reconocer voz. Verifica tu Internet."
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Micrófono ocupado. Espera un segundo e intenta de nuevo."
                            SpeechRecognizer.ERROR_AUDIO -> "Error de audio del micrófono. Revisa que no esté en uso."
                            SpeechRecognizer.ERROR_SERVER -> "El servicio de voz tardó en responder. Intenta de nuevo."
                            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "Idioma español de voz no descargado. Escribe o activa el paquete de voz en Android."
                            else -> "No se pudo capturar la voz (código $error). Intenta de nuevo o escribe."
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
            sr.startListening(buildSpeechIntent())
        } catch (_: Exception) {
            isListening = false
            resetRecognizer()
            if (!launchSystemVoiceDialog()) {
                statusMessage = "No se pudo iniciar el micrófono. Puedes escribir tu mensaje."
            }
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
            resetRecognizer()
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
