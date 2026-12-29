package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SwapVert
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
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
import kotlin.math.abs

private data class ConvUnit(val name: String, val symbol: String, val factorToBase: Double)
private data class ConvCategory(val id: String, val label: String, val units: List<ConvUnit>, val defaultFrom: Int, val defaultTo: Int)

private val CONV_CATEGORIES = listOf(
    ConvCategory(
        "length", "Longitud",
        listOf(
            ConvUnit("Milímetros", "mm", 0.001),
            ConvUnit("Centímetros", "cm", 0.01),
            ConvUnit("Metros", "m", 1.0),
            ConvUnit("Kilómetros", "km", 1000.0),
            ConvUnit("Pulgadas", "in", 0.0254),
            ConvUnit("Pies", "ft", 0.3048),
            ConvUnit("Millas", "mi", 1609.344),
        ),
        defaultFrom = 3, defaultTo = 2,
    ),
    ConvCategory(
        "mass", "Masa",
        listOf(
            ConvUnit("Miligramos", "mg", 0.000001),
            ConvUnit("Gramos", "g", 0.001),
            ConvUnit("Kilogramos", "kg", 1.0),
            ConvUnit("Libras", "lb", 0.45359237),
            ConvUnit("Onzas", "oz", 0.028349523),
            ConvUnit("Toneladas", "t", 1000.0),
        ),
        defaultFrom = 2, defaultTo = 3,
    ),
    ConvCategory(
        "temp", "Temperatura",
        listOf(
            ConvUnit("Celsius", "°C", 1.0),
            ConvUnit("Fahrenheit", "°F", 1.0),
            ConvUnit("Kelvin", "K", 1.0),
        ),
        defaultFrom = 0, defaultTo = 1,
    ),
    ConvCategory(
        "data", "Datos",
        listOf(
            ConvUnit("Bits", "bit", 0.125),
            ConvUnit("Bytes", "B", 1.0),
            ConvUnit("Kilobytes", "KB", 1024.0),
            ConvUnit("Megabytes", "MB", 1024.0 * 1024.0),
            ConvUnit("Gigabytes", "GB", 1024.0 * 1024.0 * 1024.0),
            ConvUnit("Terabytes", "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0),
        ),
        defaultFrom = 4, defaultTo = 3,
    ),
    ConvCategory(
        "speed", "Velocidad",
        listOf(
            ConvUnit("Metros/seg", "m/s", 1.0),
            ConvUnit("Km/hora", "km/h", 1.0 / 3.6),
            ConvUnit("Millas/hora", "mph", 0.44704),
            ConvUnit("Nudos", "kn", 0.514444),
        ),
        defaultFrom = 1, defaultTo = 0,
    ),
    ConvCategory(
        "time", "Tiempo",
        listOf(
            ConvUnit("Segundos", "s", 1.0),
            ConvUnit("Minutos", "min", 60.0),
            ConvUnit("Horas", "h", 3600.0),
            ConvUnit("Días", "d", 86400.0),
            ConvUnit("Semanas", "sem", 604800.0),
        ),
        defaultFrom = 2, defaultTo = 1,
    ),
)

private fun convertValue(cat: ConvCategory, value: Double, fromIdx: Int, toIdx: Int): Double {
    if (cat.id == "temp") {
        val c = when (fromIdx) {
            0 -> value
            1 -> (value - 32.0) * 5.0 / 9.0
            else -> value - 273.15
        }
        return when (toIdx) {
            0 -> c
            1 -> c * 9.0 / 5.0 + 32.0
            else -> c + 273.15
        }
    }
    val from = cat.units[fromIdx]
    val to = cat.units[toIdx]
    return (value * from.factorToBase) / to.factorToBase
}

private fun formatConv(v: Double): String {
    if (abs(v) < 1e-12) return "0"
    if (v == v.toLong().toDouble() && abs(v) < 1e14) return v.toLong().toString()
    return String.format(Locale.US, "%.6f", v).trimEnd('0').trimEnd('.')
}

@Composable
fun UnitConverterScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var catIndex by remember { mutableIntStateOf(0) }
    val cat = CONV_CATEGORIES[catIndex]
    var fromIdx by remember(catIndex) { mutableIntStateOf(cat.defaultFrom) }
    var toIdx by remember(catIndex) { mutableIntStateOf(cat.defaultTo) }
    var inputText by remember { mutableStateOf("1") }
    var copied by remember { mutableStateOf(false) }

    val inputNum = inputText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val outputNum = remember(cat, inputNum, fromIdx, toIdx) { convertValue(cat, inputNum, fromIdx, toIdx) }
    val outputStr = remember(outputNum) { formatConv(outputNum) }
    val fromUnit = cat.units[fromIdx]
    val toUnit = cat.units[toIdx]

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("converter_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Conversor Pro", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                        Text("6 categorías offline • Longitud, Masa, Temp, Datos...", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(CONV_CATEGORIES) { idx, c ->
                        val active = idx == catIndex
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.2.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable {
                                catIndex = idx
                                copied = false
                            },
                        ) {
                            Text(c.label, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                }
            }

            item {
                GlassCard(glowColor = VexoraCyan, cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it; copied = false },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            label = { Text("Valor en ${fromUnit.name} (${fromUnit.symbol})") },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = VexoraCyan,
                                unfocusedBorderColor = VexoraBorder,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("converter_value_input"),
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(cat.units) { idx, u ->
                                val active = idx == fromIdx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraVoid,
                                    border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable { fromIdx = idx; copied = false },
                                ) {
                                    Text(u.symbol, style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VexoraPurple.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, VexoraPurple),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        val tmp = fromIdx
                                        fromIdx = toIdx
                                        toIdx = tmp
                                        copied = false
                                    }
                                    .testTag("converter_swap_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Default.SwapVert, "Invertir unidades", tint = VexoraCyan, modifier = Modifier.size(18.dp))
                                    Text("Invertir", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = VexoraVoid,
                            border = BorderStroke(1.2.dp, VexoraEmerald.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Resultado en ${toUnit.name}", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                                Text(
                                    text = "$outputStr ${toUnit.symbol}",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 30.sp,
                                    ),
                                    color = VexoraEmerald,
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(
                                        onClick = {
                                            speaker.speak("conv_read", "$inputText ${fromUnit.name} equivale a $outputStr ${toUnit.name}.")
                                        },
                                    ) {
                                        Icon(Icons.Default.RecordVoiceOver, "Escuchar resultado", tint = speaker.preset.accentColor)
                                    }
                                    IconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("Conversión Vexora", "$inputText ${fromUnit.symbol} = $outputStr ${toUnit.symbol}"))
                                            copied = true
                                        },
                                    ) {
                                        Icon(if (copied) Icons.Default.Check else Icons.Default.ContentCopy, "Copiar", tint = if (copied) VexoraEmerald else VexoraGold)
                                    }
                                }
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(cat.units) { idx, u ->
                                val active = idx == toIdx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) VexoraEmerald.copy(alpha = 0.25f) else VexoraVoid,
                                    border = BorderStroke(1.dp, if (active) VexoraEmerald else VexoraBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable { toIdx = idx; copied = false },
                                ) {
                                    Text(u.symbol, style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                            }
                        }

                        // Quick presets
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("1", "10", "100", "1024").forEach { v ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VexoraSurface,
                                    border = BorderStroke(1.dp, VexoraBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable { inputText = v; copied = false },
                                ) {
                                    Text(v, style = MaterialTheme.typography.labelSmall, color = VexoraGold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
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
