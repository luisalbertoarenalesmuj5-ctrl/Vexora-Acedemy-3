package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.MaestroSpeed
import com.example.core.MaestroVoicePreset
import com.example.core.VexoraHeartsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraHearts
import com.example.core.rememberVexoraSpeaker
import com.example.core.rememberVexoraVoiceInput
import com.example.data.AcademyContent
import com.example.model.Certificate
import com.example.model.ExamResult
import com.example.model.LevelCalculator
import com.example.model.StudentProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.HeartsRow
import com.example.ui.components.NeonGameButton
import com.example.ui.components.VoiceWaveVisualizer
import com.example.ui.components.RadialLevelRing
import com.example.ui.components.XpProgressBar
import com.example.ui.components.formatNumber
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: StudentProfile,
    userEmail: String?,
    examResults: List<ExamResult>,
    certificates: List<Certificate>,
    isAdmin: Boolean,
    onUpdateName: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenFlashcards: () -> Unit = {},
    onOpenFocus: () -> Unit = {},
    onOpenNotes: () -> Unit = {},
    onReplayIntro: () -> Unit = {},
    onSignOut: () -> Unit,
) {
    val (level, into, needed) = LevelCalculator.currentLevelProgress(profile.xp.toInt())
    var showEditName by remember { mutableStateOf(false) }
    var activeCert by remember { mutableStateOf<Certificate?>(null) }
    val speaker = rememberVexoraSpeaker()
    val heartsState = rememberVexoraHearts()
    val studyState = rememberStudyToolsState()
    val voiceInput = rememberVexoraVoiceInput { /* permission check / setup only */ }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Identity & level card
            item {
                GlassCard(glowColor = VexoraCyan) {
                    Row(modifier = Modifier.padding(18.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        AvatarBadge(profile.avatarId, profile.equippedFrame, profile.equippedPet, size = 72.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary, modifier = Modifier.weight(1f, fill = false))
                                IconButton(onClick = { showEditName = true }) {
                                    Icon(Icons.Default.Edit, "Editar nombre", tint = VexoraCyan, modifier = Modifier.size(18.dp))
                                }
                            }
                            val insignia = com.example.model.MasteryRanks.forLevel(level)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = insignia.primaryColor.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, insignia.primaryColor.copy(alpha = 0.7f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = "Insignia ${insignia.title}",
                                        tint = insignia.accentColor,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${insignia.title} • Nivel $level",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = insignia.primaryColor,
                                    )
                                }
                            }
                            if (!userEmail.isNullOrBlank()) {
                                Text(userEmail, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            }
                            Text("XP Total: ${formatNumber(profile.xp)} • ${formatNumber(profile.coins)} monedas", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                        }
                        RadialLevelRing(level, into.toFloat() / needed.toFloat(), size = 72.dp)
                    }
                }
            }

            // Prestige Mastery Insignia Ladder (Principiante -> Básico -> Intermedio -> Avanzado -> Experto -> Ultra Experto -> Maestro Supremo)
            item {
                com.example.ui.components.MasteryInsigniaCard(level = level)
            }

            // Stats summary
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMiniCard("Lecciones", "${profile.completedLessonIds.size}/${AcademyContent.lessons.size}", VexoraCyan, Modifier.weight(1f))
                    StatMiniCard("Exámenes", "${profile.examsCompleted}", VexoraPurple, Modifier.weight(1f))
                    StatMiniCard("Retos", "${profile.codeChallengesCompleted.toInt().coerceAtMost(AcademyContent.codeChallenges.size)}/${AcademyContent.codeChallenges.size}", VexoraEmerald, Modifier.weight(1f))
                    StatMiniCard("Logros", "${profile.unlockedAchievements.size}/${AcademyContent.achievements.size}", VexoraGold, Modifier.weight(1f))
                }
            }

            // Live 5-Hearts Energy Card
            item {
                GlassCard(glowColor = if (heartsState.isLockedOut) VexoraRose else VexoraEmerald) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (heartsState.isLockedOut) "Corazones recargando" else "Energía de Corazones",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (heartsState.isLockedOut) VexoraRose else VexoraTextPrimary,
                                )
                                Text(
                                    text = if (heartsState.isLockedOut) {
                                        "Recuperas los 5 corazones en ${heartsState.formattedCountdown()}"
                                    } else {
                                        "${heartsState.hearts}/${VexoraHeartsManager.MAX_HEARTS} listos • Si pierdes los 5 esperas 5h"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (heartsState.isLockedOut) VexoraGold else VexoraEmerald,
                                )
                            }
                            HeartsRow(hearts = heartsState.hearts, maxHearts = VexoraHeartsManager.MAX_HEARTS, iconSize = 18.dp)
                        }
                        if (heartsState.isLockedOut) {
                            XpProgressBar(
                                progress = heartsState.rechargeProgress,
                                modifier = Modifier.fillMaxWidth(),
                                startColor = VexoraRose,
                                endColor = VexoraGold,
                            )
                        }
                    }
                }
            }

            // Weekly Focus Bar Chart + Quick Tools + 8-Academy Mastery Breakdown
            item {
                val week = studyState.last7Days()
                val maxMin = (week.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(studyState.dailyGoalMinutes.coerceAtLeast(10))
                val weekTotal = week.sumOf { it.minutes }
                GlassCard(glowColor = VexoraCyan) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.BarChart, null, tint = VexoraCyan)
                                Spacer(Modifier.width(8.dp))
                                Text("Analítica Semanal", style = MaterialTheme.typography.titleMedium, color = VexoraCyan)
                            }
                            Text("$weekTotal min (7 días)", style = MaterialTheme.typography.labelMedium, color = VexoraEmerald)
                        }

                        // Real 7-day bar chart via Canvas with daily goal marker
                        val goalMin = studyState.dailyGoalMinutes.coerceAtLeast(1)
                        val goalFraction = (goalMin.toFloat() / maxMin.toFloat()).coerceIn(0f, 1f)
                        Box(modifier = Modifier.fillMaxWidth().height(98.dp)) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 18.dp),
                            ) {
                                val goalY = size.height * (1f - goalFraction)
                                drawLine(
                                    color = VexoraGold.copy(alpha = 0.42f),
                                    start = androidx.compose.ui.geometry.Offset(0f, goalY),
                                    end = androidx.compose.ui.geometry.Offset(size.width, goalY),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().height(98.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                week.forEach { day ->
                                    val barFraction = (day.minutes.toFloat() / maxMin.toFloat()).coerceIn(0f, 1f)
                                    val metGoal = day.minutes >= goalMin
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                    ) {
                                        Text(
                                            text = if (day.minutes > 0) "${day.minutes}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (metGoal || day.isToday) VexoraGold else VexoraTextSecondary,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Canvas(modifier = Modifier.width(18.dp).height(54.dp)) {
                                            val h = (size.height * barFraction).coerceAtLeast(if (day.isToday) 6.dp.toPx() else 3.dp.toPx())
                                            drawRoundRect(
                                                color = VexoraBorder.copy(alpha = 0.35f),
                                                size = size,
                                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                            )
                                            drawRoundRect(
                                                brush = Brush.verticalGradient(
                                                    when {
                                                        metGoal -> listOf(VexoraEmerald, VexoraCyan)
                                                        day.isToday -> listOf(VexoraGold, VexoraCyan)
                                                        else -> listOf(VexoraCyan, VexoraPurple)
                                                    }
                                                ),
                                                topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - h),
                                                size = androidx.compose.ui.geometry.Size(size.width, h),
                                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = day.shortLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (day.isToday) VexoraCyan else VexoraTextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "Meta diaria: $goalMin min (línea punteada dorada)",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraTextSecondary,
                        )

                        // Quick launchers to new Pro tools
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexoraCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable(onClick = onOpenFlashcards),
                            ) {
                                Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Style, null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Flashcards", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexoraEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, VexoraEmerald.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable(onClick = onOpenFocus),
                            ) {
                                Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Timer, null, tint = VexoraEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Pomodoro", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexoraGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable(onClick = onOpenNotes),
                            ) {
                                Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MenuBook, null, tint = VexoraGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Notas", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }

                        // 8-Academy mastery breakdown
                        Text("Dominio por Academia", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AcademyContent.subjects.forEach { subject ->
                                val lessons = AcademyContent.lessonsForSubject(subject.id)
                                val done = lessons.count { it.id in profile.completedLessonIds }
                                val ratio = if (lessons.isEmpty()) 0f else done.toFloat() / lessons.size.toFloat()
                                val pct = (ratio * 100).toInt()
                                val (tierLabel, tierColor) = com.example.model.MasteryRanks.subjectTier(done, lessons.size)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = subject.shortName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = VexoraTextSecondary,
                                        modifier = Modifier.width(62.dp),
                                        maxLines = 1,
                                    )
                                    XpProgressBar(
                                        progress = ratio,
                                        modifier = Modifier.weight(1f).height(8.dp),
                                        startColor = subject.color,
                                        endColor = subject.accentColor,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = tierColor.copy(alpha = 0.16f),
                                        border = BorderStroke(0.7.dp, tierColor.copy(alpha = 0.55f)),
                                    ) {
                                        Text(
                                            text = tierLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = tierColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            maxLines = 1,
                                        )
                                    }
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = subject.accentColor,
                                        modifier = Modifier.width(32.dp),
                                        textAlign = TextAlign.End,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Favorite subjects
            item {
                GlassCard(glowColor = VexoraElectricBlue) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Materias favoritas", style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AcademyContent.subjects.forEach { subject ->
                                val fav = subject.id in profile.favoriteSubjects
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (fav) subject.color.copy(alpha = 0.35f) else VexoraVoid,
                                    border = BorderStroke(1.dp, if (fav) subject.color else VexoraBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable { onToggleFavorite(subject.id) },
                                ) {
                                    Text(subject.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Digital Diplomas PDF
            item {
                GlassCard(glowColor = VexoraGold) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.WorkspacePremium, null, tint = VexoraGold)
                                Spacer(Modifier.width(8.dp))
                                Text("Diplomas PDF (${certificates.size})", style = MaterialTheme.typography.titleMedium, color = VexoraGold)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VexoraCyan.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "PDF Real",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = VexoraCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (certificates.isEmpty()) {
                            Text(
                                "Completa una academia (Programación, Matemáticas, Comunicación, etc.), los Desafíos de Código o aprueba un examen con 80%+ para desbloquear tu Diploma PDF descargable.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VexoraTextSecondary,
                            )
                        } else {
                            certificates.forEach { cert ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = VexoraGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, VexoraGold),
                                    modifier = Modifier.fillMaxWidth().clickable { activeCert = cert },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cert.subjectName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = VexoraGold)
                                            Text("Código: ${cert.certificateCode} • ${cert.completedDate}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = VexoraCyan.copy(alpha = 0.22f),
                                        ) {
                                            Text(
                                                text = "Ver PDF »",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = VexoraCyan,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Exam History
            item {
                GlassCard(glowColor = VexoraPurple) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, null, tint = VexoraPurple)
                            Spacer(Modifier.width(8.dp))
                            Text("Historial de Exámenes (${examResults.size})", style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                        }
                        if (examResults.isEmpty()) {
                            Text("Todavía no has completado exámenes.", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                        } else {
                            examResults.take(8).forEach { r ->
                                val pct = if (r.totalQuestions > 0) ((r.score * 100) / r.totalQuestions).toInt() else 0
                                val badgeColor = when {
                                    pct >= 90 -> VexoraGold
                                    pct >= 60 -> VexoraEmerald
                                    else -> VexoraRose
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(r.title, style = MaterialTheme.typography.bodySmall, color = VexoraTextPrimary)
                                        Text("${r.score}/${r.totalQuestions} aciertos • +${r.xpEarned} XP", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = badgeColor.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                                    ) {
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeColor,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Audio & Permanent Virtual Maestro settings + Admin / Sign out
            item {
                GlassCard(glowColor = VexoraCyan) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Configuración y Maestro Virtual", style = MaterialTheme.typography.titleMedium, color = VexoraCyan)

                        // Permanently active Virtual Maestro toggle (cannot ever be turned off)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VexoraEmerald.copy(alpha = 0.14f),
                            border = BorderStroke(1.2.dp, VexoraEmerald.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth().testTag("settings_virtual_maestro_locked"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Default.RecordVoiceOver, contentDescription = "Maestro Virtual activo", tint = VexoraEmerald)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Maestro Virtual en lecciones",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = VexoraTextPrimary,
                                        )
                                        Icon(Icons.Default.Lock, contentDescription = "Siempre activo", tint = VexoraGold, modifier = Modifier.size(14.dp))
                                    }
                                    Text(
                                        text = "Siempre activo • Habla y te guía en cada lección (no se desactiva nunca).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraEmerald,
                                    )
                                }
                                Switch(
                                    checked = true,
                                    onCheckedChange = null,
                                    enabled = false,
                                    colors = SwitchDefaults.colors(
                                        disabledCheckedThumbColor = Color.White,
                                        disabledCheckedTrackColor = VexoraEmerald,
                                        disabledCheckedBorderColor = VexoraCyan,
                                    ),
                                    modifier = Modifier.testTag("settings_maestro_always_on_switch"),
                                )
                            }
                        }

                        // Android Microphone / Voice permission control
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VexoraVoid,
                            border = BorderStroke(1.dp, if (voiceInput.hasPermission) VexoraEmerald.copy(alpha = 0.6f) else VexoraGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Permiso de voz",
                                    tint = if (voiceInput.hasPermission) VexoraEmerald else VexoraGold,
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Permiso de voz (Android)", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                                    Text(
                                        text = voiceInput.statusMessage ?: if (voiceInput.hasPermission) {
                                            "Permitido • Puedes hablar con ${speaker.personaName} en lecciones, exámenes y chat."
                                        } else {
                                            "Activa el micrófono para hablar con ${speaker.personaName}."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (voiceInput.hasPermission) VexoraEmerald else VexoraGold,
                                    )
                                }
                                if (voiceInput.hasPermission) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Permitido", tint = VexoraEmerald)
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = VexoraGold.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, VexoraGold),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { voiceInput.requestPermission() }
                                            .testTag("settings_request_mic_button"),
                                    ) {
                                        Text(
                                            text = "Permitir",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraGold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Ultra Pro Voice Studio: Hombre / Mujer / Joven / Sabio / Futurista + Speed
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VexoraVoid,
                            border = BorderStroke(1.dp, speaker.preset.accentColor.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth().testTag("settings_voice_studio_card"),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Estudio de Voz • ${speaker.personaName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = speaker.preset.accentColor,
                                        )
                                        Text(
                                            text = if (speaker.spanishVoicesCount > 0) {
                                                "${speaker.preset.label} • ${speaker.speed.label} • ${speaker.spanishVoicesCount} voces ES listas"
                                            } else {
                                                "${speaker.preset.label} • ${speaker.speed.label} • Voz adaptable ES"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraTextSecondary,
                                        )
                                    }
                                    VoiceWaveVisualizer(
                                        isActive = speaker.isSpeaking,
                                        color = speaker.preset.accentColor,
                                    )
                                }

                                // Voice preset chips (Hombre, Mujer, Joven, Sabio, Futurista)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(MaestroVoicePreset.entries) { preset ->
                                        val selected = preset == speaker.preset
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) preset.accentColor.copy(alpha = 0.25f) else VexoraSurface,
                                            border = BorderStroke(1.2.dp, if (selected) preset.accentColor else VexoraBorder),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { speaker.selectPreset(preset, preview = true) }
                                                .testTag("settings_voice_preset_${preset.id}"),
                                        ) {
                                            Text(
                                                text = preset.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) Color.White else VexoraTextSecondary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            )
                                        }
                                    }
                                }

                                // Speed selector + test button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Velocidad:", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                        MaestroSpeed.entries.forEach { sp ->
                                            val active = sp == speaker.speed
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (active) speaker.preset.accentColor.copy(alpha = 0.25f) else VexoraSurface,
                                                border = BorderStroke(1.dp, if (active) speaker.preset.accentColor else VexoraBorder),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clickable { speaker.selectSpeed(sp, preview = true) }
                                                    .testTag("settings_voice_speed_${sp.id}"),
                                            ) {
                                                Text(
                                                    text = sp.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (active) Color.White else VexoraTextSecondary,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                                )
                                            }
                                        }
                                    }
                                    TextButton(
                                        modifier = Modifier.testTag("settings_test_voice_button"),
                                        onClick = {
                                            if (speaker.isSpeaking) {
                                                speaker.stop()
                                            } else {
                                                speaker.speak("settings_test_${speaker.preset.id}", speaker.preset.sampleText)
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (speaker.isSpeaking) Icons.Default.StopCircle else Icons.Default.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = if (speaker.isSpeaking) VexoraGold else speaker.preset.accentColor,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            if (speaker.isSpeaking) "Parar" else "Probar",
                                            color = if (speaker.isSpeaking) VexoraGold else speaker.preset.accentColor,
                                        )
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VolumeUp, null, tint = VexoraCyan)
                                Spacer(Modifier.width(8.dp))
                                Text("Efectos de sonido", color = VexoraTextPrimary)
                            }
                            Switch(checked = profile.soundEnabled, onCheckedChange = onToggleSound)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MusicNote, null, tint = VexoraPurple)
                                Spacer(Modifier.width(8.dp))
                                Text("Música ambiental", color = VexoraTextPrimary)
                            }
                            Switch(checked = profile.musicEnabled, onCheckedChange = onToggleMusic)
                        }
                        if (isAdmin) {
                            NeonGameButton(
                                text = "Abrir Panel de Administrador",
                                icon = Icons.Default.AdminPanelSettings,
                                startColor = VexoraViolet,
                                endColor = VexoraPurple,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "profile_admin_button",
                                onClick = onOpenAdmin,
                            )
                        }
                        NeonGameButton(
                            text = "Ver Presentación de Bienvenida",
                            icon = Icons.Default.AutoAwesome,
                            startColor = VexoraCyan,
                            endColor = VexoraPurple,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "replay_intro_button",
                            onClick = onReplayIntro,
                        )
                        NeonGameButton(
                            text = "Cerrar Sesión",
                            icon = Icons.AutoMirrored.Filled.Logout,
                            startColor = VexoraRose,
                            endColor = Color(0xFF9F1239),
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "sign_out_button",
                            onClick = onSignOut,
                        )
                        Text(
                            text = "Vexora Academy v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE}) • Edición Ultra Pro • 620,000 lecciones",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .testTag("profile_version_label"),
                        )
                    }
                }
            }
        }
    }

    if (showEditName) {
        var draft by remember { mutableStateOf(profile.displayName) }
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = VexoraSurface,
            title = { Text("Editar nombre de usuario", color = VexoraTextPrimary) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    label = { Text("Usuario") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder),
                )
            },
            confirmButton = {
                NeonGameButton(text = "Guardar", onClick = { onUpdateName(draft); showEditName = false })
            },
            dismissButton = { TextButton(onClick = { showEditName = false }) { Text("Cancelar", color = VexoraTextSecondary) } },
        )
    }

    activeCert?.let { cert ->
        com.example.ui.components.DiplomaPreviewDialog(
            cert = cert,
            onDismiss = { activeCert = null },
        )
    }
}

@Composable
private fun StatMiniCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(glowColor = color, modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = color, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary, maxLines = 1)
        }
    }
}
