package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MasteryInsignia
import com.example.model.MasteryRanks
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

/**
 * Custom vector crest shield emblem for the student's mastery insignia
 * (Básico, Intermedio, Avanzado, Experto, Ultra Experto, Maestro Supremo).
 */
@Composable
fun InsigniaShieldEmblem(
    insignia: MasteryInsignia,
    modifier: Modifier = Modifier,
    size: Dp = 66.dp,
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.04f)
                lineTo(w * 0.90f, h * 0.20f)
                lineTo(w * 0.84f, h * 0.62f)
                cubicTo(w * 0.78f, h * 0.82f, w * 0.62f, h * 0.92f, w * 0.5f, h * 0.97f)
                cubicTo(w * 0.38f, h * 0.92f, w * 0.22f, h * 0.82f, w * 0.16f, h * 0.62f)
                lineTo(w * 0.10f, h * 0.20f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(
                    listOf(insignia.primaryColor, insignia.accentColor, VexoraVoid),
                ),
            )
            drawPath(
                path = shield,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.88f), insignia.accentColor, insignia.primaryColor),
                ),
                style = Stroke(width = 2.6.dp.toPx()),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (insignia.minLevel >= 15) Icons.Default.WorkspacePremium else Icons.Default.MilitaryTech,
                contentDescription = "Insignia ${insignia.title}",
                tint = Color.White,
                modifier = Modifier.size((size.value * 0.42f).dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                repeat(insignia.stars.coerceAtMost(5)) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = VexoraGold,
                        modifier = Modifier.size((size.value * 0.13f).dp),
                    )
                }
            }
        }
    }
}

/**
 * Full Profile card displaying the student's current prestige insignia, progress toward
 * the next tier, and a scrollable horizontal ladder of every unlocked/locked insignia.
 */
@Composable
fun MasteryInsigniaCard(
    level: Int,
    modifier: Modifier = Modifier,
) {
    val current = MasteryRanks.forLevel(level)
    val next = MasteryRanks.nextForLevel(level)
    val tierProgress = if (next == null) {
        1f
    } else {
        val span = (next.minLevel - current.minLevel).coerceAtLeast(1)
        ((level - current.minLevel).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    GlassCard(glowColor = current.primaryColor, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                InsigniaShieldEmblem(insignia = current, size = 68.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "INSIGNIA DE MAESTRÍA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = current.accentColor,
                    )
                    Text(
                        text = current.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = VexoraTextPrimary,
                    )
                    Text(
                        text = current.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = VexoraTextSecondary,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (next != null) "Próxima insignia: ${next.title} (Nv. ${next.minLevel})" else "¡Rango máximo alcanzado!",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (next != null) VexoraCyan else VexoraGold,
                    )
                    Text(
                        text = "Nv. $level",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VexoraGold,
                    )
                }
                XpProgressBar(
                    progress = tierProgress,
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    startColor = current.primaryColor,
                    endColor = current.accentColor,
                )
            }

            // Complete insignia progression ladder
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MasteryRanks.tiers, key = { it.id }) { tier ->
                    val unlocked = level >= tier.minLevel
                    val isCurrent = tier.id == current.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isCurrent -> tier.primaryColor.copy(alpha = 0.24f)
                            unlocked -> VexoraVoid.copy(alpha = 0.9f)
                            else -> VexoraVoid.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            width = if (isCurrent) 1.6.dp else 0.9.dp,
                            color = when {
                                isCurrent -> tier.primaryColor
                                unlocked -> VexoraEmerald.copy(alpha = 0.55f)
                                else -> VexoraBorder
                            },
                        ),
                        modifier = Modifier.width(96.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (unlocked) Brush.linearGradient(listOf(tier.primaryColor, tier.accentColor))
                                        else Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF111827)))
                                    )
                                    .border(
                                        1.dp,
                                        if (unlocked) Color.White.copy(alpha = 0.65f) else VexoraBorder,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCurrent -> Icons.Default.WorkspacePremium
                                        unlocked -> Icons.Default.CheckCircle
                                        else -> Icons.Default.Lock
                                    },
                                    contentDescription = tier.title,
                                    tint = if (unlocked) Color.White else VexoraTextMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = tier.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                ),
                                color = if (unlocked) VexoraTextPrimary else VexoraTextMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                            Text(
                                text = "Nv. ${tier.minLevel}+",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = if (isCurrent) tier.accentColor else VexoraTextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
