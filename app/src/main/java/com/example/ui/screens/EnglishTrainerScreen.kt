package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid
import java.util.Locale

private data class VocabEntry(
    val id: String,
    val category: String,
    val english: String,
    val spanish: String,
    val phonetic: String,
    val exampleEn: String,
)

private val VOCAB_BANK = listOf(
    // Saludos y Conversación
    VocabEntry("v1", "Saludos", "Good morning!", "¡Buenos días!", "gud mor-ning", "Good morning! Ready to learn today?"),
    VocabEntry("v2", "Saludos", "How is it going?", "¿Cómo te va?", "jau is it gou-ing", "Hi Alex, how is it going?"),
    VocabEntry("v3", "Saludos", "Nice to meet you", "Mucho gusto en conocerte", "nais tu mit iu", "Hello, nice to meet you!"),
    VocabEntry("v4", "Saludos", "Keep going!", "¡Sigue adelante!", "kip gou-ing", "You got this, keep going!"),
    // Tecnología
    VocabEntry("v5", "Tecnología", "Software developer", "Desarrollador de software", "soft-uer di-ve-lo-per", "I want to be a software developer."),
    VocabEntry("v6", "Tecnología", "Database", "Base de datos", "dei-ta-beis", "The database stores user progress."),
    VocabEntry("v7", "Tecnología", "Password", "Contraseña", "pas-uerd", "Use a strong and unique password."),
    VocabEntry("v8", "Tecnología", "Cloud storage", "Almacenamiento en la nube", "claud sto-rich", "Cloud storage backs up your files."),
    // Escuela y Estudio
    VocabEntry("v9", "Escuela", "Challenge", "Desafío", "cha-lench", "Every challenge makes you smarter."),
    VocabEntry("v10", "Escuela", "Knowledge", "Conocimiento", "no-lich", "Knowledge is your greatest superpower."),
    VocabEntry("v11", "Escuela", "Homework", "Tarea escolar", "joum-uerk", "I finished my math homework early."),
    VocabEntry("v12", "Escuela", "Achievement", "Logro", "a-chiv-ment", "You unlocked a new achievement!"),
    // Conectores & Entrevistas
    VocabEntry("v13", "Entrevistas", "However", "Sin embargo", "jau-e-ver", "It was hard; however, I passed."),
    VocabEntry("v14", "Entrevistas", "Therefore", "Por lo tanto", "der-for", "I practiced daily; therefore, I improved."),
    VocabEntry("v15", "Entrevistas", "Fast learner", "Aprendiz rápido", "fast ler-ner", "I am a fast learner and team player."),
    VocabEntry("v16", "Entrevistas", "Problem solving", "Resolución de problemas", "pro-blem sol-ving", "Coding builds problem solving skills."),
    // Viajes
    VocabEntry("v17", "Viajes", "Where is the exit?", "¿Dónde está la salida?", "uer is di ek-sit", "Excuse me, where is the exit?"),
    VocabEntry("v18", "Viajes", "How much is it?", "¿Cuánto cuesta?", "jau mach is it", "Excuse me, how much is it?"),
)

private val VOCAB_CATEGORIES = listOf("Todas", "Saludos", "Tecnología", "Escuela", "Entrevistas", "Viajes")

@Composable
fun EnglishTrainerScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    var englishTts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = engine?.setLanguage(Locale.US)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                    engine?.setSpeechRate(0.92f)
                }
            }
        } catch (_: Exception) {
        }
        englishTts = engine
        onDispose {
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    fun speakEnglish(text: String) {
        if (ttsReady) {
            englishTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "en_${text.hashCode()}")
        }
    }

    var category by remember { mutableStateOf("Todas") }
    var mode by remember { mutableStateOf("list") } // list, quiz
    var quizIndex by remember { mutableIntStateOf(0) }
    var quizCorrect by remember { mutableIntStateOf(0) }
    var quizFeedback by remember { mutableStateOf<Boolean?>(null) }

    val filtered = remember(category) {
        if (category == "Todas") VOCAB_BANK else VOCAB_BANK.filter { it.category == category }
    }
    val learnedCount = VOCAB_BANK.count { it.id in studyState.learnedVocabIds }
    val currentQuiz = remember(quizIndex) { VOCAB_BANK[quizIndex % VOCAB_BANK.size] }
    val quizOptions = remember(currentQuiz) {
        val distractors = VOCAB_BANK.filter { it.id != currentQuiz.id }.shuffled().take(3).map { it.spanish }
        (distractors + currentQuiz.spanish).shuffled()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("vocab_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Inglés & Pronunciación", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                        Text("$learnedCount/${VOCAB_BANK.size} frases dominadas • Audio en inglés", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    Icon(Icons.Default.Translate, "Inglés", tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            item {
                GlassCard(glowColor = VexoraCyan) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        XpProgressBar(
                            progress = learnedCount.toFloat() / VOCAB_BANK.size.toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            startColor = VexoraCyan,
                            endColor = VexoraEmerald,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (mode == "list") VexoraCyan.copy(alpha = 0.25f) else VexoraVoid,
                                border = BorderStroke(1.dp, if (mode == "list") VexoraCyan else VexoraBorder),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { mode = "list" },
                            ) {
                                Text("Frases con Voz", style = MaterialTheme.typography.labelMedium, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (mode == "quiz") VexoraPurple.copy(alpha = 0.28f) else VexoraVoid,
                                border = BorderStroke(1.dp, if (mode == "quiz") VexoraPurple else VexoraBorder),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { mode = "quiz"; quizFeedback = null },
                            ) {
                                Row(modifier = Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Quiz, null, tint = VexoraGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mini Quiz", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            if (mode == "list") {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VOCAB_CATEGORIES) { cat ->
                            val active = category == cat
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().clickable { category = cat },
                            ) {
                                Text(cat, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
                items(filtered, key = { it.id }) { item ->
                    val learned = item.id in studyState.learnedVocabIds
                    GlassCard(glowColor = if (learned) VexoraEmerald else VexoraCyan) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.english, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                                    Text(item.spanish, style = MaterialTheme.typography.bodyMedium, color = VexoraGold)
                                    Text("Pronunciación: /${item.phonetic}/", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = VexoraCyan)
                                }
                                IconButton(onClick = { speakEnglish(item.english) }) {
                                    Icon(Icons.Default.VolumeUp, "Escuchar en inglés", tint = VexoraCyan)
                                }
                                IconButton(onClick = { VexoraStudyToolsManager.toggleVocabLearned(context, item.id) }) {
                                    Icon(
                                        imageVector = if (learned) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Marcar aprendida",
                                        tint = if (learned) VexoraEmerald else VexoraTextSecondary,
                                    )
                                }
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = VexoraVoid, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("\"${item.exampleEn}\"", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { speakEnglish(item.exampleEn) }) {
                                        Icon(Icons.Default.VolumeUp, "Escuchar ejemplo", tint = VexoraPurple, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    GlassCard(
                        glowColor = when (quizFeedback) {
                            true -> VexoraEmerald
                            false -> VexoraRose
                            null -> VexoraPurple
                        },
                        cornerRadius = 22.dp,
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("¿Qué significa en español?", style = MaterialTheme.typography.titleSmall, color = VexoraTextSecondary)
                                Text("Aciertos: $quizCorrect", style = MaterialTheme.typography.labelLarge, color = VexoraEmerald)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(currentQuiz.english, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan, modifier = Modifier.weight(1f))
                                IconButton(onClick = { speakEnglish(currentQuiz.english) }) {
                                    Icon(Icons.Default.VolumeUp, "Escuchar", tint = VexoraGold)
                                }
                            }
                            quizOptions.forEach { opt ->
                                val isRight = opt == currentQuiz.spanish
                                val bg = when {
                                    quizFeedback == null -> VexoraVoid
                                    isRight -> VexoraEmerald.copy(alpha = 0.28f)
                                    else -> VexoraVoid
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bg,
                                    border = BorderStroke(1.2.dp, if (quizFeedback != null && isRight) VexoraEmerald else VexoraBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clickable(enabled = quizFeedback == null) {
                                            val ok = isRight
                                            quizFeedback = ok
                                            if (ok) {
                                                quizCorrect++
                                                if (quizCorrect % 3 == 0) {
                                                    onEarnReward(35, 25, "¡3 aciertos en Inglés! +35 XP y +25 monedas")
                                                }
                                            }
                                        },
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary, modifier = Modifier.padding(14.dp))
                                }
                            }
                            if (quizFeedback != null) {
                                NeonGameButton(
                                    text = "Siguiente Frase »",
                                    startColor = if (quizFeedback == true) VexoraEmerald else VexoraPurple,
                                    endColor = VexoraCyan,
                                    textColor = VexoraVoid,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        quizIndex++
                                        quizFeedback = null
                                    },
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
