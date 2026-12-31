package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

enum class LessonNodeVisualState {
    LOCKED,
    CURRENT,
    UNLOCKED,
    PASSED_YELLOW,
    PASSED_GREEN,
}

data class LessonPathNode(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val state: LessonNodeVisualState,
    val scoreBadge: String? = null,
    val xpHint: String = "",
)

/**
 * Original Vexora Cosmic-Orbital progressive lesson map (S-curve glowing Bézier energy rail,
 * 3D layered crystal orbs, pulsing current-node beacon, 2/3 Gold stars, 3/3 Emerald crown,
 * and obsidian locked nodes with candado).
 */
@Composable
fun VexoraLessonPathMap(
    nodes: List<LessonPathNode>,
    accentColor: Color,
    secondaryColor: Color,
    onNodeClick: (LessonPathNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (nodes.isEmpty()) return

    val infinite = rememberInfiniteTransition(label = "vexora_path_map")
    val pulse by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "node_pulse",
    )
    val dashPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rail_dash",
    )
    val orbitSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "current_orbit",
    )

    val rowHeightDp = 128.dp
    // Original Vexora orbital S-wave pattern (normalized -1..1)
    val wavePattern = listOf(0f, -0.54f, -0.74f, -0.44f, 0f, 0.44f, 0.74f, 0.54f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        val fullWidth = maxWidth
        val horizontalTravel = ((fullWidth - 132.dp) / 2f).coerceAtLeast(36.dp).coerceAtMost(135.dp)

        Column(modifier = Modifier.fillMaxWidth()) {
            nodes.forEachIndexed { idx, node ->
                val xFactor = wavePattern[idx % wavePattern.size]
                val nextXFactor = if (idx < nodes.lastIndex) wavePattern[(idx + 1) % wavePattern.size] else xFactor
                val offsetX = horizontalTravel * xFactor

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeightDp),
                ) {
                    // Glowing dual-layer Bézier rail connecting this node center to next node center
                    if (idx < nodes.lastIndex) {
                        val segmentUnlocked = node.state == LessonNodeVisualState.PASSED_GREEN ||
                            node.state == LessonNodeVisualState.PASSED_YELLOW ||
                            node.state == LessonNodeVisualState.UNLOCKED
                        val railColor = when (node.state) {
                            LessonNodeVisualState.PASSED_GREEN -> VexoraEmerald
                            LessonNodeVisualState.PASSED_YELLOW -> VexoraGold
                            LessonNodeVisualState.CURRENT, LessonNodeVisualState.UNLOCKED -> accentColor
                            LessonNodeVisualState.LOCKED -> VexoraBorder
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeightDp)
                                .offset(y = rowHeightDp / 2),
                        ) {
                            val centerX = size.width / 2f
                            val travelPx = horizontalTravel.toPx()
                            val startX = centerX + travelPx * xFactor
                            val endX = centerX + travelPx * nextXFactor
                            val startY = 0f
                            val endY = size.height
                            val ctrlY1 = size.height * 0.42f
                            val ctrlY2 = size.height * 0.58f

                            val path = Path().apply {
                                moveTo(startX, startY)
                                cubicTo(startX, ctrlY1, endX, ctrlY2, endX, endY)
                            }
                            if (segmentUnlocked) {
                                // Outer neon glow
                                drawPath(
                                    path = path,
                                    color = railColor.copy(alpha = 0.24f),
                                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                                )
                                // Animated energy dashed core
                                drawPath(
                                    path = path,
                                    color = railColor.copy(alpha = 0.9f),
                                    style = Stroke(
                                        width = 4.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 18f), -dashPhase),
                                    ),
                                )
                            } else {
                                // Dim dotted star-path for locked segments
                                drawPath(
                                    path = path,
                                    color = VexoraBorder.copy(alpha = 0.55f),
                                    style = Stroke(
                                        width = 3.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 16f), 0f),
                                    ),
                                )
                            }
                        }
                    }

                    // 3D Crystal Node + Stars + Beacon
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(x = offsetX),
                        contentAlignment = Alignment.Center,
                    ) {
                        val isCurrent = node.state == LessonNodeVisualState.CURRENT
                        val isGreen = node.state == LessonNodeVisualState.PASSED_GREEN
                        val isYellow = node.state == LessonNodeVisualState.PASSED_YELLOW
                        val isLocked = node.state == LessonNodeVisualState.LOCKED

                        val coreGradient = when (node.state) {
                            LessonNodeVisualState.PASSED_GREEN -> Brush.linearGradient(listOf(VexoraEmerald, Color(0xFF059669)))
                            LessonNodeVisualState.PASSED_YELLOW -> Brush.linearGradient(listOf(VexoraGold, VexoraAmber))
                            LessonNodeVisualState.CURRENT, LessonNodeVisualState.UNLOCKED -> Brush.linearGradient(listOf(accentColor, secondaryColor))
                            LessonNodeVisualState.LOCKED -> Brush.linearGradient(listOf(Color(0xFF282E42), Color(0xFF1A1E2E)))
                        }
                        val bevelColor = when (node.state) {
                            LessonNodeVisualState.PASSED_GREEN -> Color(0xFF047857)
                            LessonNodeVisualState.PASSED_YELLOW -> Color(0xFFB45309)
                            LessonNodeVisualState.CURRENT, LessonNodeVisualState.UNLOCKED -> secondaryColor.copy(alpha = 0.85f)
                            LessonNodeVisualState.LOCKED -> Color(0xFF0F121D)
                        }
                        val ringColor = when (node.state) {
                            LessonNodeVisualState.PASSED_GREEN -> VexoraEmerald
                            LessonNodeVisualState.PASSED_YELLOW -> VexoraGold
                            LessonNodeVisualState.CURRENT, LessonNodeVisualState.UNLOCKED -> accentColor
                            LessonNodeVisualState.LOCKED -> VexoraBorder
                        }

                        // Pulsing double halo + rotating orbit arc for the CURRENT active lesson
                        if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .scale(pulse)
                                    .clip(CircleShape)
                                    .background(ringColor.copy(alpha = 0.16f))
                                    .border(1.5.dp, ringColor.copy(alpha = 0.48f), CircleShape),
                            )
                            Canvas(modifier = Modifier.size(92.dp)) {
                                rotate(orbitSpin) {
                                    drawArc(
                                        color = VexoraCyan,
                                        startAngle = 0f,
                                        sweepAngle = 72f,
                                        useCenter = false,
                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                    drawArc(
                                        color = VexoraGold,
                                        startAngle = 180f,
                                        sweepAngle = 56f,
                                        useCenter = false,
                                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                }
                            }
                        }

                        // Column holding floating beacon + 3D orb + stars row
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isCurrent) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VexoraCyan,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier.padding(bottom = 4.dp),
                                ) {
                                    Text(
                                        text = "¡JUGAR!",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            letterSpacing = 0.6.sp,
                                        ),
                                        color = VexoraVoid,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                    )
                                }
                            } else {
                                Spacer(Modifier.height(14.dp))
                            }

                            // 3D layered button orb (minimum 48dp touch target -> 68dp!)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(68.dp)
                                    .testTag("path_node_${node.id}")
                                    .clickable { onNodeClick(node) },
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                // Bottom 3D bevel shadow lip
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(bevelColor),
                                )
                                // Top crystal face
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(coreGradient)
                                        .border(
                                            width = if (isCurrent || isGreen || isYellow) 2.dp else 1.dp,
                                            color = if (isLocked) VexoraBorder else Color.White.copy(alpha = 0.55f),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    // Top glossy 3D crystal specular highlight crescent
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(top = 4.dp)
                                            .width(34.dp)
                                            .height(11.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.White.copy(alpha = if (isLocked) 0.08f else 0.42f),
                                                        Color.Transparent,
                                                    )
                                                )
                                            ),
                                    )
                                    when {
                                        isLocked -> Icon(Icons.Default.Lock, "Bloqueada", tint = VexoraTextMuted, modifier = Modifier.size(26.dp))
                                        isGreen -> Icon(Icons.Default.EmojiEvents, "3/3 Perfecta", tint = Color.White, modifier = Modifier.size(28.dp))
                                        isYellow -> Icon(Icons.Default.Star, "2/3 Aprobada", tint = VexoraVoid, modifier = Modifier.size(30.dp))
                                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.PlayArrow, "Jugar", tint = Color.White, modifier = Modifier.size(24.dp))
                                            Text(
                                                text = "#${node.number}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 9.sp,
                                                ),
                                                color = Color.White.copy(alpha = 0.95f),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                                // Corner score pill badge (2/3 or 3/3)
                                if (!node.scoreBadge.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = VexoraVoid,
                                        border = BorderStroke(1.dp, ringColor),
                                        modifier = Modifier.align(Alignment.BottomEnd),
                                    ) {
                                        Text(
                                            text = node.scoreBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 9.sp,
                                            ),
                                            color = ringColor,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }

                            // Stars indicator under passed nodes
                            Row(
                                modifier = Modifier.padding(top = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(1.dp),
                            ) {
                                when {
                                    isGreen -> repeat(3) {
                                        Icon(Icons.Default.Star, null, tint = VexoraEmerald, modifier = Modifier.size(13.dp))
                                    }
                                    isYellow -> {
                                        repeat(2) {
                                            Icon(Icons.Default.Star, null, tint = VexoraGold, modifier = Modifier.size(13.dp))
                                        }
                                        Icon(Icons.Default.StarBorder, null, tint = VexoraGold.copy(alpha = 0.65f), modifier = Modifier.size(13.dp))
                                    }
                                    else -> Spacer(Modifier.height(13.dp))
                                }
                            }
                        }
                    }

                    // Side floating info pill placed cleanly on the opposite side of the node
                    val labelOnRight = xFactor <= 0f
                    val labelAlignment = if (labelOnRight) Alignment.CenterEnd else Alignment.CenterStart
                    val labelMaxW = (fullWidth / 2f - 48.dp).coerceIn(110.dp, 220.dp)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when (node.state) {
                            LessonNodeVisualState.PASSED_GREEN -> VexoraEmerald.copy(alpha = 0.14f)
                            LessonNodeVisualState.PASSED_YELLOW -> VexoraGold.copy(alpha = 0.14f)
                            LessonNodeVisualState.CURRENT -> accentColor.copy(alpha = 0.16f)
                            LessonNodeVisualState.UNLOCKED -> VexoraSurface.copy(alpha = 0.9f)
                            LessonNodeVisualState.LOCKED -> VexoraVoid.copy(alpha = 0.7f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = when (node.state) {
                                LessonNodeVisualState.PASSED_GREEN -> VexoraEmerald.copy(alpha = 0.6f)
                                LessonNodeVisualState.PASSED_YELLOW -> VexoraGold.copy(alpha = 0.6f)
                                LessonNodeVisualState.CURRENT -> accentColor.copy(alpha = 0.7f)
                                else -> VexoraBorder.copy(alpha = 0.5f)
                            },
                        ),
                        modifier = Modifier
                            .align(labelAlignment)
                            .padding(horizontal = 6.dp)
                            .widthIn(max = labelMaxW)
                            .clickable { onNodeClick(node) },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalAlignment = if (labelOnRight) Alignment.Start else Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = node.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = when (node.state) {
                                    LessonNodeVisualState.LOCKED -> VexoraTextMuted
                                    LessonNodeVisualState.PASSED_GREEN -> VexoraEmerald
                                    LessonNodeVisualState.PASSED_YELLOW -> VexoraGold
                                    else -> VexoraTextPrimary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = if (labelOnRight) TextAlign.Start else TextAlign.End,
                            )
                            Text(
                                text = node.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (node.state == LessonNodeVisualState.LOCKED) VexoraTextMuted.copy(alpha = 0.75f) else VexoraTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = if (labelOnRight) TextAlign.Start else TextAlign.End,
                            )
                        }
                    }
                }
            }
        }
    }
}
