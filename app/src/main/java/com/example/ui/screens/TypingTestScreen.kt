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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid

private val typingPrompts = mapOf(
    "Español" to listOf(
        "La disciplina diaria transforma pequeños pasos en grandes logros.",
        "Aprender a programar abre puertas para resolver problemas reales.",
        "La ciencia nos enseña a observar, preguntar y comprobar cada idea.",
    ),
    "Inglés" to listOf(
        "Practice every single day and your confidence will grow fast.",
        "Knowledge is power when you turn ideas into real projects.",
        "Focus on progress over perfection and enjoy the learning journey.",
    ),
    "Código" to listOf(
        "fun greet(name: String) = \"Hola, \$name!\"",
        "val squares = (1..5).map { it * it }",
        "if (score >= 90) println(\"Excelente\") else println(\"Sigue\")",
    ),
)

@Composable
fun TypingTestScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var category by remember { mutableStateOf("Español") }
    var target by remember { mutableStateOf(typingPrompts["Español"]!!.first()) }
    var typed by remember { mutableStateOf("") }
    var startedAtMs by remember { mutableLongStateOf(0L) }
    var finishedWpm by remember { mutableStateOf<Int?>(null) }
    var finishedAcc by remember { mutableStateOf<Int?>(null) }

    fun loadNext(cat: String = category) {
        category = cat
        val pool = typingPrompts[cat] ?: typingPrompts["Español"]!!
        target = pool.filter { it != target }.randomOrNull() ?: pool.first()
        typed = ""
        startedAtMs = 0L
        finishedWpm = null
        finishedAcc = null
    }

    val correctChars = remember(typed, target) {
        typed.indices.count { i -> i < target.length && typed[i] == target[i] }
    }
    val accuracy = if (typed.isEmpty()) 100 else (correctChars * 100 / typed.length)
    val progress = if (target.isEmpty()) 0f else (typed.length.toFloat() / target.length.toFloat()).coerceIn(0f, 1f)

    val coloredPrompt = remember(target, typed) {
        buildAnnotatedString {
            target.forEachIndexed { idx, ch ->
                when {
                    idx < typed.length && typed[idx] == ch -> withStyle(SpanStyle(color = VexoraEmerald, fontWeight = FontWeight.Bold)) { append(ch) }
                    idx < typed.length -> withStyle(SpanStyle(color = VexoraRose, background = VexoraRose.copy(alpha = 0.25f))) { append(ch) }
                    idx == typed.length -> withStyle(SpanStyle(color = VexoraVoid, background = VexoraCyan, fontWeight = FontWeight.Bold)) { append(ch) }
                    else -> withStyle(SpanStyle(color = VexoraTextMuted)) { append(ch) }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("typing_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mecanografía Pro", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                        Text("Récord: ${studyState.bestTypingWpm} PPM • Español, Inglés y Código", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                    }
                    Icon(Icons.Default.Keyboard, null, tint = VexoraPurple, modifier = Modifier.size(28.dp))
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Español", "Inglés", "Código").forEach { cat ->
                        val active = category == cat
                        val accent = when (cat) {
                            "Inglés" -> VexoraCyan
                            "Código" -> VexoraPurple
                            else -> VexoraEmerald
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) accent.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (active) accent else VexoraBorder),
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { loadNext(cat) },
                        ) {
                            Text(cat, color = if (active) accent else VexoraTextSecondary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(vertical = 11.dp).fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }

            item {
                GlassCard(glowColor = if (finishedWpm != null) VexoraGold else VexoraCyan, cornerRadius = 22.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Precisión: $accuracy%", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = if (accuracy >= 90) VexoraEmerald else if (accuracy >= 70) VexoraGold else VexoraRose)
                            Text("Progreso: ${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = VexoraCyan)
                        }
                        XpProgressBar(progress = progress, modifier = Modifier.fillMaxWidth().height(7.dp), startColor = VexoraCyan, endColor = VexoraEmerald)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(VexoraVoid)
                                .padding(14.dp),
                        ) {
                            Text(
                                text = coloredPrompt,
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                fontFamily = if (category == "Código") FontFamily.Monospace else FontFamily.Default,
                            )
                        }

                        if (finishedWpm == null) {
                            OutlinedTextField(
                                value = typed,
                                onValueChange = { input ->
                                    if (startedAtMs == 0L && input.isNotEmpty()) startedAtMs = System.currentTimeMillis()
                                    val clipped = input.take(target.length)
                                    typed = clipped
                                    if (clipped.length == target.length && startedAtMs > 0L) {
                                        val minutes = ((System.currentTimeMillis() - startedAtMs).coerceAtLeast(1000L)) / 60_000.0
                                        val wordsTyped = target.trim().split(Regex("\\s+")).size.coerceAtLeast(1)
                                        val wpmVal = (wordsTyped / minutes).toInt().coerceIn(5, 220)
                                        val finalAcc = if (clipped.isEmpty()) 0 else (clipped.indices.count { i -> clipped[i] == target[i] } * 100 / clipped.length)
                                        finishedWpm = wpmVal
                                        finishedAcc = finalAcc
                                        val isBest = VexoraStudyToolsManager.recordTypingWpm(context, wpmVal)
                                        if (finalAcc >= 70) {
                                            val xp = (15 + (wpmVal / 6)).coerceAtMost(40)
                                            val coins = (xp / 2).coerceAtLeast(6)
                                            val bestTxt = if (isBest) " ¡Nuevo récord!" else ""
                                            onEarnReward(xp, coins, "¡Mecanografía: $wpmVal PPM • $finalAcc% prec.!$bestTxt +$xp XP")
                                            speaker.speak("typing_done", "Completaste la prueba a $wpmVal palabras por minuto con $finalAcc por ciento de precisión.")
                                        }
                                    }
                                },
                                label = { Text("Escribe la frase exactamente aquí...") },
                                singleLine = false,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth().testTag("typing_input"),
                                shape = RoundedCornerShape(14.dp),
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
                        } else {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = VexoraGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, VexoraGold),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${finishedWpm} PPM", style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black), color = VexoraGold)
                                    Text("Precisión final: ${finishedAcc}%", style = MaterialTheme.typography.titleSmall, color = VexoraEmerald)
                                }
                            }
                        }

                        NeonGameButton(
                            text = if (finishedWpm != null) "Siguiente Frase" else "Cambiar Frase",
                            icon = Icons.Default.Refresh,
                            startColor = VexoraCyan,
                            endColor = VexoraPurple,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "typing_next_button",
                            onClick = { loadNext() },
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
