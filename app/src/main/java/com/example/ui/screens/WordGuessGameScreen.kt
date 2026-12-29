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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

private data class SecretWord(val word: String, val subject: String, val clue: String)

private val SECRET_WORDS = listOf(
    SecretWord("PYTHON", "Programación", "Lenguaje famoso por su sintaxis limpia e ideal para IA."),
    SecretWord("ALGORITMO", "Programación", "Secuencia ordenada de pasos para resolver un problema."),
    SecretWord("PITAGORAS", "Matemáticas", "Teorema de los triángulos rectángulos: a² + b² = c²."),
    SecretWord("HIPOTENUSA", "Matemáticas", "El lado más largo de un triángulo rectángulo."),
    SecretWord("FOTOSINTESIS", "Ciencias", "Proceso con el que las plantas liberan oxígeno usando luz."),
    SecretWord("MITOCONDRIA", "Ciencias", "Organelo celular encargado de producir energía."),
    SecretWord("TIKAL", "Sociales", "Gran ciudad maya ubicada en Petén, Guatemala."),
    SecretWord("QUETZAL", "Sociales", "Ave nacional y moneda de Guatemala."),
    SecretWord("METAFORA", "Lenguaje", "Figura literaria que compara directamente sin usar 'como'."),
    SecretWord("ESDRUJULA", "Lenguaje", "Palabra que SIEMPRE lleva tilde en la antepenúltima sílaba."),
    SecretWord("BINARIO", "Tecnología", "Sistema numérico de ceros y unos que usan las computadoras."),
    SecretWord("SEGURIDAD", "Tecnología", "Protección de cuentas con HTTPS y doble factor."),
    SecretWord("PRESUPUESTO", "Finanzas", "Plan para organizar ingresos, gastos y ahorro mensual."),
    SecretWord("INTERES", "Finanzas", "Ganancia o costo generado por el uso del dinero en el tiempo."),
)

private val KEYBOARD_ROWS = listOf(
    "QWERTYUIOP",
    "ASDFGHJKLÑ",
    "ZXCVBNM",
)

@Composable
fun WordGuessGameScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var wordIndex by remember { mutableIntStateOf(0) }
    val shuffledWords = remember { SECRET_WORDS.shuffled() }
    val secret = shuffledWords[wordIndex % shuffledWords.size]
    var guessedLetters by remember(wordIndex) { mutableStateOf(setOf<Char>()) }
    var wrongAttempts by remember(wordIndex) { mutableIntStateOf(0) }
    var currentStreak by remember { mutableIntStateOf(0) }
    var roundDone by remember(wordIndex) { mutableStateOf(false) }
    var roundWon by remember(wordIndex) { mutableStateOf(false) }

    val maxAttempts = 6
    val revealedWord = secret.word.map { ch -> if (ch in guessedLetters) ch else '_' }.joinToString(" ")

    fun pressLetter(ch: Char) {
        if (roundDone || ch in guessedLetters) return
        val next = guessedLetters + ch
        guessedLetters = next
        if (ch !in secret.word) {
            val nextWrong = wrongAttempts + 1
            wrongAttempts = nextWrong
            if (nextWrong >= maxAttempts) {
                roundDone = true
                roundWon = false
                currentStreak = 0
                speaker.speak("word_lose", "La palabra era ${secret.word.lowercase()}. ¡Intenta con la siguiente!")
            }
        } else if (secret.word.all { it in next }) {
            roundDone = true
            roundWon = true
            val nextStreak = currentStreak + 1
            currentStreak = nextStreak
            val newBest = VexoraStudyToolsManager.recordWordGameWin(context, nextStreak)
            val xp = (40 + (maxAttempts - wrongAttempts) * 8).coerceIn(40, 90)
            val coins = 35
            onEarnReward(
                xp,
                coins,
                if (newBest) "¡Adivinaste ${secret.word}! Nuevo récord racha $nextStreak (+$xp XP)"
                else "¡Adivinaste ${secret.word}! +$xp XP y +$coins monedas",
            )
            speaker.speak("word_win", "¡Correcto! La palabra es ${secret.word.lowercase()}.")
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wordgame_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ahorcado Pro", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraPurple)
                        Text("Racha: $currentStreak • Récord: ${studyState.bestWordStreak}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    Icon(Icons.Default.Spellcheck, "Palabras", tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            item {
                GlassCard(glowColor = if (roundDone) (if (roundWon) VexoraEmerald else VexoraRose) else VexoraPurple, cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            repeat(maxAttempts) { i ->
                                val alive = i < (maxAttempts - wrongAttempts)
                                Icon(
                                    imageVector = if (alive) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (alive) VexoraRose else VexoraTextSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Surface(shape = RoundedCornerShape(50), color = VexoraCyan.copy(alpha = 0.18f)) {
                            Text(secret.subject, style = MaterialTheme.typography.labelSmall, color = VexoraCyan, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                        }
                        Text(
                            text = if (roundDone && !roundWon) secret.word.toCharArray().joinToString(" ") else revealedWord,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 3.sp,
                            ),
                            color = if (roundDone) (if (roundWon) VexoraEmerald else VexoraRose) else VexoraTextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VexoraVoid,
                            border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Default.Lightbulb, "Pista", tint = VexoraGold, modifier = Modifier.size(20.dp))
                                Text(secret.clue, style = MaterialTheme.typography.bodySmall, color = VexoraGold, modifier = Modifier.weight(1f))
                            }
                        }
                        if (roundDone) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (roundWon) Icon(Icons.Default.EmojiEvents, null, tint = VexoraGold)
                                Text(
                                    text = if (roundWon) "¡Excelente! Racha actual: $currentStreak" else "Sin intentos. La palabra era ${secret.word}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (roundWon) VexoraEmerald else VexoraRose,
                                )
                            }
                            NeonGameButton(
                                text = "Siguiente Palabra »",
                                icon = Icons.Default.Replay,
                                startColor = VexoraEmerald,
                                endColor = VexoraCyan,
                                textColor = VexoraVoid,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { wordIndex++ },
                            )
                        }
                    }
                }
            }

            // On-screen keyboard
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    KEYBOARD_ROWS.forEach { rowStr ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        ) {
                            rowStr.forEach { ch ->
                                val used = ch in guessedLetters
                                val hit = used && ch in secret.word
                                val miss = used && ch !in secret.word
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        hit -> VexoraEmerald.copy(alpha = 0.3f)
                                        miss -> VexoraRose.copy(alpha = 0.25f)
                                        else -> VexoraSurface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            hit -> VexoraEmerald
                                            miss -> VexoraRose
                                            else -> VexoraBorder
                                        },
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable(enabled = !used && !roundDone) { pressLetter(ch) },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = ch.toString(),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (used) (if (hit) VexoraEmerald else VexoraTextSecondary.copy(alpha = 0.45f)) else VexoraTextPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
