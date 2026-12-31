package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextOverflow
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.MaestroVoicePreset
import com.example.core.VexoraHeartsManager
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraHearts
import com.example.core.rememberVexoraSpeaker
import com.example.core.rememberVexoraVoiceInput
import com.example.data.AcademyContent
import com.example.data.LessonBank
import com.example.data.MassiveCurriculumEngine
import com.example.model.CustomLesson
import com.example.model.InteractiveQuestion
import com.example.model.LessonContent
import com.example.model.StudentProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.HeartsHudPill
import com.example.ui.components.HeartsRow
import com.example.ui.components.LessonNodeVisualState
import com.example.ui.components.LessonPathNode
import com.example.ui.components.NeonGameButton
import com.example.ui.components.OutOfHeartsCard
import com.example.ui.components.VexoraLessonPathMap
import com.example.ui.components.VirtualTeacherAvatar
import com.example.ui.components.VoiceWaveVisualizer
import com.example.ui.components.XpProgressBar
import com.example.ui.components.subjectIcon
import com.example.ui.theme.VexoraAmber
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

@Composable
fun AcademiesHubScreen(
    profile: StudentProfile,
    onOpenSubject: (String) -> Unit,
    onOpenCodeLab: () -> Unit,
    onOpenExam: (String) -> Unit,
    onOpenMassiveLessons: (String) -> Unit = {},
) {
    val heartsState = rememberVexoraHearts()
    val studyState = rememberStudyToolsState()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                val totalLessons = AcademyContent.lessons.size
                val doneTotal = AcademyContent.lessons.count { it.id in profile.completedLessonIds }
                val overallProgress = if (totalLessons == 0) 0f else doneTotal.toFloat() / totalLessons.toFloat()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Academias de Vexora",
                                style = MaterialTheme.typography.headlineLarge,
                                color = VexoraTextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            HeartsHudPill(heartsState = heartsState)
                        }
                        Text(
                            "Juega y supera $totalLessons lecciones en ${AcademyContent.subjects.size} academias. ¡5 corazones: si pierdes los 5, esperas 5h!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VexoraTextSecondary,
                        )
                    }
                    GlassCard(glowColor = VexoraCyan) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val globalPct = (overallProgress * 100).toInt()
                            val diplomasUnlocked = AcademyContent.subjects.count { subj ->
                                val ls = AcademyContent.lessonsForSubject(subj.id)
                                ls.isNotEmpty() && ls.all { it.id in profile.completedLessonIds }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Progreso global • $globalPct%", style = MaterialTheme.typography.labelLarge, color = VexoraCyan)
                                Text("$doneTotal/$totalLessons lecc. • ${AcademyContent.questions.size} preg.", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                            }
                            XpProgressBar(overallProgress, Modifier.fillMaxWidth(), VexoraCyan, VexoraEmerald)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = VexoraGold, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Diplomas PDF: $diplomasUnlocked/${AcademyContent.subjects.size} academias",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VexoraGold,
                                    )
                                }
                                Text(
                                    text = "+ Code Lab y Exámenes ≥80%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraTextSecondary,
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGameButton(
                        text = "Editor de Código",
                        icon = Icons.Default.Code,
                        startColor = VexoraElectricBlue,
                        endColor = VexoraCyan,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_codelab_button",
                        onClick = onOpenCodeLab,
                    )
                    NeonGameButton(
                        text = "Examen Mixto",
                        icon = Icons.Default.Quiz,
                        startColor = VexoraViolet,
                        endColor = VexoraPurple,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_mixed_exam_button",
                        onClick = { onOpenExam("all") },
                    )
                }
            }
            item {
                val totalMassive = MassiveCurriculumEngine.TOTAL_LESSONS
                val doneMassive = studyState.totalMassiveCompleted
                GlassCard(
                    glowColor = VexoraGold,
                    modifier = Modifier.fillMaxWidth().testTag("hub_massive_lessons_banner"),
                    onClick = { onOpenMassiveLessons("all") },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(VexoraGold, VexoraAmber))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.LibraryBooks, "Biblioteca de 620,000 lecciones", tint = VexoraVoid, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "Biblioteca 620,000 Lecciones",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexoraGold,
                            )
                            Text(
                                "${MassiveCurriculumEngine.TOTAL_TRACK_COUNT} opciones × 20,000 lecciones • Mapa Vexora • $doneMassive/$totalMassive",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextSecondary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraGold,
                        ) {
                            Text(
                                "Abrir »",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexoraVoid,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
            items(AcademyContent.subjects, key = { it.id }) { subject ->
                val lessons = AcademyContent.lessonsForSubject(subject.id)
                val completed = lessons.count { it.id in profile.completedLessonIds }
                val progress = if (lessons.isEmpty()) 0f else completed.toFloat() / lessons.size.toFloat()
                val pct = (progress * 100).toInt()
                val statusLabel = when {
                    lessons.isNotEmpty() && completed == lessons.size -> "Diploma PDF ✓"
                    completed > 0 -> "$pct% en curso"
                    else -> "Nueva"
                }
                val statusColor = when {
                    lessons.isNotEmpty() && completed == lessons.size -> VexoraEmerald
                    completed > 0 -> subject.accentColor
                    else -> VexoraCyan
                }
                GlassCard(
                    glowColor = subject.color,
                    modifier = Modifier.fillMaxWidth().testTag("list_academy_${subject.id}"),
                    onClick = { onOpenSubject(subject.id) },
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(subject.color, subject.accentColor)))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(subjectIcon(subject.iconKey), subject.name, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = VexoraTextPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = statusColor.copy(alpha = 0.20f),
                                    border = BorderStroke(0.8.dp, statusColor.copy(alpha = 0.55f)),
                                ) {
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = statusColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(subject.description, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary, maxLines = 2)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                XpProgressBar(progress, Modifier.weight(1f), subject.color, subject.accentColor)
                                Text(
                                    text = "$completed/${lessons.size} • Solo +20k lecc.",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = VexoraCyan,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectDetailScreen(
    subjectId: String,
    profile: StudentProfile,
    customLessons: List<CustomLesson>,
    onBack: () -> Unit,
    onCompleteLesson: (lessonId: String, subjectId: String, xp: Int, coins: Int, isPython: Boolean, correctCount: Int, totalCount: Int) -> Unit,
    onOpenCodeLab: () -> Unit,
    onOpenExam: (String) -> Unit,
    onOpenFlashcards: (String) -> Unit = {},
    onOpenMassiveLessons: (String) -> Unit = {},
    onAskTeacher: (subjectId: String, prompt: String) -> Unit = { _, _ -> },
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(context) {
        com.example.core.VexoraVoicePrefs.ensureLoaded(context)
    }
    val activeVoice by com.example.core.VexoraVoicePrefs.preset.collectAsStateWithLifecycle()
    val subject = remember(subjectId) { AcademyContent.subjectById(subjectId) }
    val builtInLessons = remember(subjectId) { AcademyContent.lessonsForSubject(subjectId) }
    val extraLessons = remember(customLessons, subjectId) {
        customLessons.filter { it.subjectId == subjectId }.map {
            LessonContent(
                id = "custom_${it.id}",
                subjectId = it.subjectId,
                title = it.title,
                topic = "Extra",
                summary = it.summary,
                content = it.content,
                keyPoints = listOf("Creada por el administrador de Vexora Academy"),
                difficulty = it.difficulty,
                xpReward = it.xpReward.toInt(),
                coinsReward = it.coinsReward.toInt(),
            )
        }
    }
    val allLessons = builtInLessons + extraLessons
    val studyState = rememberStudyToolsState()
    val completedCount = builtInLessons.count { it.id in profile.completedLessonIds }
    val certificateUnlocked = builtInLessons.isNotEmpty() && completedCount == builtInLessons.size
    var activeLesson by remember { mutableStateOf<LessonContent?>(null) }
    var lockedNotice by remember { mutableStateOf<String?>(null) }
    var showMapMode by remember { mutableStateOf(true) }

    val heartsState = rememberVexoraHearts()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("subject_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subject.name, style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary)
                        Text(subject.worldZoneName, style = MaterialTheme.typography.labelMedium, color = subject.accentColor)
                    }
                    HeartsHudPill(heartsState = heartsState)
                }
            }

            item {
                GlassCard(glowColor = subject.color) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(subject.description, style = MaterialTheme.typography.bodyMedium, color = VexoraTextSecondary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            subject.topics.forEach { topic ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = subject.color.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, subject.color.copy(alpha = 0.5f)),
                                ) {
                                    Text(topic, style = MaterialTheme.typography.labelSmall, color = VexoraTextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                        if (certificateUnlocked) {
                            var showSubjectDiploma by remember { mutableStateOf(false) }
                            val subjectCert = remember(profile.displayName, subject.id, subject.name, profile.xp) {
                                val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                                com.example.model.Certificate(
                                    id = "cert_${subject.id}",
                                    certificateCode = "VX-${subject.id.take(4).uppercase(java.util.Locale.US)}-${profile.userId.take(4).uppercase(java.util.Locale.US)}",
                                    studentName = profile.displayName.ifBlank { "Estudiante" },
                                    subjectId = subject.id,
                                    subjectName = subject.name,
                                    levelReached = com.example.model.LevelCalculator.levelFromXp(profile.xp.toInt()).toLong(),
                                    completedDate = today,
                                )
                            }
                            Surface(
                                color = VexoraGold.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().clickable { showSubjectDiploma = true },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Default.WorkspacePremium, "Diploma PDF desbloqueado", tint = VexoraGold)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("¡Academia completada!", style = MaterialTheme.typography.labelLarge, color = VexoraGold)
                                        Text("Toca para ver, guardar o compartir tu Diploma PDF.", style = MaterialTheme.typography.labelSmall, color = VexoraTextPrimary)
                                    }
                                    Text("PDF »", style = MaterialTheme.typography.labelMedium, color = VexoraCyan)
                                }
                            }
                            if (showSubjectDiploma) {
                                com.example.ui.components.DiplomaPreviewDialog(
                                    cert = subjectCert,
                                    onDismiss = { showSubjectDiploma = false },
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonGameButton(
                                text = "Examen (${AcademyContent.questionsForSubject(subject.id).size})",
                                icon = Icons.Default.Quiz,
                                startColor = subject.color,
                                endColor = subject.accentColor,
                                modifier = Modifier.weight(1f),
                                testTag = "subject_exam_button",
                                onClick = { onOpenExam(subject.id) },
                            )
                            if (subject.id == "programacion") {
                                NeonGameButton(
                                    text = "Code Lab",
                                    icon = Icons.Default.Code,
                                    startColor = VexoraViolet,
                                    endColor = VexoraPurple,
                                    modifier = Modifier.weight(1f),
                                    testTag = "subject_codelab_button",
                                    onClick = onOpenCodeLab,
                                )
                            } else {
                                NeonGameButton(
                                    text = activeVoice.personaName,
                                    icon = Icons.Default.Psychology,
                                    startColor = VexoraViolet,
                                    endColor = activeVoice.accentColor,
                                    modifier = Modifier.weight(1f),
                                    testTag = "subject_teacher_button",
                                    onClick = { onAskTeacher(subject.id, "Soy estudiante de ${subject.name}. Dame una introducción motivadora y 3 consejos para dominarla.") },
                                )
                            }
                        }
                        NeonGameButton(
                            text = "Flashcards Pro (${builtInLessons.size} tarjetas)",
                            icon = androidx.compose.material.icons.Icons.Default.Style,
                            startColor = com.example.ui.theme.VexoraSurface,
                            endColor = subject.color,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "subject_flashcards_button",
                            onClick = { onOpenFlashcards(subject.id) },
                        )
                        NeonGameButton(
                            text = "20,000 Lecciones Ultra Pro »",
                            icon = Icons.Default.LibraryBooks,
                            startColor = VexoraGold,
                            endColor = VexoraAmber,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "subject_massive_lessons_button",
                            onClick = { onOpenMassiveLessons(subject.id) },
                        )
                    }
                }
            }

            item {
                val greenCount = allLessons.count { (studyState.lessonBestScores[it.id] ?: 0) >= 3 }
                val yellowCount = allLessons.count {
                    val s = studyState.lessonBestScores[it.id] ?: 0
                    (s == 2) || (s == 0 && it.id in profile.completedLessonIds)
                }
                val lockedCount = allLessons.indices.count { idx ->
                    if (idx == 0) false else {
                        val prev = allLessons[idx - 1]
                        (studyState.lessonBestScores[prev.id] ?: 0) < 2 && prev.id !in profile.completedLessonIds
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Mapa de Lecciones ($completedCount/${builtInLessons.size})", style = MaterialTheme.typography.titleLarge, color = VexoraTextPrimary)
                            Text("2/3 Amarillo • 3/3 Verde • Desbloqueo con candado", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (showMapMode) subject.color.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (showMapMode) subject.color else VexoraBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("subject_view_map_button").clickable { showMapMode = true },
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Map, "Vista mapa", tint = if (showMapMode) subject.color else VexoraTextSecondary, modifier = Modifier.size(16.dp))
                                    Text("Mapa", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (showMapMode) subject.color else VexoraTextSecondary)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (!showMapMode) subject.color.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (!showMapMode) subject.color else VexoraBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("subject_view_list_button").clickable { showMapMode = false },
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.ViewList, "Vista lista", tint = if (!showMapMode) subject.color else VexoraTextSecondary, modifier = Modifier.size(16.dp))
                                    Text("Lista", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (!showMapMode) subject.color else VexoraTextSecondary)
                                }
                            }
                        }
                    }
                    // Live Mastery Summary Strip
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = VexoraEmerald.copy(alpha = 0.14f), border = BorderStroke(1.dp, VexoraEmerald.copy(alpha = 0.5f)), modifier = Modifier.weight(1f)) {
                            Text("● 3/3: $greenCount", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraEmerald, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 7.dp))
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = VexoraGold.copy(alpha = 0.14f), border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.5f)), modifier = Modifier.weight(1f)) {
                            Text("● 2/3: $yellowCount", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraGold, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 7.dp))
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = VexoraSurface, border = BorderStroke(1.dp, VexoraBorder), modifier = Modifier.weight(1f)) {
                            Text("🔒 $lockedCount", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraTextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 7.dp))
                        }
                    }
                }
            }

            if (showMapMode) {
                item {
                    val pathNodes = allLessons.mapIndexed { index, lesson ->
                        val storedScore = studyState.lessonBestScores[lesson.id] ?: 0
                        val isLegacyDone = lesson.id in profile.completedLessonIds
                        val bestScore = when {
                            storedScore > 0 -> storedScore
                            isLegacyDone -> 2
                            else -> 0
                        }
                        val passed = bestScore >= 2 || isLegacyDone
                        val unlocked = if (index == 0) true else {
                            val prev = allLessons[index - 1]
                            val prevScore = studyState.lessonBestScores[prev.id] ?: 0
                            prevScore >= 2 || prev.id in profile.completedLessonIds
                        }
                        val visualState = when {
                            !unlocked -> LessonNodeVisualState.LOCKED
                            bestScore >= 3 -> LessonNodeVisualState.PASSED_GREEN
                            passed -> LessonNodeVisualState.PASSED_YELLOW
                            else -> LessonNodeVisualState.CURRENT
                        }
                        LessonPathNode(
                            id = lesson.id,
                            number = index + 1,
                            title = lesson.title,
                            subtitle = when (visualState) {
                                LessonNodeVisualState.LOCKED -> "Gana la #${index} (mín. 2/3)"
                                LessonNodeVisualState.PASSED_GREEN -> "3/3 ¡Perfecta!"
                                LessonNodeVisualState.PASSED_YELLOW -> "2/3 • Sube a 3/3"
                                else -> "Mín. 2/3 • +${lesson.xpReward} XP"
                            },
                            state = visualState,
                            scoreBadge = when (visualState) {
                                LessonNodeVisualState.PASSED_GREEN -> "3/3"
                                LessonNodeVisualState.PASSED_YELLOW -> "2/3"
                                else -> null
                            },
                        )
                    }
                    // Keep only the first unpassed unlocked node pulsing as CURRENT
                    val firstCurrentIdx = pathNodes.indexOfFirst { it.state == LessonNodeVisualState.CURRENT }
                    val polishedNodes = pathNodes.mapIndexed { idx, n ->
                        if (n.state == LessonNodeVisualState.CURRENT && idx != firstCurrentIdx) {
                            n.copy(state = LessonNodeVisualState.UNLOCKED)
                        } else {
                            n
                        }
                    }
                    GlassCard(glowColor = subject.color.copy(alpha = 0.55f), cornerRadius = 24.dp) {
                        VexoraLessonPathMap(
                            nodes = polishedNodes,
                            accentColor = subject.color,
                            secondaryColor = subject.accentColor,
                            onNodeClick = { clicked ->
                                val target = allLessons.getOrNull(clicked.number - 1) ?: return@VexoraLessonPathMap
                                if (clicked.state != LessonNodeVisualState.LOCKED) {
                                    activeLesson = target
                                } else {
                                    lockedNotice = "Esta lección tiene candado. Primero juega y gana la lección #${clicked.number - 1} (mínimo 2/3 respuestas correctas) para desbloquearla."
                                }
                            },
                        )
                    }
                }
            } else {
                itemsIndexed(allLessons, key = { _, lesson -> lesson.id }) { index, lesson ->
                    val storedScore = studyState.lessonBestScores[lesson.id] ?: 0
                    val isLegacyDone = lesson.id in profile.completedLessonIds
                    val bestScore = when {
                        storedScore > 0 -> storedScore
                        isLegacyDone -> 2
                        else -> 0
                    }
                    val passed = bestScore >= 2 || isLegacyDone
                    val unlocked = if (index == 0) true else {
                        val prev = allLessons[index - 1]
                        val prevScore = studyState.lessonBestScores[prev.id] ?: 0
                        prevScore >= 2 || prev.id in profile.completedLessonIds
                    }
                    val isPerfect = bestScore >= 3
                    val cardGlow = when {
                        !unlocked -> VexoraBorder
                        isPerfect -> VexoraEmerald
                        passed -> VexoraGold
                        else -> subject.color
                    }
                    val iconBg = when {
                        !unlocked -> VexoraBorder.copy(alpha = 0.25f)
                        isPerfect -> VexoraEmerald.copy(alpha = 0.24f)
                        passed -> VexoraGold.copy(alpha = 0.24f)
                        else -> subject.color.copy(alpha = 0.22f)
                    }
                    val iconTint = when {
                        !unlocked -> VexoraTextSecondary.copy(alpha = 0.65f)
                        isPerfect -> VexoraEmerald
                        passed -> VexoraGold
                        else -> subject.accentColor
                    }
                    val statusLabel = when {
                        !unlocked -> "🔒 Bloqueada • Gana la lección #$index (mín. 2/3) para desbloquear"
                        isPerfect -> "3/3 • ¡Perfecta! (Verde) • Repasar para +35 XP"
                        passed -> "2/3 • Aprobada (Amarillo) • ¡Sube a 3/3 para Verde!"
                        else -> "${lesson.difficulty} • Sin candado • Mín. 2/3 para avanzar"
                    }
                    GlassCard(
                        glowColor = cardGlow,
                        modifier = Modifier.testTag("lesson_card_${lesson.id}"),
                        onClick = {
                            if (unlocked) {
                                activeLesson = lesson
                            } else {
                                lockedNotice = "Esta lección tiene candado. Primero juega y gana la lección #$index (mínimo 2/3 respuestas correctas) para desbloquearla."
                            }
                        },
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(iconBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = when {
                                        !unlocked -> Icons.Default.Lock
                                        passed -> Icons.Default.CheckCircle
                                        else -> Icons.Default.PlayArrow
                                    },
                                    contentDescription = when {
                                        !unlocked -> "Bloqueada"
                                        isPerfect -> "3/3 Perfecta"
                                        passed -> "2/3 Aprobada"
                                        else -> "Jugar ${lesson.title}"
                                    },
                                    tint = iconTint,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    "${index + 1}. ${lesson.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (!unlocked) VexoraTextSecondary else VexoraTextPrimary,
                                )
                                Text(lesson.summary, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (passed) FontWeight.Bold else FontWeight.Normal),
                                    color = when {
                                        !unlocked -> VexoraTextSecondary.copy(alpha = 0.7f)
                                        isPerfect -> VexoraEmerald
                                        passed -> VexoraGold
                                        else -> VexoraCyan
                                    },
                                )
                            }
                            if (passed) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = (if (isPerfect) VexoraEmerald else VexoraGold).copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, if (isPerfect) VexoraEmerald else VexoraGold),
                                ) {
                                    Text(
                                        text = if (isPerfect) "3/3" else "2/3",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        color = if (isPerfect) VexoraEmerald else VexoraGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Solo ${subject.name} (+20,000 lecciones)",
                        style = MaterialTheme.typography.titleLarge,
                        color = VexoraGold,
                    )
                    Text(
                        "Exclusivamente ${subject.name} • 4 niveles en mapa orbital • XP solo con desafío (mín. 2/3).",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraTextSecondary,
                    )
                }
            }

            val previewNums = listOf(1, 2, 5001, 10001, 15001, 20000)
            items(previewNums, key = { "preview_${subject.id}_$it" }) { num ->
                val ml = MassiveCurriculumEngine.lessonAt(subject.id, num)
                val doneMassive = studyState.massiveCompletedBySubject[subject.id].orEmpty()
                val isPreviewDone = num in doneMassive
                val isPreviewUnlocked = num == 1 || (num - 1) in doneMassive
                GlassCard(
                    glowColor = when {
                        isPreviewDone -> VexoraEmerald
                        isPreviewUnlocked -> VexoraGold
                        else -> VexoraBorder
                    },
                    onClick = { onOpenMassiveLessons(subject.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isPreviewDone -> VexoraEmerald.copy(alpha = 0.22f)
                                        isPreviewUnlocked -> VexoraGold.copy(alpha = 0.22f)
                                        else -> VexoraBorder.copy(alpha = 0.22f)
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!isPreviewUnlocked) {
                                Icon(Icons.Default.Lock, "Bloqueada", tint = VexoraTextSecondary, modifier = Modifier.size(20.dp))
                            } else {
                                Text(
                                    text = "#$num",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = if (isPreviewDone) VexoraEmerald else VexoraGold,
                                    maxLines = 1,
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(ml.title, style = MaterialTheme.typography.titleSmall, color = if (isPreviewUnlocked) VexoraTextPrimary else VexoraTextSecondary, maxLines = 1)
                            Text(
                                if (isPreviewUnlocked) "${ml.difficulty} • Desafío mín. 2/3 (+${ml.xpReward} XP)"
                                else "🔒 Bloqueada • Supera el desafío #${num - 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextSecondary,
                            )
                        }
                        Icon(if (isPreviewUnlocked) Icons.Default.LibraryBooks else Icons.Default.Lock, "Estado", tint = if (isPreviewUnlocked) VexoraGold else VexoraTextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            item {
                NeonGameButton(
                    text = "Abrir las 20,000 lecciones de ${subject.name} »",
                    icon = Icons.Default.LibraryBooks,
                    startColor = VexoraGold,
                    endColor = VexoraAmber,
                    textColor = VexoraVoid,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "subject_bottom_massive_button",
                    onClick = { onOpenMassiveLessons(subject.id) },
                )
            }
        }
    }

    lockedNotice?.let { msg ->
        AlertDialog(
            onDismissRequest = { lockedNotice = null },
            containerColor = VexoraSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Lock, null, tint = VexoraGold)
                    Text("Lección con candado", style = MaterialTheme.typography.titleLarge, color = VexoraTextPrimary)
                }
            },
            text = { Text(msg, style = MaterialTheme.typography.bodyMedium, color = VexoraTextSecondary) },
            confirmButton = {
                NeonGameButton(
                    text = "Entendido",
                    startColor = VexoraGold,
                    endColor = VexoraAmber,
                    textColor = VexoraVoid,
                    onClick = { lockedNotice = null },
                )
            },
        )
    }

    activeLesson?.let { lesson ->
        val alreadyDone = lesson.id in profile.completedLessonIds
        InteractiveLessonPlayDialog(
            lesson = lesson,
            subjectColor = subject.accentColor,
            alreadyDone = alreadyDone,
            onDismiss = { activeLesson = null },
            onAskTeacher = { prompt ->
                activeLesson = null
                onAskTeacher(lesson.subjectId, prompt)
            },
            onPassedChallenge = { correct, total ->
                onCompleteLesson(lesson.id, lesson.subjectId, lesson.xpReward, lesson.coinsReward, lesson.isPythonLesson, correct, total)
            },
        )
    }
}

private enum class LessonPhase { STUDY, PLAY, RESULT }

@Composable
private fun InteractiveLessonPlayDialog(
    lesson: LessonContent,
    subjectColor: Color,
    alreadyDone: Boolean,
    onDismiss: () -> Unit,
    onAskTeacher: (String) -> Unit,
    onPassedChallenge: (correct: Int, total: Int) -> Unit,
) {
    val context = LocalContext.current
    val heartsState = rememberVexoraHearts()
    val challenges: List<InteractiveQuestion> = remember(lesson.id) {
        LessonBank.questionsForLesson(lesson.id, lesson.subjectId)
    }
    var phase by remember(lesson.id) { mutableStateOf(LessonPhase.STUDY) }
    var currentIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var correctCount by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id, currentIndex) { mutableIntStateOf(-1) }
    var answered by remember(lesson.id, currentIndex) { mutableStateOf(false) }
    var showHint by remember(lesson.id, currentIndex) { mutableStateOf(false) }
    var rewardSubmitted by remember(lesson.id) { mutableStateOf(false) }

    fun restartChallenge() {
        if (VexoraHeartsManager.refresh(context).isLockedOut) return
        currentIndex = 0
        correctCount = 0
        selectedOption = -1
        answered = false
        showHint = false
        rewardSubmitted = false
        phase = LessonPhase.PLAY
    }

    val currentQ = challenges.getOrNull(currentIndex)
    val passed = correctCount >= LessonBank.MIN_PASS_CORRECT
    val showOutOfHearts = heartsState.isLockedOut && !(phase == LessonPhase.RESULT && passed)

    // Virtual Maestro is ALWAYS active inside every lesson (permanently ON, cannot be disabled)
    val speaker = rememberVexoraSpeaker()
    val voiceInput = rememberVexoraVoiceInput { spokenText ->
        speaker.stop()
        onAskTeacher("Estoy estudiando la lección '${lesson.title}' (${lesson.topic}). Mi pregunta por voz es: $spokenText")
    }

    val currentNarration: Pair<String, String> = remember(lesson.id, phase, currentIndex, answered, showHint, correctCount, speaker.personaName) {
        when (phase) {
            LessonPhase.STUDY -> "${lesson.id}_study" to
                "Hola, soy ${speaker.personaName}. Bienvenido a ${lesson.title}. ${lesson.content}. Cuando estés listo, toca Jugar Desafío para ganar tu experiencia."
            LessonPhase.PLAY -> {
                val q = currentQ
                when {
                    q == null -> "${lesson.id}_empty" to ""
                    answered -> {
                        val wasRight = selectedOption == q.correctIndex
                        "${lesson.id}_ans_$currentIndex" to
                            (if (wasRight) "¡Excelente respuesta! " else "Casi lo logras. ") + q.explanation
                    }
                    showHint -> "${lesson.id}_hint_$currentIndex" to "Aquí tienes una pista: ${q.hint}"
                    else -> "${lesson.id}_q_$currentIndex" to
                        "Pregunta ${currentIndex + 1}. ${q.prompt}"
                }
            }
            LessonPhase.RESULT -> "${lesson.id}_res_$passed" to if (passed) {
                "¡Felicidades! Lograste $correctCount de ${challenges.size} aciertos y ganaste tus recompensas."
            } else {
                "Lograste $correctCount de ${challenges.size}. Necesitas al menos ${LessonBank.MIN_PASS_CORRECT} aciertos para ganar experiencia. Repasa conmigo y vuelve a intentarlo."
            }
        }
    }

    // Auto-speak whenever entering a lesson phase, question, hint, or feedback
    LaunchedEffect(currentNarration.first) {
        if (currentNarration.second.isNotBlank()) {
            speaker.speak(currentNarration.first, currentNarration.second)
        }
    }

    AlertDialog(
        onDismissRequest = {
            speaker.stop()
            onDismiss()
        },
        containerColor = VexoraSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = when (phase) {
                        LessonPhase.STUDY -> lesson.title
                        LessonPhase.PLAY -> "Desafío ${currentIndex + 1}/${challenges.size}"
                        LessonPhase.RESULT -> if (passed) "¡Desafío Superado!" else "¡Sigue Practicando!"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = when (phase) {
                        LessonPhase.RESULT -> if (passed) VexoraEmerald else VexoraAmber
                        else -> VexoraTextPrimary
                    },
                )
                Text(
                    text = "${lesson.topic} • ${lesson.difficulty}",
                    style = MaterialTheme.typography.labelSmall,
                    color = subjectColor,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Always-on speaking Virtual Maestro bar inside every lesson (Ultra Pro Voice Studio)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VexoraVoid,
                    border = BorderStroke(
                        1.2.dp,
                        when {
                            voiceInput.isListening -> VexoraGold
                            speaker.isSpeaking -> speaker.preset.accentColor
                            else -> speaker.preset.accentColor.copy(alpha = 0.7f)
                        },
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("lesson_virtual_maestro_bar"),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            VirtualTeacherAvatar(
                                size = 40.dp,
                                isActive = speaker.isSpeaking || voiceInput.isListening,
                                accentColor = speaker.preset.accentColor,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(speaker.personaName, style = MaterialTheme.typography.labelLarge, color = VexoraGold)
                                    Icon(Icons.Default.Lock, contentDescription = "Siempre activo", tint = VexoraEmerald, modifier = Modifier.size(12.dp))
                                    VoiceWaveVisualizer(isActive = speaker.isSpeaking || voiceInput.isListening, color = speaker.preset.accentColor)
                                }
                                Text(
                                    text = when {
                                        voiceInput.isListening -> "Escuchando tu voz..."
                                        speaker.isSpeaking -> "Hablando (${speaker.preset.label})..."
                                        else -> "Siempre activo • Voz ${speaker.preset.label}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (voiceInput.isListening) VexoraGold else if (speaker.isSpeaking) VexoraEmerald else speaker.preset.accentColor,
                                )
                            }
                            IconButton(
                                modifier = Modifier.testTag("lesson_maestro_repeat_voice"),
                                onClick = {
                                    if (speaker.isSpeaking) {
                                        speaker.stop()
                                    } else {
                                        speaker.speak(currentNarration.first, currentNarration.second)
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (speaker.isSpeaking) Icons.Default.StopCircle else Icons.Default.VolumeUp,
                                    contentDescription = if (speaker.isSpeaking) "Parar voz" else "Repetir explicación",
                                    tint = if (speaker.isSpeaking) VexoraGold else VexoraCyan,
                                )
                            }
                            IconButton(
                                modifier = Modifier.testTag("lesson_maestro_mic_button"),
                                onClick = {
                                    speaker.stop()
                                    voiceInput.toggleListening()
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Hablar con ${speaker.personaName}",
                                    tint = if (voiceInput.isListening) VexoraRose else if (voiceInput.hasPermission) VexoraEmerald else VexoraGold,
                                )
                            }
                        }
                        // Compact voice switcher inside every lesson (Hombre / Mujer / Joven / Sabio / IA)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(MaestroVoicePreset.entries) { preset ->
                                val selected = preset == speaker.preset
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) preset.accentColor.copy(alpha = 0.25f) else VexoraSurface,
                                    border = BorderStroke(1.dp, if (selected) preset.accentColor else VexoraBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { speaker.selectPreset(preset, preview = true) }
                                        .testTag("lesson_voice_preset_${preset.id}"),
                                ) {
                                    Text(
                                        text = preset.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White else VexoraTextSecondary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        if (!voiceInput.statusMessage.isNullOrBlank()) {
                            Text(
                                text = voiceInput.statusMessage!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (voiceInput.hasPermission) VexoraCyan else VexoraGold,
                            )
                        }
                    }
                }

                if (showOutOfHearts) {
                    OutOfHeartsCard(
                        heartsState = heartsState,
                        onOpenTeacher = {
                            speaker.stop()
                            onAskTeacher("Me quedé sin corazones mientras estudiaba '${lesson.title}' (${lesson.topic}). ¡Explícame los puntos clave para volver más fuerte!")
                        },
                    )
                } else when (phase) {
                    LessonPhase.STUDY -> {
                        Text(lesson.content, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                        Surface(
                            color = VexoraVoid,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VexoraBorder),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Puntos clave para ganar el desafío:", style = MaterialTheme.typography.labelLarge, color = VexoraGold)
                                lesson.keyPoints.forEach { pt ->
                                    Text("• $pt", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                                }
                            }
                        }
                        Surface(
                            color = VexoraCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "Para ganar XP responde bien al menos ${LessonBank.MIN_PASS_CORRECT}/${challenges.size}. Cada error quita 1 corazón (tienes ${heartsState.hearts}/${VexoraHeartsManager.MAX_HEARTS}).",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraCyan,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }

                    LessonPhase.PLAY -> {
                        if (currentQ != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Aciertos: $correctCount/${challenges.size}", style = MaterialTheme.typography.labelMedium, color = VexoraEmerald)
                                HeartsRow(hearts = heartsState.hearts, maxHearts = VexoraHeartsManager.MAX_HEARTS, iconSize = 18.dp)
                            }
                            XpProgressBar(
                                progress = (currentIndex + if (answered) 1 else 0).toFloat() / challenges.size.toFloat(),
                                modifier = Modifier.fillMaxWidth(),
                                startColor = VexoraPurple,
                                endColor = VexoraCyan,
                            )
                            Text(currentQ.prompt, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = VexoraTextPrimary)

                            currentQ.options.forEachIndexed { idx, opt ->
                                val isRight = idx == currentQ.correctIndex
                                val bg = when {
                                    answered && isRight -> VexoraEmerald.copy(alpha = 0.25f)
                                    answered && idx == selectedOption && !isRight -> VexoraRose.copy(alpha = 0.25f)
                                    idx == selectedOption -> VexoraCyan.copy(alpha = 0.22f)
                                    else -> VexoraVoid
                                }
                                val border = when {
                                    answered && isRight -> VexoraEmerald
                                    answered && idx == selectedOption && !isRight -> VexoraRose
                                    idx == selectedOption -> VexoraCyan
                                    else -> VexoraBorder
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(1.2.dp, border),
                                    modifier = Modifier.fillMaxWidth().clickable(enabled = !answered) { selectedOption = idx },
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary, modifier = Modifier.padding(12.dp))
                                }
                            }

                            if (!answered) {
                                TextButton(onClick = { showHint = !showHint }) {
                                    Icon(Icons.Default.Lightbulb, null, tint = VexoraGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (showHint) "Ocultar pista" else "Ver pista", color = VexoraGold)
                                }
                                if (showHint) {
                                    Text("💡 ${currentQ.hint}", style = MaterialTheme.typography.bodySmall, color = VexoraCyan)
                                }
                            } else {
                                val wasRight = selectedOption == currentQ.correctIndex
                                Surface(
                                    color = (if (wasRight) VexoraEmerald else VexoraRose).copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        text = (if (wasRight) "✅ ¡Correcto! " else "❌ Incorrecto. ") + currentQ.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexoraTextPrimary,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }
                    }

                    LessonPhase.RESULT -> {
                        val perfect = correctCount >= challenges.size
                        val estXp = when {
                            !passed -> 0
                            alreadyDone -> if (perfect) 35 else 20
                            perfect -> lesson.xpReward + 25
                            else -> (lesson.xpReward * 0.75).toInt().coerceAtLeast(40)
                        }
                        val estCoins = when {
                            !passed -> 0
                            alreadyDone -> if (perfect) 20 else 10
                            perfect -> lesson.coinsReward + 15
                            else -> (lesson.coinsReward * 0.75).toInt().coerceAtLeast(25)
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (passed) Icons.Default.EmojiEvents else Icons.Default.Refresh,
                                contentDescription = null,
                                tint = when {
                                    correctCount >= challenges.size -> VexoraEmerald
                                    passed -> VexoraGold
                                    else -> VexoraAmber
                                },
                                modifier = Modifier.size(56.dp),
                            )
                            Text(
                                text = "$correctCount / ${challenges.size} respuestas correctas",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexoraTextPrimary,
                            )
                            Text(
                                text = when {
                                    correctCount >= challenges.size -> "¡VERDE 3/3 Perfecto! +$estXp XP y +$estCoins monedas • Siguiente lección desbloqueada."
                                    passed -> "¡AMARILLO 2/3 Aprobada! +$estXp XP y +$estCoins monedas • Siguiente lección desbloqueada (juega otra vez para 3/3 Verde)."
                                    else -> "Necesitas al menos ${LessonBank.MIN_PASS_CORRECT}/${challenges.size} para desbloquear la siguiente lección y ganar XP."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = when {
                                    correctCount >= challenges.size -> VexoraEmerald
                                    passed -> VexoraGold
                                    else -> VexoraRose
                                },
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (showOutOfHearts) {
                NeonGameButton(
                    text = "Recargando (${heartsState.formattedCountdown()})",
                    enabled = false,
                    startColor = VexoraRose,
                    endColor = VexoraBorder,
                    textColor = Color.White,
                    testTag = "lesson_locked_hearts_button",
                    onClick = {},
                )
            } else when (phase) {
                LessonPhase.STUDY -> {
                    NeonGameButton(
                        text = if (alreadyDone) "Jugar Repaso" else "Jugar Desafío",
                        icon = Icons.Default.PlayArrow,
                        startColor = VexoraEmerald,
                        endColor = VexoraCyan,
                        textColor = VexoraVoid,
                        testTag = "play_lesson_challenge_button",
                        onClick = { restartChallenge() },
                    )
                }

                LessonPhase.PLAY -> {
                    if (!answered && currentQ != null) {
                        NeonGameButton(
                            text = "Comprobar",
                            enabled = selectedOption >= 0,
                            startColor = VexoraElectricBlue,
                            endColor = VexoraCyan,
                            testTag = "check_lesson_answer_button",
                            onClick = {
                                val right = selectedOption == currentQ.correctIndex
                                if (right) {
                                    correctCount++
                                } else {
                                    VexoraHeartsManager.loseHeart(context)
                                }
                                answered = true
                            },
                        )
                    } else {
                        val isLast = currentIndex >= challenges.lastIndex || heartsState.hearts <= 0
                        NeonGameButton(
                            text = if (isLast) "Ver Resultado" else "Siguiente",
                            startColor = if (isLast) VexoraGold else VexoraPurple,
                            endColor = VexoraCyan,
                            textColor = if (isLast) VexoraVoid else Color.White,
                            testTag = "next_lesson_question_button",
                            onClick = {
                                if (isLast) {
                                    VexoraStudyToolsManager.recordLessonBestScore(context, lesson.id, correctCount)
                                    if (!rewardSubmitted && correctCount >= LessonBank.MIN_PASS_CORRECT) {
                                        rewardSubmitted = true
                                        onPassedChallenge(correctCount, challenges.size)
                                    }
                                    phase = LessonPhase.RESULT
                                } else {
                                    currentIndex++
                                }
                            },
                        )
                    }
                }

                LessonPhase.RESULT -> {
                    if (passed) {
                        NeonGameButton(
                            text = "Listo",
                            startColor = VexoraEmerald,
                            endColor = VexoraCyan,
                            textColor = VexoraVoid,
                            testTag = "lesson_result_done_button",
                            onClick = onDismiss,
                        )
                    } else {
                        NeonGameButton(
                            text = "Reintentar",
                            icon = Icons.Default.Refresh,
                            startColor = VexoraAmber,
                            endColor = VexoraGold,
                            textColor = VexoraVoid,
                            testTag = "lesson_retry_button",
                            onClick = { restartChallenge() },
                        )
                    }
                }
            }
        },
        dismissButton = {
            Row {
                if (phase != LessonPhase.PLAY) {
                    TextButton(onClick = {
                        onAskTeacher("Explícame paso a paso y con ejemplos fáciles la lección '${lesson.title}' sobre ${lesson.topic}.")
                    }) {
                        Text(speaker.personaName, color = speaker.preset.accentColor)
                    }
                }
                if (phase == LessonPhase.RESULT && !passed) {
                    TextButton(onClick = { phase = LessonPhase.STUDY }) {
                        Text("Repasar", color = VexoraGold)
                    }
                }
                TextButton(onClick = {
                    speaker.stop()
                    onDismiss()
                }) {
                    Text("Cerrar", color = VexoraTextSecondary)
                }
            }
        },
    )
}
