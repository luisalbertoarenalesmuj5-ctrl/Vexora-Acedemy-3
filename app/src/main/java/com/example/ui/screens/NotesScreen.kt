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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.StudyNote
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.core.rememberVexoraVoiceInput
import com.example.data.AcademyContent
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) {
        onDispose { speaker.stop() }
    }

    var searchQuery by remember { mutableStateOf("") }
    var filterSubject by remember { mutableStateOf("all") }
    var showEditor by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }

    val filteredNotes = remember(studyState.notes, searchQuery, filterSubject) {
        studyState.notes.filter { note ->
            val matchSubject = filterSubject == "all" || note.subjectId == filterSubject
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            val matchQuery = q.isEmpty() ||
                note.title.lowercase(Locale.ROOT).contains(q) ||
                note.body.lowercase(Locale.ROOT).contains(q)
            matchSubject && matchQuery
        }
    }

    val dateFmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.forLanguageTag("es-GT")) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("notes_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cuaderno de Notas", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                            Text("${studyState.notes.size} apuntes guardados • Dictado y lectura por voz", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                        }
                        IconButton(
                            onClick = {
                                editingNote = null
                                showEditor = true
                            },
                            modifier = Modifier.testTag("notes_top_add_button"),
                        ) {
                            Icon(Icons.Default.Add, "Nueva nota", tint = VexoraCyan)
                        }
                    }
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = VexoraCyan) },
                        placeholder = { Text("Buscar en tus apuntes...", color = VexoraTextSecondary) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = VexoraCyan,
                            unfocusedBorderColor = VexoraBorder,
                            focusedContainerColor = VexoraSurface,
                            unfocusedContainerColor = VexoraSurface,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("notes_search_input"),
                    )
                }

                // Subject filters
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            val active = filterSubject == "all"
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) VexoraGold.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.2.dp, if (active) VexoraGold else VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { filterSubject = "all" },
                            ) {
                                Text("Todas", style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                            }
                        }
                        items(AcademyContent.subjects, key = { it.id }) { subject ->
                            val active = filterSubject == subject.id
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) subject.color.copy(alpha = 0.32f) else VexoraSurface,
                                border = BorderStroke(1.2.dp, if (active) subject.color else VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { filterSubject = subject.id },
                            ) {
                                Text(subject.shortName, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                            }
                        }
                    }
                }

                // Empty State or Notes List
                if (filteredNotes.isEmpty()) {
                    item {
                        GlassCard(glowColor = VexoraGold) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Default.MenuBook, null, tint = VexoraGold, modifier = Modifier.size(48.dp))
                                Text(
                                    text = if (studyState.notes.isEmpty()) "Tu cuaderno está listo" else "Sin resultados",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VexoraTextPrimary,
                                )
                                Text(
                                    text = if (studyState.notes.isEmpty()) {
                                        "Guarda resúmenes, fórmulas, vocabulario o dicta apuntes por voz y escúchalos con ${speaker.personaName}."
                                    } else {
                                        "Prueba con otra palabra o cambia el filtro de academia."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexoraTextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                NeonGameButton(
                                    text = "Crear Primera Nota",
                                    icon = Icons.Default.Add,
                                    startColor = VexoraCyan,
                                    endColor = VexoraEmerald,
                                    textColor = VexoraVoid,
                                    testTag = "notes_empty_create_button",
                                    onClick = {
                                        editingNote = null
                                        showEditor = true
                                    },
                                )
                            }
                        }
                    }
                } else {
                    items(filteredNotes, key = { it.id }) { note ->
                        val subject = AcademyContent.subjectById(note.subjectId)
                        val isSpeaking = speaker.speakingId == "note_${note.id}"
                        GlassCard(
                            glowColor = if (note.pinned) VexoraGold else subject.color,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                editingNote = note
                                showEditor = true
                            },
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = subject.color.copy(alpha = 0.22f),
                                        border = BorderStroke(0.8.dp, subject.accentColor.copy(alpha = 0.6f)),
                                    ) {
                                        Text(
                                            text = subject.shortName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = subject.accentColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        )
                                    }
                                    Text(
                                        text = dateFmt.format(Date(note.updatedAtMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                    )
                                }
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (note.pinned) VexoraGold else VexoraTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (note.body.isNotBlank()) {
                                    Text(
                                        text = note.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexoraTextSecondary,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        onClick = {
                                            speaker.speak("note_${note.id}", "${note.title}. ${note.body}")
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Default.StopCircle else Icons.Default.RecordVoiceOver,
                                            contentDescription = if (isSpeaking) "Detener" else "Leer en voz alta",
                                            tint = if (isSpeaking) VexoraGold else speaker.preset.accentColor,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(onClick = { VexoraStudyToolsManager.togglePinNote(context, note.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.PushPin,
                                            contentDescription = if (note.pinned) "Desfijar nota" else "Fijar nota",
                                            tint = if (note.pinned) VexoraGold else VexoraTextSecondary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingNote = note
                                            showEditor = true
                                        },
                                    ) {
                                        Icon(Icons.Default.Edit, "Editar nota", tint = VexoraCyan, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { VexoraStudyToolsManager.deleteNote(context, note.id) }) {
                                        Icon(Icons.Default.Delete, "Eliminar nota", tint = VexoraRose, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingNote = null
                showEditor = true
            },
            containerColor = VexoraCyan,
            contentColor = VexoraVoid,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("notes_fab_add"),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nueva nota")
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initial = editingNote,
            onDismiss = { showEditor = false },
            onSave = { title, body, subjectId ->
                VexoraStudyToolsManager.upsertNote(
                    context = context,
                    id = editingNote?.id,
                    title = title,
                    body = body,
                    subjectId = subjectId,
                )
                showEditor = false
            },
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initial: StudyNote?,
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, subjectId: String) -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var body by remember(initial) { mutableStateOf(initial?.body.orEmpty()) }
    var subjectId by remember(initial) { mutableStateOf(initial?.subjectId ?: "programacion") }

    val voiceInput = rememberVexoraVoiceInput { spoken ->
        body = if (body.isBlank()) spoken else "$body $spoken"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VexoraSurface,
        title = {
            Text(
                text = if (initial == null) "Nueva Nota de Estudio" else "Editar Nota",
                color = VexoraCyan,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AcademyContent.subjects, key = { it.id }) { s ->
                        val active = s.id == subjectId
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) s.color.copy(alpha = 0.35f) else VexoraVoid,
                            border = BorderStroke(1.dp, if (active) s.color else VexoraBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { subjectId = s.id },
                        ) {
                            Text(s.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    label = { Text("Título") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder),
                    modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    minLines = 4,
                    maxLines = 8,
                    label = { Text("Contenido o resumen") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder),
                    modifier = Modifier.fillMaxWidth().testTag("note_body_input"),
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (voiceInput.isListening) VexoraRose.copy(alpha = 0.25f) else VexoraPurple.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, if (voiceInput.isListening) VexoraRose else VexoraPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { voiceInput.toggleListening() }
                        .testTag("note_dictate_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Dictar nota",
                            tint = if (voiceInput.isListening) VexoraRose else VexoraCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (voiceInput.isListening) "Escuchando... toca para parar" else "Dictar con micrófono",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
                voiceInput.statusMessage?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                }
            }
        },
        confirmButton = {
            NeonGameButton(
                text = "Guardar",
                enabled = title.isNotBlank() || body.isNotBlank(),
                testTag = "note_save_button",
                onClick = { onSave(title, body, subjectId) },
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = VexoraTextSecondary) }
        },
    )
}
