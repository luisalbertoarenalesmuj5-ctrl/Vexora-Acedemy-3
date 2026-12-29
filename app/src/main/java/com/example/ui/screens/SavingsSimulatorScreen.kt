package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Savings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid
import java.util.Locale

private data class YearPoint(val year: Int, val contributed: Double, val total: Double)

@Composable
fun SavingsSimulatorScreen(
    onBack: () -> Unit,
) {
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var tab by remember { mutableStateOf("compound") } // compound, budget
    var initialText by remember { mutableStateOf("500") }
    var monthlyText by remember { mutableStateOf("100") }
    var rateText by remember { mutableStateOf("8") }
    var yearsText by remember { mutableStateOf("10") }
    var incomeText by remember { mutableStateOf("1000") }

    val initial = (initialText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val monthly = (monthlyText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val annualRate = (rateText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 40.0)
    val years = (yearsText.toIntOrNull() ?: 1).coerceIn(1, 30)

    val series = remember(initial, monthly, annualRate, years) {
        val r = annualRate / 100.0 / 12.0
        var balance = initial
        var contributed = initial
        val pts = mutableListOf<YearPoint>()
        for (y in 1..years) {
            repeat(12) {
                balance = balance * (1.0 + r) + monthly
                contributed += monthly
            }
            pts.add(YearPoint(y, contributed, balance))
        }
        pts
    }
    val finalPoint = series.last()
    val interestEarned = (finalPoint.total - finalPoint.contributed).coerceAtLeast(0.0)

    val income = (incomeText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val needs = income * 0.50
    val wants = income * 0.30
    val savings = income * 0.20

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("finance_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Finanzas Pro", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraGold)
                        Text("Interés compuesto y Regla 50/30/20", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    Icon(Icons.Default.Savings, "Finanzas", tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (tab == "compound") VexoraGold.copy(alpha = 0.25f) else VexoraSurface,
                        border = BorderStroke(1.2.dp, if (tab == "compound") VexoraGold else VexoraBorder),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { tab = "compound" },
                    ) {
                        Text("Interés Compuesto", style = MaterialTheme.typography.labelMedium, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (tab == "budget") VexoraEmerald.copy(alpha = 0.25f) else VexoraSurface,
                        border = BorderStroke(1.2.dp, if (tab == "budget") VexoraEmerald else VexoraBorder),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { tab = "budget" },
                    ) {
                        Text("Regla 50/30/20", style = MaterialTheme.typography.labelMedium, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }

            if (tab == "compound") {
                item {
                    GlassCard(glowColor = VexoraGold) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FinInput("Inicial", initialText, Modifier.weight(1f)) { initialText = it }
                                FinInput("Mensual", monthlyText, Modifier.weight(1f)) { monthlyText = it }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FinInput("Tasa % anual", rateText, Modifier.weight(1f)) { rateText = it }
                                FinInput("Años (1-30)", yearsText, Modifier.weight(1f)) { yearsText = it }
                            }
                        }
                    }
                }

                item {
                    GlassCard(glowColor = VexoraEmerald) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("Total proyectado en $years años", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                    Text(
                                        text = fmtMoney(finalPoint.total),
                                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold),
                                        color = VexoraGold,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        speaker.speak(
                                            "fin_read",
                                            "En $years años tendrías ${finalPoint.total.toInt()}. De ese total, ${interestEarned.toInt()} serían intereses ganados.",
                                        )
                                    },
                                ) {
                                    Icon(Icons.Default.RecordVoiceOver, "Escuchar resumen", tint = speaker.preset.accentColor)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FinStatPill("Aportado", fmtMoney(finalPoint.contributed), VexoraCyan, Modifier.weight(1f))
                                FinStatPill("Interés ganado", fmtMoney(interestEarned), VexoraEmerald, Modifier.weight(1f))
                            }
                            // Growth bar chart via Canvas
                            val maxVal = finalPoint.total.coerceAtLeast(1.0)
                            val shown = if (series.size <= 10) series else series.filterIndexed { i, _ -> i % ((series.size + 9) / 10) == 0 || i == series.lastIndex }
                            Row(
                                modifier = Modifier.fillMaxWidth().height(92.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                shown.forEach { pt ->
                                    val totFrac = (pt.total / maxVal).toFloat().coerceIn(0.05f, 1f)
                                    val capFrac = (pt.contributed / maxVal).toFloat().coerceIn(0.02f, totFrac)
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                                            val totalH = size.height * totFrac
                                            val capH = size.height * capFrac
                                            drawRoundRect(
                                                brush = Brush.verticalGradient(listOf(VexoraGold, VexoraEmerald)),
                                                topLeft = Offset(0f, size.height - totalH),
                                                size = Size(size.width, totalH),
                                                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                                            )
                                            drawRoundRect(
                                                color = VexoraCyan,
                                                topLeft = Offset(0f, size.height - capH),
                                                size = Size(size.width, capH),
                                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                            )
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text("A${pt.year}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    GlassCard(glowColor = VexoraEmerald) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FinInput("Tu ingreso mensual", incomeText, Modifier.fillMaxWidth()) { incomeText = it }
                            BudgetRow("Necesidades (50%)", needs, 0.50f, VexoraCyan, "Comida, transporte, estudio, servicios")
                            BudgetRow("Deseos (30%)", wants, 0.30f, VexoraPurple, "Ocio, salidas, compras opcionales")
                            BudgetRow("Ahorro y metas (20%)", savings, 0.20f, VexoraEmerald, "Fondo de emergencia y proyectos")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun FinInput(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        label = { Text(label) },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = VexoraGold,
            unfocusedBorderColor = VexoraBorder,
        ),
        modifier = modifier,
    )
}

@Composable
private fun FinStatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
        }
    }
}

@Composable
private fun BudgetRow(title: String, amount: Double, fraction: Float, color: Color, desc: String) {
    Surface(shape = RoundedCornerShape(14.dp), color = VexoraVoid, border = BorderStroke(1.dp, color.copy(alpha = 0.5f)), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
                Text(fmtMoney(amount), style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
            }
            XpProgressBar(fraction, Modifier.fillMaxWidth().height(7.dp), color, VexoraGold)
            Text(desc, style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
        }
    }
}

private fun fmtMoney(value: Double): String = String.format(Locale.US, "$%,.2f", value)
