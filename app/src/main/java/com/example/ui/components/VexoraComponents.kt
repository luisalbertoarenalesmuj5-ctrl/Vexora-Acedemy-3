package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.VexoraAbyss
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraGoldLight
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
import kotlin.math.sin

fun subjectIcon(iconKey: String): ImageVector = when (iconKey) {
    "code" -> Icons.Default.Code
    "math" -> Icons.Default.Calculate
    "book" -> Icons.AutoMirrored.Filled.MenuBook
    "science" -> Icons.Default.Science
    "globe" -> Icons.Default.Public
    "english" -> Icons.Default.Translate
    "tech" -> Icons.Default.Memory
    "finance" -> Icons.Default.TrendingUp
    else -> Icons.Default.AutoAwesome
}

private val STAR_COORDS = listOf(
    0.06f to 0.06f, 0.21f to 0.11f, 0.39f to 0.04f, 0.61f to 0.08f, 0.88f to 0.05f,
    0.14f to 0.26f, 0.74f to 0.22f, 0.93f to 0.40f, 0.05f to 0.52f, 0.32f to 0.60f,
    0.82f to 0.69f, 0.18f to 0.82f, 0.56f to 0.88f, 0.92f to 0.90f, 0.47f to 0.17f,
    0.68f to 0.48f, 0.28f to 0.42f, 0.79f to 0.86f, 0.52f to 0.33f, 0.11f to 0.71f,
)

@Composable
fun VexoraBackdrop(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "bg_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(VexoraVoid, VexoraAbyss, Color(0xFF0E0B2B), VexoraVoid)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle luxury orbital telemetry grid
            val gridStep = 56.dp.toPx()
            val gridColor = VexoraCyan.copy(alpha = 0.032f)
            var gx = gridStep
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 0.7.dp.toPx())
                gx += gridStep
            }
            var gy = gridStep
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 0.7.dp.toPx())
                gy += gridStep
            }
            // Layered atmospheric nebula glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VexoraElectricBlue.copy(alpha = 0.26f + pulse * 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.10f),
                    radius = size.maxDimension * 0.48f,
                ),
                radius = size.maxDimension * 0.48f,
                center = Offset(size.width * 0.14f, size.height * 0.10f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VexoraPurple.copy(alpha = 0.22f + (1f - pulse) * 0.09f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.30f),
                    radius = size.maxDimension * 0.42f,
                ),
                radius = size.maxDimension * 0.42f,
                center = Offset(size.width * 0.88f, size.height * 0.30f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VexoraCyan.copy(alpha = 0.14f + pulse * 0.05f), Color.Transparent),
                    center = Offset(size.width * 0.50f, size.height * 0.92f),
                    radius = size.maxDimension * 0.36f,
                ),
                radius = size.maxDimension * 0.36f,
                center = Offset(size.width * 0.50f, size.height * 0.92f),
            )
            // Twinkling cosmos starfield
            STAR_COORDS.forEachIndexed { idx, (fx, fy) ->
                val alpha = 0.20f + 0.60f * ((sin(pulse * 2 * PI + idx * 0.9) + 1.0) / 2.0).toFloat()
                val radius = if (idx % 4 == 0) 2.2.dp.toPx() else 1.2.dp.toPx()
                val starCenter = Offset(size.width * fx, size.height * fy)
                val starColor = when (idx % 3) {
                    0 -> VexoraCyan
                    1 -> VexoraGoldLight
                    else -> Color.White
                }
                if (idx % 4 == 0) {
                    drawCircle(
                        color = starColor.copy(alpha = alpha * 0.22f),
                        radius = radius * 3f,
                        center = starCenter,
                    )
                }
                drawCircle(
                    color = starColor.copy(alpha = if (idx % 3 == 1) alpha * 0.85f else alpha),
                    radius = radius,
                    center = starCenter,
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
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_scale",
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glowColor.copy(alpha = 0.95f),
            Color.White.copy(alpha = 0.34f),
            VexoraBorder.copy(alpha = 0.65f),
            glowColor.copy(alpha = 0.58f),
        )
    )
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (pressed) 4.dp else 10.dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = 0.38f),
                spotColor = glowColor.copy(alpha = 0.48f),
            )
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = glowColor.copy(alpha = 0.30f)),
                        onClick = onClick,
                    )
                } else Modifier
            )
            .border(1.3.dp, borderBrush, shape),
        shape = shape,
        color = VexoraSurfaceGlass,
        tonalElevation = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.12f),
                            Color.Transparent,
                            VexoraVoid.copy(alpha = 0.28f),
                        )
                    )
                )
                .drawBehind {
                    val lineWidth = size.width * 0.86f
                    val startX = (size.width - lineWidth) / 2f
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color.Transparent),
                            startX = startX,
                            endX = startX + lineWidth,
                        ),
                        start = Offset(startX, 0.5.dp.toPx()),
                        end = Offset(startX + lineWidth, 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
        ) {
            content()
        }
    }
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
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale",
    )
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = startColor.copy(alpha = 0.55f),
                spotColor = endColor.copy(alpha = 0.65f),
            )
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = if (enabled) listOf(startColor, endColor)
                    else listOf(Color(0xFF283449), Color(0xFF3A4861))
                )
            )
            .drawBehind {
                if (enabled) {
                    val bevelH = 22.dp.toPx().coerceAtMost(size.height * 0.55f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                            startY = 0f,
                            endY = bevelH,
                        ),
                        size = Size(size.width, bevelH),
                    )
                }
            }
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = if (enabled) listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.16f))
                    else listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f))
                ),
                shape = shape,
            )
            .testTag(testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White.copy(alpha = 0.35f)),
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) textColor else Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (enabled) textColor else Color.White.copy(alpha = 0.65f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun VexoraLogoBadge(modifier: Modifier = Modifier, showTagline: Boolean = true, crestSize: Dp = 52.dp) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_launcher_vexora) else null
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(crestSize)
                    .shadow(12.dp, RoundedCornerShape(14.dp), ambientColor = VexoraCyan, spotColor = VexoraPurple)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF02122B))
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(VexoraCyan, VexoraGold, VexoraPurple)),
                        RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.img_launcher_vexora,
                    contentDescription = "Emblema Vexora Academy",
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "VEXORA",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.6.sp,
                    ),
                    color = VexoraTextPrimary,
                )
                Text(
                    text = "ACADEMY",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.6.sp,
                    ),
                    color = VexoraGold,
                )
            }
        }
        if (showTagline) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = VexoraVoid.copy(alpha = 0.80f),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(VexoraCyan.copy(alpha = 0.7f), VexoraPurple.copy(alpha = 0.7f))),
                ),
            ) {
                Text(
                    text = "APRENDE, JUEGA Y SUPERA TUS LÍMITES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = VexoraCyan,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    textAlign = TextAlign.Center,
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
        color = VexoraSurface.copy(alpha = 0.95f),
        border = BorderStroke(1.2.dp, tint.copy(alpha = 0.65f)),
        tonalElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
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
    useHeroPortrait: Boolean = false,
) {
    val (bgStart, bgEnd, glyph) = when (avatarId) {
        "cyber_mage" -> Triple(VexoraPurple, VexoraViolet, "Q")
        "pixel_knight" -> Triple(VexoraGold, VexoraOrange, "K")
        "astro_scout" -> Triple(VexoraEmerald, VexoraCyan, "E")
        else -> Triple(VexoraElectricBlue, VexoraCyan, "V")
    }
    val frameBrush = when (frameId) {
        "frame_gold" -> Brush.linearGradient(listOf(VexoraGoldLight, VexoraGold, VexoraOrange))
        "frame_galaxy" -> Brush.linearGradient(listOf(VexoraPurple, VexoraCyan, VexoraViolet))
        "fx_aurora" -> Brush.linearGradient(listOf(VexoraEmerald, VexoraCyan, VexoraEmerald))
        "fx_spark" -> Brush.linearGradient(listOf(VexoraCyan, Color.White, VexoraElectricBlue))
        else -> Brush.linearGradient(listOf(VexoraCyan, VexoraElectricBlue, VexoraPurple))
    }

    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(8.dp, CircleShape, ambientColor = bgStart, spotColor = VexoraPurple)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(bgStart, bgEnd)))
                .border(2.8.dp, frameBrush, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp)
                    .fillMaxWidth(0.66f)
                    .height((size.value * 0.24f).dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.36f), Color.Transparent)
                        )
                    ),
            )
            if (useHeroPortrait && (avatarId.isBlank() || avatarId == "default" || avatarId == "vexora_hero")) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "Avatar de estudiante",
                    tint = Color.White,
                    modifier = Modifier.size((size.value * 0.5f).dp),
                )
            } else {
                Text(
                    text = glyph,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                    ),
                    color = Color.White,
                )
            }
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
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "level_ring_progress",
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            // Soft inner aura
            drawCircle(
                brush = Brush.radialGradient(listOf(VexoraCyan.copy(alpha = 0.26f), Color.Transparent)),
                radius = this.size.minDimension * 0.48f,
                center = center,
            )
            // Delicate 12-tick orbital gauge marks
            val outerR = this.size.minDimension / 2f - 1.dp.toPx()
            val innerR = outerR - 3.dp.toPx()
            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val sx = center.x + (kotlin.math.cos(angle) * innerR).toFloat()
                val sy = center.y + (sin(angle) * innerR).toFloat()
                val ex = center.x + (kotlin.math.cos(angle) * outerR).toFloat()
                val ey = center.y + (sin(angle) * outerR).toFloat()
                drawLine(
                    color = VexoraCyan.copy(alpha = 0.30f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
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
                brush = Brush.sweepGradient(listOf(VexoraCyan, VexoraElectricBlue, VexoraPurple, VexoraGold, VexoraCyan)),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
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
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_academy) else null
    Box(modifier = modifier.clip(RoundedCornerShape(22.dp))) {
        AsyncImage(
            model = R.drawable.img_hero_academy,
            contentDescription = "Ciudadela de Vexora Academy",
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        // Atmospheric gradient scrim so overlaid logo & buttons stay razor-sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to VexoraVoid.copy(alpha = 0.42f),
                            0.38f to VexoraAbyss.copy(alpha = 0.14f),
                            0.72f to VexoraVoid.copy(alpha = 0.56f),
                            1.0f to VexoraVoid.copy(alpha = 0.88f),
                        )
                    )
                )
        )
    }
}

@Composable
fun VexoraAiRobotMascot(modifier: Modifier = Modifier, size: Dp = 68.dp) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_vexora_ai_mascot) else null
    val infinite = rememberInfiniteTransition(label = "robot_bob")
    val dy by infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(2100), RepeatMode.Reverse),
        label = "robot_dy",
    )
    val glow by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "robot_glow",
    )
    Box(
        modifier = modifier
            .size(size)
            .offset { IntOffset(0, dy.dp.roundToPx()) }
            .shadow(10.dp, CircleShape, ambientColor = VexoraCyan.copy(alpha = glow), spotColor = VexoraPurple.copy(alpha = glow))
            .clip(CircleShape)
            .background(Color(0xFF0B1536))
            .border(
                width = 2.2.dp,
                brush = Brush.linearGradient(
                    listOf(VexoraCyan.copy(alpha = glow), VexoraPurple.copy(alpha = glow))
                ),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_vexora_ai_mascot,
            contentDescription = "Mascota robot VEXORA AI",
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
fun VexoraSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    badgeColor: Color = VexoraCyan,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = VexoraTextPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = VexoraTextSecondary,
                )
            }
        }
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun XpProgressBar(progress: Float, modifier: Modifier = Modifier, startColor: Color = VexoraEmerald, endColor: Color = VexoraCyan) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 520),
        label = "xp_bar_fill",
    )
    Box(
        modifier = modifier
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF0E1B3E))
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50)),
    ) {
        if (animated > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(startColor, endColor))),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.White.copy(alpha = 0.28f)),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.65f)),
                )
            }
        }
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

@Composable
fun VirtualTeacherAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    isActive: Boolean = false,
    accentColor: Color = VexoraCyan,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_maestro_virtual) else null
    val infinite = rememberInfiniteTransition(label = "teacher_aura")
    val glow by infinite.animateFloat(
        initialValue = if (isActive) 0.72f else 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(if (isActive) 650 else 1800), RepeatMode.Reverse),
        label = "teacher_glow",
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (isActive) 1.07f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "teacher_scale",
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .shadow(
                elevation = if (isActive) 18.dp else 10.dp,
                shape = CircleShape,
                ambientColor = accentColor.copy(alpha = glow),
                spotColor = VexoraGold.copy(alpha = glow),
            )
            .clip(CircleShape)
            .background(Color(0xFF050C24))
            .border(
                width = if (isActive) 3.dp else 2.2.dp,
                brush = Brush.linearGradient(
                    if (isActive) listOf(VexoraGoldLight, accentColor, VexoraPurple)
                    else listOf(accentColor.copy(alpha = glow), VexoraGold.copy(alpha = glow), VexoraPurple.copy(alpha = glow))
                ),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_maestro_virtual,
            contentDescription = "Maestro Virtual Vexora",
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
fun VoiceWaveVisualizer(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    color: Color = VexoraCyan,
) {
    val transition = rememberInfiniteTransition(label = "voice_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "wave_phase",
    )
    Row(
        modifier = modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val offsets = remember { listOf(0f, 1.1f, 2.2f, 3.3f, 4.4f) }
        offsets.forEach { offset ->
            val h = if (isActive) {
                (5f + 12f * ((sin(phase + offset) + 1f) / 2f)).dp
            } else {
                4.dp
            }
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(RoundedCornerShape(50))
                    .background(color.copy(alpha = if (isActive) 0.95f else 0.35f)),
            )
        }
    }
}

fun formatAiMarkdown(raw: String, boldColor: Color, codeColor: Color): androidx.compose.ui.text.AnnotatedString {
    return androidx.compose.ui.text.buildAnnotatedString {
        var i = 0
        while (i < raw.length) {
            when {
                raw.startsWith("**", i) -> {
                    val end = raw.indexOf("**", i + 2)
                    if (end > i + 2) {
                        val startPos = length
                        append(raw.substring(i + 2, end))
                        addStyle(
                            androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.ExtraBold, color = boldColor),
                            startPos,
                            length,
                        )
                        i = end + 2
                    } else {
                        append(raw[i])
                        i++
                    }
                }
                raw[i] == '`' -> {
                    val end = raw.indexOf('`', i + 1)
                    if (end > i + 1) {
                        val startPos = length
                        append(" ${raw.substring(i + 1, end)} ")
                        addStyle(
                            androidx.compose.ui.text.SpanStyle(
                                color = codeColor,
                                background = Color(0xFF0A1433),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            startPos,
                            length,
                        )
                        i = end + 1
                    } else {
                        append(raw[i])
                        i++
                    }
                }
                else -> {
                    append(raw[i])
                    i++
                }
            }
        }
    }
}

fun formatNumber(value: Long): String = String.format(Locale.getDefault(), "%,d", value)
