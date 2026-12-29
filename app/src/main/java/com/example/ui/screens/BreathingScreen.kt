package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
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

private data class BreathPhase(val label: String, val seconds: Int, val targetScale: Float, val color: Color)

private data class BreathingTechnique(
    val id: String,
    val title: String,
    val subtitle: String,
    val phases: List<BreathPhase>,
    val accent: Color,
)

private val breathingTechniques = listOf(
    BreathingTechnique(
        id = "box",
        title = "Respiración Caja",
        subtitle = "4-4-4-4 • Enfoque máximo pre-examen",
        accent = VexoraCyan,
        phases = listOf(
            BreathPhase("Inhala", 4, 1.0f, VexoraCyan),
            BreathPhase("Mantén", 4, 1.0f, VexoraPurple),
            BreathPhase("Exhala", 4, 0.45f, VexoraEmerald),
            BreathPhase("Pausa", 4, 0.45f, VexoraViolet),
        ),
    ),
    BreathingTechnique(
        id = "relax",
        title = "Calma 4-7-8",
        subtitle = "Reduce estrés y despeja la mente",
        accent = VexoraPurple,
        phases = listOf(
            BreathPhase("Inhala", 4, 1.0f, VexoraCyan),
            BreathPhase("Mantén", 7, 1.0f, VexoraGold),
            BreathPhase("Exhala", 8, 0.45f, VexoraPurple),
        ),
    ),
    BreathingTechnique(
        id = "energy",
        title = "Energía Rápida",
        subtitle = "4-2-4 • Recarga antes de estudiar",
        accent = VexoraEmerald,
        phases = listOf(
            BreathPhase("Inhala", 4, 1.0f, VexoraEmerald),
            BreathPhase("Mantén", 2, 1.0f, VexoraGold),
            BreathPhase("Exhala", 4, 0.45f, VexoraCyan),
        ),
    ),
)

@Composable
fun BreathingScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var selectedTech by remember { mutableStateOf(breathingTechniques.first()) }
    var isRunning by remember { mutableStateOf(false) }
    var voiceGuide by remember { mutableStateOf(true) }
    var phaseIndex by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(selectedTech.phases.first().seconds) }
    var completedCycles by remember { mutableIntStateOf(0) }
    var sessionRewarded by remember { mutableStateOf(false) }
    val targetCycles = 3

    val currentPhase = selectedTech.phases[phaseIndex]
    val animatedScale by animateFloatAsState(
        targetValue = if (isRunning) currentPhase.targetScale else 0.58f,
        animationSpec = tween(durationMillis = if (isRunning) 950 else 500),
        label = "breath_scale",
    )

    LaunchedEffect(isRunning, selectedTech) {
        if (!isRunning) return@LaunchedEffect
        if (voiceGuide) speaker.speak("breath_start_${selectedTech.id}", "${currentPhase.label} durante ${currentPhase.seconds} segundos.")
        while (isRunning) {
            delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft--
            } else {
                val nextIdx = (phaseIndex + 1) % selectedTech.phases.size
                phaseIndex = nextIdx
                secondsLeft = selectedTech.phases[nextIdx].seconds
                if (nextIdx == 0) {
                    completedCycles++
                    if (completedCycles >= targetCycles && !sessionRewarded) {
                        sessionRewarded = true
                        isRunning = false
                        VexoraStudyToolsManager.recordBreathingSession(context)
                        onEarnReward(20, 12, "¡Sesión de respiración completada! Mente enfocada +20 XP")
                        if (voiceGuide) speaker.speak("breath_done", "Excelente trabajo. Has completado tres ciclos. Tu mente está lista para aprender.")
                        break
                    }
                }
                if (voiceGuide) speaker.speak("breath_phase_${completedCycles}_$nextIdx", selectedTech.phases[nextIdx].label)
            }
        }
    }

    fun selectTechnique(tech: BreathingTechnique) {
        isRunning = false
        selectedTech = tech
        phaseIndex = 0
        secondsLeft = tech.phases.first().seconds
        completedCycles = 0
        sessionRewarded = false
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("breathing_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Respiración y Calma",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraTextPrimary,
                            )
                            Text(
                                text = "${studyState.breathingSessions} sesiones completadas",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraCyan,
                            )
                        }
                    }
                    IconButton(
                        onClick = { voiceGuide = !voiceGuide },
                        modifier = Modifier.testTag("breathing_voice_toggle"),
                    ) {
                        Icon(
                            if (voiceGuide) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = if (voiceGuide) "Silenciar guía" else "Activar guía",
                            tint = if (voiceGuide) VexoraGold else VexoraTextSecondary,
                        )
                    }
                }
            }

            // Main animated Canvas breathing ring
            item {
                GlassCard(glowColor = if (isRunning) currentPhase.color else selectedTech.accent, cornerRadius = 26.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = selectedTech.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = selectedTech.accent,
                        )
                        Box(
                            modifier = Modifier.size(230.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val maxR = size.minDimension / 2f - 10f
                                val ringR = maxR * 0.94f

                                // Outer track ring
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = ringR,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 12f, cap = StrokeCap.Round),
                                )
                                // Progress arc for completed cycles
                                val totalRatio = (completedCycles.toFloat() / targetCycles.toFloat()).coerceIn(0f, 1f)
                                if (totalRatio > 0f) {
                                    drawArc(
                                        color = VexoraGold,
                                        startAngle = -90f,
                                        sweepAngle = 360f * totalRatio,
                                        useCenter = false,
                                        topLeft = Offset(cx - ringR, cy - ringR),
                                        size = Size(ringR * 2f, ringR * 2f),
                                        style = Stroke(width = 12f, cap = StrokeCap.Round),
                                    )
                                }

                                // Soft ambient glow
                                val orbR = maxR * 0.78f * animatedScale
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            currentPhase.color.copy(alpha = 0.48f),
                                            currentPhase.color.copy(alpha = 0.14f),
                                            Color.Transparent,
                                        ),
                                        center = Offset(cx, cy),
                                        radius = (orbR * 1.35f).coerceAtLeast(10f),
                                    ),
                                    radius = orbR * 1.35f,
                                    center = Offset(cx, cy),
                                )
                                // Core neon sphere
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color.White.copy(alpha = 0.35f), currentPhase.color),
                                        center = Offset(cx - orbR * 0.25f, cy - orbR * 0.25f),
                                        radius = orbR.coerceAtLeast(10f),
                                    ),
                                    radius = orbR,
                                    center = Offset(cx, cy),
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isRunning) currentPhase.label else if (sessionRewarded) "¡Listo!" else "Preparado",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                                Text(
                                    text = if (isRunning) "${secondsLeft}s" else "$completedCycles/$targetCycles ciclos",
                                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                                    color = VexoraVoid.copy(alpha = 0.9f),
                                )
                            }
                        }

                        Text(
                            text = if (sessionRewarded) "Completaste tu sesión de enfoque. Puedes repetir cuando quieras." else "Completa $targetCycles ciclos seguidos para ganar +20 XP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VexoraTextSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonGameButton(
                                text = if (isRunning) "Pausar" else "Iniciar",
                                icon = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                startColor = if (isRunning) VexoraPurple else VexoraEmerald,
                                endColor = if (isRunning) VexoraViolet else VexoraCyan,
                                textColor = if (isRunning) Color.White else VexoraVoid,
                                modifier = Modifier.weight(1f),
                                testTag = "breathing_start_pause_button",
                                onClick = {
                                    if (sessionRewarded) {
                                        completedCycles = 0
                                        sessionRewarded = false
                                        phaseIndex = 0
                                        secondsLeft = selectedTech.phases.first().seconds
                                    }
                                    isRunning = !isRunning
                                },
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = VexoraSurface,
                                border = BorderStroke(1.dp, VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(52.dp)
                                    .testTag("breathing_reset_button")
                                    .clickable {
                                        isRunning = false
                                        phaseIndex = 0
                                        secondsLeft = selectedTech.phases.first().seconds
                                        completedCycles = 0
                                        sessionRewarded = false
                                    },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Refresh, "Reiniciar sesión", tint = VexoraTextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // Technique selector
            item {
                Text(
                    text = "Elige tu técnica",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = VexoraTextPrimary,
                )
            }
            breathingTechniques.forEach { tech ->
                item {
                    val active = selectedTech.id == tech.id
                    GlassCard(
                        glowColor = if (active) tech.accent else VexoraBorder,
                        cornerRadius = 18.dp,
                        modifier = Modifier.testTag("breathing_tech_${tech.id}"),
                        onClick = { selectTechnique(tech) },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = if (tech.id == "box") Icons.Default.SelfImprovement else Icons.Default.Air,
                                contentDescription = tech.title,
                                tint = tech.accent,
                                modifier = Modifier.size(30.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tech.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = VexoraTextPrimary)
                                Text(tech.subtitle, style = MaterialTheme.typography.labelSmall, color = tech.accent)
                            }
                            if (active) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = tech.accent.copy(alpha = 0.22f),
                                ) {
                                    Text(
                                        "Activa",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tech.accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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
