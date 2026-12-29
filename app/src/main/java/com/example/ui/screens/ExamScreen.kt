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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AcademyContent
import com.example.model.CustomQuestion
import com.example.model.InteractiveQuestion
import com.example.model.QuestionType
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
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
import com.example.ui.theme.VexoraVoid
import kotlinx.coroutines.delay

@Composable
fun ExamScreen(
    subjectId: String,
    customQuestions: List<CustomQuestion>,
    onBack: () -> Unit,
    onFinishExam: (subjectId: String, title: String, score: Int, total: Int, durationSeconds: Int) -> Unit,
) {
    val subjectName = if (subjectId == "all") "Examen Mixto Vexora" else "Examen: ${AcademyContent.subjectById(subjectId).name}"
    val questions = remember(subjectId, customQuestions) {
        val base = AcademyContent.questionsForSubject(subjectId)
        val extra = customQuestions
            .filter { subjectId == "all" || it.subjectId == subjectId }
            .map {
                InteractiveQuestion(
                    id = "cq_${it.id}",
                    subjectId = it.subjectId,
                    prompt = it.prompt,
                    type = QuestionType.entries.firstOrNull { qt -> qt.wire == it.questionType } ?: QuestionType.MULTIPLE_CHOICE,
                    options = it.options,
                    correctIndex = it.correctIndex.toInt(),
                    correctText = it.correctText,
                    explanation = it.explanation,
                    hint = it.hint.ifBlank { "Lee cuidadosamente el enunciado." },
                )
            }
        (base + extra).ifEmpty { AcademyContent.questions.take(4) }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var writtenAnswer by remember { mutableStateOf("") }
    var answered by remember { mutableStateOf(false) }
    var isLastCorrect by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var timerEnabled by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var savedOnce by remember { mutableStateOf(false) }

    LaunchedEffect(timerEnabled, finished) {
        while (!finished) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val currentQ = questions.getOrNull(currentIndex) ?: questions.first()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("exam_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subjectName, style = MaterialTheme.typography.titleLarge, color = VexoraTextPrimary)
                        Text(
                            if (finished) "Resultado final" else "Pregunta ${currentIndex + 1} de ${questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, "Cronómetro", tint = if (timerEnabled) VexoraGold else VexoraTextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${elapsedSeconds}s", style = MaterialTheme.typography.labelMedium, color = VexoraTextPrimary)
                        Spacer(Modifier.width(4.dp))
                        Switch(checked = timerEnabled, onCheckedChange = { timerEnabled = it })
                    }
                }
            }

            if (finished) {
                item {
                    val xp = (score * 60 + 40).coerceAtLeast(40)
                    val coins = (score * 45 + 30).coerceAtLeast(30)
                    GlassCard(glowColor = VexoraGold) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Default.EmojiEvents, "Trofeo", tint = VexoraGold, modifier = Modifier.size(64.dp))
                            Text("¡Examen Completado!", style = MaterialTheme.typography.headlineMedium, color = VexoraGold)
                            Text(
                                text = "$score / ${questions.size} respuestas correctas",
                                style = MaterialTheme.typography.titleLarge,
                                color = VexoraTextPrimary,
                            )
                            Text(
                                text = "Ganaste +$xp XP y +$coins monedas en $elapsedSeconds segundos.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VexoraCyan,
                                textAlign = TextAlign.Center,
                            )
                            NeonGameButton(
                                text = "Volver a la Academia",
                                startColor = VexoraElectricBlue,
                                endColor = VexoraCyan,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "exam_done_button",
                                onClick = onBack,
                            )
                        }
                    }
                }
            } else {
                item {
                    XpProgressBar(
                        progress = (currentIndex + if (answered) 1 else 0).toFloat() / questions.size.toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                        startColor = VexoraPurple,
                        endColor = VexoraCyan,
                    )
                }

                item {
                    GlassCard(glowColor = VexoraCyan) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Surface(color = VexoraPurple.copy(alpha = 0.25f), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = when (currentQ.type) {
                                        QuestionType.MULTIPLE_CHOICE -> "Opción múltiple"
                                        QuestionType.TRUE_FALSE -> "Verdadero o falso"
                                        QuestionType.WRITTEN -> "Respuesta escrita"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                            Text(currentQ.prompt, style = MaterialTheme.typography.titleLarge, color = VexoraTextPrimary)

                            if (currentQ.type == QuestionType.WRITTEN) {
                                OutlinedTextField(
                                    value = writtenAnswer,
                                    onValueChange = { if (!answered) writtenAnswer = it },
                                    label = { Text("Escribe tu respuesta") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("exam_written_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = VexoraCyan,
                                        unfocusedBorderColor = VexoraBorder,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                    ),
                                )
                            } else {
                                currentQ.options.forEachIndexed { idx, opt ->
                                    val isChosen = selectedOption == idx
                                    val isRight = idx == currentQ.correctIndex
                                    val borderCol = when {
                                        answered && isRight -> VexoraEmerald
                                        answered && isChosen && !isRight -> VexoraRose
                                        isChosen -> VexoraCyan
                                        else -> VexoraBorder
                                    }
                                    val bgCol = when {
                                        answered && isRight -> VexoraEmerald.copy(alpha = 0.22f)
                                        answered && isChosen && !isRight -> VexoraRose.copy(alpha = 0.22f)
                                        isChosen -> VexoraCyan.copy(alpha = 0.16f)
                                        else -> VexoraSurface
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bgCol,
                                        border = BorderStroke(1.5.dp, borderCol),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !answered) { selectedOption = idx },
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = VexoraTextPrimary,
                                            modifier = Modifier.padding(14.dp),
                                        )
                                    }
                                }
                            }

                            if (!answered) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NeonGameButton(
                                        text = if (showHint) "Ocultar Pista" else "Pista",
                                        icon = Icons.Default.Lightbulb,
                                        startColor = VexoraAmber,
                                        endColor = VexoraGold,
                                        textColor = VexoraVoid,
                                        onClick = { showHint = !showHint },
                                    )
                                    NeonGameButton(
                                        text = "Comprobar",
                                        startColor = VexoraElectricBlue,
                                        endColor = VexoraCyan,
                                        modifier = Modifier.weight(1f),
                                        testTag = "check_answer_button",
                                        enabled = if (currentQ.type == QuestionType.WRITTEN) writtenAnswer.isNotBlank() else selectedOption >= 0,
                                        onClick = {
                                            val ok = if (currentQ.type == QuestionType.WRITTEN) {
                                                writtenAnswer.trim().equals(currentQ.correctText.trim(), ignoreCase = true)
                                            } else {
                                                selectedOption == currentQ.correctIndex
                                            }
                                            isLastCorrect = ok
                                            if (ok) score++
                                            answered = true
                                        },
                                    )
                                }
                                if (showHint) {
                                    Surface(color = VexoraGold.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)) {
                                        Text("💡 ${currentQ.hint}", style = MaterialTheme.typography.bodySmall, color = VexoraGold, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            } else {
                                // Always explain HOW to solve, whether correct or incorrect!
                                Surface(
                                    color = (if (isLastCorrect) VexoraEmerald else VexoraRose).copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isLastCorrect) VexoraEmerald else VexoraRose),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isLastCorrect) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = if (isLastCorrect) VexoraEmerald else VexoraRose,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (isLastCorrect) "¡Correcto! Así se resuelve:" else "Respuesta incorrecta. Cómo resolverlo:",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isLastCorrect) VexoraEmerald else VexoraRose,
                                            )
                                        }
                                        Text(currentQ.explanation, style = MaterialTheme.typography.bodySmall, color = VexoraTextPrimary)
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                NeonGameButton(
                                    text = if (currentIndex + 1 < questions.size) "Siguiente Pregunta »" else "Finalizar Examen",
                                    startColor = VexoraPurple,
                                    endColor = VexoraCyan,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "next_question_button",
                                    onClick = {
                                        if (currentIndex + 1 < questions.size) {
                                            currentIndex++
                                            selectedOption = -1
                                            writtenAnswer = ""
                                            answered = false
                                            showHint = false
                                        } else {
                                            finished = true
                                            if (!savedOnce) {
                                                savedOnce = true
                                                onFinishExam(subjectId, subjectName, score, questions.size, elapsedSeconds)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
