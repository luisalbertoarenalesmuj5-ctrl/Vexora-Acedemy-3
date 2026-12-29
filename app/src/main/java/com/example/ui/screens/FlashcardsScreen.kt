package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.data.AcademyContent
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.VoiceWaveVisualizer
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid

private data class StudyFlashcard(
    val id: String,
    val subjectId: String,
    val topic: String,
    val difficulty: String,
    val frontTitle: String,
    val frontPrompt: String,
    val backAnswer: String,
    val keyPoints: List<String>,
)

@Composable
fun FlashcardsScreen(
    initialSubjectId: String = "all",
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
    onAskTeacher: (subjectId: String, prompt: String) -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) {
        onDispose { speaker.stop() }
    }

    val allCards = remember {
        AcademyContent.lessons.map { lesson ->
            StudyFlashcard(
                id = "fc_${lesson.id}",
                subjectId = lesson.subjectId,
                topic = lesson.topic,
                difficulty = lesson.difficulty,
                frontTitle = lesson.title,
                frontPrompt = lesson.summary,
                backAnswer = lesson.content,
                keyPoints = lesson.keyPoints,
            )
        }
    }

    var selectedSubject by remember(initialSubjectId) { mutableStateOf(initialSubjectId) }
    var filterMode by remember { mutableStateOf("all") } // all, pending, mastered
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var sessionMasteredIds by remember { mutableStateOf(setOf<String>()) }
    var rewardClaimedCount by remember { mutableIntStateOf(0) }

    val baseDeck = remember(allCards, selectedSubject, filterMode, studyState.masteredCardIds, shuffleSeed) {
        val bySubject = if (selectedSubject == "all") allCards else allCards.filter { it.subjectId == selectedSubject }
        val byStatus = when (filterMode) {
            "pending" -> bySubject.filter { it.id !in studyState.masteredCardIds }
            "mastered" -> bySubject.filter { it.id in studyState.masteredCardIds }
            else -> bySubject
        }
        if (shuffleSeed == 0) byStatus else byStatus.shuffled(kotlin.random.Random(shuffleSeed))
    }

    val safeIndex = if (baseDeck.isEmpty()) 0 else currentIndex.coerceIn(0, baseDeck.lastIndex)
    val currentCard = baseDeck.getOrNull(safeIndex)
    val totalMasteredAll = allCards.count { it.id in studyState.masteredCardIds }
    val subjectTotalCards = if (selectedSubject == "all") allCards.size else allCards.count { it.subjectId == selectedSubject }
    val subjectMastered = (if (selectedSubject == "all") allCards else allCards.filter { it.subjectId == selectedSubject })
        .count { it.id in studyState.masteredCardIds }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "flashcard_flip",
    )

    val canClaimSessionReward = sessionMasteredIds.size >= (rewardClaimedCount + 1) * 5

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("flashcards_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Flashcards Pro", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                        Text("$totalMasteredAll/${allCards.size} tarjetas dominadas • Toca para girar", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    IconButton(
                        onClick = {
                            speaker.stop()
                            shuffleSeed++
                            currentIndex = 0
                            isFlipped = false
                        },
                        modifier = Modifier.testTag("flashcards_shuffle_button"),
                    ) {
                        Icon(Icons.Default.Shuffle, "Barajar mazo", tint = VexoraGold)
                    }
                }
            }

            // Progress bar card
            item {
                GlassCard(glowColor = VexoraCyan) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Progreso del mazo",
                                style = MaterialTheme.typography.titleSmall,
                                color = VexoraTextPrimary,
                            )
                            Text(
                                text = "$subjectMastered / $subjectTotalCards",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraEmerald,
                            )
                        }
                        XpProgressBar(
                            progress = if (subjectTotalCards == 0) 0f else subjectMastered.toFloat() / subjectTotalCards.toFloat(),
                            modifier = Modifier.fillMaxWidth(),
                            startColor = VexoraCyan,
                            endColor = VexoraEmerald,
                        )
                        // Status filter chips
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val modes = listOf("all" to "Todas", "pending" to "Por repasar", "mastered" to "Dominadas")
                            modes.forEach { (key, label) ->
                                val active = filterMode == key
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) VexoraPurple.copy(alpha = 0.30f) else VexoraVoid,
                                    border = BorderStroke(1.dp, if (active) VexoraPurple else VexoraBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            speaker.stop()
                                            filterMode = key
                                            currentIndex = 0
                                            isFlipped = false
                                        },
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color.White else VexoraTextSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subject Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val active = selectedSubject == "all"
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.2.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    speaker.stop()
                                    selectedSubject = "all"
                                    currentIndex = 0
                                    isFlipped = false
                                },
                        ) {
                            Text("Todas (8)", style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                    items(AcademyContent.subjects, key = { it.id }) { subject ->
                        val active = selectedSubject == subject.id
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) subject.color.copy(alpha = 0.32f) else VexoraSurface,
                            border = BorderStroke(1.2.dp, if (active) subject.color else VexoraBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    speaker.stop()
                                    selectedSubject = subject.id
                                    currentIndex = 0
                                    isFlipped = false
                                },
                        ) {
                            Text(subject.shortName, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else VexoraTextSecondary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                }
            }

            // Session Reward Banner when earned (never free XP: must dominate 5+ cards)
            if (canClaimSessionReward) {
                item {
                    GlassCard(glowColor = VexoraGold) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.EmojiEvents, "Bono listo", tint = VexoraGold, modifier = Modifier.size(32.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("¡Ronda de 5 tarjetas completada!", style = MaterialTheme.typography.titleSmall, color = VexoraGold)
                                Text("Reclama tu premio por repasar activamente.", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            }
                            NeonGameButton(
                                text = "+60 XP",
                                startColor = VexoraGold,
                                endColor = VexoraEmerald,
                                textColor = VexoraVoid,
                                testTag = "flashcards_claim_bonus_button",
                                onClick = {
                                    rewardClaimedCount++
                                    onEarnReward(60, 40, "¡Bono de Flashcards! +60 XP y +40 monedas")
                                },
                            )
                        }
                    }
                }
            }

            // Main 3D Flip Card
            item {
                if (currentCard == null) {
                    GlassCard(glowColor = VexoraEmerald) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.Style, null, tint = VexoraEmerald, modifier = Modifier.size(48.dp))
                            Text(
                                text = if (filterMode == "pending") "¡Ya dominaste todas las tarjetas de este filtro!" else "No hay tarjetas en este filtro.",
                                style = MaterialTheme.typography.titleMedium,
                                color = VexoraTextPrimary,
                                textAlign = TextAlign.Center,
                            )
                            NeonGameButton(
                                text = "Ver Todas las Tarjetas",
                                icon = Icons.Default.Replay,
                                onClick = {
                                    filterMode = "all"
                                    currentIndex = 0
                                    isFlipped = false
                                },
                            )
                        }
                    }
                } else {
                    val subject = AcademyContent.subjectById(currentCard.subjectId)
                    val mastered = currentCard.id in studyState.masteredCardIds
                    val isBack = rotation > 90f
                    val utteranceId = "${currentCard.id}_${if (isBack) "back" else "front"}"
                    val isThisSpeaking = speaker.speakingId == utteranceId

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Card counter row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Tarjeta ${safeIndex + 1} de ${baseDeck.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = VexoraCyan,
                            )
                            if (mastered) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VexoraEmerald.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, VexoraEmerald),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = VexoraEmerald, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Dominada", style = MaterialTheme.typography.labelSmall, color = VexoraEmerald)
                                    }
                                }
                            } else {
                                Text(
                                    text = "${subject.shortName} • ${currentCard.difficulty}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subject.accentColor,
                                )
                            }
                        }

                        // 3D Flip Container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 290.dp)
                                .graphicsLayer {
                                    rotationY = rotation
                                    cameraDistance = 12f * density
                                }
                                .clip(RoundedCornerShape(26.dp))
                                .clickable { isFlipped = !isFlipped }
                                .testTag("flashcard_flip_surface"),
                        ) {
                            if (!isBack) {
                                // FRONT SIDE
                                GlassCard(
                                    glowColor = subject.color,
                                    cornerRadius = 26.dp,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 290.dp),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 290.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(subject.color.copy(alpha = 0.16f), Color.Transparent, VexoraVoid.copy(alpha = 0.35f))
                                                )
                                            )
                                            .padding(22.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = subject.color.copy(alpha = 0.25f),
                                            border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.65f)),
                                        ) {
                                            Text(
                                                text = "PREGUNTA • ${currentCard.topic.uppercase()}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = subject.accentColor,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Text(
                                                text = currentCard.frontTitle,
                                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = VexoraTextPrimary,
                                                textAlign = TextAlign.Center,
                                            )
                                            Text(
                                                text = currentCard.frontPrompt,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = VexoraTextSecondary,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(Icons.Default.Flip, null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                                            Text("Toca la tarjeta para ver la respuesta", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                                        }
                                    }
                                }
                            } else {
                                // BACK SIDE (counter-rotated so text reads naturally)
                                Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                                    GlassCard(
                                        glowColor = VexoraGold,
                                        cornerRadius = 26.dp,
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 290.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 290.dp)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(VexoraGold.copy(alpha = 0.14f), Color.Transparent, VexoraVoid.copy(alpha = 0.35f))
                                                    )
                                                )
                                                .padding(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = VexoraGold.copy(alpha = 0.22f),
                                                border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.7f)),
                                            ) {
                                                Text(
                                                    text = "RESPUESTA CLAVE",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = VexoraGold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                                )
                                            }
                                            Text(
                                                text = currentCard.backAnswer,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = VexoraTextPrimary,
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                currentCard.keyPoints.forEach { pt ->
                                                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Icon(Icons.Default.CheckCircle, null, tint = VexoraEmerald, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                                        Text(pt, style = MaterialTheme.typography.bodySmall, color = VexoraEmerald)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Voice read-aloud + Ask Maestro bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = speaker.preset.accentColor.copy(alpha = if (isThisSpeaking) 0.28f else 0.14f),
                                border = BorderStroke(1.dp, speaker.preset.accentColor.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        val speech = if (isBack) {
                                            "${currentCard.backAnswer}. Puntos clave: ${currentCard.keyPoints.joinToString(". ")}"
                                        } else {
                                            "${currentCard.frontTitle}. ${currentCard.frontPrompt}"
                                        }
                                        speaker.speak(utteranceId, speech)
                                    }
                                    .testTag("flashcards_speak_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    if (isThisSpeaking) {
                                        VoiceWaveVisualizer(isActive = true, color = speaker.preset.accentColor)
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.Default.StopCircle, "Detener lectura", tint = VexoraGold, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Parar", style = MaterialTheme.typography.labelMedium, color = VexoraGold)
                                    } else {
                                        Icon(Icons.Default.RecordVoiceOver, "Escuchar tarjeta", tint = speaker.preset.accentColor, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Escuchar (${speaker.personaName})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = speaker.preset.accentColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = VexoraViolet.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, VexoraPurple.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onAskTeacher(
                                            currentCard.subjectId,
                                            "Explícame de forma fácil y con un ejemplo práctico: ${currentCard.frontTitle}.",
                                        )
                                    }
                                    .testTag("flashcards_ask_ai_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.Psychology, "Preguntar al Maestro", tint = VexoraPurple, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Duda IA", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }

                        // Action Controls: Repasar luego / La domino
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NeonGameButton(
                                text = "Repasar Luego",
                                icon = Icons.Default.Replay,
                                startColor = VexoraSurface,
                                endColor = VexoraRose.copy(alpha = 0.75f),
                                modifier = Modifier.weight(1f),
                                testTag = "flashcards_review_later_button",
                                onClick = {
                                    speaker.stop()
                                    isFlipped = false
                                    if (baseDeck.size > 1) currentIndex = (safeIndex + 1) % baseDeck.size
                                },
                            )
                            NeonGameButton(
                                text = if (mastered) "Dominada ✓" else "¡La Domino!",
                                icon = Icons.Default.CheckCircle,
                                startColor = if (mastered) VexoraEmerald else VexoraCyan,
                                endColor = VexoraEmerald,
                                textColor = VexoraVoid,
                                modifier = Modifier.weight(1f),
                                testTag = "flashcards_master_button",
                                onClick = {
                                    speaker.stop()
                                    if (!mastered) {
                                        VexoraStudyToolsManager.markCardMastered(context, currentCard.id)
                                        sessionMasteredIds = sessionMasteredIds + currentCard.id
                                    }
                                    isFlipped = false
                                    if (baseDeck.size > 1) currentIndex = (safeIndex + 1) % baseDeck.size
                                },
                            )
                        }

                        // Prev / Next navigation row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    speaker.stop()
                                    isFlipped = false
                                    currentIndex = if (safeIndex == 0) (baseDeck.size - 1).coerceAtLeast(0) else safeIndex - 1
                                },
                                enabled = baseDeck.size > 1,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Anterior", tint = VexoraCyan)
                            }
                            Text(
                                text = "Sesión actual: ${sessionMasteredIds.size} dominadas (meta 5 = +60 XP)",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = {
                                    speaker.stop()
                                    isFlipped = false
                                    currentIndex = if (baseDeck.isEmpty()) 0 else (safeIndex + 1) % baseDeck.size
                                },
                                enabled = baseDeck.size > 1,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, "Siguiente", tint = VexoraCyan)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
