package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.VexoraHeartsManager
import com.example.core.rememberVexoraHearts
import com.example.core.rememberVexoraSpeaker
import com.example.data.AcademyContent
import com.example.model.CustomQuestion
import com.example.model.InteractiveQuestion
import com.example.model.QuestionType
import com.example.ui.components.GlassCard
import com.example.ui.components.HeartsHudPill
import com.example.ui.components.HeartsRow
import com.example.ui.components.NeonGameButton
import com.example.ui.components.OutOfHeartsCard
import com.example.ui.components.VirtualTeacherAvatar
import com.example.ui.components.VoiceWaveVisualizer
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraOrange
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlinx.coroutines.delay

private data class ExamAnswerRecord(
    val question: InteractiveQuestion,
    val userAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
)

@Composable
fun ExamScreen(
    subjectId: String,
    customQuestions: List<CustomQuestion>,
    preloadedAiQuestions: List<InteractiveQuestion>? = null,
    onClearPreloadedAi: () -> Unit = {},
    isGeneratingAiExam: Boolean = false,
    aiExamError: String? = null,
    onRequestAiExam: (difficulty: String) -> Unit = {},
    onAskTeacher: (prompt: String) -> Unit = {},
    onBack: () -> Unit,
    onFinishExam: (subjectId: String, title: String, score: Int, total: Int, durationSeconds: Int) -> Unit,
) {
    val context = LocalContext.current
    val heartsState = rememberVexoraHearts()
    val speaker = rememberVexoraSpeaker()
    val subjectName = if (subjectId == "all") "Examen Mixto Vexora" else "Examen: ${AcademyContent.subjectById(subjectId).name}"
    val pool = remember(subjectId, customQuestions) {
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
        (base + extra).ifEmpty { AcademyContent.questions.take(5) }
    }

    // Pre-exam setup state
    var selectedDifficulty by remember { mutableStateOf("Todas") }
    var selectedCount by remember { mutableIntStateOf(10) }
    var timerEnabled by remember { mutableStateOf(true) }
    var examStarted by remember { mutableStateOf(!preloadedAiQuestions.isNullOrEmpty()) }
    var activeQuestions by remember {
        mutableStateOf(
            if (!preloadedAiQuestions.isNullOrEmpty()) preloadedAiQuestions else pool.take(10)
        )
    }
    var isAiGeneratedRun by remember { mutableStateOf(!preloadedAiQuestions.isNullOrEmpty()) }

    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var writtenAnswer by remember { mutableStateOf("") }
    var answered by remember { mutableStateOf(false) }
    var isLastCorrect by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var savedOnce by remember { mutableStateOf(false) }
    val answerRecords = remember { mutableStateListOf<ExamAnswerRecord>() }

    val filteredPool = remember(pool, selectedDifficulty) {
        if (selectedDifficulty == "Todas") pool else pool.filter { it.difficulty.equals(selectedDifficulty, ignoreCase = true) }.ifEmpty { pool }
    }

    fun startStandardExam() {
        if (VexoraHeartsManager.refresh(context).isLockedOut) return
        val shuffled = filteredPool.shuffled()
        val chosen = if (selectedCount <= 0) shuffled else shuffled.take(selectedCount.coerceAtMost(shuffled.size))
        onClearPreloadedAi()
        speaker.stop()
        isAiGeneratedRun = false
        activeQuestions = chosen
        currentIndex = 0
        score = 0
        combo = 0
        maxCombo = 0
        selectedOption = -1
        writtenAnswer = ""
        answered = false
        isLastCorrect = false
        showHint = false
        finished = false
        elapsedSeconds = 0
        savedOnce = false
        answerRecords.clear()
        examStarted = true
    }

    LaunchedEffect(preloadedAiQuestions) {
        if (!preloadedAiQuestions.isNullOrEmpty()) {
            activeQuestions = preloadedAiQuestions
            isAiGeneratedRun = true
            currentIndex = 0
            score = 0
            combo = 0
            maxCombo = 0
            selectedOption = -1
            writtenAnswer = ""
            answered = false
            isLastCorrect = false
            showHint = false
            finished = false
            elapsedSeconds = 0
            savedOnce = false
            answerRecords.clear()
            examStarted = true
        }
    }

    LaunchedEffect(examStarted, timerEnabled, finished, heartsState.isLockedOut) {
        if (examStarted && timerEnabled && !finished && !heartsState.isLockedOut) {
            while (!finished && timerEnabled && !heartsState.isLockedOut) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    BackHandler {
        onClearPreloadedAi()
        onBack()
    }

    val currentQ = activeQuestions.getOrNull(currentIndex) ?: activeQuestions.firstOrNull() ?: pool.first()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = {
                        onClearPreloadedAi()
                        onBack()
                    }, modifier = Modifier.testTag("exam_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAiGeneratedRun) "$subjectName (IA)" else subjectName,
                            style = MaterialTheme.typography.titleLarge,
                            color = VexoraTextPrimary,
                        )
                        Text(
                            text = when {
                                !examStarted -> "Configura tu examen • ${pool.size} preguntas disponibles"
                                finished -> "Resultado final"
                                else -> "Pregunta ${currentIndex + 1} de ${activeQuestions.size} • ${currentQ.difficulty}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HeartsHudPill(heartsState = heartsState)
                        if (examStarted && !finished && !heartsState.isLockedOut) {
                            if (combo >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VexoraOrange.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, VexoraOrange),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Default.LocalFireDepartment, "Racha", tint = VexoraOrange, modifier = Modifier.size(14.dp))
                                        Text("x$combo", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                                    }
                                }
                            }
                            if (timerEnabled) {
                                Surface(shape = RoundedCornerShape(50), color = VexoraSurface, border = BorderStroke(1.dp, VexoraBorder)) {
                                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Timer, "Tiempo", tint = VexoraGold, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("${elapsedSeconds}s", style = MaterialTheme.typography.labelSmall, color = VexoraTextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (heartsState.isLockedOut && !finished) {
                item {
                    OutOfHeartsCard(
                        heartsState = heartsState,
                        onOpenTeacher = {
                            onClearPreloadedAi()
                            speaker.stop()
                            onAskTeacher("Me quedé sin corazones en $subjectName. Ayúdame a repasar con ejemplos claros mientras se recargan mis 5 corazones.")
                        },
                        onClose = {
                            onClearPreloadedAi()
                            speaker.stop()
                            onBack()
                        },
                    )
                }
            } else if (!examStarted) {
                // Pre-exam Pro Setup Panel
                item {
                    GlassCard(glowColor = VexoraCyan, cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Elige la dificultad", style = MaterialTheme.typography.titleMedium, color = VexoraGold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("Todas", "Básico", "Intermedio", "Avanzado")) { diff ->
                                    val active = selectedDifficulty == diff
                                    val count = if (diff == "Todas") pool.size else pool.count { it.difficulty.equals(diff, ignoreCase = true) }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                                        border = BorderStroke(1.2.dp, if (active) VexoraCyan else VexoraBorder),
                                        modifier = Modifier.minimumInteractiveComponentSize().clickable { selectedDifficulty = diff },
                                    ) {
                                        Text(
                                            text = "$diff ($count)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) VexoraCyan else VexoraTextSecondary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        )
                                    }
                                }
                            }

                            Text("Cantidad de preguntas", style = MaterialTheme.typography.titleMedium, color = VexoraGold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(5 to "5", 10 to "10", 0 to "Todas (${filteredPool.size})").forEach { (value, label) ->
                                    val active = selectedCount == value
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) VexoraPurple.copy(alpha = 0.35f) else VexoraSurface,
                                        border = BorderStroke(1.2.dp, if (active) VexoraPurple else VexoraBorder),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { selectedCount = value },
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) Color.White else VexoraTextSecondary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 12.dp),
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Timer, "Cronómetro", tint = if (timerEnabled) VexoraGold else VexoraTextSecondary)
                                    Text("Cronómetro activo", style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                                }
                                Switch(checked = timerEnabled, onCheckedChange = { timerEnabled = it })
                            }

                            NeonGameButton(
                                text = "Iniciar Examen »",
                                icon = Icons.Default.PlayArrow,
                                startColor = VexoraElectricBlue,
                                endColor = VexoraCyan,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "start_exam_button",
                                onClick = { startStandardExam() },
                            )
                        }
                    }
                }

                // AI Exam Generator Card
                item {
                    GlassCard(glowColor = VexoraPurple, cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                VirtualTeacherAvatar(size = 54.dp, isActive = isGeneratingAiExam, accentColor = speaker.preset.accentColor)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Examen Infinito con ${speaker.personaName}", style = MaterialTheme.typography.titleMedium, color = VexoraGold)
                                    Text(
                                        "Genera 5 preguntas inéditas usando Gemini adaptadas a tu nivel.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexoraTextSecondary,
                                    )
                                }
                            }
                            if (!aiExamError.isNullOrBlank()) {
                                Surface(color = VexoraRose.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                                    Text(aiExamError, color = VexoraRose, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                                }
                            }
                            NeonGameButton(
                                text = if (isGeneratingAiExam) "Generando examen..." else "Generar Examen IA (5)",
                                icon = Icons.Default.AutoAwesome,
                                startColor = VexoraViolet,
                                endColor = VexoraPurple,
                                enabled = !isGeneratingAiExam,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "exam_ai_generate_button",
                                onClick = {
                                    val diff = if (selectedDifficulty == "Todas") "Intermedio" else selectedDifficulty
                                    onRequestAiExam(diff)
                                },
                            )
                            if (isGeneratingAiExam) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = VexoraCyan)
                                    Text("El Maestro Virtual está preparando tus preguntas...", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                                }
                            }
                        }
                    }
                }
            } else if (finished) {
                // Ultra-Pro Results Screen
                item {
                    val total = activeQuestions.size.coerceAtLeast(1)
                    val pct = (score * 100) / total
                    val (gradeLabel, gradeColor) = when {
                        pct >= 95 -> "S+ LEYENDA" to VexoraGold
                        pct >= 80 -> "A SOBRESALIENTE" to VexoraEmerald
                        pct >= 60 -> "B NOTABLE" to VexoraCyan
                        else -> "C EN PROGRESO" to VexoraOrange
                    }
                    val xp = if (score <= 0) 0 else (score * 60 + if (pct >= 60) 50 else 0)
                    val coins = if (score <= 0) 0 else (score * 45 + if (pct >= 60) 35 else 0)

                    GlassCard(glowColor = gradeColor, cornerRadius = 26.dp) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(Icons.Default.EmojiEvents, "Trofeo", tint = gradeColor, modifier = Modifier.size(56.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = gradeColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.2.dp, gradeColor),
                            ) {
                                Text(
                                    text = gradeLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = gradeColor,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                                )
                            }

                            // Accuracy ring
                            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 11.dp.toPx()
                                    val arcSize = Size(size.width - stroke, size.height - stroke)
                                    val topLeft = Offset(stroke / 2f, stroke / 2f)
                                    drawArc(VexoraBorder.copy(alpha = 0.5f), -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                                    drawArc(
                                        Brush.sweepGradient(listOf(gradeColor, VexoraCyan, VexoraPurple, gradeColor)),
                                        -90f,
                                        360f * (pct / 100f),
                                        false,
                                        topLeft,
                                        arcSize,
                                        style = Stroke(stroke, cap = StrokeCap.Round),
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$pct%", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                                    Text("$score/$total", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ResultMiniStat("Racha Máx.", "x$maxCombo", VexoraOrange, Modifier.weight(1f))
                                ResultMiniStat("Tiempo", "${elapsedSeconds}s", VexoraCyan, Modifier.weight(1f))
                                ResultMiniStat("Botín", "+$xp XP", VexoraGold, Modifier.weight(1f))
                            }

                            Text(
                                text = if (score <= 0) "0 aciertos: no se otorgó XP. ¡Repasa y vuelve a intentarlo!"
                                else if (pct >= 60) "¡Aprobado con bono! También ganaste +$coins monedas virtuales."
                                else "Ganaste +$coins monedas por tus aciertos. ¡Llega al 60% para el bono!",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (pct >= 60) VexoraEmerald else VexoraOrange,
                                textAlign = TextAlign.Center,
                            )

                            NeonGameButton(
                                text = "Repasar con ${speaker.personaName}",
                                icon = Icons.Default.Psychology,
                                startColor = VexoraViolet,
                                endColor = speaker.preset.accentColor,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "exam_review_teacher_button",
                                onClick = {
                                    onClearPreloadedAi()
                                    val prompt = "Acabo de terminar un examen de $subjectName y saqué $score/$total ($pct%). Dame consejos clave y un mini plan de repaso para llegar al 100%."
                                    onAskTeacher(prompt)
                                },
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NeonGameButton(
                                    text = "Otro Examen",
                                    icon = Icons.Default.Refresh,
                                    startColor = VexoraAmber,
                                    endColor = VexoraGold,
                                    textColor = VexoraVoid,
                                    modifier = Modifier.weight(1f),
                                    testTag = "exam_retry_button",
                                    onClick = {
                                        onClearPreloadedAi()
                                        speaker.stop()
                                        examStarted = false
                                    },
                                )
                                NeonGameButton(
                                    text = "Listo",
                                    startColor = VexoraElectricBlue,
                                    endColor = VexoraCyan,
                                    modifier = Modifier.weight(1f),
                                    testTag = "exam_done_button",
                                    onClick = {
                                        onClearPreloadedAi()
                                        speaker.stop()
                                        onBack()
                                    },
                                )
                            }
                        }
                    }
                }

                // Detailed Answer Review
                if (answerRecords.isNotEmpty()) {
                    item {
                        Text(
                            text = "Revisión de respuestas (${answerRecords.count { it.isCorrect }}/${answerRecords.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = VexoraTextPrimary,
                        )
                    }
                    items(answerRecords) { rec ->
                        GlassCard(glowColor = if (rec.isCorrect) VexoraEmerald else VexoraRose, cornerRadius = 18.dp) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = if (rec.isCorrect) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (rec.isCorrect) VexoraEmerald else VexoraRose,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = rec.question.prompt,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = VexoraTextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Text(
                                    text = "Tu respuesta: ${rec.userAnswer}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (rec.isCorrect) VexoraEmerald else VexoraRose,
                                )
                                if (!rec.isCorrect) {
                                    Text(
                                        text = "Correcta: ${rec.correctAnswer}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraGold,
                                    )
                                }
                                Text(
                                    text = rec.question.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VexoraTextSecondary,
                                )
                            }
                        }
                    }
                }
            } else {
                // Active Exam Question
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Aciertos: $score/${activeQuestions.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = VexoraEmerald,
                            )
                            HeartsRow(hearts = heartsState.hearts, maxHearts = VexoraHeartsManager.MAX_HEARTS, iconSize = 19.dp)
                        }
                        XpProgressBar(
                            progress = (currentIndex + if (answered) 1 else 0).toFloat() / activeQuestions.size.coerceAtLeast(1).toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            startColor = VexoraPurple,
                            endColor = VexoraCyan,
                        )
                    }
                }

                item {
                    GlassCard(glowColor = VexoraCyan) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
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
                                    Surface(
                                        color = when (currentQ.difficulty) {
                                            "Avanzado" -> VexoraRose.copy(alpha = 0.22f)
                                            "Intermedio" -> VexoraGold.copy(alpha = 0.22f)
                                            else -> VexoraEmerald.copy(alpha = 0.22f)
                                        },
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text(
                                            text = currentQ.difficulty,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (currentQ.difficulty) {
                                                "Avanzado" -> VexoraRose
                                                "Intermedio" -> VexoraGold
                                                else -> VexoraEmerald
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    VoiceWaveVisualizer(
                                        isActive = speaker.isSpeaking && speaker.speakingId == "exam_q_$currentIndex",
                                        color = speaker.preset.accentColor,
                                    )
                                    IconButton(
                                        modifier = Modifier.testTag("exam_read_question_button"),
                                        onClick = {
                                            val key = "exam_q_$currentIndex"
                                            if (speaker.isSpeaking && speaker.speakingId == key) {
                                                speaker.stop()
                                            } else {
                                                val textToRead = buildString {
                                                    append(currentQ.prompt)
                                                    if (currentQ.options.isNotEmpty()) {
                                                        append(". Opciones: ")
                                                        append(currentQ.options.joinToString(". "))
                                                    }
                                                    if (answered) {
                                                        append(". ")
                                                        append(if (isLastCorrect) "Respuesta correcta. " else "Respuesta incorrecta. ")
                                                        append(currentQ.explanation)
                                                    }
                                                }
                                                speaker.speak(key, textToRead)
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (speaker.isSpeaking && speaker.speakingId == "exam_q_$currentIndex") {
                                                Icons.Default.StopCircle
                                            } else {
                                                Icons.Default.RecordVoiceOver
                                            },
                                            contentDescription = "Escuchar pregunta con ${speaker.personaName}",
                                            tint = speaker.preset.accentColor,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                            Text(currentQ.prompt, style = MaterialTheme.typography.titleLarge, color = VexoraTextPrimary)

                            if (currentQ.type == QuestionType.WRITTEN) {
                                OutlinedTextField(
                                    value = writtenAnswer,
                                    onValueChange = { if (!answered) writtenAnswer = it },
                                    label = { Text("Escribe tu respuesta") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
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
                                        text = if (showHint) "Ocultar" else "Pista",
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
                                            val chosenText = if (currentQ.type == QuestionType.WRITTEN) {
                                                writtenAnswer.trim()
                                            } else {
                                                currentQ.options.getOrNull(selectedOption).orEmpty()
                                            }
                                            val correctLabel = if (currentQ.type == QuestionType.WRITTEN) {
                                                currentQ.correctText
                                            } else {
                                                currentQ.options.getOrNull(currentQ.correctIndex).orEmpty()
                                            }
                                            answerRecords.add(ExamAnswerRecord(currentQ, chosenText, correctLabel, ok))
                                            isLastCorrect = ok
                                            if (ok) {
                                                score++
                                                combo++
                                                if (combo > maxCombo) maxCombo = combo
                                            } else {
                                                combo = 0
                                                VexoraHeartsManager.loseHeart(context)
                                            }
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
                                Surface(
                                    color = (if (isLastCorrect) VexoraEmerald else VexoraRose).copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isLastCorrect) VexoraEmerald else VexoraRose),
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isLastCorrect) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = if (isLastCorrect) VexoraEmerald else VexoraRose,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (isLastCorrect) "¡Correcto! Así se resuelve:" else "Incorrecto. Cómo resolverlo:",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isLastCorrect) VexoraEmerald else VexoraRose,
                                            )
                                        }
                                        Text(currentQ.explanation, style = MaterialTheme.typography.bodySmall, color = VexoraTextPrimary)
                                        if (!isLastCorrect && currentQ.type == QuestionType.WRITTEN) {
                                            Text("Respuesta correcta: ${currentQ.correctText}", style = MaterialTheme.typography.labelMedium, color = VexoraGold)
                                        }
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NeonGameButton(
                                        text = "Explicar",
                                        icon = Icons.Default.Psychology,
                                        startColor = VexoraViolet,
                                        endColor = VexoraPurple,
                                        testTag = "explain_with_teacher_button",
                                        onClick = {
                                            onAskTeacher("Explícame paso a paso esta pregunta y cómo evitar errores:\n\"${currentQ.prompt}\"")
                                        },
                                    )
                                    NeonGameButton(
                                        text = if (currentIndex + 1 < activeQuestions.size) "Siguiente »" else "Ver Resultado",
                                        startColor = VexoraElectricBlue,
                                        endColor = VexoraCyan,
                                        modifier = Modifier.weight(1f),
                                        testTag = "next_question_button",
                                        onClick = {
                                            if (currentIndex + 1 < activeQuestions.size) {
                                                currentIndex++
                                                selectedOption = -1
                                                writtenAnswer = ""
                                                answered = false
                                                showHint = false
                                            } else {
                                                finished = true
                                                if (!savedOnce) {
                                                    savedOnce = true
                                                    onFinishExam(subjectId, if (isAiGeneratedRun) "$subjectName (IA)" else subjectName, score, activeQuestions.size, elapsedSeconds)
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
}

@Composable
private fun ResultMiniStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
        }
    }
}
