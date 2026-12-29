package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VexoraAbyss
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraOrange
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRoyalBlue
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraSurfaceGlass
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun subjectIcon(iconKey: String): ImageVector = when (iconKey) {
    "code" -> Icons.Default.Code
    "math" -> Icons.Default.Calculate
    "book" -> Icons.AutoMirrored.Filled.MenuBook
    "science" -> Icons.Default.Science
    "globe" -> Icons.Default.Public
    "english" -> Icons.Default.Translate
    "tech" -> Icons.Default.Memory
    else -> Icons.Default.AutoAwesome
}

@Composable
fun VexoraBackdrop(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "bg_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(VexoraVoid, VexoraAbyss, Color(0xFF100E2E), VexoraVoid)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle nebula glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VexoraElectricBlue.copy(alpha = 0.22f + pulse * 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.14f),
                    radius = size.maxDimension * 0.42f,
                ),
                radius = size.maxDimension * 0.42f,
                center = Offset(size.width * 0.18f, size.height * 0.14f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VexoraPurple.copy(alpha = 0.20f + (1f - pulse) * 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.35f),
                    radius = size.maxDimension * 0.38f,
                ),
                radius = size.maxDimension * 0.38f,
                center = Offset(size.width * 0.85f, size.height * 0.35f),
            )
            // Starfield dots
            val starCoords = listOf(
                0.08f to 0.07f, 0.23f to 0.11f, 0.41f to 0.05f, 0.63f to 0.09f, 0.89f to 0.06f,
                0.15f to 0.29f, 0.72f to 0.24f, 0.94f to 0.42f, 0.06f to 0.54f, 0.34f to 0.61f,
                0.81f to 0.71f, 0.19f to 0.84f, 0.57f to 0.89f, 0.91f to 0.92f,
            )
            starCoords.forEachIndexed { idx, (fx, fy) ->
                val alpha = 0.25f + 0.5f * ((sin(pulse * 2 * PI + idx) + 1.0) / 2.0).toFloat()
                drawCircle(
                    color = if (idx % 3 == 0) VexoraCyan.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                    radius = if (idx % 4 == 0) 2.5.dp.toPx() else 1.5.dp.toPx(),
                    center = Offset(size.width * fx, size.height * fy),
                )
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color = VexoraCyan,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(
        colors = listOf(glowColor.copy(alpha = 0.85f), VexoraBorder.copy(alpha = 0.6f), glowColor.copy(alpha = 0.45f))
    )
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .border(1.3.dp, borderBrush, shape),
        shape = shape,
        color = VexoraSurfaceGlass,
        tonalElevation = 4.dp,
        content = content,
    )
}

@Composable
fun NeonGameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    startColor: Color = VexoraElectricBlue,
    endColor: Color = VexoraCyan,
    textColor: Color = Color.White,
    enabled: Boolean = true,
    testTag: String = "neon_button",
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = if (enabled) listOf(startColor, endColor)
                    else listOf(Color(0xFF334155), Color(0xFF475569))
                )
            )
            .border(
                width = 1.5.dp,
                color = if (enabled) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f),
                shape = shape,
            )
            .testTag(testTag)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun VexoraLogoBadge(modifier: Modifier = Modifier, showTagline: Boolean = true) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(40.dp)) {
                val w = size.width
                val h = size.height
                // Graduation cap
                val cap = Path().apply {
                    moveTo(w * 0.5f, h * 0.04f)
                    lineTo(w * 0.90f, h * 0.22f)
                    lineTo(w * 0.5f, h * 0.40f)
                    lineTo(w * 0.10f, h * 0.22f)
                    close()
                }
                drawPath(cap, color = VexoraGold)
                // Glowing V shield
                val vPath = Path().apply {
                    moveTo(w * 0.14f, h * 0.42f)
                    lineTo(w * 0.34f, h * 0.42f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.66f, h * 0.42f)
                    lineTo(w * 0.86f, h * 0.42f)
                    lineTo(w * 0.56f, h * 0.96f)
                    lineTo(w * 0.44f, h * 0.96f)
                    close()
                }
                drawPath(vPath, brush = Brush.verticalGradient(listOf(VexoraCyan, VexoraRoyalBlue)))
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = "VEXORA",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                    ),
                    color = VexoraTextPrimary,
                )
                Text(
                    text = "ACADEMY",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp,
                    ),
                    color = VexoraGold,
                )
            }
        }
        if (showTagline) {
            Spacer(Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = VexoraVoid.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = "APRENDE, JUEGA Y SUPERA TUS LÍMITES",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = VexoraCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun CurrencyPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    contentDesc: String,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(50),
        color = VexoraSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = VexoraTextPrimary,
            )
        }
    }
}

@Composable
fun AvatarBadge(
    avatarId: String,
    frameId: String = "frame_default",
    petId: String = "pet_none",
    size: Dp = 56.dp,
) {
    val (bgStart, bgEnd, glyph) = when (avatarId) {
        "cyber_mage" -> Triple(VexoraPurple, VexoraViolet, "M")
        "pixel_knight" -> Triple(VexoraGold, VexoraOrange, "K")
        "astro_scout" -> Triple(VexoraEmerald, VexoraCyan, "E")
        else -> Triple(VexoraElectricBlue, VexoraCyan, "V")
    }
    val frameColor = when (frameId) {
        "frame_gold" -> VexoraGold
        "frame_galaxy" -> VexoraPurple
        "fx_aurora" -> VexoraEmerald
        "fx_spark" -> VexoraCyan
        else -> VexoraCyan.copy(alpha = 0.7f)
    }

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(bgStart, bgEnd)))
                .border(3.dp, frameColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = glyph,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
            )
        }
        if (petId != "pet_none" && petId.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.36f).dp)
                    .clip(CircleShape)
                    .background(if (petId == "pet_phoenix") VexoraOrange else VexoraCyan)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = "Mascota equipada",
                    tint = VexoraVoid,
                    modifier = Modifier.size((size.value * 0.22f).dp),
                )
            }
        }
    }
}

@Composable
fun RadialLevelRing(
    level: Int,
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            drawArc(
                color = VexoraBorder.copy(alpha = 0.55f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(VexoraCyan, VexoraElectricBlue, VexoraPurple, VexoraCyan)),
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
                text = "Nivel",
                style = MaterialTheme.typography.labelSmall,
                color = VexoraTextSecondary,
            )
            Text(
                text = "$level",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = VexoraTextPrimary,
            )
        }
    }
}

@Composable
fun AcademyHeroIllustration(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "hero_anim")
    val bob by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse),
        label = "bob",
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Sky glow
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0D245E), Color(0xFF1E3A8A), Color(0xFF2E1065))
            ),
            cornerRadius = CornerRadius(24.dp.toPx()),
        )
        // Floating horizon sun/portal
        drawCircle(
            brush = Brush.radialGradient(
                listOf(VexoraCyan.copy(alpha = 0.65f), VexoraPurple.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.56f),
                radius = h * 0.55f,
            ),
            radius = h * 0.55f,
            center = Offset(w * 0.5f, h * 0.56f),
        )
        // Futuristic Academy Towers
        drawRoundRect(
            color = Color(0xFF172554),
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.08f, h * 0.62f),
            cornerRadius = CornerRadius(8.dp.toPx()),
        )
        drawRoundRect(
            color = Color(0xFF172554),
            topLeft = Offset(w * 0.76f, h * 0.22f),
            size = Size(w * 0.08f, h * 0.64f),
            cornerRadius = CornerRadius(8.dp.toPx()),
        )
        // Tower beacons
        drawCircle(VexoraCyan, radius = 6.dp.toPx(), center = Offset(w * 0.20f, h * 0.22f + bob))
        drawCircle(VexoraPurple, radius = 6.dp.toPx(), center = Offset(w * 0.80f, h * 0.20f - bob))
        // Main Academy Glass Dome
        drawArc(
            brush = Brush.verticalGradient(listOf(VexoraCyan.copy(alpha = 0.8f), VexoraRoyalBlue)),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.28f, h * 0.30f),
            size = Size(w * 0.44f, h * 0.76f),
        )
        // Glowing arched entrance
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(VexoraGold, VexoraAmber)),
            topLeft = Offset(w * 0.45f, h * 0.62f),
            size = Size(w * 0.10f, h * 0.26f),
            cornerRadius = CornerRadius(24.dp.toPx()),
        )
        // Floating cyber ring
        drawOval(
            color = VexoraCyan.copy(alpha = 0.5f),
            topLeft = Offset(w * 0.24f, h * 0.25f + bob),
            size = Size(w * 0.52f, h * 0.14f),
            style = Stroke(width = 2.dp.toPx()),
        )
        // Ground platform
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF0A1432), Color(0xFF1B2B63), Color(0xFF0A1432))),
            topLeft = Offset(0f, h * 0.84f),
            size = Size(w, h * 0.16f),
        )
        // Neon energy lines on plaza
        for (i in 1..5) {
            val x = w * (i / 6f)
            drawLine(
                color = VexoraCyan.copy(alpha = 0.4f),
                start = Offset(x, h * 0.84f),
                end = Offset(w * 0.5f + (x - w * 0.5f) * 1.4f, h),
                strokeWidth = 1.5.dp.toPx(),
            )
        }
    }
}

@Composable
fun VexoraAiRobotMascot(modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val infinite = rememberInfiniteTransition(label = "robot_bob")
    val dy by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1900), RepeatMode.Reverse),
        label = "robot_dy",
    )
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val offset = dy.dp.toPx() * 0.4f
        // Halo glow
        drawCircle(
            brush = Brush.radialGradient(listOf(VexoraCyan.copy(alpha = 0.45f), Color.Transparent)),
            radius = w * 0.5f,
            center = Offset(w * 0.5f, h * 0.5f + offset),
        )
        // Antenna
        drawLine(VexoraCyan, Offset(w * 0.5f, h * 0.08f + offset), Offset(w * 0.5f, h * 0.22f + offset), strokeWidth = 3.dp.toPx())
        drawCircle(VexoraPurple, radius = 4.dp.toPx(), center = Offset(w * 0.5f, h * 0.08f + offset))
        // Head
        drawRoundRect(
            color = Color(0xFFE2E8F0),
            topLeft = Offset(w * 0.16f, h * 0.20f + offset),
            size = Size(w * 0.68f, h * 0.48f),
            cornerRadius = CornerRadius(14.dp.toPx()),
        )
        // Visor screen
        drawRoundRect(
            color = Color(0xFF0A142D),
            topLeft = Offset(w * 0.24f, h * 0.29f + offset),
            size = Size(w * 0.52f, h * 0.29f),
            cornerRadius = CornerRadius(9.dp.toPx()),
        )
        // Glowing Eyes
        drawCircle(VexoraCyan, radius = w * 0.065f, center = Offset(w * 0.39f, h * 0.42f + offset))
        drawCircle(VexoraCyan, radius = w * 0.065f, center = Offset(w * 0.61f, h * 0.42f + offset))
        // Friendly smile arc
        drawArc(
            color = VexoraCyan,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, h * 0.43f + offset),
            size = Size(w * 0.20f, h * 0.10f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
        // Side headphones
        drawRoundRect(VexoraElectricBlue, Offset(w * 0.09f, h * 0.35f + offset), Size(w * 0.08f, h * 0.20f), CornerRadius(6.dp.toPx()))
        drawRoundRect(VexoraPurple, Offset(w * 0.83f, h * 0.35f + offset), Size(w * 0.08f, h * 0.20f), CornerRadius(6.dp.toPx()))
        // Body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFCBD5E1))),
            topLeft = Offset(w * 0.28f, h * 0.71f + offset),
            size = Size(w * 0.44f, h * 0.22f),
            cornerRadius = CornerRadius(10.dp.toPx()),
        )
        // Chest core
        drawCircle(VexoraCyan, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.82f + offset))
    }
}

@Composable
fun XpProgressBar(progress: Float, modifier: Modifier = Modifier, startColor: Color = VexoraEmerald, endColor: Color = VexoraCyan) {
    Box(
        modifier = modifier
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF172554))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(startColor, endColor)))
        )
    }
}

@Composable
fun StatsTopPills(coins: Long, gems: Long, streakDays: Long, onShopClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        CurrencyPill(Icons.Default.MonetizationOn, formatNumber(coins), VexoraGold, "Monedas", onClick = onShopClick)
        CurrencyPill(Icons.Default.Diamond, formatNumber(gems), VexoraPurple, "Gemas", onClick = onShopClick)
        CurrencyPill(Icons.Default.LocalFireDepartment, "${streakDays}d", VexoraOrange, "Racha de días")
    }
}

fun formatNumber(value: Long): String = String.format("%,d", value)
