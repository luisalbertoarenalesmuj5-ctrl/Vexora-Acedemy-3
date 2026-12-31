package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberVexoraSpeaker
import com.example.ui.theme.VexoraAbyss
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private data class IntroHighlight(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val accent: Color,
)

private val introHighlights = listOf(
    IntroHighlight(Icons.Default.School, "31 Opciones • 620,000 Lecciones", "20,000 lecciones por opción • Mapa Orbital Vexora", VexoraCyan),
    IntroHighlight(Icons.Default.Psychology, "Maestro Virtual con Voz IA", "Te escucha, te explica y te guía en vivo", VexoraPurple),
    IntroHighlight(Icons.Default.Bolt, "2/3 Amarillo • 3/3 Verde", "Candado progresivo en 4 niveles por módulo", VexoraGold),
)

private data class StarParticle(val angle: Float, val distanceFactor: Float, val radius: Float, val speed: Float, val color: Color)

/**
 * Full-screen cinematic presentation shown after signing in with email (or replayed from Profile).
 */
@Composable
fun VexoraIntroPresentation(
    userEmail: String?,
    displayName: String?,
    onFinished: () -> Unit,
) {
    BackHandler { onFinished() }
    val speaker = rememberVexoraSpeaker()
    var voiceEnabled by remember { mutableStateOf(true) }
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var stage by remember { mutableIntStateOf(0) }
    var highlightIdx by remember { mutableIntStateOf(0) }
    var progressTarget by remember { mutableFloatStateOf(0.08f) }

    val smoothProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "intro_progress",
    )

    val infinite = rememberInfiniteTransition(label = "intro_cosmic")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit_angle",
    )
    val reverseOrbit by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(19000, easing = LinearEasing), RepeatMode.Restart),
        label = "reverse_orbit",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val shimmerShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer",
    )

    val particles = remember {
        listOf(
            StarParticle(0.2f, 0.28f, 3.2f, 1.0f, VexoraCyan),
            StarParticle(1.1f, 0.36f, 2.5f, 1.4f, VexoraPurple),
            StarParticle(2.0f, 0.44f, 3.5f, 0.8f, VexoraGold),
            StarParticle(2.8f, 0.31f, 2.2f, 1.7f, VexoraEmerald),
            StarParticle(3.7f, 0.47f, 3.0f, 1.1f, VexoraCyan),
            StarParticle(4.5f, 0.39f, 2.8f, 1.3f, VexoraElectricBlue),
            StarParticle(5.2f, 0.25f, 2.4f, 1.6f, VexoraGold),
            StarParticle(5.9f, 0.42f, 3.3f, 0.9f, VexoraPurple),
            StarParticle(0.7f, 0.56f, 2.0f, 1.2f, VexoraCyan),
            StarParticle(2.4f, 0.58f, 2.6f, 0.7f, VexoraEmerald),
            StarParticle(4.0f, 0.53f, 2.2f, 1.5f, VexoraGold),
            StarParticle(5.6f, 0.60f, 2.8f, 1.0f, VexoraElectricBlue),
        )
    }

    val safeEmail = userEmail?.takeIf { it.isNotBlank() } ?: "tu cuenta de correo"
    val greetingName = displayName?.takeIf { it.isNotBlank() } ?: safeEmail.substringBefore("@").ifBlank { "Estudiante" }

    // Staggered presentation timeline
    LaunchedEffect(Unit) {
        delay(250)
        stage = 1 // Crest locks in
        progressTarget = 0.28f
        if (voiceEnabled && speaker.isReady) {
            speaker.speak("intro_welcome", "¡Bienvenido a Vexora Academy, $greetingName! Tu cuenta está lista. Prepárate para dominar tus estudios.")
        }
        delay(1050)
        stage = 2 // Brand title VEXORA ACADEMY
        progressTarget = 0.52f
        delay(1250)
        stage = 3 // Verified email card
        progressTarget = 0.74f
        delay(1350)
        stage = 4 // Showcase highlights + CTA
        progressTarget = 0.90f
        delay(1500)
        highlightIdx = 1
        progressTarget = 0.95f
        delay(1500)
        highlightIdx = 2
        progressTarget = 1.0f
    }

    // Trigger voice once TTS becomes ready during stage 1 if not spoken yet
    var spokenOnce by remember { mutableStateOf(false) }
    LaunchedEffect(speaker.isReady, stage, voiceEnabled) {
        if (voiceEnabled && speaker.isReady && stage >= 1 && !spokenOnce) {
            spokenOnce = true
            speaker.speak("intro_welcome", "¡Bienvenido a Vexora Academy, $greetingName! Tu correo ha sido verificado. Explora ocho academias, herramientas pro y tu maestro virtual.")
        }
    }

    val crestScale by animateFloatAsState(
        targetValue = if (stage >= 1) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "crest_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(VexoraVoid, VexoraAbyss, Color(0xFF0A0D2E), VexoraVoid)
                )
            )
            .testTag("vexora_intro_presentation"),
    ) {
        // Animated cosmic Canvas (orbital rings, aura, drifting neon stars)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.34f
            val baseR = size.minDimension * 0.36f

            // Ambient radial nebula glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VexoraCyan.copy(alpha = 0.24f),
                        VexoraPurple.copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = baseR * 2.1f * pulse,
                ),
                radius = baseR * 2.1f * pulse,
                center = Offset(cx, cy),
            )

            // Secondary bottom horizon aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VexoraViolet.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(cx, size.height * 0.88f),
                    radius = size.width * 0.85f,
                ),
                radius = size.width * 0.85f,
                center = Offset(cx, size.height * 0.88f),
            )

            // Rotating outer orbital ring
            rotate(orbitAngle, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(Color.Transparent, VexoraCyan, VexoraPurple, VexoraGold, Color.Transparent),
                        center = Offset(cx, cy),
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(cx - baseR, cy - baseR),
                    size = androidx.compose.ui.geometry.Size(baseR * 2f, baseR * 2f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round),
                )
            }

            // Counter-rotating inner orbital ring
            val innerR = baseR * 0.78f
            rotate(reverseOrbit, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(Color.Transparent, VexoraEmerald, VexoraElectricBlue, Color.Transparent),
                        center = Offset(cx, cy),
                    ),
                    startAngle = 40f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(cx - innerR, cy - innerR),
                    size = androidx.compose.ui.geometry.Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round),
                )
            }

            // Drifting glowing particles
            particles.forEach { p ->
                val a = p.angle + (shimmerShift * 6.28318f * p.speed)
                val dist = size.minDimension * p.distanceFactor
                val px = cx + cos(a) * dist
                val py = cy + sin(a) * dist * 0.78f
                drawCircle(
                    color = p.color.copy(alpha = 0.25f),
                    radius = p.radius * 3.4f,
                    center = Offset(px, py),
                )
                drawCircle(
                    color = p.color.copy(alpha = 0.9f),
                    radius = p.radius,
                    center = Offset(px, py),
                )
            }
        }

        // Foreground content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: voice toggle + skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        voiceEnabled = !voiceEnabled
                        if (!voiceEnabled) speaker.stop()
                    },
                    modifier = Modifier.testTag("intro_voice_toggle"),
                ) {
                    Icon(
                        imageVector = if (voiceEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = if (voiceEnabled) "Silenciar presentación" else "Activar voz",
                        tint = if (voiceEnabled) VexoraCyan else VexoraTextSecondary,
                    )
                }
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("intro_skip_button"),
                ) {
                    Text("Saltar", color = VexoraTextSecondary, fontWeight = FontWeight.SemiBold)
                }
            }

            // Center hero presentation
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Stage 1: Animated Crest
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .scale(crestScale * (if (stage >= 1) 1f + (pulse - 1f) * 0.18f else 1f))
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(VexoraCyan.copy(alpha = 0.28f), VexoraPurple.copy(alpha = 0.35f)))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    VexoraLogoBadge(showTagline = false, crestSize = 74.dp)
                }

                // Stage 2: Title reveal
                AnimatedVisibility(
                    visible = stage >= 2,
                    enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 2 },
                    exit = fadeOut(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VexoraGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.7f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = VexoraGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "PRESENTACIÓN ULTRA PRO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                    ),
                                    color = VexoraGold,
                                )
                            }
                        }
                        Text(
                            text = "VEXORA ACADEMY",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                            ),
                            color = VexoraTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Tu ecosistema inteligente de aprendizaje",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VexoraCyan,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Stage 3: Personalized Email Verification Card
                AnimatedVisibility(
                    visible = stage >= 3,
                    enter = fadeIn(tween(500)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy), initialScale = 0.88f),
                    exit = fadeOut(),
                ) {
                    GlassCard(glowColor = VexoraEmerald, cornerRadius = 22.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(VexoraEmerald, VexoraCyan))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Email, contentDescription = "Correo verificado", tint = VexoraVoid, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.VerifiedUser, null, tint = VexoraEmerald, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "¡Bienvenido, $greetingName!",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = safeEmail,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VexoraTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Sesión conectada • Progreso sincronizado",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraTextSecondary,
                                )
                            }
                        }
                    }
                }

                // Stage 4: Feature showcase carousel
                AnimatedVisibility(
                    visible = stage >= 4,
                    enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 3 },
                ) {
                    val h = introHighlights[highlightIdx]
                    GlassCard(glowColor = h.accent, cornerRadius = 18.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(h.accent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(h.icon, contentDescription = h.title, tint = h.accent, modifier = Modifier.size(24.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(h.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = VexoraTextPrimary)
                                Text(h.subtitle, style = MaterialTheme.typography.labelSmall, color = h.accent)
                            }
                        }
                    }
                }

                // Indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.alpha(if (stage >= 2) 1f else 0f)) {
                    introHighlights.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (stage >= 4 && i == highlightIdx) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (stage >= 4 && i == highlightIdx) VexoraCyan else VexoraSurface
                                ),
                        )
                    }
                }
            }

            // Bottom loading bar + primary CTA
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                XpProgressBar(
                    progress = smoothProgress,
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    startColor = VexoraCyan,
                    endColor = VexoraPurple,
                )
                NeonGameButton(
                    text = if (stage >= 3) "Entrar a Vexora Academy" else "Iniciando Academia...",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    startColor = VexoraCyan,
                    endColor = VexoraPurple,
                    textColor = VexoraVoid,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "intro_enter_button",
                    onClick = onFinished,
                )
            }
        }
    }
}
