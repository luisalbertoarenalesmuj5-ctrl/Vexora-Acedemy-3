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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.core.VexoraVoicePrefs
import com.example.data.AcademyContent
import com.example.model.LevelCalculator
import com.example.model.StudentProfile
import com.example.model.WorldZone
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.components.subjectIcon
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
import kotlin.math.roundToInt

@Composable
fun WorldMapScreen(
    profile: StudentProfile,
    onEnterZoneSubject: (String) -> Unit,
    onStartZoneExam: (String) -> Unit,
    onOpenCodeLab: () -> Unit = {},
    onOpenAi: () -> Unit = {},
) {
    val context = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(context) {
        VexoraVoicePrefs.ensureLoaded(context)
    }
    val activeVoice by VexoraVoicePrefs.preset.collectAsStateWithLifecycle()
    val playerLevel = LevelCalculator.levelFromXp(profile.xp.toInt())
    val zones = AcademyContent.worldZones
    val totalLessons = AcademyContent.lessons.size
    val totalDone = AcademyContent.lessons.count { it.id in profile.completedLessonIds }
    val globalProgress = if (totalLessons == 0) 0f else totalDone.toFloat() / totalLessons.toFloat()
    val academyZones = remember(zones) { zones.filterNot { it.subjectId.startsWith("special_") } }
    val masteredIslands = remember(profile.completedLessonIds, academyZones) {
        academyZones.count { z ->
            val ls = AcademyContent.lessonsForSubject(z.subjectId)
            ls.isNotEmpty() && ls.all { it.id in profile.completedLessonIds }
        }
    }

    // Recommend the first unlocked academy zone that isn't yet 100% conquered
    val heroZoneId = remember(profile.completedLessonIds, playerLevel) {
        zones.firstOrNull { z ->
            !z.subjectId.startsWith("special_") &&
                playerLevel >= z.unlockLevel &&
                AcademyContent.lessonsForSubject(z.subjectId).any { it.id !in profile.completedLessonIds }
        }?.subjectId ?: zones.first().subjectId
    }

    var selectedZone by remember { mutableStateOf<WorldZone>(zones.firstOrNull { it.subjectId == heroZoneId } ?: zones.first()) }
    val pulse by rememberInfiniteTransition(label = "world_pulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "p",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header + Global World Mastery Bar
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mundo Vexora 3D", style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary)
                    Text("${zones.size} zonas interactivas • $masteredIslands/${academyZones.size} islas dominadas", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VexoraSurface,
                    modifier = Modifier.border(1.dp, VexoraGold, RoundedCornerShape(50)),
                ) {
                    Text(
                        "Nv. $playerLevel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = VexoraGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                XpProgressBar(globalProgress, Modifier.weight(1f), VexoraEmerald, VexoraGold)
                Text("$totalDone/$totalLessons lecciones", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
            }
        }

        // Scrollable Perspective Adventure World Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, VexoraCyan.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF050F26), Color(0xFF0B1C48), Color(0xFF1A1044)))),
        ) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_world_map) else null
            // Fixed parallax backdrop artwork
            AsyncImage(
                model = R.drawable.img_world_map,
                contentDescription = "Mapa del Mundo Vexora",
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                VexoraVoid.copy(alpha = 0.35f),
                                VexoraVoid.copy(alpha = 0.18f),
                                VexoraVoid.copy(alpha = 0.45f),
                            )
                        )
                    ),
            )

            // Tall scrollable adventure trail across all floating islands
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                val mapWidth = maxWidth
                val mapHeight = 960.dp
                val mapW = constraints.maxWidth.toFloat()
                val mapH = with(androidx.compose.ui.platform.LocalDensity.current) { mapHeight.toPx() }

                Box(modifier = Modifier.width(mapWidth).height(mapHeight)) {

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Winding glowing Bezier energy roads between consecutive islands
                        val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), phase = -pulse * 60f)
                        for (i in 0 until zones.lastIndex) {
                            val a = Offset(size.width * zones[i].xFraction, size.height * zones[i].yFraction)
                            val b = Offset(size.width * zones[i + 1].xFraction, size.height * zones[i + 1].yFraction)
                            val midY = (a.y + b.y) / 2f
                            val ctrl1 = Offset(a.x, midY)
                            val ctrl2 = Offset(b.x, midY)
                            val path = Path().apply {
                                moveTo(a.x, a.y)
                                cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, b.x, b.y)
                            }
                            // Soft outer glow
                            drawPath(
                                path = path,
                                color = zones[i].color.copy(alpha = 0.25f),
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                            )
                            // Animated energy stream
                            drawPath(
                                path = path,
                                color = Color.White.copy(alpha = 0.6f),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, pathEffect = dash),
                            )
                        }

                        // Glowing portal base platforms & progress arcs
                        zones.forEach { zone ->
                            val center = Offset(size.width * zone.xFraction, size.height * zone.yFraction)
                            val isSel = zone.subjectId == selectedZone.subjectId
                            val isSpecial = zone.subjectId.startsWith("special_")
                            val lessonList = if (isSpecial) emptyList() else AcademyContent.lessonsForSubject(zone.subjectId)
                            val doneCnt = lessonList.count { it.id in profile.completedLessonIds }
                            val prog = if (lessonList.isEmpty()) 0f else doneCnt.toFloat() / lessonList.size.toFloat()

                            // Island aura
                            drawOval(
                                brush = Brush.radialGradient(
                                    listOf(zone.color.copy(alpha = if (isSel) 0.72f else 0.42f), Color.Transparent),
                                    center = center,
                                    radius = 56.dp.toPx(),
                                ),
                                topLeft = Offset(center.x - 52.dp.toPx(), center.y - 24.dp.toPx()),
                                size = Size(104.dp.toPx(), 48.dp.toPx()),
                            )

                            // Selected pulsing target ring
                            if (isSel) {
                                drawCircle(
                                    color = VexoraGold.copy(alpha = 0.85f - pulse * 0.4f),
                                    radius = (34f + pulse * 12f).dp.toPx(),
                                    center = center,
                                    style = Stroke(width = 2.5.dp.toPx()),
                                )
                            }

                            // Mastery progress ring around academy islands
                            if (!isSpecial && prog > 0f) {
                                val ringR = 32.dp.toPx()
                                drawArc(
                                    color = if (prog >= 1f) VexoraGold else VexoraEmerald,
                                    startAngle = -90f,
                                    sweepAngle = 360f * prog,
                                    useCenter = false,
                                    topLeft = Offset(center.x - ringR, center.y - ringR),
                                    size = Size(ringR * 2f, ringR * 2f),
                                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                        }
                    }

                    // Render all interactive node pins
                    zones.forEach { zone ->
                        val locked = playerLevel < zone.unlockLevel
                        val isSpecial = zone.subjectId.startsWith("special_")
                        val isHeroHere = zone.subjectId == heroZoneId
                        val isSelected = selectedZone.subjectId == zone.subjectId
                        val subject = if (!isSpecial) AcademyContent.subjectById(zone.subjectId) else null
                        val lessonList = if (!isSpecial) AcademyContent.lessonsForSubject(zone.subjectId) else emptyList()
                        val doneCnt = lessonList.count { it.id in profile.completedLessonIds }
                        val mastered = !isSpecial && lessonList.isNotEmpty() && doneCnt == lessonList.size

                        val icon = when (zone.subjectId) {
                            "special_codelab" -> Icons.Default.Code
                            "special_ai" -> Icons.Default.Psychology
                            "special_exam" -> Icons.Default.EmojiEvents
                            else -> subjectIcon(subject?.iconKey ?: "code")
                        }
                        val shortLabel = when (zone.subjectId) {
                            "special_codelab" -> "Code Lab"
                            "special_ai" -> activeVoice.personaName
                            "special_exam" -> "Torre Final"
                            else -> subject?.shortName ?: zone.name
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset {
                                    val halfW = 60.dp.toPx()
                                    val halfH = 38.dp.toPx()
                                    val maxX = (mapW - 120.dp.toPx()).coerceAtLeast(0f)
                                    val maxY = (mapH - 96.dp.toPx()).coerceAtLeast(0f)
                                    IntOffset(
                                        x = (mapW * zone.xFraction - halfW).coerceIn(0f, maxX).roundToInt(),
                                        y = (mapH * zone.yFraction - halfH - (if (isHeroHere) 16.dp.toPx() else 0f)).coerceIn(0f, maxY).roundToInt(),
                                    )
                                }
                                .width(120.dp)
                                .testTag("world_zone_${zone.subjectId}")
                                .clickable { selectedZone = zone },
                        ) {
                            if (isHeroHere) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VexoraGold,
                                    modifier = Modifier.padding(bottom = 3.dp),
                                ) {
                                    Text(
                                        "¡AQUÍ!",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraVoid,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Box(contentAlignment = Alignment.TopEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isSpecial) 58.dp else 54.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                locked -> Color(0xCC1E293B)
                                                isSpecial -> VexoraVoid.copy(alpha = 0.92f)
                                                else -> zone.color
                                            }
                                        )
                                        .border(
                                            width = if (isSelected || mastered) 3.dp else 2.dp,
                                            color = when {
                                                isSelected -> VexoraGold
                                                mastered -> VexoraEmerald
                                                isSpecial -> zone.color
                                                else -> Color.White.copy(alpha = 0.85f)
                                            },
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (locked) Icons.Default.Lock else icon,
                                        contentDescription = zone.name,
                                        tint = when {
                                            locked -> Color.LightGray
                                            isSpecial -> zone.color
                                            else -> Color.White
                                        },
                                        modifier = Modifier.size(27.dp),
                                    )
                                }
                                if (mastered) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(VexoraEmerald)
                                            .border(1.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Default.CheckCircle, "Dominada", tint = VexoraVoid, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Surface(
                                color = VexoraVoid.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.border(
                                    width = if (isSelected) 1.2.dp else 0.7.dp,
                                    color = if (isSelected) VexoraGold else zone.color.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp),
                                ),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) VexoraGold else VexoraTextPrimary,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (!isSpecial && !locked) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Icon(Icons.Default.Star, null, tint = if (mastered) VexoraGold else VexoraCyan, modifier = Modifier.size(10.dp))
                                            Text(
                                                text = "$doneCnt/${lessonList.size}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (mastered) VexoraGold else VexoraCyan,
                                            )
                                        }
                                    } else if (locked) {
                                        Text("Nv. ${zone.unlockLevel}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Zone Interactive Info Card
        val unlocked = playerLevel >= selectedZone.unlockLevel
        val isSpecial = selectedZone.subjectId.startsWith("special_")
        val zoneLessons = if (isSpecial) emptyList() else AcademyContent.lessonsForSubject(selectedZone.subjectId)
        val zoneDone = zoneLessons.count { it.id in profile.completedLessonIds }

        GlassCard(glowColor = selectedZone.color) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedZone.name, style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                        Text(
                            text = if (isSpecial) "Zona especial • ${selectedZone.buildingName}"
                            else "${selectedZone.buildingName} • $zoneDone/${zoneLessons.size} lecciones",
                            style = MaterialTheme.typography.labelSmall,
                            color = selectedZone.color,
                        )
                    }
                    Surface(
                        color = (if (unlocked) VexoraEmerald else VexoraPurple).copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = if (unlocked) "Abierta" else "Nivel ${selectedZone.unlockLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) VexoraEmerald else VexoraPurple,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                if (!isSpecial && zoneLessons.isNotEmpty()) {
                    XpProgressBar(
                        progress = zoneDone.toFloat() / zoneLessons.size.toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                        startColor = selectedZone.color,
                        endColor = VexoraGold,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PersonPin, "Guía", tint = VexoraCyan, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${selectedZone.npcName}: \"${selectedZone.npcGreeting}\"", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (selectedZone.subjectId) {
                        "special_codelab" -> {
                            NeonGameButton(
                                text = "Abrir Arena de Código",
                                icon = Icons.Default.Code,
                                startColor = VexoraElectricBlue,
                                endColor = VexoraCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "enter_selected_zone_button",
                                onClick = onOpenCodeLab,
                            )
                        }
                        "special_ai" -> {
                            NeonGameButton(
                                text = "Entrar con ${activeVoice.personaName}",
                                icon = Icons.Default.Psychology,
                                startColor = VexoraGold,
                                endColor = activeVoice.accentColor,
                                textColor = VexoraVoid,
                                modifier = Modifier.weight(1f),
                                testTag = "enter_selected_zone_button",
                                onClick = onOpenAi,
                            )
                        }
                        "special_exam" -> {
                            NeonGameButton(
                                text = "Iniciar Examen Mixto",
                                icon = Icons.Default.EmojiEvents,
                                startColor = VexoraPurple,
                                endColor = VexoraCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "enter_selected_zone_button",
                                onClick = { onStartZoneExam("all") },
                            )
                        }
                        else -> {
                            NeonGameButton(
                                text = if (unlocked) "Jugar Lecciones" else "Nivel ${selectedZone.unlockLevel}",
                                icon = if (unlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                                enabled = unlocked,
                                startColor = selectedZone.color,
                                endColor = VexoraCyan,
                                modifier = Modifier.weight(1f),
                                testTag = "enter_selected_zone_button",
                                onClick = { onEnterZoneSubject(selectedZone.subjectId) },
                            )
                            NeonGameButton(
                                text = "Examen",
                                icon = Icons.Default.Quiz,
                                enabled = unlocked,
                                startColor = VexoraViolet,
                                endColor = selectedZone.color,
                                testTag = "zone_mission_button",
                                onClick = { onStartZoneExam(selectedZone.subjectId) },
                            )
                        }
                    }
                }
            }
        }
    }
}
