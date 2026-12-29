package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.core.rememberVexoraVoiceInput
import com.example.data.AcademyContent
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

private val PLANNER_DAYS = listOf("Hoy", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
private val PRIORITIES = listOf("Alta", "Media", "Baja")

@Composable
fun StudyPlannerScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var statusFilter by remember { mutableStateOf("pending") } // pending, done, all
    var dayFilter by remember { mutableStateOf("Todos") }
    var showAddDialog by remember { mutableStateOf(false) }

    val total = studyState.tasks.size
    val doneCount = studyState.tasks.count { it.done }
    val pendingTasks = studyState.tasks.filter { !it.done }
    val progress = if (total == 0) 0f else doneCount.toFloat() / total.toFloat()

    val visible = remember(studyState.tasks, statusFilter, dayFilter) {
        studyState.tasks.filter { t ->
            val okStatus = when (statusFilter) {
                "pending" -> !t.done
                "done" -> t.done
                else -> true
            }
            val okDay = dayFilter == "Todos" || t.dayLabel == dayFilter
            okStatus && okDay
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("planner_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Agenda Escolar Pro", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                            Text("${pendingTasks.size} pendientes • $doneCount completadas", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                        }
                        IconButton(
                            onClick = {
                                val summary = if (pendingTasks.isEmpty()) {
                                    "¡Excelente! No tienes tareas pendientes en tu agenda."
                                } else {
                                    "Tienes ${pendingTasks.size} tareas pendientes: " + pendingTasks.take(4).joinToString(". ") { "${it.title} para ${it.dayLabel}" }
                                }
                                speaker.speak("planner_summary", summary)
                            },
                        ) {
                            Icon(
                                imageVector = if (speaker.speakingId == "planner_summary") Icons.Default.StopCircle else Icons.Default.RecordVoiceOver,
                                contentDescription = "Leer agenda",
                                tint = if (speaker.speakingId == "planner_summary") VexoraGold else speaker.preset.accentColor,
                            )
                        }
                    }
                }

                // Progress card
                item {
                    GlassCard(glowColor = VexoraEmerald) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Progreso de tus tareas", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                                Text("$doneCount / $total", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = VexoraEmerald)
                            }
                            XpProgressBar(progress, Modifier.fillMaxWidth(), VexoraCyan, VexoraEmerald)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("pending" to "Pendientes", "done" to "Listas", "all" to "Todas").forEach { (k, lbl) ->
                                    val active = statusFilter == k
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) VexoraPurple.copy(alpha = 0.3f) else VexoraVoid,
                                        border = BorderStroke(1.dp, if (active) VexoraPurple else VexoraBorder),
                                        modifier = Modifier.minimumInteractiveComponentSize().clickable { statusFilter = k },
                                    ) {
                                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Day filter chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            val active = dayFilter == "Todos"
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().clickable { dayFilter = "Todos" },
                            ) {
                                Text("Todos", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                        items(PLANNER_DAYS) { d ->
                            val active = dayFilter == d
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().clickable { dayFilter = d },
                            ) {
                                Text(d, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                }

                if (visible.isEmpty()) {
                    item {
                        GlassCard(glowColor = VexoraCyan) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Default.CalendarMonth, null, tint = VexoraCyan, modifier = Modifier.size(48.dp))
                                Text(
                                    text = if (studyState.tasks.isEmpty()) "Organiza tu semana escolar" else "Sin tareas en este filtro",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VexoraTextPrimary,
                                )
                                Text(
                                    text = "Agrega exámenes, tareas o metas de repaso por voz o texto para no olvidar nada.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexoraTextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                NeonGameButton(
                                    text = "Agregar Primera Tarea",
                                    icon = Icons.Default.Add,
                                    testTag = "planner_empty_add_button",
                                    onClick = { showAddDialog = true },
                                )
                            }
                        }
                    }
                } else {
                    items(visible, key = { it.id }) { task ->
                        val subject = AcademyContent.subjectById(task.subjectId)
                        val priColor = when (task.priority) {
                            "Alta" -> VexoraRose
                            "Baja" -> VexoraEmerald
                            else -> VexoraAmber
                        }
                        GlassCard(
                            glowColor = if (task.done) VexoraEmerald else priColor,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { VexoraStudyToolsManager.toggleTaskDone(context, task.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                IconButton(onClick = { VexoraStudyToolsManager.toggleTaskDone(context, task.id) }) {
                                    Icon(
                                        imageVector = if (task.done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = if (task.done) "Completada" else "Marcar completada",
                                        tint = if (task.done) VexoraEmerald else VexoraTextSecondary,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = if (task.done) VexoraTextSecondary else VexoraTextPrimary,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(50), color = subject.color.copy(alpha = 0.22f)) {
                                            Text(subject.shortName, style = MaterialTheme.typography.labelSmall, color = subject.accentColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                        Surface(shape = RoundedCornerShape(50), color = VexoraVoid, border = BorderStroke(0.8.dp, VexoraBorder)) {
                                            Text(task.dayLabel, style = MaterialTheme.typography.labelSmall, color = VexoraCyan, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                        Surface(shape = RoundedCornerShape(50), color = priColor.copy(alpha = 0.18f)) {
                                            Text(task.priority, style = MaterialTheme.typography.labelSmall, color = priColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                IconButton(onClick = { VexoraStudyToolsManager.deleteTask(context, task.id) }) {
                                    Icon(Icons.Default.Delete, "Eliminar tarea", tint = VexoraRose, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = VexoraCyan,
            contentColor = VexoraVoid,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp).testTag("planner_fab_add"),
        ) {
            Icon(Icons.Default.Add, "Agregar tarea")
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, subjectId, day, priority ->
                VexoraStudyToolsManager.addTask(context, title, subjectId, day, priority)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, subjectId: String, day: String, priority: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subjectId by remember { mutableStateOf("matematicas") }
    var day by remember { mutableStateOf("Hoy") }
    var priority by remember { mutableStateOf("Alta") }

    val voiceInput = rememberVexoraVoiceInput { spoken ->
        title = spoken
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VexoraSurface,
        title = { Text("Nueva Tarea / Meta", color = VexoraCyan) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = false,
                    maxLines = 3,
                    label = { Text("¿Qué necesitas hacer?") },
                    trailingIcon = {
                        IconButton(onClick = { voiceInput.toggleListening() }) {
                            Icon(Icons.Default.Mic, "Dictar tarea", tint = if (voiceInput.isListening) VexoraRose else VexoraCyan)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder),
                    modifier = Modifier.fillMaxWidth().testTag("planner_task_input"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AcademyContent.subjects, key = { it.id }) { s ->
                        val active = s.id == subjectId
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) s.color.copy(alpha = 0.35f) else VexoraVoid,
                            border = BorderStroke(1.dp, if (active) s.color else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { subjectId = s.id },
                        ) {
                            Text(s.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PLANNER_DAYS) { d ->
                        val active = d == day
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraCyan.copy(alpha = 0.3f) else VexoraVoid,
                            border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { day = d },
                        ) {
                            Text(d, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PRIORITIES.forEach { p ->
                        val active = p == priority
                        val c = when (p) {
                            "Alta" -> VexoraRose
                            "Baja" -> VexoraEmerald
                            else -> VexoraAmber
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) c.copy(alpha = 0.3f) else VexoraVoid,
                            border = BorderStroke(1.dp, if (active) c else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { priority = p },
                        ) {
                            Text(p, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else c, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            NeonGameButton(text = "Agregar", enabled = title.isNotBlank(), onClick = { onAdd(title, subjectId, day, priority) })
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = VexoraTextSecondary) } },
    )
}
