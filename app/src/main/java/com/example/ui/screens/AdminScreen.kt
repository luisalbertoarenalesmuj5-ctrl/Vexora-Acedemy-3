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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.CustomLesson
import com.example.model.ModerationReport
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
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

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    customLessons: List<CustomLesson>,
    reports: List<ModerationReport>,
    totalStudents: Int,
    onBack: () -> Unit,
    onCreateLesson: (subjectId: String, title: String, summary: String, content: String, difficulty: String, xp: Int, coins: Int) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onPublishAnnouncement: (title: String, body: String) -> Unit,
    onCreateQuestion: (subjectId: String, prompt: String, options: List<String>, correctIdx: Int, explanation: String, hint: String) -> Unit,
    onResolveReport: (String) -> Unit,
) {
    if (!isAdmin) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassCard(glowColor = VexoraRose, modifier = Modifier.padding(24.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.AdminPanelSettings, null, tint = VexoraRose)
                    Text("Acceso Restringido", style = MaterialTheme.typography.titleLarge, color = VexoraRose)
                    Text("Solo los administradores autorizados pueden acceder a este panel.", color = VexoraTextSecondary)
                    NeonGameButton(text = "Volver", onClick = onBack)
                }
            }
        }
        return
    }

    var tab by remember { mutableIntStateOf(0) } // 0=Lecciones, 1=Anuncios/Preguntas, 2=Reportes

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary) }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Panel de Administrador", style = MaterialTheme.typography.headlineMedium, color = VexoraGold)
                        Text("Estudiantes en ranking: $totalStudents • Lecciones extra: ${customLessons.size} • Reportes: ${reports.count { it.status == "open" }}", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val openReports = reports.count { it.status == "open" }
                    listOf(
                        Triple("Estudiantes", "$totalStudents", VexoraCyan),
                        Triple("Lecciones Extra", "${customLessons.size}", VexoraEmerald),
                        Triple("Reportes", "$openReports", if (openReports > 0) VexoraRose else VexoraGold),
                    ).forEach { (label, value, color) ->
                        GlassCard(glowColor = color, modifier = Modifier.weight(1f)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(value, style = MaterialTheme.typography.titleLarge, color = color)
                                Text(label, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            }
                        }
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lecciones", "Anuncios", "Reportes").forEachIndexed { idx, label ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (tab == idx) VexoraPurple else VexoraSurface,
                            border = BorderStroke(1.dp, if (tab == idx) VexoraCyan else VexoraBorder),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { tab = idx },
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.padding(vertical = 10.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }

            when (tab) {
                0 -> {
                    item {
                        var title by remember { mutableStateOf("") }
                        var summary by remember { mutableStateOf("") }
                        var body by remember { mutableStateOf("") }
                        var subjectId by remember { mutableStateOf(AcademyContent.subjects.first().id) }
                        var difficulty by remember { mutableStateOf("Intermedio") }
                        GlassCard(glowColor = VexoraElectricBlue) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Crear nueva lección", style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(AcademyContent.subjects, key = { "adm_l_${it.id}" }) { sub ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (subjectId == sub.id) sub.color.copy(alpha = 0.35f) else VexoraSurface,
                                            border = BorderStroke(1.dp, if (subjectId == sub.id) sub.color else VexoraBorder),
                                            modifier = Modifier.clickable { subjectId = sub.id },
                                        ) {
                                            Text(sub.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Básico", "Intermedio", "Avanzado").forEach { d ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (difficulty == d) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                                            border = BorderStroke(1.dp, if (difficulty == d) VexoraCyan else VexoraBorder),
                                            modifier = Modifier.clickable { difficulty = d },
                                        ) {
                                            Text(d, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                        }
                                    }
                                }
                                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Resumen breve") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Contenido educativo") }, modifier = Modifier.fillMaxWidth(), minLines = 3, colors = adminFieldColors())
                                NeonGameButton(
                                    text = "Publicar Lección",
                                    enabled = title.trim().length >= 3 && summary.trim().length >= 3 && body.trim().length >= 10,
                                    startColor = VexoraElectricBlue,
                                    endColor = VexoraCyan,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "admin_publish_lesson_button",
                                    onClick = {
                                        onCreateLesson(subjectId, title, summary, body, difficulty, 150, 100)
                                        title = ""; summary = ""; body = ""
                                    },
                                )
                            }
                        }
                    }
                    items(customLessons, key = { it.id }) { les ->
                        GlassCard(glowColor = VexoraBorder) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(les.title, style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                                    Text("${les.subjectId} • ${les.difficulty}", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                                }
                                IconButton(onClick = { onDeleteLesson(les.id) }) {
                                    Icon(Icons.Default.Delete, "Eliminar", tint = VexoraRose)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        var annTitle by remember { mutableStateOf("") }
                        var annBody by remember { mutableStateOf("") }
                        GlassCard(glowColor = VexoraGold) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Publicar actualización de la academia", style = MaterialTheme.typography.titleMedium, color = VexoraGold)
                                OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Título del anuncio") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                                OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Mensaje para estudiantes") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = adminFieldColors())
                                NeonGameButton(
                                    text = "Publicar Anuncio",
                                    enabled = annTitle.trim().length >= 2 && annBody.trim().length >= 4,
                                    startColor = VexoraViolet,
                                    endColor = VexoraPurple,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        onPublishAnnouncement(annTitle, annBody)
                                        annTitle = ""; annBody = ""
                                    },
                                )
                            }
                        }
                    }
                    item {
                        var qSubjectId by remember { mutableStateOf(AcademyContent.subjects.first().id) }
                        var qPrompt by remember { mutableStateOf("") }
                        var qOptA by remember { mutableStateOf("") }
                        var qOptB by remember { mutableStateOf("") }
                        var qExp by remember { mutableStateOf("") }
                        GlassCard(glowColor = VexoraCyan) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Agregar pregunta de examen", style = MaterialTheme.typography.titleMedium, color = VexoraCyan)
                                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(AcademyContent.subjects, key = { "adm_q_${it.id}" }) { sub ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (qSubjectId == sub.id) sub.color.copy(alpha = 0.35f) else VexoraSurface,
                                            border = BorderStroke(1.dp, if (qSubjectId == sub.id) sub.color else VexoraBorder),
                                            modifier = Modifier.clickable { qSubjectId = sub.id },
                                        ) {
                                            Text(sub.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                        }
                                    }
                                }
                                OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text("Pregunta") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                                OutlinedTextField(value = qOptA, onValueChange = { qOptA = it }, label = { Text("Opción correcta (A)") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                                OutlinedTextField(value = qOptB, onValueChange = { qOptB = it }, label = { Text("Opción incorrecta (B)") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                                OutlinedTextField(value = qExp, onValueChange = { qExp = it }, label = { Text("Explicación") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                                NeonGameButton(
                                    text = "Guardar Pregunta",
                                    enabled = qPrompt.length >= 4 && qOptA.isNotBlank() && qOptB.isNotBlank() && qExp.length >= 4,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        onCreateQuestion(qSubjectId, qPrompt, listOf(qOptA, qOptB), 0, qExp, "Revisa los conceptos básicos.")
                                        qPrompt = ""; qOptA = ""; qOptB = ""; qExp = ""
                                    },
                                )
                            }
                        }
                    }
                }
                else -> {
                    if (reports.isEmpty()) {
                        item {
                            GlassCard(glowColor = VexoraEmerald) {
                                Text("Sin reportes pendientes. ¡La comunidad está segura!", color = VexoraEmerald, modifier = Modifier.padding(16.dp))
                            }
                        }
                    } else {
                        items(reports, key = { it.id }) { rep ->
                            GlassCard(glowColor = if (rep.status == "resolved") VexoraEmerald else VexoraRose) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rep.reason, style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                                        Text("Objetivo: ${rep.targetType} (${rep.targetId}) • Estado: ${rep.status}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (rep.status != "resolved") {
                                        NeonGameButton(text = "Resolver", icon = Icons.Default.Verified, startColor = VexoraEmerald, endColor = VexoraCyan, onClick = { onResolveReport(rep.id) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = VexoraCyan,
    unfocusedBorderColor = VexoraBorder,
)
