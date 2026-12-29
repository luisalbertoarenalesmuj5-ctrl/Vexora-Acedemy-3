package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AcademyContent
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.VexoraAiRobotMascot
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
import com.example.viewmodel.AiQuizState
import com.example.viewmodel.VexoraAiViewModel

@Composable
fun VexoraAiScreen(
    aiViewModel: VexoraAiViewModel,
    initialPrompt: String? = null,
    onConsumeInitialPrompt: () -> Unit = {},
) {
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val isStreaming by aiViewModel.isStreaming.collectAsStateWithLifecycle()
    val errorMsg by aiViewModel.errorMessage.collectAsStateWithLifecycle()
    val selectedLevel by aiViewModel.selectedLevel.collectAsStateWithLifecycle()
    val quizState by aiViewModel.quizState.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(AcademyContent.subjects.first()) }
    val listState = rememberLazyListState()

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            aiViewModel.sendMessage(initialPrompt)
            onConsumeInitialPrompt()
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        "Explícame paso a paso: 3x + 5 = 20",
        "¿Cómo funciona un ciclo for en Python?",
        "Corrige mi gramática: 'ella estudian mucho ayer'",
        "Resumen corto de la civilización maya en Guatemala",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.widthIn(max = 860.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header
            GlassCard(glowColor = VexoraPurple) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VexoraAiRobotMascot(size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("VEXORA AI", style = MaterialTheme.typography.titleLarge, color = VexoraCyan)
                        Text("Tutor inteligente impulsado por Gemini", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    NeonGameButton(
                        text = "Reto IA",
                        icon = Icons.Default.Quiz,
                        startColor = VexoraViolet,
                        endColor = VexoraPurple,
                        testTag = "ai_generate_quiz_button",
                        onClick = { aiViewModel.generateCustomExercise(selectedSubject.id, selectedSubject.name) },
                    )
                }
            }

            // Difficulty & Subject selectors
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Básico", "Intermedio", "Avanzado")) { lvl ->
                    val active = lvl == selectedLevel
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                        border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                        modifier = Modifier.clickable { aiViewModel.setDifficulty(lvl) },
                    ) {
                        Text(
                            text = "Nivel: $lvl",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) VexoraCyan else VexoraTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
                items(AcademyContent.subjects, key = { "ai_sub_${it.id}" }) { subject ->
                    val active = subject.id == selectedSubject.id
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) subject.color.copy(alpha = 0.3f) else VexoraSurface,
                        border = BorderStroke(1.dp, if (active) subject.color else VexoraBorder),
                        modifier = Modifier.clickable { selectedSubject = subject },
                    ) {
                        Text(
                            text = subject.shortName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else VexoraTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            // Quick prompts
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPrompts) { prompt ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VexoraPurple.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, VexoraPurple.copy(alpha = 0.6f)),
                        modifier = Modifier.clickable { aiViewModel.sendMessage(prompt) },
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraTextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (msg.fromUser) VexoraElectricBlue.copy(alpha = 0.35f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (msg.fromUser) VexoraCyan else VexoraPurple.copy(alpha = 0.7f)),
                            modifier = Modifier.widthIn(max = 310.dp),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (msg.fromUser) "Tú" else "VEXORA AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.fromUser) VexoraCyan else VexoraGold,
                                )
                                Spacer(Modifier.size(3.dp))
                                if (msg.text.isBlank() && isStreaming) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = VexoraCyan)
                                        Text("Pensando...", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                                    }
                                } else {
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Surface(color = VexoraRose.copy(alpha = 0.18f), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(errorMsg!!, color = VexoraRose, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        TextButton(onClick = { aiViewModel.clearError() }) { Text("OK", color = VexoraRose) }
                    }
                }
            }

            // Input bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Pregunta sobre matemáticas, código o gramática...", style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.weight(1f).testTag("ai_input_field"),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VexoraCyan,
                        unfocusedBorderColor = VexoraBorder,
                        focusedContainerColor = VexoraVoid,
                        unfocusedContainerColor = VexoraVoid,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isStreaming) VexoraSurface else VexoraPurple,
                    modifier = Modifier.size(52.dp),
                ) {
                    IconButton(
                        enabled = !isStreaming && input.isNotBlank(),
                        modifier = Modifier.testTag("ai_send_button"),
                        onClick = {
                            val toSend = input
                            input = ""
                            aiViewModel.sendMessage(toSend)
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Enviar pregunta", tint = Color.White)
                    }
                }
            }
        }
    }

    // Generated custom quiz dialog
    when (val qState = quizState) {
        is AiQuizState.Loading -> {
            AlertDialog(
                onDismissRequest = { aiViewModel.clearQuiz() },
                containerColor = VexoraSurface,
                title = { Text("Generando ejercicio personalizado...", color = VexoraTextPrimary) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = VexoraCyan)
                        Text("VEXORA AI está diseñando tu reto.", color = VexoraTextSecondary)
                    }
                },
                confirmButton = {},
            )
        }
        is AiQuizState.Error -> {
            AlertDialog(
                onDismissRequest = { aiViewModel.clearQuiz() },
                containerColor = VexoraSurface,
                title = { Text("No se pudo generar", color = VexoraRose) },
                text = { Text(qState.message, color = VexoraTextPrimary) },
                confirmButton = { TextButton(onClick = { aiViewModel.clearQuiz() }) { Text("Cerrar", color = VexoraCyan) } },
            )
        }
        is AiQuizState.Ready -> {
            val q = qState.question
            var chosen by remember(q.id) { mutableIntStateOf(-1) }
            var checked by remember(q.id) { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { aiViewModel.clearQuiz() },
                containerColor = VexoraSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = VexoraGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Ejercicio de VEXORA AI", color = VexoraGold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(q.prompt, color = VexoraTextPrimary, style = MaterialTheme.typography.bodyLarge)
                        q.options.forEachIndexed { idx, opt ->
                            val isRight = idx == q.correctIndex
                            val bg = when {
                                checked && isRight -> VexoraEmerald.copy(alpha = 0.25f)
                                checked && idx == chosen && !isRight -> VexoraRose.copy(alpha = 0.25f)
                                idx == chosen -> VexoraCyan.copy(alpha = 0.2f)
                                else -> VexoraVoid
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(1.dp, if (checked && isRight) VexoraEmerald else VexoraBorder),
                                modifier = Modifier.fillMaxWidth().clickable(enabled = !checked) { chosen = idx },
                            ) {
                                Text(opt, color = VexoraTextPrimary, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (checked) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(VexoraVoid, RoundedCornerShape(8.dp)).padding(8.dp)) {
                                Icon(Icons.Default.CheckCircle, null, tint = if (chosen == q.correctIndex) VexoraEmerald else VexoraGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(q.explanation, color = VexoraTextSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            Text("Pista: ${q.hint}", color = VexoraCyan, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                confirmButton = {
                    if (!checked) {
                        NeonGameButton(
                            text = "Comprobar",
                            enabled = chosen >= 0,
                            onClick = { checked = true },
                        )
                    } else {
                        TextButton(onClick = { aiViewModel.clearQuiz() }) { Text("¡Genial!", color = VexoraCyan) }
                    }
                },
                dismissButton = { TextButton(onClick = { aiViewModel.clearQuiz() }) { Text("Cerrar", color = VexoraTextSecondary) } },
            )
        }
        AiQuizState.Idle -> {}
    }
}
