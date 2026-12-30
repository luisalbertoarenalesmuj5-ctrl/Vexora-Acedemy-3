package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid
import java.util.Locale

@Composable
fun GpaCalculatorScreen(
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val state = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var showAdd by remember { mutableStateOf(false) }
    var subjInput by remember { mutableStateOf("") }
    var scoreInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("100") }

    // Final exam simulator inputs
    var currentAvgText by remember { mutableStateOf("78") }
    var targetAvgText by remember { mutableStateOf("80") }
    var finalWeightText by remember { mutableStateOf("30") }

    val grades = state.grades
    val totalWeight = grades.sumOf { it.weight }
    val weightedAvg = if (totalWeight <= 0.0) 0.0 else grades.sumOf { it.score * it.weight } / totalWeight
    val avgAccent = when {
        grades.isEmpty() -> VexoraCyan
        weightedAvg >= 85 -> VexoraEmerald
        weightedAvg >= 60 -> VexoraGold
        else -> VexoraRose
    }
    val statusLabel = when {
        grades.isEmpty() -> "Sin notas aún"
        weightedAvg >= 90 -> "Sobresaliente"
        weightedAvg >= 75 -> "Muy bien"
        weightedAvg >= 60 -> "Aprobado"
        else -> "En riesgo"
    }

    val cur = (currentAvgText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val tgt = (targetAvgText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val fw = (finalWeightText.toDoubleOrNull() ?: 30.0).coerceIn(1.0, 99.0) / 100.0
    val neededFinal = (tgt - cur * (1.0 - fw)) / fw

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("gpa_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text("Promedio Pro", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                            Text("Control de calificaciones y simulador final", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                        }
                    }
                    IconButton(onClick = {
                        val msg = if (grades.isEmpty()) "Aún no tienes notas registradas. Agrega una materia para calcular tu promedio."
                        else String.format(Locale.US, "Tu promedio ponderado actual es %.1f sobre 100. Estado: %s.", weightedAvg, statusLabel)
                        speaker.speak("gpa_summary", msg)
                    }) {
                        Icon(Icons.Default.RecordVoiceOver, "Escuchar promedio", tint = VexoraGold)
                    }
                }
            }

            item {
                GlassCard(glowColor = avgAccent, cornerRadius = 24.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 16f
                                val pad = stroke / 2f + 4f
                                val d = size.minDimension - pad * 2f
                                drawArc(Color.White.copy(alpha = 0.08f), -90f, 360f, false, Offset(pad, pad), Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
                                val sweep = ((weightedAvg / 100.0).coerceIn(0.0, 1.0) * 360.0).toFloat()
                                if (sweep > 0f) {
                                    drawArc(avgAccent, -90f, sweep, false, Offset(pad, pad), Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(String.format(Locale.US, "%.1f", weightedAvg), style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black), color = avgAccent)
                                Text(statusLabel, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            }
                        }
                        NeonGameButton(
                            text = "Agregar Materia / Nota",
                            icon = Icons.Default.Add,
                            startColor = VexoraCyan,
                            endColor = VexoraEmerald,
                            textColor = VexoraVoid,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "gpa_add_button",
                            onClick = {
                                subjInput = ""
                                scoreInput = ""
                                weightInput = "1"
                                showAdd = true
                            },
                        )
                    }
                }
            }

            // Needed final exam simulator
            item {
                GlassCard(glowColor = VexoraGold, cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("¿Cuánto necesito en el examen final?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = VexoraGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = currentAvgText,
                                onValueChange = { currentAvgText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                                label = { Text("Actual") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VexoraGold, unfocusedBorderColor = VexoraBorder, focusedTextColor = VexoraTextPrimary, unfocusedTextColor = VexoraTextPrimary),
                            )
                            OutlinedTextField(
                                value = targetAvgText,
                                onValueChange = { targetAvgText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                                label = { Text("Meta") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VexoraGold, unfocusedBorderColor = VexoraBorder, focusedTextColor = VexoraTextPrimary, unfocusedTextColor = VexoraTextPrimary),
                            )
                            OutlinedTextField(
                                value = finalWeightText,
                                onValueChange = { finalWeightText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(4) },
                                label = { Text("% Final") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VexoraGold, unfocusedBorderColor = VexoraBorder, focusedTextColor = VexoraTextPrimary, unfocusedTextColor = VexoraTextPrimary),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = (if (neededFinal > 100) VexoraRose else if (neededFinal <= 0) VexoraEmerald else VexoraCyan).copy(alpha = 0.16f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = when {
                                    neededFinal <= 0 -> "¡Ya alcanzaste la meta incluso con 0 en el final!"
                                    neededFinal > 100 -> String.format(Locale.US, "Necesitarías %.1f (supera 100). Ajusta tu meta.", neededFinal)
                                    else -> String.format(Locale.US, "Necesitas %.1f / 100 en tu examen final.", neededFinal)
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (neededFinal > 100) VexoraRose else if (neededFinal <= 0) VexoraEmerald else VexoraCyan,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }

            if (grades.isNotEmpty()) {
                items(grades, key = { it.id }) { g ->
                    val c = when {
                        g.score >= 85 -> VexoraEmerald
                        g.score >= 60 -> VexoraGold
                        else -> VexoraRose
                    }
                    GlassCard(glowColor = c, cornerRadius = 16.dp) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Grade, null, tint = c, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(g.subject, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = VexoraTextPrimary)
                                Text("Peso / créditos: ${g.weight}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                            }
                            Text(String.format(Locale.US, "%.1f", g.score), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = c)
                            IconButton(onClick = { VexoraStudyToolsManager.deleteGrade(context, g.id) }) {
                                Icon(Icons.Default.Delete, "Eliminar nota", tint = VexoraTextMuted)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = VexoraSurface,
            title = { Text("Agregar nota", color = VexoraTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = subjInput,
                        onValueChange = { subjInput = it.take(50) },
                        label = { Text("Materia") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder, focusedTextColor = VexoraTextPrimary, unfocusedTextColor = VexoraTextPrimary),
                    )
                    OutlinedTextField(
                        value = scoreInput,
                        onValueChange = { scoreInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                        label = { Text("Calificación (0 - 100)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder, focusedTextColor = VexoraTextPrimary, unfocusedTextColor = VexoraTextPrimary),
                    )
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                        label = { Text("Peso o créditos (ej. 1 o 30)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VexoraCyan, unfocusedBorderColor = VexoraBorder, focusedTextColor = VexoraTextPrimary, unfocusedTextColor = VexoraTextPrimary),
                    )
                }
            },
            confirmButton = {
                val parsedScore = scoreInput.toDoubleOrNull()
                val parsedWeight = weightInput.toDoubleOrNull() ?: 1.0
                NeonGameButton(
                    text = "Guardar",
                    enabled = subjInput.isNotBlank() && parsedScore != null && parsedScore in 0.0..100.0,
                    onClick = {
                        if (parsedScore != null) {
                            VexoraStudyToolsManager.addGrade(context, subjInput, parsedScore, parsedWeight)
                            showAdd = false
                        }
                    },
                )
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancelar", color = VexoraTextSecondary) }
            },
        )
    }
}
