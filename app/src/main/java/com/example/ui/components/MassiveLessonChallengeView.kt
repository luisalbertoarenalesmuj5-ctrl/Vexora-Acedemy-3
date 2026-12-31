package com.example.ui.components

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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumTrack
import com.example.data.MassiveLesson
import com.example.data.MassiveLessonChallengeBank
import com.example.model.InteractiveQuestion
import com.example.ui.theme.VexoraAmber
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

@Composable
fun MassiveLessonChallengeView(
    lesson: MassiveLesson,
    track: CurriculumTrack,
    questions: List<InteractiveQuestion>,
    onBackToLesson: () -> Unit,
    onChallengeFinished: (correctCount: Int, totalCount: Int) -> Unit,
    onContinueToNext: (() -> Unit)?,
) {
    var currentIndex by remember(lesson.uniqueKey) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.uniqueKey) { mutableStateOf<Int?>(null) }
    var answered by remember(lesson.uniqueKey) { mutableStateOf(false) }
    var showHint by remember(lesson.uniqueKey) { mutableStateOf(false) }
    var correctCount by remember(lesson.uniqueKey) { mutableIntStateOf(0) }
    var finished by remember(lesson.uniqueKey) { mutableStateOf(false) }
    var rewardDispatched by remember(lesson.uniqueKey) { mutableStateOf(false) }

    val total = questions.size.coerceAtLeast(1)
    val passed = correctCount >= MassiveLessonChallengeBank.MIN_PASS_CORRECT
    val perfect = correctCount >= total

    fun resetChallenge() {
        currentIndex = 0
        selectedOption = null
        answered = false
        showHint = false
        correctCount = 0
        finished = false
        rewardDispatched = false
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBackToLesson, modifier = Modifier.testTag("massive_challenge_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver a la lección", tint = VexoraTextPrimary)
                        }
                        Column {
                            Text(
                                text = "Desafío • ${track.name} #${lesson.number}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = track.color,
                            )
                            Text(
                                text = if (finished) "Resultado final" else "Pregunta ${currentIndex + 1} de $total • Mín. 2/3 para XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraTextSecondary,
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = VexoraEmerald.copy(alpha = 0.16f), border = BorderStroke(1.dp, VexoraEmerald.copy(alpha = 0.5f))) {
                        Text(
                            text = "$correctCount/$total",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            color = VexoraEmerald,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            if (!finished) {
                val q = questions[currentIndex.coerceIn(0, questions.lastIndex)]
                val isCorrect = selectedOption == q.correctIndex

                item {
                    XpProgressBar(
                        progress = (currentIndex + if (answered) 1 else 0).toFloat() / total.toFloat(),
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        startColor = track.color,
                        endColor = VexoraCyan,
                    )
                }

                item {
                    GlassCard(glowColor = track.color, cornerRadius = 22.dp) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = track.color.copy(alpha = 0.18f)) {
                                Text(
                                    text = "${track.name} • ${q.difficulty}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = track.color,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = q.prompt,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = VexoraTextPrimary,
                            )
                            TextButton(
                                onClick = { showHint = !showHint },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Default.Lightbulb, null, tint = VexoraGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (showHint) "Ocultar pista" else "Ver pista", color = VexoraGold)
                            }
                            if (showHint) {
                                Surface(shape = RoundedCornerShape(12.dp), color = VexoraGold.copy(alpha = 0.12f), border = BorderStroke(1.dp, VexoraGold.copy(alpha = 0.45f))) {
                                    Text(
                                        text = q.hint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexoraGold,
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                items(q.options.size) { optIdx ->
                    val optionText = q.options[optIdx]
                    val isSelected = selectedOption == optIdx
                    val isRightOpt = optIdx == q.correctIndex
                    val borderColor = when {
                        !answered && isSelected -> VexoraCyan
                        answered && isRightOpt -> VexoraEmerald
                        answered && isSelected && !isRightOpt -> VexoraRose
                        else -> VexoraBorder
                    }
                    val bgColor = when {
                        answered && isRightOpt -> VexoraEmerald.copy(alpha = 0.16f)
                        answered && isSelected && !isRightOpt -> VexoraRose.copy(alpha = 0.16f)
                        else -> VexoraSurface
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (answered && (isRightOpt || isSelected)) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("massive_challenge_opt_$optIdx")
                            .clickable(enabled = !answered) {
                                selectedOption = optIdx
                                answered = true
                                if (optIdx == q.correctIndex) correctCount++
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(borderColor.copy(alpha = 0.22f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = ('A' + optIdx).toString(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    color = if (answered && isRightOpt) VexoraEmerald else if (answered && isSelected) VexoraRose else VexoraTextPrimary,
                                )
                            }
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VexoraTextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (answered && isRightOpt) {
                                Icon(Icons.Default.CheckCircle, "Correcta", tint = VexoraEmerald, modifier = Modifier.size(22.dp))
                            } else if (answered && isSelected && !isRightOpt) {
                                Icon(Icons.Default.Cancel, "Incorrecta", tint = VexoraRose, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }

                if (answered) {
                    item {
                        GlassCard(glowColor = if (isCorrect) VexoraEmerald else VexoraRose, cornerRadius = 18.dp) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isCorrect) "¡Correcto! +1 acierto" else "Respuesta incorrecta",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isCorrect) VexoraEmerald else VexoraRose,
                                )
                                Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                            }
                        }
                    }
                    item {
                        NeonGameButton(
                            text = if (currentIndex < questions.lastIndex) "Siguiente Pregunta »" else "Ver Resultado",
                            startColor = if (isCorrect) VexoraEmerald else track.color,
                            endColor = VexoraCyan,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "massive_challenge_next",
                            onClick = {
                                if (currentIndex < questions.lastIndex) {
                                    currentIndex++
                                    selectedOption = null
                                    answered = false
                                    showHint = false
                                } else {
                                    finished = true
                                    if (!rewardDispatched) {
                                        rewardDispatched = true
                                        onChallengeFinished(correctCount, total)
                                    }
                                }
                            },
                        )
                    }
                }
            } else {
                // Result screen
                val accent = when {
                    perfect -> VexoraEmerald
                    passed -> VexoraGold
                    else -> VexoraRose
                }
                item {
                    GlassCard(glowColor = accent, cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = if (passed) Icons.Default.WorkspacePremium else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(62.dp),
                            )
                            Text(
                                text = when {
                                    perfect -> "¡PERFECTO 3/3! (Verde)"
                                    passed -> "¡APROBADO 2/3! (Amarillo)"
                                    else -> "DESAFÍO NO SUPERADO"
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                color = accent,
                                textAlign = TextAlign.Center,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(total) { i ->
                                    Icon(
                                        imageVector = if (i < correctCount) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    perfect -> "Lograste $correctCount/$total aciertos. Ganaste el 100% del XP y monedas y desbloqueaste la siguiente lección."
                                    passed -> "Lograste $correctCount/$total aciertos. Ganaste XP y monedas, desbloqueaste la siguiente lección y puedes subir a 3/3 Verde cuando quieras."
                                    else -> "Lograste $correctCount/$total aciertos. El XP solo se gana superando el desafío (mínimo 2/3). La siguiente lección sigue con candado."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = VexoraTextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            ) {
                                Text(
                                    text = when {
                                        perfect -> "Recompensa: +${lesson.xpReward} XP • +${lesson.coinsReward} monedas"
                                        passed -> "Recompensa: +${(lesson.xpReward * 0.75).toInt().coerceAtLeast(8)} XP • +${(lesson.coinsReward * 0.75).toInt().coerceAtLeast(4)} monedas"
                                        else -> "Recompensa: 0 XP • 0 monedas"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (passed && onContinueToNext != null) {
                            NeonGameButton(
                                text = "Siguiente Lección #${lesson.number + 1} »",
                                startColor = VexoraEmerald,
                                endColor = VexoraCyan,
                                textColor = VexoraVoid,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "massive_challenge_continue_next",
                                onClick = onContinueToNext,
                            )
                        }
                        if (!perfect) {
                            NeonGameButton(
                                text = if (passed) "Reintentar para 3/3 Verde" else "Reintentar Desafío",
                                icon = Icons.Default.Refresh,
                                startColor = if (passed) VexoraGold else VexoraPurple,
                                endColor = if (passed) VexoraAmber else track.color,
                                textColor = if (passed) VexoraVoid else Color.White,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "massive_challenge_retry",
                                onClick = { resetChallenge() },
                            )
                        }
                        NeonGameButton(
                            text = "Volver a la Lección",
                            startColor = VexoraSurface,
                            endColor = VexoraSurface,
                            textColor = VexoraTextPrimary,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onBackToLesson,
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
