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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AcademyContent
import com.example.model.LeaderboardEntry
import com.example.model.StudyRoom
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.formatNumber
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
fun RankingScreen(
    currentUserId: String,
    leaderboard: List<LeaderboardEntry>,
    studyRooms: List<StudyRoom>,
    onBack: () -> Unit = {},
    onStartMathDuel: () -> Unit,
    onStartCodeDuel: () -> Unit,
    onCreateRoom: (title: String, subjectId: String, difficulty: String) -> Unit,
    onJoinRoom: (StudyRoom) -> Unit,
    onReportRoom: (roomId: String, reason: String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Mundial, 1 = Semanal, 2 = Salas
    var showCreateDialog by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<StudyRoom?>(null) }

    val sortedEntries = remember(leaderboard, selectedTab) {
        if (selectedTab == 1) leaderboard.sortedByDescending { it.weeklyXp }
        else leaderboard.sortedByDescending { it.xp }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ranking_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver al inicio", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Text("Clasificación y Retos", style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary)
                        Text("Compite con estudiantes de forma segura y únete a salas de aprendizaje.", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonGameButton(
                        text = "Duelo Mates",
                        icon = Icons.Default.Calculate,
                        startColor = VexoraEmerald,
                        endColor = VexoraCyan,
                        textColor = VexoraVoid,
                        modifier = Modifier.weight(1f),
                        testTag = "math_duel_button",
                        onClick = onStartMathDuel,
                    )
                    NeonGameButton(
                        text = "Reto Código",
                        icon = Icons.Default.Code,
                        startColor = VexoraViolet,
                        endColor = VexoraPurple,
                        modifier = Modifier.weight(1f),
                        testTag = "code_duel_button",
                        onClick = onStartCodeDuel,
                    )
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Mundial", "Semanal", "Salas").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) VexoraElectricBlue else VexoraSurface,
                            border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { selectedTab = idx },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            }

            if (selectedTab != 2) {
                if (sortedEntries.isEmpty()) {
                    item {
                        GlassCard(glowColor = VexoraCyan) {
                            Text(
                                "Aún no hay estudiantes en la tabla. Completa lecciones o exámenes para liderar el ranking.",
                                color = VexoraTextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(18.dp),
                            )
                        }
                    }
                } else {
                    val myIndex = sortedEntries.indexOfFirst { it.userId == currentUserId }
                    if (myIndex >= 0) {
                        val me = sortedEntries[myIndex]
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = VexoraGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Tu posición actual: #${myIndex + 1}", style = MaterialTheme.typography.titleSmall, color = VexoraGold)
                                    Text(
                                        "${formatNumber(if (selectedTab == 1) me.weeklyXp else me.xp)} XP",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VexoraCyan,
                                    )
                                }
                            }
                        }
                    }
                    if (sortedEntries.size >= 2) {
                        item {
                            TopThreePodiumCard(
                                entries = sortedEntries.take(3),
                                weekly = selectedTab == 1,
                            )
                        }
                    }
                    itemsIndexed(sortedEntries, key = { _, e -> e.userId }) { idx, entry ->
                        val isMe = entry.userId == currentUserId
                        val medalColor = when (idx) {
                            0 -> VexoraGold
                            1 -> Color(0xFFCBD5E1)
                            2 -> VexoraAmber
                            else -> VexoraCyan
                        }
                        GlassCard(glowColor = if (isMe) VexoraGold else medalColor) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = medalColor,
                                    modifier = Modifier.width(40.dp),
                                )
                                AvatarBadge(entry.avatarId, size = 44.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMe) "${entry.displayName} (Tú)" else entry.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = VexoraTextPrimary,
                                    )
                                    Text(
                                        text = "Nivel ${entry.level} • Racha ${entry.streakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Icon(Icons.Default.EmojiEvents, null, tint = medalColor, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${formatNumber(if (selectedTab == 1) entry.weeklyXp else entry.xp)} XP",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VexoraGold,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    NeonGameButton(
                        text = "Crear Sala de Aprendizaje",
                        icon = Icons.Default.Add,
                        startColor = VexoraElectricBlue,
                        endColor = VexoraCyan,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "create_room_button",
                        onClick = { showCreateDialog = true },
                    )
                }
                if (studyRooms.isEmpty()) {
                    item {
                        GlassCard(glowColor = VexoraPurple) {
                            Text(
                                "No hay salas activas todavía. ¡Crea la primera sala de estudio para competir con amigos!",
                                color = VexoraTextSecondary,
                                modifier = Modifier.padding(18.dp),
                            )
                        }
                    }
                } else {
                    items(studyRooms, key = { it.id }) { room ->
                        GlassCard(glowColor = VexoraPurple) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Groups, "Sala", tint = VexoraCyan, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(room.title, style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                                    Text(
                                        "${AcademyContent.subjectById(room.subjectId).shortName} • ${room.difficulty} • ${room.memberCount} estudiantes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                    )
                                    Text("Anfitrión: ${room.hostName}", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                                }
                                IconButton(onClick = { reportTarget = room }) {
                                    Icon(Icons.Default.Flag, "Reportar sala", tint = VexoraRose)
                                }
                                NeonGameButton(
                                    text = "Unirme",
                                    startColor = VexoraViolet,
                                    endColor = VexoraPurple,
                                    onClick = { onJoinRoom(room) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var diff by remember { mutableStateOf("Intermedio") }
        var roomSubjectId by remember { mutableStateOf(AcademyContent.subjects.first().id) }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = VexoraSurface,
            title = { Text("Nueva Sala de Aprendizaje", color = VexoraTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nombre de la sala") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder),
                    )
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AcademyContent.subjects, key = { "rm_${it.id}" }) { sub ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (roomSubjectId == sub.id) sub.color.copy(alpha = 0.35f) else VexoraVoid,
                                border = BorderStroke(1.dp, if (roomSubjectId == sub.id) sub.color else VexoraBorder),
                                modifier = Modifier.clickable { roomSubjectId = sub.id },
                            ) {
                                Text(sub.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Básico", "Intermedio", "Avanzado").forEach { d ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (diff == d) VexoraCyan.copy(alpha = 0.25f) else VexoraVoid,
                                border = BorderStroke(1.dp, if (diff == d) VexoraCyan else VexoraBorder),
                                modifier = Modifier.clickable { diff = d },
                            ) {
                                Text(d, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                NeonGameButton(
                    text = "Crear",
                    enabled = title.trim().length >= 3,
                    onClick = {
                        onCreateRoom(title, roomSubjectId, diff)
                        showCreateDialog = false
                    },
                )
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar", color = VexoraTextSecondary) } },
        )
    }

    reportTarget?.let { target ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            containerColor = VexoraSurface,
            title = { Text("Reportar contenido por seguridad", color = VexoraRose) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Motivo del reporte") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = VexoraRose, unfocusedBorderColor = VexoraBorder),
                )
            },
            confirmButton = {
                NeonGameButton(
                    text = "Enviar Reporte",
                    startColor = VexoraRose,
                    endColor = VexoraAmber,
                    enabled = reason.trim().length >= 4,
                    onClick = {
                        onReportRoom(target.id, reason)
                        reportTarget = null
                    },
                )
            },
            dismissButton = { TextButton(onClick = { reportTarget = null }) { Text("Cancelar", color = VexoraTextSecondary) } },
        )
    }
}

@Composable
private fun TopThreePodiumCard(
    entries: List<LeaderboardEntry>,
    weekly: Boolean,
) {
    GlassCard(glowColor = VexoraGold) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = VexoraGold, modifier = Modifier.size(18.dp))
                Text("Podio de Campeones", style = MaterialTheme.typography.titleSmall, color = VexoraGold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Visual order: #2, #1 (tallest center), #3
                val order = listOfNotNull(entries.getOrNull(1)?.let { 2 to it }, entries.getOrNull(0)?.let { 1 to it }, entries.getOrNull(2)?.let { 3 to it })
                order.forEach { (rank, entry) ->
                    val medalColor = when (rank) {
                        1 -> VexoraGold
                        2 -> Color(0xFFCBD5E1)
                        else -> VexoraAmber
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = medalColor.copy(alpha = if (rank == 1) 0.18f else 0.10f),
                        border = BorderStroke(if (rank == 1) 1.5.dp else 1.dp, medalColor.copy(alpha = 0.7f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = if (rank == 1) 14.dp else 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("#$rank", style = MaterialTheme.typography.labelLarge, color = medalColor)
                            AvatarBadge(entry.avatarId, size = if (rank == 1) 48.dp else 40.dp)
                            Text(
                                text = entry.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = "${formatNumber(if (weekly) entry.weeklyXp else entry.xp)} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = medalColor,
                            )
                        }
                    }
                }
            }
        }
    }
}
