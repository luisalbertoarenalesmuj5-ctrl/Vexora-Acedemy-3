package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AcademyContent
import com.example.model.CustomLesson
import com.example.model.LessonContent
import com.example.model.StudentProfile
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

@Composable
fun AcademiesHubScreen(
    profile: StudentProfile,
    onOpenSubject: (String) -> Unit,
    onOpenCodeLab: () -> Unit,
    onOpenExam: (String) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Academias de Vexora", style = MaterialTheme.typography.headlineLarge, color = VexoraTextPrimary)
                    Text("Elige tu academia, completa lecciones, programa y obtén certificados digitales.", style = MaterialTheme.typography.bodyMedium, color = VexoraTextSecondary)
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
            items(AcademyContent.subjects, key = { it.id }) { subject ->
                val lessons = AcademyContent.lessonsForSubject(subject.id)
                val completed = lessons.count { it.id in profile.completedLessonIds }
                val progress = if (lessons.isEmpty()) 0f else completed.toFloat() / lessons.size.toFloat()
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
                                .background(Brush.linearGradient(listOf(subject.color, subject.accentColor))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(subjectIcon(subject.iconKey), subject.name, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(subject.name, style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                            Text(subject.description, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary, maxLines = 2)
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                XpProgressBar(progress, Modifier.weight(1f), subject.color, subject.accentColor)
                                Text("$completed/${lessons.size} • ${AcademyContent.questionsForSubject(subject.id).size} preg.", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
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
    onCompleteLesson: (lessonId: String, subjectId: String, xp: Int, coins: Int, isPython: Boolean) -> Unit,
    onOpenCodeLab: () -> Unit,
    onOpenExam: (String) -> Unit,
    onAskTeacher: (subjectId: String, prompt: String) -> Unit = { _, _ -> },
) {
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
    val completedCount = builtInLessons.count { it.id in profile.completedLessonIds }
    val certificateUnlocked = builtInLessons.isNotEmpty() && completedCount == builtInLessons.size
    var activeLesson by remember { mutableStateOf<LessonContent?>(null) }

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
                            Surface(color = VexoraGold.copy(alpha = 0.18f), shape = RoundedCornerShape(12.dp)) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WorkspacePremium, "Certificado desbloqueado", tint = VexoraGold)
                                    Spacer(Modifier.width(8.dp))
                                    Text("¡Academia completada! Revisa tu certificado digital en Perfil.", style = MaterialTheme.typography.labelMedium, color = VexoraGold)
                                }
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
                                    text = "Prof. Vexor",
                                    icon = Icons.Default.Psychology,
                                    startColor = VexoraViolet,
                                    endColor = VexoraPurple,
                                    modifier = Modifier.weight(1f),
                                    testTag = "subject_teacher_button",
                                    onClick = { onAskTeacher(subject.id, "Soy estudiante de ${subject.name}. Dame una introducción motivadora y 3 consejos para dominarla.") },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("Lecciones interactivas ($completedCount/${builtInLessons.size})", style = MaterialTheme.typography.titleLarge, color = VexoraTextPrimary)
            }

            items(allLessons, key = { it.id }) { lesson ->
                val done = lesson.id in profile.completedLessonIds
                GlassCard(
                    glowColor = if (done) VexoraEmerald else subject.color,
                    onClick = { activeLesson = lesson },
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else subjectIcon(subject.iconKey),
                            contentDescription = if (done) "Completada" else lesson.title,
                            tint = if (done) VexoraEmerald else subject.accentColor,
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                            Text(lesson.summary, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                            Text(
                                text = "${lesson.difficulty} • +${lesson.xpReward} XP • +${lesson.coinsReward} monedas",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraGold,
                            )
                        }
                    }
                }
            }
        }
    }

    activeLesson?.let { lesson ->
        val alreadyDone = lesson.id in profile.completedLessonIds
        AlertDialog(
            onDismissRequest = { activeLesson = null },
            containerColor = VexoraSurface,
            title = { Text(lesson.title, style = MaterialTheme.typography.titleLarge, color = VexoraTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${lesson.topic} • ${lesson.difficulty}", style = MaterialTheme.typography.labelMedium, color = subject.accentColor)
                    Text(lesson.content, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Puntos clave:", style = MaterialTheme.typography.labelLarge, color = VexoraGold)
                        lesson.keyPoints.forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                        }
                    }
                }
            },
            confirmButton = {
                NeonGameButton(
                    text = if (alreadyDone) "Repasar (+25 XP)" else "Completar (+${lesson.xpReward} XP)",
                    startColor = VexoraEmerald,
                    endColor = VexoraCyan,
                    textColor = VexoraVoid,
                    testTag = "complete_lesson_button",
                    onClick = {
                        onCompleteLesson(lesson.id, lesson.subjectId, lesson.xpReward, lesson.coinsReward, lesson.isPythonLesson)
                        activeLesson = null
                    },
                )
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onAskTeacher(lesson.subjectId, "Explícame con ejemplos fáciles la lección '${lesson.title}' sobre ${lesson.topic}.")
                        activeLesson = null
                    }) {
                        Text("Prof. Vexor", color = VexoraCyan)
                    }
                    TextButton(onClick = { activeLesson = null }) {
                        Text("Cerrar", color = VexoraTextSecondary)
                    }
                }
            },
        )
    }
}
