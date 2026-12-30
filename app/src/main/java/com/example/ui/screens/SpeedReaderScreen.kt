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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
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
import kotlinx.coroutines.delay

private data class ReadingPassage(val id: String, val title: String, val text: String)

private val curatedPassages = listOf(
    ReadingPassage(
        "code",
        "Pensar como Programador",
        "Programar no consiste solo en escribir líneas de código en un idioma técnico. Consiste en dividir problemas grandes en pasos pequeños, claros y ordenados. Cuando entiendes un algoritmo, puedes automatizar tareas repetitivas, crear aplicaciones útiles y transformar ideas en herramientas reales para millones de personas.",
    ),
    ReadingPassage(
        "science",
        "El Poder del Cerebro",
        "Tu cerebro contiene cerca de ochenta y seis mil millones de neuronas que crean conexiones nuevas cada vez que practicas una habilidad. Dormir bien, hidratarte y repasar con intervalos espaciados multiplica tu memoria y acelera la comprensión en matemáticas, ciencias e idiomas.",
    ),
    ReadingPassage(
        "finance",
        "Interés Compuesto",
        "El interés compuesto es uno de los conceptos más poderosos de las finanzas personales. Ocurre cuando las ganancias de tu ahorro generan nuevas ganancias con el paso del tiempo. Comenzar pronto, aunque sea con cantidades modestas, te permite construir estabilidad y libertad financiera.",
    ),
)

@Composable
fun SpeedReaderScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var selectedId by remember { mutableStateOf(curatedPassages.first().id) }
    var rawText by remember { mutableStateOf(curatedPassages.first().text) }
    var wpm by remember { mutableIntStateOf(260) }
    var isPlaying by remember { mutableStateOf(false) }
    var wordIndex by remember { mutableIntStateOf(0) }
    var finishedRewarded by remember { mutableStateOf(false) }

    val words = remember(rawText) {
        rawText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val safeIndex = wordIndex.coerceIn(0, (words.size - 1).coerceAtLeast(0))
    val currentWord = words.getOrNull(safeIndex) ?: "Listo"

    LaunchedEffect(isPlaying, wpm, words.size) {
        if (!isPlaying || words.isEmpty()) return@LaunchedEffect
        val delayMs = (60_000L / wpm.coerceIn(120, 600)).coerceAtLeast(90L)
        while (isPlaying && wordIndex < words.lastIndex) {
            delay(delayMs)
            wordIndex++
        }
        if (isPlaying && wordIndex >= words.lastIndex && words.size >= 15) {
            isPlaying = false
            val isBest = VexoraStudyToolsManager.recordReadingWpm(context, wpm)
            if (!finishedRewarded) {
                finishedRewarded = true
                val xp = (12 + (wpm / 40)).coerceAtMost(30)
                val coins = (xp / 2).coerceAtLeast(6)
                val bestTxt = if (isBest) " ¡Nuevo récord!" else ""
                onEarnReward(xp, coins, "¡Lectura completada a $wpm PPM!$bestTxt +$xp XP")
            }
        } else if (wordIndex >= words.lastIndex) {
            isPlaying = false
        }
    }

    val orpAnnotated = remember(currentWord) {
        val focalIdx = when {
            currentWord.length <= 1 -> 0
            currentWord.length <= 5 -> 1
            currentWord.length <= 9 -> 2
            else -> 3
        }.coerceAtMost((currentWord.length - 1).coerceAtLeast(0))
        buildAnnotatedString {
            withStyle(SpanStyle(color = VexoraTextPrimary)) { append(currentWord.substring(0, focalIdx)) }
            withStyle(SpanStyle(color = VexoraCyan, fontWeight = FontWeight.Black)) { append(currentWord.substring(focalIdx, focalIdx + 1)) }
            if (focalIdx + 1 < currentWord.length) {
                withStyle(SpanStyle(color = VexoraTextPrimary)) { append(currentWord.substring(focalIdx + 1)) }
            }
        }
    }

    val progress = if (words.size <= 1) 0f else safeIndex.toFloat() / words.lastIndex.toFloat()
    val estSeconds = if (wpm <= 0) 0 else ((words.size - safeIndex) * 60) / wpm

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("speed_reader_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text("Lector Rápido Pro", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                            Text("Récord: ${studyState.bestReadingWpm} PPM • Modo RSVP focal", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                        }
                    }
                    IconButton(onClick = { speaker.speak("sr_read", rawText.take(500)) }) {
                        Icon(Icons.Default.RecordVoiceOver, "Escuchar texto", tint = VexoraGold)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(curatedPassages) { p ->
                        val active = selectedId == p.id
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    isPlaying = false
                                    selectedId = p.id
                                    rawText = p.text
                                    wordIndex = 0
                                    finishedRewarded = false
                                },
                        ) {
                            Text(p.title, color = if (active) VexoraCyan else VexoraTextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal), modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                        }
                    }
                }
            }

            item {
                GlassCard(glowColor = if (isPlaying) VexoraCyan else VexoraPurple, cornerRadius = 26.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(VexoraVoid),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.width(2.dp).height(10.dp).background(VexoraCyan.copy(alpha = 0.7f)))
                                Text(
                                    text = orpAnnotated,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                )
                                Box(Modifier.width(2.dp).height(10.dp).background(VexoraCyan.copy(alpha = 0.7f)))
                            }
                        }

                        XpProgressBar(progress = progress, modifier = Modifier.fillMaxWidth().height(8.dp), startColor = VexoraCyan, endColor = VexoraEmerald)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${safeIndex + 1} / ${words.size} palabras", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            Text("Restante: ~${estSeconds}s", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                        }

                        // WPM controls
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            IconButton(onClick = { wpm = (wpm - 30).coerceAtLeast(150) }) {
                                Icon(Icons.Default.Remove, "Reducir velocidad", tint = VexoraCyan)
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = VexoraSurface, border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.5f))) {
                                Text("$wpm PPM", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = VexoraCyan, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                            }
                            IconButton(onClick = { wpm = (wpm + 30).coerceAtMost(570) }) {
                                Icon(Icons.Default.Add, "Aumentar velocidad", tint = VexoraEmerald)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonGameButton(
                                text = if (isPlaying) "Pausar" else if (wordIndex >= words.lastIndex) "Leer de nuevo" else "Iniciar Lectura",
                                icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                startColor = if (isPlaying) VexoraPurple else VexoraCyan,
                                endColor = if (isPlaying) VexoraViolet else VexoraEmerald,
                                textColor = if (isPlaying) Color.White else VexoraVoid,
                                modifier = Modifier.weight(1f),
                                testTag = "speed_reader_play_button",
                                onClick = {
                                    if (wordIndex >= words.lastIndex) {
                                        wordIndex = 0
                                        finishedRewarded = false
                                    }
                                    isPlaying = !isPlaying
                                },
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = VexoraSurface,
                                border = BorderStroke(1.dp, VexoraBorder),
                                modifier = Modifier.minimumInteractiveComponentSize().size(52.dp).clickable {
                                    isPlaying = false
                                    wordIndex = 0
                                    finishedRewarded = false
                                },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Refresh, "Reiniciar", tint = VexoraTextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = rawText,
                    onValueChange = {
                        isPlaying = false
                        selectedId = "custom"
                        rawText = it.take(1500)
                        wordIndex = 0
                        finishedRewarded = false
                    },
                    label = { Text("Pega tu propio texto para entrenar lectura") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VexoraCyan,
                        unfocusedBorderColor = VexoraBorder,
                        focusedTextColor = VexoraTextPrimary,
                        unfocusedTextColor = VexoraTextPrimary,
                        focusedContainerColor = VexoraSurface,
                        unfocusedContainerColor = VexoraSurface,
                        focusedLabelColor = VexoraCyan,
                        unfocusedLabelColor = VexoraTextMuted,
                    ),
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
