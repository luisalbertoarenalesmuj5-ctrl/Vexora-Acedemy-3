package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlinx.coroutines.delay
import java.util.Locale

private data class IntervalPreset(
    val id: String,
    val title: String,
    val desc: String,
    val workSec: Int,
    val restSec: Int,
    val rounds: Int,
    val accent: Color,
)

private val intervalPresets = listOf(
    IntervalPreset("2020", "Regla 20-20-20", "Descanso visual rápido para cuidar tus ojos", 20 * 60, 20, 2, VexoraCyan),
    IntervalPreset("sprint", "Sprint 15/3", "Estudio intenso con pausas activas cortas", 15 * 60, 3 * 60, 2, VexoraEmerald),
    IntervalPreset("demo", "Demo Rápida 1m/15s", "Prueba los intervalos y alertas por voz", 60, 15, 2, VexoraGold),
)

@Composable
fun IntervalStudyScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var preset by remember { mutableStateOf(intervalPresets.first()) }
    var isRunning by remember { mutableStateOf(false) }
    var isRest by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(1) }
    var secondsLeft by remember { mutableIntStateOf(preset.workSec) }
    var doneRewarded by remember { mutableStateOf(false) }

    val totalPhaseSec = if (isRest) preset.restSec else preset.workSec
    val progress = if (totalPhaseSec <= 0) 0f else (1f - (secondsLeft.toFloat() / totalPhaseSec.toFloat())).coerceIn(0f, 1f)
    val accent = if (isRest) VexoraEmerald else preset.accent

    LaunchedEffect(isRunning, preset) {
        if (!isRunning) return@LaunchedEffect
        while (isRunning) {
            delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft--
            } else if (!isRest) {
                isRest = true
                secondsLeft = preset.restSec
                speaker.speak("int_rest", "Hora de descansar. Mira un punto lejano para relajar tu vista.")
            } else if (round < preset.rounds) {
                round++
                isRest = false
                secondsLeft = preset.workSec
                speaker.speak("int_work_$round", "Descanso terminado. Comenzamos la ronda número $round.")
            } else {
                isRunning = false
                if (!doneRewarded) {
                    doneRewarded = true
                    VexoraStudyToolsManager.recordIntervalSession(context)
                    val xp = if (preset.id == "demo") 10 else 25
                    val coins = if (preset.id == "demo") 5 else 15
                    onEarnReward(xp, coins, "¡Ciclo ${preset.title} completado! +$xp XP")
                    speaker.speak("int_done", "Excelente. Completaste todas las rondas de estudio.")
                }
                break
            }
        }
    }

    val mm = secondsLeft / 60
    val ss = secondsLeft % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mm, ss)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("interval_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Intervalos 20-20-20", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                        Text("${studyState.intervalSessions} ciclos completados • Salud visual", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                    }
                    Icon(Icons.Default.Visibility, null, tint = VexoraEmerald, modifier = Modifier.size(28.dp))
                }
            }

            item {
                GlassCard(glowColor = accent, cornerRadius = 26.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(if (isRest) "DESCANSO VISUAL" else "ESTUDIO ACTIVO", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = accent)
                        Text("Ronda $round de ${preset.rounds}", style = MaterialTheme.typography.titleSmall, color = VexoraTextSecondary)
                        Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 18f
                                val pad = stroke / 2f + 6f
                                val d = size.minDimension - pad * 2f
                                drawArc(Color.White.copy(alpha = 0.08f), -90f, 360f, false, Offset(pad, pad), Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
                                drawArc(accent, -90f, progress * 360f, false, Offset(pad, pad), Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
                            }
                            Text(formatted, style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black), color = Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonGameButton(
                                text = if (isRunning) "Pausar" else "Iniciar",
                                icon = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                startColor = if (isRunning) VexoraPurple else VexoraEmerald,
                                endColor = if (isRunning) VexoraViolet else VexoraCyan,
                                textColor = if (isRunning) Color.White else VexoraVoid,
                                modifier = Modifier.weight(1f),
                                testTag = "interval_play_button",
                                onClick = {
                                    if (doneRewarded) {
                                        doneRewarded = false
                                        round = 1
                                        isRest = false
                                        secondsLeft = preset.workSec
                                    }
                                    isRunning = !isRunning
                                },
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = VexoraSurface,
                                border = BorderStroke(1.dp, VexoraBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().size(52.dp).clickable {
                                    isRunning = false
                                    doneRewarded = false
                                    round = 1
                                    isRest = false
                                    secondsLeft = preset.workSec
                                },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Refresh, "Reiniciar", tint = VexoraTextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            intervalPresets.forEach { p ->
                item {
                    val active = preset.id == p.id
                    GlassCard(
                        glowColor = if (active) p.accent else VexoraBorder,
                        cornerRadius = 18.dp,
                        onClick = {
                            isRunning = false
                            preset = p
                            doneRewarded = false
                            round = 1
                            isRest = false
                            secondsLeft = p.workSec
                        },
                    ) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = VexoraTextPrimary)
                                Text(p.desc, style = MaterialTheme.typography.labelSmall, color = p.accent)
                            }
                            if (active) {
                                Text("Activo", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = p.accent, textAlign = TextAlign.End)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
