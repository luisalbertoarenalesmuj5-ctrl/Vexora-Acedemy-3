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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.data.AcademyContent
import com.example.data.MassiveCurriculumEngine
import com.example.data.MassiveLesson
import com.example.data.MassiveLessonChallengeBank
import com.example.ui.components.GlassCard
import com.example.ui.components.LessonNodeVisualState
import com.example.ui.components.LessonPathNode
import com.example.ui.components.MassiveLessonChallengeView
import com.example.ui.components.NeonGameButton
import com.example.ui.components.VexoraLessonPathMap
import com.example.ui.components.XpProgressBar
import com.example.ui.components.formatNumber
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid

@Composable
fun MassiveLessonsScreen(
    initialSubjectId: String,
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
    onAskTeacher: (subjectId: String, prompt: String) -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    val allTracks = remember { MassiveCurriculumEngine.allTracks() }
    val isLockedToSingleTrack = remember(initialSubjectId) {
        initialSubjectId != "all" && allTracks.any { it.id == initialSubjectId }
    }
    val initialTrack = remember(initialSubjectId) {
        if (initialSubjectId == "all" || allTracks.none { it.id == initialSubjectId }) allTracks.first()
        else allTracks.first { it.id == initialSubjectId }
    }
    var selectedCategory by remember { mutableStateOf(if (initialSubjectId == "all") "Todas" else initialTrack.category) }
    var activeSubjectId by remember { mutableStateOf(initialTrack.id) }
    var selectedModule by remember { mutableStateOf<Int?>(null) } // 1..25
    var selectedDifficulty by remember { mutableStateOf<String?>(null) }
    var currentPage by remember { mutableIntStateOf(0) }
    var jumpInput by remember { mutableStateOf("") }
    var openedLesson by remember { mutableStateOf<MassiveLesson?>(null) }
    var playingChallengeFor by remember { mutableStateOf<MassiveLesson?>(null) }
    var savedNoteFeedback by remember { mutableStateOf(false) }
    var lockedFeedback by remember { mutableStateOf<String?>(null) }
    var showMapMode by remember { mutableStateOf(true) }

    BackHandler {
        when {
            playingChallengeFor != null -> playingChallengeFor = null
            openedLesson != null -> {
                openedLesson = null
                savedNoteFeedback = false
            }
            else -> onBack()
        }
    }

    val subject = remember(activeSubjectId) { MassiveCurriculumEngine.trackById(activeSubjectId) }
    val visibleTracks = remember(selectedCategory) { MassiveCurriculumEngine.tracksForCategory(selectedCategory) }
    val doneSet = studyState.massiveCompletedBySubject[activeSubjectId].orEmpty()
    val modules = remember(activeSubjectId) { MassiveCurriculumEngine.modulesFor(activeSubjectId) }
    val (pageLessons, totalPages) = remember(activeSubjectId, selectedModule, selectedDifficulty, currentPage) {
        MassiveCurriculumEngine.pageSlice(
            subjectId = activeSubjectId,
            moduleFilter = selectedModule,
            difficultyFilter = selectedDifficulty,
            page = currentPage,
            pageSize = 25,
        )
    }

    if (playingChallengeFor != null) {
        val lesson = playingChallengeFor!!
        val questions = remember(lesson.uniqueKey, subject.id) {
            MassiveLessonChallengeBank.challengeFor(lesson, subject)
        }
        val prevBest = studyState.lessonBestScores[lesson.uniqueKey] ?: 0
        val alreadyDone = lesson.number in doneSet
        MassiveLessonChallengeView(
            lesson = lesson,
            track = subject,
            questions = questions,
            onBackToLesson = { playingChallengeFor = null },
            onChallengeFinished = { correct, total ->
                val passed = correct >= MassiveLessonChallengeBank.MIN_PASS_CORRECT
                if (!passed) {
                    // Strictly zero free XP and lesson stays locked
                    onEarnReward(0, 0, "Lograste $correct/$total. Necesitas al menos 2/3 para ganar XP y desbloquear.")
                } else {
                    val isPerfect = correct >= total
                    val wasPerfect = prevBest >= 3
                    VexoraStudyToolsManager.markMassiveLessonDone(context, lesson.subjectId, lesson.number)
                    VexoraStudyToolsManager.recordLessonBestScore(context, lesson.uniqueKey, correct)
                    val fullXp = lesson.xpReward
                    val fullCoins = lesson.coinsReward
                    val xpEarned = when {
                        isPerfect && !alreadyDone -> fullXp
                        !isPerfect && !alreadyDone -> (fullXp * 0.75).toInt().coerceAtLeast(8)
                        isPerfect && !wasPerfect -> (fullXp * 0.35).toInt().coerceAtLeast(5)
                        else -> (fullXp * 0.25).toInt().coerceAtLeast(4)
                    }
                    val coinsEarned = when {
                        isPerfect && !alreadyDone -> fullCoins
                        !isPerfect && !alreadyDone -> (fullCoins * 0.75).toInt().coerceAtLeast(4)
                        isPerfect && !wasPerfect -> (fullCoins * 0.35).toInt().coerceAtLeast(3)
                        else -> (fullCoins * 0.25).toInt().coerceAtLeast(2)
                    }
                    val label = if (isPerfect) "3/3 Verde" else "2/3 Amarillo"
                    onEarnReward(xpEarned, coinsEarned, "¡Desafío superado ($label) en ${subject.name} #${lesson.number}! +$xpEarned XP")
                }
            },
            onContinueToNext = if (lesson.number < MassiveCurriculumEngine.LESSONS_PER_ACADEMY) {
                {
                    playingChallengeFor = null
                    savedNoteFeedback = false
                    openedLesson = MassiveCurriculumEngine.lessonAt(activeSubjectId, lesson.number + 1)
                }
            } else null,
        )
        return
    }

    if (openedLesson != null) {
        val lesson = openedLesson!!
        val isDone = lesson.number in doneSet
        val bestScore = studyState.lessonBestScores[lesson.uniqueKey] ?: 0
        val isPerfect = bestScore >= 3
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(onClick = { openedLesson = null; savedNoteFeedback = false }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver al índice", tint = VexoraTextPrimary)
                            }
                            Column {
                                Text("Lección #${lesson.number} de 20,000", style = MaterialTheme.typography.labelMedium, color = subject.color)
                                Text("Módulo ${lesson.moduleNumber} • ${lesson.difficulty}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            }
                        }
                        IconButton(onClick = {
                            speaker.speak("ml_${lesson.uniqueKey}", "${lesson.title}. ${lesson.objective} ${lesson.explanation} ${lesson.proTip}")
                        }) {
                            Icon(Icons.Default.RecordVoiceOver, "Escuchar lección", tint = VexoraGold)
                        }
                    }
                }

                item {
                    GlassCard(glowColor = subject.color, cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                            Surface(shape = RoundedCornerShape(10.dp), color = subject.color.copy(alpha = 0.16f)) {
                                Text("Objetivo: ${lesson.objective}", style = MaterialTheme.typography.bodySmall, color = subject.color, modifier = Modifier.padding(10.dp))
                            }
                            Text(lesson.explanation, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                        }
                    }
                }

                item {
                    GlassCard(glowColor = VexoraCyan, cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Ejemplo Aplicado", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = VexoraCyan)
                            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(VexoraVoid).padding(12.dp)) {
                                Text(lesson.example, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = VexoraTextPrimary)
                            }
                        }
                    }
                }

                item {
                    GlassCard(glowColor = VexoraGold, cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Práctica Guiada", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = VexoraGold)
                            Text(lesson.practice, style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                            Text("Autoevaluación: ${lesson.selfCheck}", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                            Text(lesson.proTip, style = MaterialTheme.typography.labelSmall, color = VexoraEmerald)
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeonGameButton(
                            text = if (savedNoteFeedback) "Guardada ✓" else "Guardar Nota",
                            icon = Icons.Default.NoteAdd,
                            startColor = VexoraAmber,
                            endColor = VexoraGold,
                            textColor = VexoraVoid,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                VexoraStudyToolsManager.upsertNote(
                                    context = context,
                                    id = null,
                                    title = "${subject.name} #${lesson.number}: ${lesson.moduleName}",
                                    body = "${lesson.objective}\n\n${lesson.explanation}\n\n${lesson.example}",
                                    subjectId = subject.fallbackSubjectId,
                                )
                                savedNoteFeedback = true
                            },
                        )
                        NeonGameButton(
                            text = "Maestro IA",
                            icon = Icons.Default.Psychology,
                            startColor = VexoraViolet,
                            endColor = VexoraPurple,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onAskTeacher(
                                    subject.fallbackSubjectId,
                                    "Explícame paso a paso la lección #${lesson.number} de ${subject.name}: ${lesson.title}. Dame un ejercicio extra con solución.",
                                )
                            },
                        )
                    }
                }

                item {
                    val btnLabel = when {
                        isPerfect -> "Rejugar Desafío (3/3 Verde ✓)"
                        isDone -> "Subir a 3/3 Verde (Ahora: 2/3 Amarillo)"
                        else -> "Iniciar Desafío (3 preg. • +${lesson.xpReward} XP)"
                    }
                    NeonGameButton(
                        text = btnLabel,
                        icon = if (isPerfect) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                        startColor = if (isPerfect) VexoraEmerald else if (isDone) VexoraGold else subject.color,
                        endColor = if (isPerfect) VexoraCyan else if (isDone) VexoraAmber else VexoraPurple,
                        textColor = if (isPerfect || isDone) VexoraVoid else Color.White,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "massive_start_challenge_button",
                        onClick = { playingChallengeFor = lesson },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "El XP y el desbloqueo de la siguiente lección solo se obtienen superando el desafío de ${subject.name} (mín. 2/3).",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraTextSecondary,
                    )
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VexoraSurface,
                            border = BorderStroke(1.dp, VexoraBorder),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable(enabled = lesson.number > 1) {
                                savedNoteFeedback = false
                                openedLesson = MassiveCurriculumEngine.lessonAt(activeSubjectId, lesson.number - 1)
                            },
                        ) {
                            Row(modifier = Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = if (lesson.number > 1) VexoraCyan else VexoraTextMuted, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Anterior", color = if (lesson.number > 1) VexoraCyan else VexoraTextMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                        val canGoNext = lesson.number < MassiveCurriculumEngine.LESSONS_PER_ACADEMY && lesson.number in doneSet
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VexoraSurface,
                            border = BorderStroke(1.dp, if (canGoNext) VexoraBorder else VexoraBorder.copy(alpha = 0.5f)),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable(enabled = canGoNext) {
                                savedNoteFeedback = false
                                openedLesson = MassiveCurriculumEngine.lessonAt(activeSubjectId, lesson.number + 1)
                            },
                        ) {
                            Row(modifier = Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (canGoNext) "Siguiente" else "Bloqueada", color = if (canGoNext) VexoraCyan else VexoraTextMuted, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                Icon(if (canGoNext) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Lock, null, tint = if (canGoNext) VexoraCyan else VexoraTextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
        return
    }

    // Browser mode
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("massive_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLockedToSingleTrack) "Lecciones de ${subject.name}" else "Biblioteca 620,000 Lecciones",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = VexoraTextPrimary,
                        )
                        Text(
                            text = if (isLockedToSingleTrack) {
                                "Solo ${subject.name} • 20,000 lecciones • Hechas: ${formatNumber(doneSet.size.toLong())}"
                            } else {
                                "31 opciones × 20,000 • Mapa Orbital Vexora • Hechas: ${formatNumber(studyState.totalMassiveCompleted.toLong())}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLockedToSingleTrack) subject.color else VexoraCyan,
                        )
                    }
                    Icon(Icons.Default.LibraryBooks, null, tint = if (isLockedToSingleTrack) subject.color else VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            if (!isLockedToSingleTrack) {
                // Category filter pills only in global Biblioteca mode ("all")
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MassiveCurriculumEngine.categories) { cat ->
                            val active = cat == selectedCategory
                            val count = if (cat == "Todas") allTracks.size else allTracks.count { it.category == cat }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) VexoraGold.copy(alpha = 0.24f) else VexoraVoid,
                                border = BorderStroke(1.dp, if (active) VexoraGold else VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("massive_category_$cat")
                                    .clickable {
                                        selectedCategory = cat
                                        val first = MassiveCurriculumEngine.tracksForCategory(cat).firstOrNull()
                                        if (first != null && MassiveCurriculumEngine.tracksForCategory(cat).none { it.id == activeSubjectId }) {
                                            activeSubjectId = first.id
                                            selectedModule = null
                                            currentPage = 0
                                        }
                                    },
                            ) {
                                Text(
                                    text = "$cat ($count)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                    color = if (active) VexoraGold else VexoraTextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                // Track switcher chips only in global Biblioteca mode ("all")
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(visibleTracks, key = { it.id }) { tr ->
                            val active = tr.id == activeSubjectId
                            val trDone = studyState.massiveCompletedBySubject[tr.id]?.size ?: 0
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) tr.color.copy(alpha = 0.28f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (active) tr.color else VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("massive_subject_${tr.id}")
                                    .clickable {
                                        activeSubjectId = tr.id
                                        selectedModule = null
                                        currentPage = 0
                                    },
                            ) {
                                Text(
                                    text = if (trDone > 0) "${tr.name} ($trDone)" else "${tr.name} • 20K",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                    color = if (active) tr.color else VexoraTextSecondary,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Progress summary + Jump directly to any lesson 1..20000
            item {
                GlassCard(glowColor = subject.color, cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${subject.name}: ${doneSet.size} / 20,000", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = subject.color)
                            Surface(shape = RoundedCornerShape(50), color = VexoraGold.copy(alpha = 0.16f)) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = VexoraGold, modifier = Modifier.size(13.dp))
                                    Text("25 mód. • 4 niveles", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                                }
                            }
                        }
                        XpProgressBar(
                            progress = doneSet.size / MassiveCurriculumEngine.LESSONS_PER_ACADEMY.toFloat(),
                            modifier = Modifier.fillMaxWidth().height(7.dp),
                            startColor = subject.color,
                            endColor = subject.accentColor,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = jumpInput,
                                onValueChange = { jumpInput = it.filter { ch -> ch.isDigit() }.take(5) },
                                placeholder = { Text("Ir a # (1 - 20000)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("massive_jump_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = subject.color, unfocusedBorderColor = VexoraBorder, focusedTextColor = VexoraTextPrimary, unfocusedTextColor = VexoraTextPrimary),
                            )
                            NeonGameButton(
                                text = "Abrir",
                                startColor = subject.color,
                                endColor = subject.accentColor,
                                textColor = Color.White,
                                onClick = {
                                    val num = jumpInput.toIntOrNull()?.coerceIn(1, MassiveCurriculumEngine.LESSONS_PER_ACADEMY) ?: return@NeonGameButton
                                    val isUnlocked = num == 1 || (num - 1) in doneSet
                                    if (isUnlocked) {
                                        lockedFeedback = null
                                        savedNoteFeedback = false
                                        openedLesson = MassiveCurriculumEngine.lessonAt(activeSubjectId, num)
                                    } else {
                                        lockedFeedback = "🔒 La lección #$num tiene candado. Completa primero la #${num - 1} para desbloquearla."
                                    }
                                },
                            )
                        }
                        if (!lockedFeedback.isNullOrBlank()) {
                            Text(lockedFeedback!!, style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                        }
                    }
                }
            }

            // Difficulty filter chips
            item {
                val diffs = listOf("Todas", "Básico", "Intermedio", "Avanzado", "Experto", "Maestro")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(diffs) { d ->
                        val active = (d == "Todas" && selectedDifficulty == null) || selectedDifficulty == d
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraCyan.copy(alpha = 0.24f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable {
                                selectedModule = null
                                selectedDifficulty = if (d == "Todas") null else d
                                currentPage = 0
                            },
                        ) {
                            Text(d, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal), color = if (active) VexoraCyan else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }
            }

            // Module chips (25 modules × 200 lessons)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items((1..modules.size).toList()) { mNum ->
                        val active = selectedModule == mNum
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) subject.color.copy(alpha = 0.24f) else VexoraVoid,
                            border = BorderStroke(1.dp, if (active) subject.color else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable {
                                selectedDifficulty = null
                                selectedModule = if (active) null else mNum
                                currentPage = 0
                            },
                        ) {
                            Text("M$mNum: ${modules[mNum - 1]}", style = MaterialTheme.typography.labelSmall, color = if (active) subject.color else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), maxLines = 1)
                        }
                    }
                }
            }

            // Pagination header + Mapa Vexora / Lista toggle
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Pág. ${currentPage + 1}/$totalPages", style = MaterialTheme.typography.labelLarge, color = VexoraTextPrimary)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showMapMode) subject.color.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (showMapMode) subject.color else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { showMapMode = true },
                        ) {
                            Icon(Icons.Default.Map, "Mapa", tint = if (showMapMode) subject.color else VexoraTextSecondary, modifier = Modifier.padding(6.dp).size(16.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (!showMapMode) subject.color.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (!showMapMode) subject.color else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { showMapMode = false },
                        ) {
                            Icon(Icons.Default.ViewList, "Lista", tint = if (!showMapMode) subject.color else VexoraTextSecondary, modifier = Modifier.padding(6.dp).size(16.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { if (currentPage > 0) currentPage-- }, enabled = currentPage > 0) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Página anterior", tint = if (currentPage > 0) VexoraCyan else VexoraTextMuted)
                        }
                        IconButton(onClick = { if (currentPage < totalPages - 1) currentPage++ }, enabled = currentPage < totalPages - 1) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, "Página siguiente", tint = if (currentPage < totalPages - 1) VexoraCyan else VexoraTextMuted)
                        }
                    }
                }
            }

            if (showMapMode) {
                item {
                    val nodes = pageLessons.map { ml ->
                        val best = studyState.lessonBestScores[ml.uniqueKey] ?: 0
                        val done = ml.number in doneSet
                        val isPerfect = best >= 3
                        val isYellow = best == 2 || (done && best < 3)
                        val unlocked = ml.number == 1 || (ml.number - 1) in doneSet
                        LessonPathNode(
                            id = ml.uniqueKey,
                            number = ml.number,
                            title = ml.moduleName,
                            subtitle = when {
                                isPerfect -> "3/3 Verde • Superada"
                                isYellow -> "2/3 Amarillo • Sube a 3/3"
                                unlocked -> "Desafío mín. 2/3 • +${ml.xpReward} XP"
                                else -> "Gana la #${ml.number - 1} (mín. 2/3)"
                            },
                            state = when {
                                isPerfect -> LessonNodeVisualState.PASSED_GREEN
                                isYellow -> LessonNodeVisualState.PASSED_YELLOW
                                unlocked -> LessonNodeVisualState.CURRENT
                                else -> LessonNodeVisualState.LOCKED
                            },
                            scoreBadge = when {
                                isPerfect -> "3/3"
                                isYellow -> "2/3"
                                else -> null
                            },
                        )
                    }
                    GlassCard(glowColor = subject.color.copy(alpha = 0.55f), cornerRadius = 24.dp) {
                        VexoraLessonPathMap(
                            nodes = nodes,
                            accentColor = subject.color,
                            secondaryColor = subject.accentColor,
                            onNodeClick = { clicked ->
                                val lesson = pageLessons.firstOrNull { it.uniqueKey == clicked.id } ?: return@VexoraLessonPathMap
                                if (clicked.state != LessonNodeVisualState.LOCKED) {
                                    lockedFeedback = null
                                    savedNoteFeedback = false
                                    openedLesson = lesson
                                } else {
                                    lockedFeedback = "🔒 Supera el desafío de la lección #${lesson.number - 1} (mín. 2/3) para desbloquear la #${lesson.number}."
                                }
                            },
                        )
                    }
                }
            } else {
                // Current page lessons (25 items -> ultra smooth, sequential candao lock)
                items(pageLessons, key = { it.uniqueKey }) { lesson ->
                    val best = studyState.lessonBestScores[lesson.uniqueKey] ?: 0
                    val done = lesson.number in doneSet
                    val isPerfect = best >= 3
                    val isYellow = best == 2 || (done && best < 3)
                    val unlocked = lesson.number == 1 || (lesson.number - 1) in doneSet
                    val statusColor = when {
                        isPerfect -> VexoraEmerald
                        isYellow -> VexoraGold
                        unlocked -> subject.color
                        else -> VexoraTextMuted
                    }
                    GlassCard(
                        glowColor = when {
                            isPerfect -> VexoraEmerald
                            isYellow -> VexoraGold
                            unlocked -> subject.color.copy(alpha = 0.85f)
                            else -> VexoraBorder
                        },
                        cornerRadius = 16.dp,
                        onClick = {
                            if (unlocked) {
                                lockedFeedback = null
                                savedNoteFeedback = false
                                openedLesson = lesson
                            } else {
                                lockedFeedback = "🔒 Supera el desafío de la lección #${lesson.number - 1} (mín. 2/3) para desbloquear la #${lesson.number}."
                            }
                        },
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isPerfect -> Brush.linearGradient(listOf(VexoraEmerald.copy(alpha = 0.28f), VexoraEmerald.copy(alpha = 0.14f)))
                                            isYellow -> Brush.linearGradient(listOf(VexoraGold.copy(alpha = 0.28f), VexoraGold.copy(alpha = 0.14f)))
                                            unlocked -> Brush.linearGradient(listOf(subject.color.copy(alpha = 0.35f), VexoraSurface))
                                            else -> Brush.linearGradient(listOf(VexoraBorder.copy(alpha = 0.22f), VexoraSurface))
                                        }
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    isPerfect || isYellow -> Icon(Icons.Default.CheckCircle, "Superada", tint = statusColor, modifier = Modifier.size(22.dp))
                                    !unlocked -> Icon(Icons.Default.Lock, "Bloqueada", tint = VexoraTextMuted, modifier = Modifier.size(20.dp))
                                    else -> Text("#${lesson.number}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Color.White, maxLines = 1)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    lesson.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isPerfect || isYellow) statusColor else if (unlocked) VexoraTextPrimary else VexoraTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    when {
                                        isPerfect -> "3/3 Verde • Dominada"
                                        isYellow -> "2/3 Amarillo • ¡Sube a 3/3!"
                                        unlocked -> "${lesson.difficulty} • Desafío mín. 2/3 • +${lesson.xpReward} XP"
                                        else -> "Bloqueada • Supera el desafío #${lesson.number - 1}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) VexoraTextSecondary else VexoraTextMuted,
                                )
                            }
                            Icon(
                                if (unlocked) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Lock,
                                if (unlocked) "Abrir lección" else "Bloqueada",
                                tint = if (unlocked) statusColor else VexoraTextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
