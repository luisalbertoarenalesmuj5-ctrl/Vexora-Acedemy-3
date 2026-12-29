package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlinx.coroutines.delay

private data class MemoryPair(val id: String, val term: String, val match: String, val color: Color)

private val MEMORY_PAIRS = listOf(
    MemoryPair("p1", "H₂O", "Agua", VexoraCyan),
    MemoryPair("p2", "F = m·a", "Newton", VexoraEmerald),
    MemoryPair("p3", "CPU", "Procesador", VexoraPurple),
    MemoryPair("p4", "1821", "Indep. GT", VexoraGold),
    MemoryPair("p5", "a²+b²=c²", "Pitágoras", VexoraEmerald),
    MemoryPair("p6", "print()", "Python", VexoraCyan),
    MemoryPair("p7", "HTML", "Web", VexoraPurple),
    MemoryPair("p8", "50/30/20", "Ahorro", VexoraGold),
    MemoryPair("p9", "ADN", "Genes", VexoraEmerald),
    MemoryPair("p10", "However", "Sin embargo", VexoraCyan),
)

private data class MemoryCardState(
    val uid: Int,
    val pairId: String,
    val label: String,
    val accent: Color,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)

private fun buildDeck(pairCount: Int): List<MemoryCardState> {
    val chosen = MEMORY_PAIRS.shuffled().take(pairCount)
    val cards = mutableListOf<MemoryCardState>()
    var nextId = 0
    chosen.forEach { p ->
        cards.add(MemoryCardState(nextId++, p.id, p.term, p.color))
        cards.add(MemoryCardState(nextId++, p.id, p.match, p.color))
    }
    return cards.shuffled()
}

@Composable
fun MemoryGameScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var pairCount by remember { mutableIntStateOf(6) }
    var cards by remember { mutableStateOf(buildDeck(6)) }
    var selectedIndices by remember { mutableStateOf(listOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }
    var isNewRecord by remember { mutableStateOf(false) }
    var lockBoard by remember { mutableStateOf(false) }

    val matchedPairs = cards.count { it.isMatched } / 2

    fun restart(newPairs: Int = pairCount) {
        pairCount = newPairs
        cards = buildDeck(newPairs)
        selectedIndices = emptyList()
        moves = 0
        elapsedSeconds = 0
        won = false
        isNewRecord = false
        lockBoard = false
    }

    LaunchedEffect(won, moves) {
        if (won || moves == 0) return@LaunchedEffect
        while (!won) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    LaunchedEffect(selectedIndices) {
        if (selectedIndices.size != 2) return@LaunchedEffect
        lockBoard = true
        val (i1, i2) = selectedIndices
        val c1 = cards[i1]
        val c2 = cards[i2]
        delay(650L)
        if (c1.pairId == c2.pairId) {
            cards = cards.mapIndexed { idx, c ->
                if (idx == i1 || idx == i2) c.copy(isMatched = true, isFaceUp = true) else c
            }
            if (cards.all { it.isMatched }) {
                won = true
                isNewRecord = VexoraStudyToolsManager.recordMemoryWin(context, moves)
                val xp = (pairCount * 10 + (if (moves <= pairCount * 2) 25 else 0)).coerceIn(50, 125)
                val coins = (pairCount * 7).coerceIn(35, 80)
                onEarnReward(
                    xp,
                    coins,
                    if (isNewRecord) "¡Nuevo récord en Memoria ($moves jugadas)! +$xp XP"
                    else "¡Tablero completado en $moves jugadas! +$xp XP",
                )
                speaker.speak("mem_win", "¡Increíble memoria! Completaste todos los pares en $moves jugadas.")
            }
        } else {
            cards = cards.mapIndexed { idx, c ->
                if (idx == i1 || idx == i2) c.copy(isFaceUp = false) else c
            }
        }
        selectedIndices = emptyList()
        lockBoard = false
    }

    val cols = if (pairCount >= 8) 4 else 3
    val rows = cards.chunked(cols)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("memory_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Memoria Vexora", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraEmerald)
                        val recText = if (studyState.bestMemoryMoves > 0) "Récord: ${studyState.bestMemoryMoves} jugadas" else "Encuentra los pares"
                        Text("$recText • Empareja concepto y respuesta", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    IconButton(onClick = { restart(pairCount) }) {
                        Icon(Icons.Default.Replay, "Reiniciar", tint = VexoraCyan)
                    }
                }
            }

            // Difficulty selector
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(6 to "Fácil (6)", 8 to "Medio (8)", 10 to "Pro (10)").forEach { (count, lbl) ->
                        val active = pairCount == count
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraEmerald.copy(alpha = 0.28f) else VexoraSurface,
                            border = BorderStroke(1.2.dp, if (active) VexoraEmerald else VexoraBorder),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { restart(count) },
                        ) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            // Stats bar
            item {
                GlassCard(glowColor = VexoraEmerald) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$matchedPairs/$pairCount", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraEmerald)
                            Text("Pares", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$moves", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                            Text("Jugadas", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${elapsedSeconds}s", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                            Text("Tiempo", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                        }
                    }
                }
            }

            // Win Banner
            if (won) {
                item {
                    GlassCard(glowColor = VexoraGold) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.EmojiEvents, null, tint = VexoraGold, modifier = Modifier.size(44.dp))
                            Text(
                                text = if (isNewRecord) "¡NUEVO RÉCORD EN $moves JUGADAS!" else "¡Tablero completado!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraGold,
                                textAlign = TextAlign.Center,
                            )
                            NeonGameButton(
                                text = "Jugar Otra Vez",
                                icon = Icons.Default.Replay,
                                startColor = VexoraEmerald,
                                endColor = VexoraCyan,
                                textColor = VexoraVoid,
                                onClick = { restart(pairCount) },
                            )
                        }
                    }
                }
            }

            // Grid of 3D Flip Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEachIndexed { rIdx, rowCards ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowCards.forEachIndexed { cIdx, card ->
                                val globalIdx = rIdx * cols + cIdx
                                MemoryTile(
                                    card = card,
                                    modifier = Modifier.weight(1f).aspectRatio(0.95f),
                                    onClick = {
                                        if (lockBoard || card.isFaceUp || card.isMatched || globalIdx in selectedIndices) return@MemoryTile
                                        cards = cards.mapIndexed { idx, c -> if (idx == globalIdx) c.copy(isFaceUp = true) else c }
                                        val nextSel = selectedIndices + globalIdx
                                        if (nextSel.size == 2) moves++
                                        selectedIndices = nextSel
                                    },
                                )
                            }
                            repeat(cols - rowCards.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MemoryTile(
    card: MemoryCardState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shown = card.isFaceUp || card.isMatched
    val rot by animateFloatAsState(
        targetValue = if (shown) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mem_flip",
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when {
            card.isMatched -> VexoraEmerald.copy(alpha = 0.24f)
            rot > 90f -> card.accent.copy(alpha = 0.22f)
            else -> VexoraSurface
        },
        border = BorderStroke(
            width = if (card.isMatched) 1.8.dp else 1.2.dp,
            color = when {
                card.isMatched -> VexoraEmerald
                rot > 90f -> card.accent
                else -> VexoraBorder
            },
        ),
        modifier = modifier
            .graphicsLayer {
                rotationY = rot
                cameraDistance = 10f * density
            }
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (rot > 90f) {
                Text(
                    text = card.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (card.isMatched) VexoraEmerald else VexoraTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { rotationY = 180f },
                )
            } else {
                Icon(Icons.Default.Extension, "Carta oculta", tint = VexoraViolet, modifier = Modifier.size(28.dp))
            }
        }
    }
}
