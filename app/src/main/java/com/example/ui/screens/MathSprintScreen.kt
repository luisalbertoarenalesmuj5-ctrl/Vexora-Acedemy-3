package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class MathProblem(val expression: String, val answer: Int, val options: List<Int>)

private fun generateMathProblem(level: String): MathProblem {
    val expr: String
    val ans: Int
    when (level) {
        "Fácil" -> {
            val a = Random.nextInt(3, 21)
            val b = Random.nextInt(2, 16)
            when (Random.nextInt(3)) {
                0 -> { expr = "$a + $b"; ans = a + b }
                1 -> { val hi = maxOf(a, b); val lo = minOf(a, b); expr = "$hi − $lo"; ans = hi - lo }
                else -> { val x = Random.nextInt(2, 10); val y = Random.nextInt(2, 10); expr = "$x × $y"; ans = x * y }
            }
        }
        "Medio" -> {
            when (Random.nextInt(4)) {
                0 -> { val a = Random.nextInt(15, 75); val b = Random.nextInt(12, 48); expr = "$a + $b"; ans = a + b }
                1 -> { val a = Random.nextInt(6, 15); val b = Random.nextInt(4, 13); expr = "$a × $b"; ans = a * b }
                2 -> { val b = Random.nextInt(2, 12); val q = Random.nextInt(3, 15); expr = "${b * q} ÷ $b"; ans = q }
                else -> { val n = Random.nextInt(4, 13); expr = "$n²"; ans = n * n }
            }
        }
        else -> { // Ultra Pro
            when (Random.nextInt(4)) {
                0 -> { val a = Random.nextInt(11, 26); val b = Random.nextInt(6, 15); expr = "$a × $b"; ans = a * b }
                1 -> { val x = Random.nextInt(3, 16); val k = Random.nextInt(2, 6); val c = Random.nextInt(4, 20); expr = "${k}x + $c = ${k * x + c}"; ans = x }
                2 -> { val n = Random.nextInt(11, 21); expr = "$n²"; ans = n * n }
                else -> { val a = Random.nextInt(5, 13); val b = Random.nextInt(4, 11); val c = Random.nextInt(5, 25); expr = "($a × $b) + $c"; ans = a * b + c }
            }
        }
    }
    val opts = mutableSetOf(ans)
    var tries = 0
    while (opts.size < 4 && tries < 40) {
        tries++
        val delta = listOf(-10, -5, -3, -2, -1, 1, 2, 3, 5, 10).random()
        val candidate = ans + delta
        if (candidate >= 0 || ans < 0) opts.add(candidate)
    }
    while (opts.size < 4) opts.add(ans + opts.size + 1)
    return MathProblem(expr, ans, opts.shuffled())
}

@Composable
fun MathSprintScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var difficulty by remember { mutableStateOf("Medio") }
    var phase by remember { mutableStateOf("ready") } // ready, playing, done
    var secondsLeft by remember { mutableIntStateOf(45) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var problem by remember { mutableStateOf(generateMathProblem("Medio")) }
    var lastFeedback by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(phase) {
        if (phase != "playing") return@LaunchedEffect
        while (secondsLeft > 0 && phase == "playing") {
            delay(1000L)
            secondsLeft--
        }
        if (secondsLeft <= 0 && phase == "playing") {
            phase = "done"
            val isBest = VexoraStudyToolsManager.recordMathSprintScore(context, score)
            if (correctCount >= 3) {
                val xp = (correctCount * 4 + (if (difficulty == "Ultra Pro") 15 else if (difficulty == "Medio") 8 else 0)).coerceAtMost(90)
                val coins = (xp / 2).coerceAtLeast(5)
                val bestTxt = if (isBest) " ¡Nuevo récord!" else ""
                onEarnReward(xp, coins, "¡Sprint Mental: $score pts ($correctCount aciertos)!$bestTxt +$xp XP")
                speaker.speak("math_done", "Tiempo terminado. Lograste $score puntos con $correctCount aciertos.")
            }
        }
    }

    fun startRound() {
        secondsLeft = 45
        score = 0
        streak = 0
        correctCount = 0
        lastFeedback = null
        problem = generateMathProblem(difficulty)
        phase = "playing"
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("math_sprint_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cálculo Mental Pro",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = VexoraTextPrimary,
                        )
                        Text(
                            text = "Récord: ${studyState.bestMathSprintScore} pts • Sprint 45s",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                        )
                    }
                    Icon(Icons.Default.Speed, null, tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            if (phase == "ready") {
                item {
                    GlassCard(glowColor = VexoraCyan, cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Brush.linearGradient(listOf(VexoraCyan, VexoraPurple))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Calculate, null, tint = Color.White, modifier = Modifier.size(38.dp))
                            }
                            Text(
                                text = "Elige tu dificultad",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraTextPrimary,
                            )
                            Text(
                                text = "Resuelve operaciones y ecuaciones en 45 segundos. ¡Sube tu combo hasta ×3!",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexoraTextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Fácil", "Medio", "Ultra Pro").forEach { lvl ->
                                    val selected = difficulty == lvl
                                    val accent = when (lvl) {
                                        "Fácil" -> VexoraEmerald
                                        "Medio" -> VexoraCyan
                                        else -> VexoraGold
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) accent.copy(alpha = 0.25f) else VexoraVoid,
                                        border = BorderStroke(1.2.dp, if (selected) accent else VexoraBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("math_diff_$lvl")
                                            .clickable { difficulty = lvl },
                                    ) {
                                        Text(
                                            text = lvl,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) accent else VexoraTextSecondary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 12.dp),
                                        )
                                    }
                                }
                            }
                            NeonGameButton(
                                text = "Comenzar Sprint 45s",
                                icon = Icons.Default.PlayArrow,
                                startColor = VexoraAmber,
                                endColor = VexoraGold,
                                textColor = VexoraVoid,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "math_sprint_start_button",
                                onClick = { startRound() },
                            )
                        }
                    }
                }
            } else if (phase == "playing") {
                val mult = when {
                    streak >= 6 -> 3
                    streak >= 3 -> 2
                    else -> 1
                }
                item {
                    GlassCard(
                        glowColor = when (lastFeedback) {
                            true -> VexoraEmerald
                            false -> VexoraRose
                            null -> VexoraCyan
                        },
                        cornerRadius = 24.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${secondsLeft}s", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = if (secondsLeft <= 10) VexoraRose else VexoraCyan)
                                Surface(shape = RoundedCornerShape(50), color = VexoraAmber.copy(alpha = 0.22f)) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.LocalFireDepartment, null, tint = VexoraGold, modifier = Modifier.size(16.dp))
                                        Text("×$mult ($streak)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                                    }
                                }
                                Text("$score pts", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = VexoraGold)
                            }
                            XpProgressBar(
                                progress = secondsLeft / 45f,
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                startColor = if (secondsLeft <= 10) VexoraRose else VexoraCyan,
                                endColor = VexoraGold,
                            )
                            Text(
                                text = problem.expression,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                            problem.options.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { opt ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = VexoraSurface,
                                            border = BorderStroke(1.2.dp, VexoraCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clickable {
                                                    if (opt == problem.answer) {
                                                        correctCount++
                                                        streak++
                                                        val gain = 10 * when {
                                                            streak >= 6 -> 3
                                                            streak >= 3 -> 2
                                                            else -> 1
                                                        }
                                                        score += gain
                                                        lastFeedback = true
                                                    } else {
                                                        streak = 0
                                                        lastFeedback = false
                                                    }
                                                    problem = generateMathProblem(difficulty)
                                                },
                                        ) {
                                            Text(
                                                text = "$opt",
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFamily = FontFamily.Monospace,
                                                ),
                                                color = VexoraTextPrimary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    GlassCard(glowColor = VexoraGold, cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Default.Speed, null, tint = VexoraGold, modifier = Modifier.size(50.dp))
                            Text("¡Sprint Finalizado!", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                            Text("$score puntos", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black), color = Color.White)
                            Text("$correctCount respuestas correctas • Dificultad: $difficulty", style = MaterialTheme.typography.bodyMedium, color = VexoraCyan)
                            NeonGameButton(
                                text = "Jugar Otra Vez",
                                icon = Icons.Default.Refresh,
                                startColor = VexoraViolet,
                                endColor = VexoraCyan,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "math_sprint_retry_button",
                                onClick = { startRound() },
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
