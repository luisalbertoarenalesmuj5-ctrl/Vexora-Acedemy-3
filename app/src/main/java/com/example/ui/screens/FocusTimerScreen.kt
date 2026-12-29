package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.data.AcademyContent
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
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

private data class FocusPreset(val label: String, val minutes: Int, val isBreak: Boolean, val tip: String)

private val FOCUS_PRESETS = listOf(
    FocusPreset("Descanso", 5, true, "Relaja la vista, estira los hombros y toma agua."),
    FocusPreset("Rápida", 15, false, "Perfecto para dominar una lección o un reto de código."),
    FocusPreset("Pomodoro", 25, false, "Concentración total sin distracciones. ¡Tú puedes!"),
    FocusPreset("Maratón", 45, false, "Sesión profunda de maestría para exámenes y proyectos."),
)

@Composable
fun FocusTimerScreen(
    onBack: () -> Unit,
    onSessionReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) {
        onDispose { speaker.stop() }
    }

    var selectedPreset by remember { mutableStateOf(FOCUS_PRESETS[2]) }
    var selectedSubjectId by remember { mutableStateOf("programacion") }
    var remainingSeconds by remember { mutableIntStateOf(selectedPreset.minutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var completedNotice by remember { mutableStateOf<String?>(null) }

    val totalSeconds = (selectedPreset.minutes * 60).coerceAtLeast(1)
    val progress = 1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())
    val subject = AcademyContent.subjectById(selectedSubjectId)

    LaunchedEffect(isRunning, remainingSeconds) {
        if (!isRunning) return@LaunchedEffect
        if (remainingSeconds <= 0) {
            isRunning = false
            if (!selectedPreset.isBreak) {
                VexoraStudyToolsManager.recordFocusSession(context, selectedPreset.minutes)
                val xp = (selectedPreset.minutes * 2).coerceIn(25, 90)
                val coins = (selectedPreset.minutes * 1.5).toInt().coerceIn(20, 70)
                val msg = "¡Sesión de ${selectedPreset.minutes} min completada! +$xp XP y +$coins monedas"
                completedNotice = msg
                speaker.speak("focus_done", "¡Excelente trabajo! Completaste ${selectedPreset.minutes} minutos de enfoque en ${subject.name}.")
                onSessionReward(xp, coins, msg)
            } else {
                completedNotice = "¡Descanso terminado! Lista tu mente para volver a estudiar."
                speaker.speak("break_done", "Tu descanso terminó. Volvamos con energía a estudiar.")
            }
            return@LaunchedEffect
        }
        delay(1000L)
        remainingSeconds--
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedClock = String.format("%02d:%02d", mins, secs)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("focus_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enfoque Pomodoro", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                        Text("Hoy: ${studyState.todayFocusMinutes} min • ${studyState.totalFocusSessions} sesiones totales", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    Icon(Icons.Default.Timer, "Temporizador", tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            // Preset selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FOCUS_PRESETS.forEach { preset ->
                        val active = preset == selectedPreset
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) (if (preset.isBreak) VexoraEmerald else VexoraCyan).copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.2.dp, if (active) (if (preset.isBreak) VexoraEmerald else VexoraCyan) else VexoraBorder),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    isRunning = false
                                    completedNotice = null
                                    selectedPreset = preset
                                    remainingSeconds = preset.minutes * 60
                                }
                                .testTag("focus_preset_${preset.minutes}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("${preset.minutes}m", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = if (active) Color.White else VexoraTextPrimary)
                                Text(preset.label, style = MaterialTheme.typography.labelSmall, color = if (active) VexoraCyan else VexoraTextSecondary, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Circular Animated Timer Card
            item {
                GlassCard(glowColor = if (selectedPreset.isBreak) VexoraEmerald else subject.color, cornerRadius = 28.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(230.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 14.dp.toPx()
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                val topLeft = Offset(stroke / 2f, stroke / 2f)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf((if (selectedPreset.isBreak) VexoraEmerald else subject.color).copy(alpha = 0.18f), Color.Transparent)
                                    ),
                                    radius = size.minDimension * 0.48f,
                                )
                                drawArc(
                                    color = VexoraBorder.copy(alpha = 0.45f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                                )
                                val arcColors = if (selectedPreset.isBreak) {
                                    listOf(VexoraEmerald, VexoraCyan, VexoraEmerald)
                                } else {
                                    listOf(VexoraCyan, subject.color, VexoraPurple, VexoraGold, VexoraCyan)
                                }
                                drawArc(
                                    brush = Brush.sweepGradient(arcColors),
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (selectedPreset.isBreak) "DESCANSO" else subject.shortName.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                                    color = if (selectedPreset.isBreak) VexoraEmerald else subject.accentColor,
                                )
                                Text(
                                    text = formattedClock,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                    color = VexoraTextPrimary,
                                )
                                Text(
                                    text = if (isRunning) "En curso..." else if (remainingSeconds == 0) "¡Completado!" else "Listo para iniciar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isRunning) VexoraGold else VexoraTextSecondary,
                                )
                            }
                        }

                        completedNotice?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexoraEmerald.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, VexoraEmerald),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = VexoraEmerald, modifier = Modifier.size(18.dp))
                                    Text(msg, style = MaterialTheme.typography.labelSmall, color = VexoraEmerald)
                                }
                            }
                        }

                        Text(
                            text = selectedPreset.tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = VexoraTextSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NeonGameButton(
                                text = if (isRunning) "Pausar" else if (remainingSeconds < totalSeconds && remainingSeconds > 0) "Reanudar" else "Iniciar",
                                icon = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                startColor = if (isRunning) VexoraRose else VexoraElectricBlue,
                                endColor = if (isRunning) VexoraPurple else VexoraCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "focus_start_pause_button",
                                onClick = {
                                    completedNotice = null
                                    if (remainingSeconds <= 0) {
                                        remainingSeconds = totalSeconds
                                    }
                                    val nextRunning = !isRunning
                                    isRunning = nextRunning
                                    if (nextRunning) {
                                        val intro = if (selectedPreset.isBreak) {
                                            "Inicia tu descanso de ${selectedPreset.minutes} minutos."
                                        } else {
                                            "Enfoque iniciado por ${selectedPreset.minutes} minutos en ${subject.name}. ¡Concéntrate!"
                                        }
                                        speaker.speak("focus_start", intro)
                                    }
                                },
                            )
                            NeonGameButton(
                                text = "Reiniciar",
                                icon = Icons.Default.Replay,
                                startColor = VexoraSurface,
                                endColor = VexoraViolet,
                                testTag = "focus_reset_button",
                                onClick = {
                                    isRunning = false
                                    completedNotice = null
                                    remainingSeconds = totalSeconds
                                },
                            )
                        }
                    }
                }
            }

            // Subject Focus Link
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Academia que estás estudiando", style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AcademyContent.subjects, key = { it.id }) { s ->
                            val active = s.id == selectedSubjectId
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) s.color.copy(alpha = 0.35f) else VexoraSurface,
                                border = BorderStroke(1.2.dp, if (active) s.color else VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedSubjectId = s.id },
                            ) {
                                Text(s.shortName, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                            }
                        }
                    }
                }
            }

            // Daily Goal Config Card
            item {
                GlassCard(glowColor = VexoraGold) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Flag, null, tint = VexoraGold, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Meta Diaria de Enfoque", style = MaterialTheme.typography.titleSmall, color = VexoraGold)
                            }
                            Text(
                                text = "${studyState.todayFocusMinutes} / ${studyState.dailyGoalMinutes} min",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraEmerald,
                            )
                        }
                        XpProgressBar(
                            progress = studyState.goalProgress,
                            modifier = Modifier.fillMaxWidth(),
                            startColor = VexoraGold,
                            endColor = VexoraEmerald,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Objetivo:", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            listOf(10, 20, 25, 45, 60).forEach { goal ->
                                val active = studyState.dailyGoalMinutes == goal
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) VexoraGold.copy(alpha = 0.25f) else VexoraVoid,
                                    border = BorderStroke(1.dp, if (active) VexoraGold else VexoraBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { VexoraStudyToolsManager.setDailyGoalMinutes(context, goal) },
                                ) {
                                    Text("${goal}m", style = MaterialTheme.typography.labelSmall, color = if (active) VexoraGold else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, null, tint = speaker.preset.accentColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Guiado por ${speaker.personaName}", style = MaterialTheme.typography.labelSmall, color = speaker.preset.accentColor)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
