package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.StudyHabit
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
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
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid

private val habitCategories = listOf("Estudio", "Lectura", "Ciencia", "Idiomas", "Salud")

private fun categoryAccent(cat: String): Color = when (cat) {
    "Lectura" -> VexoraGold
    "Ciencia" -> VexoraEmerald
    "Idiomas" -> VexoraPurple
    "Salud" -> VexoraRose
    else -> VexoraCyan
}

@Composable
fun HabitsScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val state = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    val todayKey = VexoraStudyToolsManager.todayKey()
    val habits = state.habits
    val doneToday = habits.count { it.isDoneToday(todayKey) }
    val totalHabits = habits.size
    val progress = if (totalHabits == 0) 0f else doneToday.toFloat() / totalHabits.toFloat()
    val bestStreak = habits.maxOfOrNull { it.currentStreak(todayKey) } ?: 0

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Estudio") }
    var selectedFilter by remember { mutableStateOf("Todos") }

    val visibleHabits = remember(habits, selectedFilter) {
        if (selectedFilter == "Todos") habits else habits.filter { it.category == selectedFilter }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("habits_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Hábitos Pro",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraTextPrimary,
                            )
                            Text(
                                text = "Disciplina diaria y rachas reales",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraCyan,
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            val summary = if (totalHabits == 0) {
                                "Aún no tienes hábitos creados. Toca el botón de agregar para comenzar tu rutina de estudio."
                            } else {
                                "Hoy completaste $doneToday de $totalHabits hábitos. Tu mejor racha activa es de $bestStreak días seguidos. ¡Sigue así!"
                            }
                            speaker.speak("habits_summary", summary)
                        },
                        modifier = Modifier.testTag("habits_voice_button"),
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, "Escuchar resumen", tint = VexoraGold)
                    }
                }
            }

            // Daily overview card
            item {
                GlassCard(glowColor = VexoraEmerald, cornerRadius = 22.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(VexoraEmerald, VexoraCyan))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.Checklist, "Progreso diario", tint = VexoraVoid, modifier = Modifier.size(26.dp))
                                }
                                Column {
                                    Text(
                                        text = "$doneToday / $totalHabits completados hoy",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraTextPrimary,
                                    )
                                    Text(
                                        text = if (totalHabits > 0 && doneToday == totalHabits) {
                                            "¡Día perfecto! Todos tus hábitos listos."
                                        } else {
                                            "Completa hábitos para ganar XP (1 vez al día por hábito)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = VexoraAmber.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.6f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Default.LocalFireDepartment, "Mejor racha", tint = VexoraGold, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${bestStreak}d",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraGold,
                                    )
                                }
                            }
                        }
                        XpProgressBar(
                            progress = progress,
                            modifier = Modifier.fillMaxWidth().height(9.dp),
                            startColor = VexoraCyan,
                            endColor = VexoraEmerald,
                        )
                        NeonGameButton(
                            text = "Nuevo Hábito",
                            icon = Icons.Default.Add,
                            startColor = VexoraEmerald,
                            endColor = VexoraCyan,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "habits_add_button",
                            onClick = {
                                newTitle = ""
                                newCategory = "Estudio"
                                showAddDialog = true
                            },
                        )
                    }
                }
            }

            // Category filters
            item {
                val allFilters = listOf("Todos") + habitCategories
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allFilters) { cat ->
                        val active = selectedFilter == cat
                        val accent = if (cat == "Todos") VexoraCyan else categoryAccent(cat)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) accent.copy(alpha = 0.26f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (active) accent else VexoraBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("habits_filter_$cat")
                                .clickable { selectedFilter = cat },
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                color = if (active) accent else VexoraTextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            if (visibleHabits.isEmpty()) {
                item {
                    GlassCard(glowColor = VexoraBorder) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.Checklist, null, tint = VexoraTextMuted, modifier = Modifier.size(36.dp))
                            Text("No hay hábitos en esta categoría.", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                            Text("Agrega un hábito para empezar a construir tu racha diaria.", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                        }
                    }
                }
            } else {
                items(visibleHabits, key = { it.id }) { habit ->
                    HabitCard(
                        habit = habit,
                        todayKey = todayKey,
                        onToggle = {
                            val earned = VexoraStudyToolsManager.toggleHabitToday(context, habit.id)
                            if (earned) {
                                onEarnReward(15, 10, "¡Hábito completado: ${habit.title}! +15 XP • +10 monedas")
                            }
                        },
                        onDelete = { VexoraStudyToolsManager.deleteHabit(context, habit.id) },
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = VexoraSurface,
            title = { Text("Crear nuevo hábito", color = VexoraTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { if (it.length <= 60) newTitle = it },
                        label = { Text("Nombre del hábito") },
                        placeholder = { Text("Ej. Repasar 20 min de inglés") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("habit_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VexoraCyan,
                            unfocusedBorderColor = VexoraBorder,
                            focusedTextColor = VexoraTextPrimary,
                            unfocusedTextColor = VexoraTextPrimary,
                            focusedLabelColor = VexoraCyan,
                            unfocusedLabelColor = VexoraTextMuted,
                        ),
                    )
                    Text("Categoría", style = MaterialTheme.typography.labelMedium, color = VexoraTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(habitCategories) { cat ->
                            val selected = newCategory == cat
                            val accent = categoryAccent(cat)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) accent.copy(alpha = 0.25f) else VexoraVoid,
                                border = BorderStroke(1.dp, if (selected) accent else VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { newCategory = cat },
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) accent else VexoraTextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                NeonGameButton(
                    text = "Guardar",
                    startColor = VexoraEmerald,
                    endColor = VexoraCyan,
                    textColor = VexoraVoid,
                    enabled = newTitle.isNotBlank(),
                    testTag = "habit_save_button",
                    onClick = {
                        VexoraStudyToolsManager.addHabit(context, newTitle, newCategory)
                        showAddDialog = false
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar", color = VexoraTextSecondary)
                }
            },
        )
    }
}

@Composable
private fun HabitCard(
    habit: StudyHabit,
    todayKey: String,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val done = habit.isDoneToday(todayKey)
    val streak = habit.currentStreak(todayKey)
    val accent = categoryAccent(habit.category)
    val week = habit.last7Completed()

    GlassCard(glowColor = if (done) VexoraEmerald else accent, cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("habit_toggle_${habit.id}")
                        .clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (done) VexoraEmerald else Color.Transparent)
                            .then(
                                if (!done) Modifier.background(accent.copy(alpha = 0.14f)) else Modifier
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (done) {
                            Icon(Icons.Default.Check, "Completado", tint = VexoraVoid, modifier = Modifier.size(18.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(VexoraVoid.copy(alpha = 0.65f))
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = habit.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        color = if (done) VexoraEmerald else VexoraTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.18f),
                            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = habit.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = "Racha",
                                tint = if (streak > 0) VexoraGold else VexoraTextMuted,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "$streak ${if (streak == 1) "día" else "días"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (streak > 0) VexoraGold else VexoraTextMuted,
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("habit_delete_${habit.id}"),
                ) {
                    Icon(Icons.Default.Delete, "Eliminar hábito", tint = VexoraTextMuted, modifier = Modifier.size(20.dp))
                }
            }

            // 7-day mini completion strip
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                week.forEach { (dayLabel, completed) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    if (completed) Brush.linearGradient(listOf(VexoraEmerald, VexoraCyan))
                                    else Brush.linearGradient(listOf(VexoraVoid, VexoraSurface))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (completed) {
                                Icon(Icons.Default.Check, null, tint = VexoraVoid, modifier = Modifier.size(13.dp))
                            }
                        }
                        Text(dayLabel, style = MaterialTheme.typography.labelSmall, color = if (completed) VexoraEmerald else VexoraTextMuted)
                    }
                }
            }
        }
    }
}
