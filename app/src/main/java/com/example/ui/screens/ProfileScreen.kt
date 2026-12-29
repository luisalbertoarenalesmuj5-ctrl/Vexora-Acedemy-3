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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.AcademyContent
import com.example.model.Certificate
import com.example.model.ExamResult
import com.example.model.LevelCalculator
import com.example.model.StudentProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.RadialLevelRing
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
    onSignOut: () -> Unit,
) {
    val (level, into, needed) = LevelCalculator.currentLevelProgress(profile.xp.toInt())
    var showEditName by remember { mutableStateOf(false) }
    var activeCert by remember { mutableStateOf<Certificate?>(null) }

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
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary, modifier = Modifier.weight(1f, fill = false))
                                IconButton(onClick = { showEditName = true }) {
                                    Icon(Icons.Default.Edit, "Editar nombre", tint = VexoraCyan, modifier = Modifier.size(18.dp))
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

            // Stats summary
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniCard("Lecciones", "${profile.completedLessonIds.size}", VexoraCyan, Modifier.weight(1f))
                    StatMiniCard("Exámenes", "${profile.examsCompleted}", VexoraPurple, Modifier.weight(1f))
                    StatMiniCard("Logros", "${profile.unlockedAchievements.size}", VexoraGold, Modifier.weight(1f))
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
                                    modifier = Modifier.clickable { onToggleFavorite(subject.id) },
                                ) {
                                    Text(subject.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Digital Certificates
            item {
                GlassCard(glowColor = VexoraGold) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WorkspacePremium, null, tint = VexoraGold)
                            Spacer(Modifier.width(8.dp))
                            Text("Certificados Digitales (${certificates.size})", style = MaterialTheme.typography.titleMedium, color = VexoraGold)
                        }
                        if (certificates.isEmpty()) {
                            Text("Completa todas las lecciones de una academia para ganar tu certificado digital de finalización (no es título académico oficial).", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                        } else {
                            certificates.forEach { cert ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = VexoraGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, VexoraGold),
                                    modifier = Modifier.fillMaxWidth().clickable { activeCert = cert },
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text(cert.subjectName, style = MaterialTheme.typography.titleSmall, color = VexoraGold)
                                            Text("Código: ${cert.certificateCode} • ${cert.completedDate}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                        }
                                        Text("Ver »", style = MaterialTheme.typography.labelMedium, color = VexoraCyan)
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
                            examResults.take(6).forEach { r ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(r.title, style = MaterialTheme.typography.bodySmall, color = VexoraTextPrimary, modifier = Modifier.weight(1f))
                                    Text("${r.score}/${r.totalQuestions} (+${r.xpEarned} XP)", style = MaterialTheme.typography.labelSmall, color = VexoraEmerald)
                                }
                            }
                        }
                    }
                }
            }

            // Audio settings & Admin / Sign out
            item {
                GlassCard(glowColor = VexoraBorder) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            text = "Cerrar Sesión",
                            icon = Icons.AutoMirrored.Filled.Logout,
                            startColor = VexoraRose,
                            endColor = Color(0xFF9F1239),
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "sign_out_button",
                            onClick = onSignOut,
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
        AlertDialog(
            onDismissRequest = { activeCert = null },
            containerColor = VexoraVoid,
            title = null,
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xFF0E1B42), Color(0xFF1E0F47), Color(0xFF0B1433))), RoundedCornerShape(20.dp))
                        .padding(3.dp)
                        .background(Brush.linearGradient(listOf(VexoraGold, VexoraCyan, VexoraGold)), RoundedCornerShape(18.dp))
                        .padding(2.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFF0D193D), Color(0xFF1A0D3D))), RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.WorkspacePremium, "Sello de certificado", tint = VexoraGold, modifier = Modifier.size(54.dp))
                    Text("CERTIFICADO DIGITAL", style = MaterialTheme.typography.titleLarge, color = VexoraGold)
                    Text("VEXORA ACADEMY", style = MaterialTheme.typography.labelLarge, color = VexoraCyan)
                    Spacer(Modifier.height(4.dp))
                    Text("Otorgado a:", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    Text(cert.studentName, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                    Text("Por completar satisfactoriamente la academia de ${cert.subjectName}", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary, textAlign = TextAlign.Center)
                    Text("Nivel alcanzado: ${cert.levelReached} • Fecha: ${cert.completedDate}", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                    Text("ID: ${cert.certificateCode}", style = MaterialTheme.typography.labelMedium, color = VexoraGold)
                    Text(
                        "Certificado de curso completado dentro de Vexora Academy. No constituye un título académico oficial.",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraTextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { activeCert = null }) { Text("Cerrar", color = VexoraGold) } },
        )
    }
}

@Composable
private fun StatMiniCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(glowColor = color, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
        }
    }
}
