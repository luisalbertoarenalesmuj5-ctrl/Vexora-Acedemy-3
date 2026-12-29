package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

private data class CalcHistoryItem(val expression: String, val result: String)

@Composable
fun ScientificCalculatorScreen(
    onBack: () -> Unit,
    onAskTeacher: (prompt: String) -> Unit,
) {
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var expression by remember { mutableStateOf("") }
    var lastAnswer by remember { mutableStateOf("0") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var useDegrees by remember { mutableStateOf(true) }
    var history by remember { mutableStateOf(listOf<CalcHistoryItem>()) }

    val livePreview = remember(expression, useDegrees, lastAnswer) {
        if (expression.isBlank()) null
        else runCatching { formatCalcNumber(evaluateMathExpression(expression, useDegrees, lastAnswer)) }.getOrNull()
    }

    fun append(token: String) {
        errorText = null
        expression += token
    }

    fun evaluateNow() {
        if (expression.isBlank()) return
        val result = runCatching {
            val raw = evaluateMathExpression(expression, useDegrees, lastAnswer)
            if (raw.isNaN() || raw.isInfinite()) error("Resultado indefinido")
            formatCalcNumber(raw)
        }
        result.onSuccess { value ->
            history = (listOf(CalcHistoryItem(expression, value)) + history).take(15)
            lastAnswer = value
            expression = value
            errorText = null
        }.onFailure {
            errorText = "Expresión inválida"
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calc_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Calculadora Científica", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                        Text("Álgebra, trigonometría, potencias y voz", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (useDegrees) VexoraEmerald.copy(alpha = 0.22f) else VexoraPurple.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, if (useDegrees) VexoraEmerald else VexoraPurple),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { useDegrees = !useDegrees }
                            .testTag("calc_angle_toggle"),
                    ) {
                        Text(
                            text = if (useDegrees) "DEG" else "RAD",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (useDegrees) VexoraEmerald else VexoraPurple,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Display Screen
            item {
                GlassCard(glowColor = if (errorText != null) VexoraRose else VexoraCyan, cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        val speakTarget = livePreview ?: lastAnswer
                                        speaker.speak("calc_read", "El resultado es $speakTarget")
                                    },
                                ) {
                                    Icon(Icons.Default.RecordVoiceOver, "Leer resultado", tint = speaker.preset.accentColor, modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = {
                                        val q = if (expression.isNotBlank()) {
                                            "Explícame paso a paso cómo resolver la operación matemática: $expression"
                                        } else {
                                            "Enséñame un truco rápido para resolver ecuaciones y porcentajes."
                                        }
                                        onAskTeacher(q)
                                    },
                                ) {
                                    Icon(Icons.Default.Psychology, "Explicar con Maestro IA", tint = VexoraPurple, modifier = Modifier.size(20.dp))
                                }
                            }
                            Text(
                                text = "ANS = $lastAnswer",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = VexoraGold,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Text(
                                text = expression.ifBlank { "0" },
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 34.sp,
                                ),
                                color = VexoraTextPrimary,
                                maxLines = 1,
                                textAlign = TextAlign.End,
                            )
                        }
                        Text(
                            text = errorText ?: (if (livePreview != null && expression != livePreview) "= $livePreview" else " "),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                            color = if (errorText != null) VexoraRose else VexoraEmerald,
                        )
                    }
                }
            }

            // Scientific Functions Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcKey("sin", Modifier.weight(1f), VexoraPurple) { append("sin(") }
                        CalcKey("cos", Modifier.weight(1f), VexoraPurple) { append("cos(") }
                        CalcKey("tan", Modifier.weight(1f), VexoraPurple) { append("tan(") }
                        CalcKey("log", Modifier.weight(1f), VexoraPurple) { append("log(") }
                        CalcKey("ln", Modifier.weight(1f), VexoraPurple) { append("ln(") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcKey("√", Modifier.weight(1f), VexoraElectricBlue) { append("sqrt(") }
                        CalcKey("xʸ", Modifier.weight(1f), VexoraElectricBlue) { append("^") }
                        CalcKey("(", Modifier.weight(1f), VexoraElectricBlue) { append("(") }
                        CalcKey(")", Modifier.weight(1f), VexoraElectricBlue) { append(")") }
                        CalcKey("π", Modifier.weight(1f), VexoraGold) { append("π") }
                    }
                    // Main Keypad
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcKey("AC", Modifier.weight(1f), VexoraRose, isFilled = true) { expression = ""; errorText = null }
                        CalcKey("e", Modifier.weight(1f), VexoraGold) { append("e") }
                        CalcKey("%", Modifier.weight(1f), VexoraCyan) { append("%") }
                        CalcKey("÷", Modifier.weight(1f), VexoraCyan, isFilled = true) { append("÷") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcKey("7", Modifier.weight(1f)) { append("7") }
                        CalcKey("8", Modifier.weight(1f)) { append("8") }
                        CalcKey("9", Modifier.weight(1f)) { append("9") }
                        CalcKey("×", Modifier.weight(1f), VexoraCyan, isFilled = true) { append("×") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcKey("4", Modifier.weight(1f)) { append("4") }
                        CalcKey("5", Modifier.weight(1f)) { append("5") }
                        CalcKey("6", Modifier.weight(1f)) { append("6") }
                        CalcKey("-", Modifier.weight(1f), VexoraCyan, isFilled = true) { append("-") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcKey("1", Modifier.weight(1f)) { append("1") }
                        CalcKey("2", Modifier.weight(1f)) { append("2") }
                        CalcKey("3", Modifier.weight(1f)) { append("3") }
                        CalcKey("+", Modifier.weight(1f), VexoraCyan, isFilled = true) { append("+") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalcKey("ANS", Modifier.weight(1f), VexoraGold) { append("ANS") }
                        CalcKey("0", Modifier.weight(1f)) { append("0") }
                        CalcKey(".", Modifier.weight(1f)) { append(".") }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = VexoraSurface,
                            border = BorderStroke(1.dp, VexoraBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clickable {
                                    if (expression.isNotEmpty()) {
                                        expression = expression.dropLast(1)
                                        errorText = null
                                    }
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, "Borrar", tint = VexoraRose, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clickable(onClick = ::evaluateNow)
                            .testTag("calc_equals_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(0.dp)
                                .run {
                                    this
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VexoraCyan,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "=",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = VexoraVoid,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // History
            if (history.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Calculate, null, tint = VexoraGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Historial", style = MaterialTheme.typography.titleSmall, color = VexoraGold)
                        }
                        IconButton(onClick = { history = emptyList() }) {
                            Icon(Icons.Default.DeleteSweep, "Limpiar historial", tint = VexoraTextSecondary)
                        }
                    }
                }
                items(history) { item ->
                    GlassCard(
                        glowColor = VexoraViolet,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { expression = item.result; errorText = null },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.expression,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = VexoraTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "= ${item.result}",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                                color = VexoraEmerald,
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = VexoraTextPrimary,
    isFilled: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isFilled) accent.copy(alpha = 0.24f) else VexoraSurface,
        border = BorderStroke(1.dp, if (isFilled) accent.copy(alpha = 0.7f) else VexoraBorder.copy(alpha = 0.75f)),
        modifier = modifier
            .height(50.dp)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = if (label.length == 1 && label[0].isDigit()) FontFamily.Monospace else FontFamily.Default,
                ),
                color = accent,
                maxLines = 1,
            )
        }
    }
}

private fun formatCalcNumber(value: Double): String {
    if (abs(value) < 1e-12) return "0"
    if (value == value.toLong().toDouble() && abs(value) < 1e14) {
        return value.toLong().toString()
    }
    return String.format(java.util.Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
}

/**
 * Self-contained recursive-descent scientific expression parser.
 * Supports: + - × ÷ ^ % ( ) sin cos tan log ln sqrt π e ANS.
 */
private fun evaluateMathExpression(raw: String, useDegrees: Boolean, lastAnswer: String): Double {
    val sanitized = raw
        .replace(" ", "")
        .replace("×", "*")
        .replace("÷", "/")
        .replace("π", PI.toString())
        .replace("ANS", "(${lastAnswer.toDoubleOrNull() ?: 0.0})")
        .replace(Regex("(?<![a-zA-Z])e(?![a-zA-Z])"), Math.E.toString())

    return object {
        var pos = -1
        var ch = 0

        fun nextChar() {
            ch = if (++pos < sanitized.length) sanitized[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < sanitized.length) error("Unexpected character")
            return x
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseFactor()
                    eat('/'.code) -> {
                        val denom = parseFactor()
                        if (denom == 0.0) error("Divide by zero")
                        x /= denom
                    }
                    else -> return x
                }
            }
        }

        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()
            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) error("Missing )")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = sanitized.substring(startPos, pos).toDouble()
            } else if (ch in 'a'.code..'z'.code) {
                while (ch in 'a'.code..'z'.code) nextChar()
                val func = sanitized.substring(startPos, pos)
                x = parseFactor()
                val rad = if (useDegrees) Math.toRadians(x) else x
                x = when (func) {
                    "sqrt" -> sqrt(x)
                    "sin" -> sin(rad)
                    "cos" -> cos(rad)
                    "tan" -> tan(rad)
                    "log" -> log10(x)
                    "ln" -> ln(x)
                    else -> error("Unknown function: $func")
                }
            } else {
                error("Unexpected token")
            }
            if (eat('^'.code)) x = x.pow(parseFactor())
            if (eat('%'.code)) x /= 100.0
            return x
        }
    }.parse()
}
