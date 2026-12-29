package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AcademyContent
import com.example.model.LevelCalculator
import com.example.model.StudentProfile
import com.example.model.WorldZone
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.subjectIcon
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid
import kotlin.math.roundToInt

@Composable
fun WorldMapScreen(
    profile: StudentProfile,
    onEnterZoneSubject: (String) -> Unit,
    onStartZoneExam: (String) -> Unit,
) {
    val playerLevel = LevelCalculator.levelFromXp(profile.xp.toInt())
    var selectedZone by remember { mutableStateOf<WorldZone>(AcademyContent.worldZones.first()) }
    val pulse by rememberInfiniteTransition(label = "world_pulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "p",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Mundo Vexora 3D", style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary)
                Text("Explora zonas, edificios, personajes y portales de misión", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
            }
            Surface(shape = RoundedCornerShape(50), color = VexoraSurface, modifier = Modifier.border(1.dp, VexoraGold, RoundedCornerShape(50))) {
                Text("Nivel $playerLevel", style = MaterialTheme.typography.labelMedium, color = VexoraGold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }

        // Interactive Perspective World Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, VexoraCyan.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF06102A), Color(0xFF0C1D4A), Color(0xFF1F1248)))
                )
        ) {
            val mapW = constraints.maxWidth.toFloat()
            val mapH = constraints.maxHeight.toFloat()
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_world_map) else null

            // Ultra-pro 3D floating-islands world artwork
            AsyncImage(
                model = R.drawable.img_world_map,
                contentDescription = "Mapa del Mundo Vexora",
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            // Soft cosmos vignette so pins and energy paths pop crisply
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                VexoraVoid.copy(alpha = 0.25f),
                                Color.Transparent,
                                VexoraVoid.copy(alpha = 0.35f),
                            )
                        )
                    )
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Subtle translucent horizon lines
                val gridColor = VexoraCyan.copy(alpha = 0.08f)
                for (i in 0..8) {
                    val y = size.height * (i / 8f)
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.8.dp.toPx())
                }
                for (i in 0..6) {
                    val topX = size.width * (0.2f + i * 0.1f)
                    val bottomX = size.width * (i / 6f)
                    drawLine(gridColor, Offset(topX, 0f), Offset(bottomX, size.height), strokeWidth = 1.dp.toPx())
                }

                // Glowing energy paths connecting the 7 islands
                val zones = AcademyContent.worldZones
                val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), phase = pulse * 48f)
                for (i in 0 until zones.lastIndex) {
                    val a = Offset(size.width * zones[i].xFraction, size.height * zones[i].yFraction)
                    val b = Offset(size.width * zones[i + 1].xFraction, size.height * zones[i + 1].yFraction)
                    drawLine(
                        color = zones[i].color.copy(alpha = 0.65f),
                        start = a,
                        end = b,
                        strokeWidth = 3.dp.toPx(),
                        pathEffect = dash,
                    )
                }

                // Glowing portals / floating island rings
                zones.forEach { zone ->
                    val center = Offset(size.width * zone.xFraction, size.height * zone.yFraction)
                    val isSel = zone.subjectId == selectedZone.subjectId
                    drawOval(
                        brush = Brush.radialGradient(
                            listOf(zone.color.copy(alpha = if (isSel) 0.6f else 0.3f), Color.Transparent),
                            center = center,
                            radius = 52.dp.toPx(),
                        ),
                        topLeft = Offset(center.x - 46.dp.toPx(), center.y - 24.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(92.dp.toPx(), 48.dp.toPx()),
                    )
                    if (isSel) {
                        drawCircle(
                            color = VexoraGold.copy(alpha = 0.7f - pulse * 0.35f),
                            radius = (34f + pulse * 10f).dp.toPx(),
                            center = center,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
            }

            // Interactive Zone Portal Nodes (safely clamped inside container bounds)
            AcademyContent.worldZones.forEach { zone ->
                val locked = playerLevel < zone.unlockLevel
                val subject = AcademyContent.subjectById(zone.subjectId)
                val isSelected = selectedZone.subjectId == zone.subjectId
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset {
                            val halfW = 54.dp.toPx()
                            val halfH = 38.dp.toPx()
                            val maxX = (mapW - 108.dp.toPx()).coerceAtLeast(0f)
                            val maxY = (mapH - 80.dp.toPx()).coerceAtLeast(0f)
                            IntOffset(
                                x = (mapW * zone.xFraction - halfW).coerceIn(0f, maxX).roundToInt(),
                                y = (mapH * zone.yFraction - halfH).coerceIn(0f, maxY).roundToInt(),
                            )
                        }
                        .width(108.dp)
                        .testTag("world_zone_${zone.subjectId}")
                        .clickable { selectedZone = zone },
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                if (locked) Color(0xCC1E293B)
                                else zone.color
                            )
                            .border(
                                width = if (isSelected) 3.dp else 1.8.dp,
                                color = if (isSelected) VexoraGold else Color.White.copy(alpha = 0.85f),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (locked) Icons.Default.Lock else subjectIcon(subject.iconKey),
                            contentDescription = zone.name,
                            tint = if (locked) Color.LightGray else Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Surface(
                        color = VexoraVoid.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(
                            width = if (isSelected) 1.dp else 0.6.dp,
                            color = if (isSelected) VexoraGold else Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp),
                        ),
                    ) {
                        Text(
                            text = subject.shortName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) VexoraGold else VexoraTextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        // Selected Zone Info & NPC Card
        val unlocked = playerLevel >= selectedZone.unlockLevel
        GlassCard(glowColor = selectedZone.color) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedZone.name, style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                        Text("Edificio: ${selectedZone.buildingName}", style = MaterialTheme.typography.labelSmall, color = selectedZone.color)
                    }
                    Surface(color = (if (unlocked) VexoraEmerald else VexoraPurple).copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                        Text(
                            text = if (unlocked) "Abierta" else "Nivel ${selectedZone.unlockLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) VexoraEmerald else VexoraPurple,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PersonPin, "Guía", tint = VexoraCyan, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${selectedZone.npcName}: \"${selectedZone.npcGreeting}\"", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGameButton(
                        text = if (unlocked) "Entrar a la Zona" else "Requiere Nivel ${selectedZone.unlockLevel}",
                        icon = if (unlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                        enabled = unlocked,
                        startColor = selectedZone.color,
                        endColor = VexoraCyan,
                        modifier = Modifier.weight(1f),
                        testTag = "enter_selected_zone_button",
                        onClick = { onEnterZoneSubject(selectedZone.subjectId) },
                    )
                    NeonGameButton(
                        text = "Misión Rápida",
                        icon = Icons.Default.Quiz,
                        enabled = unlocked,
                        startColor = VexoraPurple,
                        endColor = selectedZone.color,
                        testTag = "zone_mission_button",
                        onClick = { onStartZoneExam(selectedZone.subjectId) },
                    )
                }
            }
        }
    }
}
