package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.data.AcademyContent
import com.example.data.ExamBank
import com.example.model.InteractiveQuestion
import com.example.model.QuestionType
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraOrange
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlinx.coroutines.delay

private enum class SpeedQuizPhase { LOBBY, PLAYING, FINISHED }

@Composable
fun SpeedQuizScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var selectedSubject by remember { mutableStateOf("all") }
    var phase by remember { mutableStateOf(SpeedQuizPhase.LOBBY) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var wrongCount by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var isNewRecord by remember { mutableStateOf(false) }
    var feedbackCorrect by remember { mutableStateOf<Boolean?>(null) }
    var deck by remember { mutableStateOf<List<InteractiveQuestion>>(emptyList()) }
    var qIndex by remember { mutableIntStateOf(0) }

    val pool = remember(selectedSubject) {
        val raw = if (selectedSubject == "all") ExamBank.allQuestions
        else ExamBank.allQuestions.filter { it.subjectId == selectedSubject }
        raw.filter { it.type != QuestionType.WRITTEN && it.options.size >= 2 }
    }

    val multiplier = when {
        combo >= 6 -> 3
        combo >= 3 -> 2
        else -> 1
    }

    fun startRound() {
        deck = pool.shuffled()
        qIndex = 0
        secondsLeft = 60
        score = 0
        correctCount = 0
        wrongCount = 0
        combo = 0
        maxCombo = 0
        isNewRecord = false
        feedbackCorrect = null
        phase = SpeedQuizPhase.PLAYING
    }

    LaunchedEffect(phase, secondsLeft) {
        if (phase != SpeedQuizPhase.PLAYING) return@LaunchedEffect
        if (secondsLeft <= 0) {
            phase = SpeedQuizPhase.FINISHED
            isNewRecord = VexoraStudyToolsManager.recordSpeedQuizResult(context, score)
            val xp = (correctCount * 10 + (if (isNewRecord && correctCount > 0) 20 else 0)).coerceIn(0, 140)
            val coins = (correctCount * 8).coerceIn(0, 100)
            if (xp > 0) {
                onEarnReward(
                    xp,
                    coins,
                    if (isNewRecord) "¡Nuevo récord en Reto Relámpago! +$xp XP y +$coins monedas"
                    else "Reto Relámpago finalizado: +$xp XP y +$coins monedas",
                )
            }
            val voiceMsg = if (correctCount == 0) {
                "Tiempo terminado. Sigue practicando y lo harás mucho mejor."
            } else if (isNewRecord) {
                "¡Nuevo récord personal! Lograste $score puntos y $correctCount aciertos."
            } else {
                "¡Bien hecho! Lograste $score puntos y una racha máxima de $maxCombo."
            }
            speaker.speak("speed_done", voiceMsg)
            return@LaunchedEffect
        }
        delay(1000L)
        secondsLeft--
    }

    LaunchedEffect(feedbackCorrect) {
        if (feedbackCorrect != null) {
            delay(320L)
            feedbackCorrect = null
            if (deck.isNotEmpty()) {
                qIndex = (qIndex + 1) % deck.size
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("speed_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reto Relámpago 60s", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                        Text("Récord personal: ${studyState.bestSpeedScore} pts • ${studyState.totalSpeedGames} partidas", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    Icon(Icons.Default.Bolt, "Relámpago", tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            when (phase) {
                SpeedQuizPhase.LOBBY -> {
                    item {
                        GlassCard(glowColor = VexoraGold, cornerRadius = 24.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Default.Bolt, null, tint = VexoraGold, modifier = Modifier.size(56.dp))
                                Text("¿Cuántas aciertas en 60 segundos?", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary, textAlign = TextAlign.Center)
                                Text("Cada acierto suma puntos y sube tu multiplicador de combo (×1, ×2, ×3). Todo XP se gana únicamente respondiendo bien.", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary, textAlign = TextAlign.Center)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SpeedStatBox("Récord", "${studyState.bestSpeedScore} pts", VexoraGold, Modifier.weight(1f))
                                    SpeedStatBox("Partidas", "${studyState.totalSpeedGames}", VexoraCyan, Modifier.weight(1f))
                                    SpeedStatBox("Preguntas", "${pool.size}", VexoraEmerald, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    item {
                        Text("Elige una academia", style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                val active = selectedSubject == "all"
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) VexoraGold.copy(alpha = 0.28f) else VexoraSurface,
                                    border = BorderStroke(1.2.dp, if (active) VexoraGold else VexoraBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable { selectedSubject = "all" },
                                ) {
                                    Text("Todas (Mix)", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                }
                            }
                            items(AcademyContent.subjects, key = { it.id }) { s ->
                                val active = selectedSubject == s.id
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) s.color.copy(alpha = 0.35f) else VexoraSurface,
                                    border = BorderStroke(1.2.dp, if (active) s.color else VexoraBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable { selectedSubject = s.id },
                                ) {
                                    Text(s.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                }
                            }
                        }
                    }
                    item {
                        NeonGameButton(
                            text = "¡Iniciar Reto de 60 Segundos!",
                            icon = Icons.Default.PlayArrow,
                            startColor = VexoraAmber,
                            endColor = VexoraGold,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "speed_start_button",
                            onClick = ::startRound,
                        )
                    }
                }

                SpeedQuizPhase.PLAYING -> {
                    val q = deck.getOrNull(qIndex)
                    item {
                        GlassCard(glowColor = if (secondsLeft <= 10) VexoraRose else VexoraCyan) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Timer, null, tint = if (secondsLeft <= 10) VexoraRose else VexoraCyan)
                                        Text(
                                            text = "${secondsLeft}s",
                                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold),
                                            color = if (secondsLeft <= 10) VexoraRose else VexoraCyan,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.LocalFireDepartment, null, tint = VexoraOrange, modifier = Modifier.size(18.dp))
                                        Text("Combo ×$multiplier", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = VexoraOrange)
                                    }
                                    Text("$score pts", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                                }
                                XpProgressBar(
                                    progress = secondsLeft / 60f,
                                    modifier = Modifier.fillMaxWidth(),
                                    startColor = if (secondsLeft <= 10) VexoraRose else VexoraGold,
                                    endColor = if (secondsLeft <= 10) VexoraOrange else VexoraCyan,
                                )
                            }
                        }
                    }

                    if (q != null) {
                        val subject = AcademyContent.subjectById(q.subjectId)
                        item {
                            GlassCard(
                                glowColor = when (feedbackCorrect) {
                                    true -> VexoraEmerald
                                    false -> VexoraRose
                                    null -> subject.color
                                },
                                cornerRadius = 22.dp,
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = subject.color.copy(alpha = 0.25f),
                                        ) {
                                            Text(subject.shortName, style = MaterialTheme.typography.labelSmall, color = subject.accentColor, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                        }
                                        if (feedbackCorrect != null) {
                                            Icon(
                                                imageVector = if (feedbackCorrect == true) Icons.Default.CheckCircle else Icons.Default.Close,
                                                contentDescription = null,
                                                tint = if (feedbackCorrect == true) VexoraEmerald else VexoraRose,
                                            )
                                        }
                                    }
                                    Text(
                                        text = q.prompt,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = VexoraTextPrimary,
                                    )
                                    q.options.forEachIndexed { idx, option ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = VexoraVoid,
                                            border = BorderStroke(1.2.dp, VexoraBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .clickable(enabled = feedbackCorrect == null) {
                                                    val ok = idx == q.correctIndex
                                                    if (ok) {
                                                        correctCount++
                                                        combo++
                                                        if (combo > maxCombo) maxCombo = combo
                                                        score += 10 * multiplier
                                                    } else {
                                                        wrongCount++
                                                        combo = 0
                                                    }
                                                    feedbackCorrect = ok
                                                }
                                                .testTag("speed_option_$idx"),
                                        ) {
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = VexoraTextPrimary,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SpeedQuizPhase.FINISHED -> {
                    item {
                        GlassCard(glowColor = if (isNewRecord) VexoraGold else VexoraCyan, cornerRadius = 24.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Default.EmojiEvents, null, tint = if (isNewRecord) VexoraGold else VexoraCyan, modifier = Modifier.size(58.dp))
                                Text(
                                    text = if (isNewRecord) "¡NUEVO RÉCORD!" else "¡Tiempo terminado!",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isNewRecord) VexoraGold else VexoraCyan,
                                )
                                Text("$score pts", style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SpeedStatBox("Aciertos", "$correctCount", VexoraEmerald, Modifier.weight(1f))
                                    SpeedStatBox("Fallos", "$wrongCount", VexoraRose, Modifier.weight(1f))
                                    SpeedStatBox("Racha máx.", "×$maxCombo", VexoraGold, Modifier.weight(1f))
                                }
                                Text(
                                    text = if (correctCount > 0) {
                                        "XP ganado por tus $correctCount aciertos reales."
                                    } else {
                                        "0 aciertos = 0 XP ganado. ¡Inténtalo otra vez!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexoraTextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NeonGameButton(
                                        text = "Jugar Otra Vez",
                                        icon = Icons.Default.Replay,
                                        startColor = VexoraAmber,
                                        endColor = VexoraGold,
                                        textColor = VexoraVoid,
                                        modifier = Modifier.weight(1f),
                                        onClick = ::startRound,
                                    )
                                    NeonGameButton(
                                        text = "Cambiar Materia",
                                        startColor = VexoraViolet,
                                        endColor = VexoraPurple,
                                        modifier = Modifier.weight(1f),
                                        onClick = { phase = SpeedQuizPhase.LOBBY },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SpeedStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
        }
    }
}
