package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.MaestroSpeed
import com.example.core.MaestroVoicePreset
import com.example.core.rememberVexoraSpeaker
import com.example.core.rememberVexoraVoiceInput
import com.example.data.AcademyContent
import com.example.data.TeacherMode
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.VirtualTeacherAvatar
import com.example.ui.components.VoiceWaveVisualizer
import com.example.ui.components.formatAiMarkdown
import com.example.ui.theme.JetBrainsMonoFontFamily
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
import com.example.viewmodel.AiExamState
import com.example.viewmodel.AiQuizState
import com.example.viewmodel.VexoraAiViewModel

@Composable
fun VexoraAiScreen(
    aiViewModel: VexoraAiViewModel,
    initialPrompt: String? = null,
    onConsumeInitialPrompt: () -> Unit = {},
    onStartAiExam: (subjectId: String) -> Unit = {},
    onEarnQuizReward: (xp: Int, coins: Int, message: String) -> Unit = { _, _, _ -> },
) {
    val messages by aiViewModel.messages.collectAsStateWithLifecycle()
    val isStreaming by aiViewModel.isStreaming.collectAsStateWithLifecycle()
    val errorMsg by aiViewModel.errorMessage.collectAsStateWithLifecycle()
    val canRetryLast by aiViewModel.canRetryLast.collectAsStateWithLifecycle()
    val selectedLevel by aiViewModel.selectedLevel.collectAsStateWithLifecycle()
    val teacherMode by aiViewModel.teacherMode.collectAsStateWithLifecycle()
    val selectedSubjectId by aiViewModel.selectedSubjectId.collectAsStateWithLifecycle()
    val quizState by aiViewModel.quizState.collectAsStateWithLifecycle()
    val aiExamState by aiViewModel.aiExamState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val selectedSubject = remember(selectedSubjectId) { AcademyContent.subjectById(selectedSubjectId) }
    var input by remember { mutableStateOf("") }
    // Fixed: autoSpeak can now actually be toggled ON/OFF by the speaker button
    var autoSpeak by remember { mutableStateOf(true) }
    var showStudioControls by remember { mutableStateOf(false) }
    var lastSpokenMsgId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val speaker = rememberVexoraSpeaker()
    val ttsReady = speaker.isReady
    val speakingMsgId = speaker.speakingId

    val voiceInput = rememberVexoraVoiceInput { spokenText ->
        input = spokenText
        if (!isStreaming) {
            input = ""
            aiViewModel.sendMessage(spokenText)
        }
    }

    fun speakText(msgId: String, raw: String) {
        speaker.speak(msgId, raw)
    }

    fun submitInput() {
        val toSend = input.trim()
        if (toSend.isBlank() || isStreaming) return
        input = ""
        aiViewModel.sendMessage(toSend)
    }

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            aiViewModel.sendMessage(initialPrompt)
            onConsumeInitialPrompt()
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    // Auto-read newest completed Prof. Vexor reply when voice mode is active
    LaunchedEffect(isStreaming, autoSpeak, messages.lastOrNull()?.id) {
        val last = messages.lastOrNull()
        if (autoSpeak && !isStreaming && last != null && !last.fromUser && last.text.isNotBlank() && last.id != lastSpokenMsgId && !last.id.startsWith("welcome")) {
            lastSpokenMsgId = last.id
            speakText(last.id, last.text)
        }
    }

    // Open ExamScreen once AI 5-question exam is ready
    LaunchedEffect(aiExamState) {
        if (aiExamState is AiExamState.Ready) {
            onStartAiExam((aiExamState as AiExamState.Ready).subjectId)
        }
    }

    val quickPrompts = remember(selectedSubject.id) {
        when (selectedSubject.id) {
            "programacion" -> listOf(
                "Explícame paso a paso los ciclos for en Python",
                "¿Qué diferencia hay entre let y const en JS?",
                "Dame un mini reto de HTML y CSS",
            )
            "matematicas" -> listOf(
                "Resuelve paso a paso: 3x + 5 = 20",
                "¿Cómo sacar porcentajes mentalmente rápido?",
                "Explícame el teorema de Pitágoras con un ejemplo",
            )
            "comunicacion" -> listOf(
                "Corrige: 'ella estudian mucho ayer'",
                "Enséñame la regla de agudas, graves y esdrújulas",
                "Dame 3 ejemplos de metáfora vs símil",
            )
            "ciencias_naturales" -> listOf(
                "¿Cómo funciona la fotosíntesis paso a paso?",
                "Explícame la Segunda Ley de Newton",
                "Resume las partes principales de una célula",
            )
            "ciencias_sociales" -> listOf(
                "Resumen de la civilización maya en Guatemala",
                "¿Qué pasó el 15 de septiembre de 1821?",
                "Principales causas de la Revolución Francesa",
            )
            "ingles" -> listOf(
                "Practica una conversación corta en inglés conmigo",
                "Diferencia entre 'since' y 'for' con ejemplos",
                "Corrige: 'She go to school yesterday'",
            )
            "finanzas" -> listOf(
                "Explícame la regla 50/30/20 con un ejemplo real",
                "¿Cómo funciona el interés compuesto en 5 años?",
                "Dame una idea de emprendimiento escolar con MVP",
            )
            else -> listOf(
                "¿Cómo funciona el phishing y cómo evitarlo?",
                "Diferencia entre RAM, CPU y SSD",
                "Explícame cómo aprende una Inteligencia Artificial",
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.widthIn(max = 860.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Virtual Teacher Header Card (Ultra Pro Voice Studio)
            GlassCard(glowColor = speaker.preset.accentColor, cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VirtualTeacherAvatar(
                            size = 48.dp,
                            isActive = isStreaming || speakingMsgId != null || voiceInput.isListening,
                            accentColor = speaker.preset.accentColor,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = speaker.personaName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraGold,
                                maxLines = 1,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = (if (isStreaming || speakingMsgId != null || voiceInput.isListening) VexoraEmerald else speaker.preset.accentColor).copy(alpha = 0.22f),
                                    border = BorderStroke(
                                        0.8.dp,
                                        (if (isStreaming || speakingMsgId != null || voiceInput.isListening) VexoraEmerald else speaker.preset.accentColor).copy(alpha = 0.5f),
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isStreaming || speakingMsgId != null || voiceInput.isListening) VexoraEmerald else speaker.preset.accentColor),
                                        )
                                        Text(
                                            text = when {
                                                voiceInput.isListening -> "Escuchando"
                                                speakingMsgId != null -> "Hablando"
                                                isStreaming -> "Escribiendo"
                                                else -> speaker.preset.label
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isStreaming || speakingMsgId != null || voiceInput.isListening) VexoraEmerald else speaker.preset.accentColor,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                VoiceWaveVisualizer(
                                    isActive = speakingMsgId != null || voiceInput.isListening,
                                    color = speaker.preset.accentColor,
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                val next = !autoSpeak
                                autoSpeak = next
                                if (!next) {
                                    speaker.stop()
                                } else {
                                    val last = messages.lastOrNull { !it.fromUser && it.text.isNotBlank() && !it.id.startsWith("welcome") }
                                    if (last != null) {
                                        lastSpokenMsgId = last.id
                                        speaker.speak(last.id, last.text)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("teacher_voice_toggle"),
                        ) {
                            Icon(
                                imageVector = if (autoSpeak && ttsReady) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (autoSpeak) "Silenciar lectura automática" else "Activar lectura automática",
                                tint = when {
                                    !ttsReady -> VexoraTextSecondary
                                    autoSpeak -> VexoraEmerald
                                    else -> VexoraRose
                                },
                            )
                        }
                        IconButton(
                            onClick = { showStudioControls = !showStudioControls },
                            modifier = Modifier.testTag("teacher_studio_toggle"),
                        ) {
                            Icon(
                                imageVector = if (showStudioControls) Icons.Default.ExpandLess else Icons.Default.Tune,
                                contentDescription = "Ajustes de voz y modo",
                                tint = if (showStudioControls) VexoraGold else VexoraCyan,
                            )
                        }
                        IconButton(
                            onClick = {
                                speaker.stop()
                                lastSpokenMsgId = null
                                aiViewModel.resetChat()
                            },
                            modifier = Modifier.testTag("teacher_reset_button"),
                        ) {
                            Icon(Icons.Default.Refresh, "Nueva clase", tint = VexoraCyan)
                        }
                    }

                    // Always-accessible quick action buttons (compact height so chat gets maximum space!)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonGameButton(
                            text = "Reto (+45 XP)",
                            icon = Icons.Default.AutoAwesome,
                            startColor = VexoraViolet,
                            endColor = VexoraPurple,
                            modifier = Modifier.weight(1f),
                            testTag = "ai_generate_quiz_button",
                            onClick = { aiViewModel.generateCustomExercise(selectedSubject.id, selectedSubject.name) },
                        )
                        NeonGameButton(
                            text = "Examen IA (5)",
                            icon = Icons.Default.Quiz,
                            startColor = VexoraAmber,
                            endColor = VexoraGold,
                            textColor = VexoraVoid,
                            modifier = Modifier.weight(1f),
                            testTag = "ai_generate_exam_button",
                            onClick = { aiViewModel.generateAiExam(selectedSubject.id, selectedSubject.name, selectedLevel) },
                        )
                    }

                    // Active config summary strip (tap to open full Studio & Subject selector)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VexoraGold.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, VexoraGold.copy(alpha = 0.45f)),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { showStudioControls = !showStudioControls },
                        ) {
                            Text(
                                text = teacherMode.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = VexoraGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = selectedSubject.color.copy(alpha = 0.22f),
                            border = BorderStroke(0.8.dp, selectedSubject.color.copy(alpha = 0.55f)),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { showStudioControls = !showStudioControls },
                        ) {
                            Text(
                                text = selectedSubject.shortName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VexoraCyan.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, VexoraCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { showStudioControls = !showStudioControls },
                        ) {
                            Text(
                                text = selectedLevel,
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = if (showStudioControls) "Ocultar" else "Cambiar",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = VexoraCyan,
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { showStudioControls = !showStudioControls }.padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                    }

                    // Collapsible Studio Drawer: Mode, Level, Subject, Voice & Speed
                    AnimatedVisibility(visible = showStudioControls) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Modo pedagógico", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraGold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(TeacherMode.entries) { mode ->
                                    val active = mode == teacherMode
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) VexoraGold.copy(alpha = 0.24f) else VexoraVoid,
                                        border = BorderStroke(1.dp, if (active) VexoraGold else VexoraBorder),
                                        modifier = Modifier.minimumInteractiveComponentSize().clickable { aiViewModel.setTeacherMode(mode) },
                                    ) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                            color = if (active) VexoraGold else VexoraTextSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                            Text("Nivel y Academia", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraCyan)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("Básico", "Intermedio", "Avanzado")) { lvl ->
                                    val active = lvl == selectedLevel
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraVoid,
                                        border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                                        modifier = Modifier.minimumInteractiveComponentSize().clickable { aiViewModel.setDifficulty(lvl) },
                                    ) {
                                        Text(
                                            text = lvl,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) VexoraCyan else VexoraTextSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                items(AcademyContent.subjects, key = { "ai_sub_${it.id}" }) { subject ->
                                    val active = subject.id == selectedSubject.id
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) subject.color.copy(alpha = 0.32f) else VexoraVoid,
                                        border = BorderStroke(1.dp, if (active) subject.color else VexoraBorder),
                                        modifier = Modifier.minimumInteractiveComponentSize().clickable { aiViewModel.setSubject(subject.id) },
                                    ) {
                                        Text(
                                            text = subject.shortName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) Color.White else VexoraTextSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                            Text("Voz del Maestro", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraCyan)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(MaestroVoicePreset.entries) { preset ->
                                    val selected = preset == speaker.preset
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) preset.accentColor.copy(alpha = 0.25f) else VexoraVoid,
                                        border = BorderStroke(1.dp, if (selected) preset.accentColor else VexoraBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { speaker.selectPreset(preset, preview = true) }
                                            .testTag("ai_voice_preset_${preset.id}"),
                                    ) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal),
                                            color = if (selected) Color.White else VexoraTextSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("Velocidad:", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                MaestroSpeed.entries.forEach { spd ->
                                    val active = spd == speaker.speed
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) VexoraEmerald.copy(alpha = 0.24f) else VexoraVoid,
                                        border = BorderStroke(1.dp, if (active) VexoraEmerald else VexoraBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { speaker.selectSpeed(spd, preview = false) }
                                            .testTag("ai_voice_speed_${spd.id}"),
                                    ) {
                                        Text(
                                            text = spd.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                            color = if (active) VexoraEmerald else VexoraTextSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = if (autoSpeak) "Auto-voz ON" else "Auto-voz OFF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (autoSpeak) VexoraEmerald else VexoraRose,
                                )
                            }
                        }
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
                        verticalAlignment = Alignment.Top,
                    ) {
                        if (!msg.fromUser) {
                            VirtualTeacherAvatar(size = 34.dp, isActive = speakingMsgId == msg.id)
                            Spacer(Modifier.width(7.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = if (msg.fromUser) 18.dp else 6.dp,
                                topEnd = if (msg.fromUser) 6.dp else 18.dp,
                                bottomStart = 18.dp,
                                bottomEnd = 18.dp,
                            ),
                            color = if (msg.fromUser) VexoraElectricBlue.copy(alpha = 0.36f) else VexoraSurface,
                            border = BorderStroke(
                                1.1.dp,
                                if (msg.fromUser) VexoraCyan else if (speakingMsgId == msg.id) VexoraGold else VexoraPurple.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier.widthIn(max = 310.dp),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (msg.fromUser) "Tú" else speaker.personaName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (msg.fromUser) VexoraCyan else speaker.preset.accentColor,
                                )
                                if (msg.text.isBlank() && isStreaming) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = VexoraCyan)
                                        Text("Preparando tu clase...", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                                    }
                                } else if (msg.fromUser) {
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                                } else {
                                    AiMessageRichBody(
                                        rawText = msg.text,
                                        onCopyCode = { snippet ->
                                            val cm = context.getSystemService(ClipboardManager::class.java)
                                            cm?.setPrimaryClip(ClipData.newPlainText("Código Vexora", snippet))
                                            Toast.makeText(context, "Código copiado", Toast.LENGTH_SHORT).show()
                                        },
                                    )
                                }
                                if (!msg.fromUser && msg.text.isNotBlank()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = VexoraCyan.copy(alpha = 0.12f),
                                            border = BorderStroke(0.6.dp, VexoraCyan.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable {
                                                    val cm = context.getSystemService(ClipboardManager::class.java)
                                                    cm?.setPrimaryClip(ClipData.newPlainText("Respuesta Maestro", msg.text))
                                                    Toast.makeText(context, "Texto copiado", Toast.LENGTH_SHORT).show()
                                                },
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = "Copiar respuesta",
                                                    tint = VexoraCyan,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                                Text("Copiar", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                                            }
                                        }
                                        if (ttsReady) {
                                            Spacer(Modifier.width(6.dp))
                                            val isSpeakingThis = speakingMsgId == msg.id
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = (if (isSpeakingThis) VexoraGold else VexoraEmerald).copy(alpha = 0.14f),
                                                border = BorderStroke(0.6.dp, (if (isSpeakingThis) VexoraGold else VexoraEmerald).copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clickable { speakText(msg.id, msg.text) },
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = if (isSpeakingThis) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                                                        contentDescription = if (isSpeakingThis) "Detener audio" else "Escuchar explicación",
                                                        tint = if (isSpeakingThis) VexoraGold else VexoraEmerald,
                                                        modifier = Modifier.size(13.dp),
                                                    )
                                                    Text(
                                                        text = if (isSpeakingThis) "Parar" else "Oír",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isSpeakingThis) VexoraGold else VexoraEmerald,
                                                    )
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

            // Dynamic subject-specific quick prompts
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPrompts) { prompt ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = selectedSubject.color.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, selectedSubject.color.copy(alpha = 0.65f)),
                        modifier = Modifier.minimumInteractiveComponentSize().clickable(enabled = !isStreaming) { aiViewModel.sendMessage(prompt) },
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

            if (errorMsg != null) {
                Surface(color = VexoraRose.copy(alpha = 0.18f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, VexoraRose.copy(alpha = 0.5f))) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(errorMsg!!, color = VexoraRose, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        if (canRetryLast) {
                            TextButton(onClick = { aiViewModel.retryLastMessage() }) {
                                Text("Reintentar", color = VexoraCyan)
                            }
                        }
                        TextButton(onClick = { aiViewModel.clearError() }) { Text("OK", color = VexoraRose) }
                    }
                }
            }

            if (!voiceInput.statusMessage.isNullOrBlank()) {
                Text(
                    text = voiceInput.statusMessage!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (voiceInput.hasPermission) VexoraEmerald else VexoraGold,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            // Input bar with Voice Mic + Keyboard Send + Stop Streaming button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (voiceInput.isListening) VexoraRose else if (voiceInput.hasPermission) VexoraEmerald.copy(alpha = 0.25f) else VexoraSurface,
                    border = BorderStroke(
                        1.dp,
                        if (voiceInput.isListening) VexoraGold else if (voiceInput.hasPermission) VexoraEmerald else VexoraGold,
                    ),
                    modifier = Modifier.size(52.dp),
                ) {
                    IconButton(
                        modifier = Modifier.testTag("ai_voice_mic_button"),
                        onClick = {
                            speaker.stop()
                            voiceInput.toggleListening()
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = if (voiceInput.isListening) "Detener micrófono" else "Hablar con ${speaker.personaName}",
                            tint = if (voiceInput.isListening) Color.White else if (voiceInput.hasPermission) VexoraEmerald else VexoraGold,
                        )
                    }
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = {
                        Text(
                            "Pregúntale a ${speaker.personaName} sobre ${selectedSubject.shortName}...",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("ai_input_field"),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitInput() }),
                    shape = RoundedCornerShape(16.dp),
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
                    color = when {
                        isStreaming -> VexoraRose
                        input.isBlank() -> VexoraSurface
                        else -> VexoraPurple
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isStreaming -> VexoraGold
                            input.isBlank() -> VexoraBorder
                            else -> VexoraCyan
                        },
                    ),
                    modifier = Modifier.size(52.dp),
                ) {
                    IconButton(
                        enabled = isStreaming || input.isNotBlank(),
                        modifier = Modifier.testTag("ai_send_button"),
                        onClick = {
                            if (isStreaming) aiViewModel.cancelStreaming() else submitInput()
                        },
                    ) {
                        Icon(
                            imageVector = if (isStreaming) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.Send,
                            contentDescription = if (isStreaming) "Detener respuesta" else "Enviar al Maestro Virtual",
                            tint = Color.White,
                        )
                    }
                }
            }
        }
    }

    // AI 5-question Exam Loading / Error dialog
    when (val eState = aiExamState) {
        is AiExamState.Loading -> {
            AlertDialog(
                onDismissRequest = { aiViewModel.clearAiExam() },
                containerColor = VexoraSurface,
                title = { Text("Creando examen personalizado...", color = VexoraGold) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = VexoraCyan)
                        Text("${speaker.personaName} está redactando 5 preguntas nuevas de ${selectedSubject.name} ($selectedLevel).", color = VexoraTextSecondary)
                    }
                },
                confirmButton = {},
            )
        }
        is AiExamState.Error -> {
            AlertDialog(
                onDismissRequest = { aiViewModel.clearAiExam() },
                containerColor = VexoraSurface,
                title = { Text("No se pudo generar el examen", color = VexoraRose) },
                text = { Text(eState.message, color = VexoraTextPrimary) },
                confirmButton = {
                    TextButton(onClick = { aiViewModel.generateAiExam(selectedSubject.id, selectedSubject.name, selectedLevel) }) {
                        Text("Reintentar", color = VexoraCyan)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { aiViewModel.clearAiExam() }) { Text("Cerrar", color = VexoraTextSecondary) }
                },
            )
        }
        else -> {}
    }

    // Single quick quiz dialog — earned XP ONLY if answered correctly!
    when (val qState = quizState) {
        is AiQuizState.Loading -> {
            AlertDialog(
                onDismissRequest = { aiViewModel.clearQuiz() },
                containerColor = VexoraSurface,
                title = { Text("Preparando tu reto...", color = VexoraTextPrimary) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = VexoraCyan)
                        Text("${speaker.personaName} está diseñando tu ejercicio.", color = VexoraTextSecondary)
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
                confirmButton = {
                    TextButton(onClick = { aiViewModel.generateCustomExercise(selectedSubject.id, selectedSubject.name) }) {
                        Text("Reintentar", color = VexoraCyan)
                    }
                },
                dismissButton = { TextButton(onClick = { aiViewModel.clearQuiz() }) { Text("Cerrar", color = VexoraTextSecondary) } },
            )
        }
        is AiQuizState.Ready -> {
            val q = qState.question
            var chosen by remember(q.id) { mutableIntStateOf(-1) }
            var checked by remember(q.id) { mutableStateOf(false) }
            var rewarded by remember(q.id) { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { aiViewModel.clearQuiz() },
                containerColor = VexoraSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = VexoraGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Reto de ${speaker.personaName}", color = VexoraGold)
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
                            val isCorrect = chosen == q.correctIndex
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(VexoraVoid, RoundedCornerShape(8.dp)).padding(8.dp)) {
                                Icon(Icons.Default.CheckCircle, null, tint = if (isCorrect) VexoraEmerald else VexoraRose, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = (if (isCorrect) "¡Correcto! +45 XP y +30 monedas. " else "Incorrecto (0 XP). ") + q.explanation,
                                    color = if (isCorrect) VexoraEmerald else VexoraTextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        } else {
                            Text("💡 Pista: ${q.hint}", color = VexoraCyan, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                confirmButton = {
                    if (!checked) {
                        NeonGameButton(
                            text = "Comprobar",
                            enabled = chosen >= 0,
                            onClick = {
                                checked = true
                                if (chosen == q.correctIndex && !rewarded) {
                                    rewarded = true
                                    onEarnQuizReward(45, 30, "¡Reto de ${speaker.personaName} superado! +45 XP y +30 monedas")
                                }
                            },
                        )
                    } else {
                        TextButton(onClick = { aiViewModel.generateCustomExercise(selectedSubject.id, selectedSubject.name) }) {
                            Text("Otro reto", color = VexoraCyan)
                        }
                    }
                },
                dismissButton = { TextButton(onClick = { aiViewModel.clearQuiz() }) { Text("Cerrar", color = VexoraTextSecondary) } },
            )
        }
        AiQuizState.Idle -> {}
    }
}

private val AI_CODE_BLOCK_REGEX = Regex("```(\\w*)\\n?([\\s\\S]*?)```")

@Composable
private fun AiMessageRichBody(
    rawText: String,
    onCopyCode: (String) -> Unit,
) {
    val parts = remember(rawText) {
        val list = mutableListOf<Triple<Boolean, String, String>>() // isCode, lang, content
        var cursor = 0
        AI_CODE_BLOCK_REGEX.findAll(rawText).forEach { match ->
            if (match.range.first > cursor) {
                val prose = rawText.substring(cursor, match.range.first).trim()
                if (prose.isNotEmpty()) list.add(Triple(false, "", prose))
            }
            val lang = match.groupValues[1].ifBlank { "código" }
            val code = match.groupValues[2].trimEnd()
            if (code.isNotEmpty()) list.add(Triple(true, lang, code))
            cursor = match.range.last + 1
        }
        if (cursor < rawText.length) {
            val tail = rawText.substring(cursor).trim()
            if (tail.isNotEmpty()) list.add(Triple(false, "", tail))
        }
        list
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        parts.forEach { (isCode, lang, content) ->
            if (!isCode) {
                Text(
                    text = formatAiMarkdown(content, boldColor = VexoraGold, codeColor = VexoraCyan),
                    style = MaterialTheme.typography.bodyMedium,
                    color = VexoraTextPrimary,
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VexoraVoid,
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0E1B36))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = lang.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = VexoraGold,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VexoraCyan.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onCopyCode(content) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Default.ContentCopy, "Copiar código", tint = VexoraCyan, modifier = Modifier.size(11.dp))
                                    Text("Copiar código", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(10.dp),
                        ) {
                            Text(
                                text = content,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = VexoraCyan,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

