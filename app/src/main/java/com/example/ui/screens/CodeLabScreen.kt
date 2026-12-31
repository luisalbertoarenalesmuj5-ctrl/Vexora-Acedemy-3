package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AcademyContent
import com.example.model.CodeChallenge
import com.example.model.StudentProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid

@Composable
fun CodeLabScreen(
    profile: StudentProfile,
    onBack: () -> Unit,
    onChallengeCompleted: (challengeId: String, xp: Int, coins: Int) -> Unit,
    onAskAiHelp: (String) -> Unit,
) {
    var selectedChallenge by remember { mutableStateOf(AcademyContent.codeChallenges.first()) }
    var code by remember(selectedChallenge) { mutableStateOf(selectedChallenge.starterCode) }
    var outputText by remember(selectedChallenge) { mutableStateOf("Consola lista. Pulsa «Ejecutar» para probar tu código de forma segura.") }
    var lastPassed by remember(selectedChallenge) { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf(selectedChallenge.language) }
    val languages = listOf("HTML", "CSS", "JavaScript", "Python", "Java", "C++", "SQL")
    val doneCodeCount = remember(profile.completedLessonIds) {
        AcademyContent.codeChallenges.count { "code_${it.id}" in profile.completedLessonIds }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("codelab_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Laboratorio de Código", style = MaterialTheme.typography.headlineMedium, color = VexoraTextPrimary)
                        Text("Entorno seguro de práctica y desafíos interactivos", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VexoraEmerald.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VexoraEmerald.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = "$doneCodeCount/${AcademyContent.codeChallenges.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            item {
                XpProgressBar(
                    progress = doneCodeCount.toFloat() / AcademyContent.codeChallenges.size.coerceAtLeast(1).toFloat(),
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    startColor = VexoraElectricBlue,
                    endColor = VexoraEmerald,
                )
            }

            if (AcademyContent.codeChallenges.isNotEmpty() && doneCodeCount >= AcademyContent.codeChallenges.size) {
                item {
                    var showCodeDiploma by remember { mutableStateOf(false) }
                    val codeCert = remember(profile.displayName, profile.userId, profile.xp) {
                        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                        com.example.model.Certificate(
                            id = "cert_codelab",
                            certificateCode = "VX-CODE-${profile.userId.take(4).uppercase(java.util.Locale.US)}",
                            studentName = profile.displayName.ifBlank { "Estudiante" },
                            subjectId = "codelab",
                            subjectName = "Desafíos de Programación (Code Lab)",
                            levelReached = com.example.model.LevelCalculator.levelFromXp(profile.xp.toInt()).toLong(),
                            completedDate = today,
                        )
                    }
                    GlassCard(
                        glowColor = VexoraGold,
                        modifier = Modifier.fillMaxWidth().testTag("codelab_diploma_banner"),
                        onClick = { showCodeDiploma = true },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Diploma de Programación",
                                tint = VexoraGold,
                                modifier = Modifier.size(34.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "¡Todos los Desafíos de Código superados!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = VexoraGold,
                                )
                                Text(
                                    text = "Toca aquí para ver, guardar o compartir tu Diploma PDF.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraTextSecondary,
                                )
                            }
                            Text("PDF »", style = MaterialTheme.typography.labelMedium, color = VexoraCyan)
                        }
                    }
                    if (showCodeDiploma) {
                        com.example.ui.components.DiplomaPreviewDialog(
                            cert = codeCert,
                            onDismiss = { showCodeDiploma = false },
                        )
                    }
                }
            }

            // Challenge selector
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AcademyContent.codeChallenges, key = { it.id }) { ch ->
                        val active = ch.id == selectedChallenge.id
                        val done = "code_${ch.id}" in profile.completedLessonIds
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) VexoraElectricBlue.copy(alpha = 0.35f) else VexoraVoid.copy(alpha = 0.8f),
                            border = BorderStroke(1.3.dp, if (done) VexoraEmerald else if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable {
                                selectedChallenge = ch
                                selectedLanguage = ch.language
                            },
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (done) {
                                    Icon(Icons.Default.CheckCircle, "Completado", tint = VexoraEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                Column {
                                    Text(ch.title, style = MaterialTheme.typography.labelMedium, color = VexoraTextPrimary)
                                    Text("${ch.language} • +${ch.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                                }
                            }
                        }
                    }
                }
            }

            // Language selector pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(languages) { lang ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selectedLanguage == lang) VexoraCyan.copy(alpha = 0.25f) else VexoraVoid.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, if (selectedLanguage == lang) VexoraCyan else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { selectedLanguage = lang },
                        ) {
                            Text(
                                text = lang,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selectedLanguage == lang) VexoraCyan else VexoraTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            // Active Challenge Card + Code Editor
            item {
                GlassCard(glowColor = VexoraCyan) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(selectedChallenge.title, style = MaterialTheme.typography.titleMedium, color = VexoraTextPrimary)
                            Text(selectedChallenge.difficulty, style = MaterialTheme.typography.labelSmall, color = VexoraGold)
                        }
                        Text(selectedChallenge.description, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                        Text("Pista: ${selectedChallenge.expectedOutputHint}", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)

                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .testTag("code_editor_input"),
                            textStyle = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = VexoraCyan,
                            ),
                            label = { Text("Editor ($selectedLanguage)", color = VexoraTextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VexoraCyan,
                                unfocusedBorderColor = VexoraBorder,
                                focusedContainerColor = VexoraVoid,
                                unfocusedContainerColor = VexoraVoid,
                            ),
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonGameButton(
                                text = "Ejecutar Código",
                                icon = Icons.Default.PlayArrow,
                                startColor = VexoraEmerald,
                                endColor = VexoraCyan,
                                textColor = VexoraVoid,
                                modifier = Modifier.weight(1f),
                                testTag = "run_code_button",
                                onClick = {
                                    val result = evaluateSafeCode(selectedChallenge, selectedLanguage, code)
                                    outputText = result.first
                                    lastPassed = result.second
                                    if (result.second) {
                                        onChallengeCompleted(selectedChallenge.id, selectedChallenge.xpReward, selectedChallenge.coinsReward)
                                    }
                                },
                            )
                            IconButton(
                                modifier = Modifier.testTag("codelab_reset_button"),
                                onClick = {
                                    code = selectedChallenge.starterCode
                                    outputText = "Código reiniciado a la plantilla inicial."
                                    lastPassed = false
                                },
                            ) {
                                Icon(Icons.Default.Refresh, "Reiniciar código", tint = VexoraGold)
                            }
                            NeonGameButton(
                                text = "VEXORA AI",
                                icon = Icons.Default.AutoAwesome,
                                startColor = VexoraViolet,
                                endColor = VexoraPurple,
                                testTag = "codelab_ask_ai_button",
                                onClick = {
                                    onAskAiHelp("Revisa este código de $selectedLanguage para el reto '${selectedChallenge.title}':\n$code")
                                },
                            )
                        }
                    }
                }
            }

            // Output console
            item {
                GlassCard(glowColor = if (lastPassed) VexoraEmerald else VexoraElectricBlue) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Terminal, "Consola", tint = if (lastPassed) VexoraEmerald else VexoraCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Salida en entorno seguro", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).background(VexoraRose, androidx.compose.foundation.shape.CircleShape))
                                Box(Modifier.size(8.dp).background(VexoraGold, androidx.compose.foundation.shape.CircleShape))
                                Box(Modifier.size(8.dp).background(VexoraEmerald, androidx.compose.foundation.shape.CircleShape))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VexoraVoid, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = outputText,
                                style = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = if (lastPassed) VexoraEmerald else VexoraTextPrimary,
                                ),
                            )
                        }
                        if (!lastPassed && outputText.startsWith("✕")) {
                            Text("Tip: Pide ayuda a VEXORA AI para depurar tu código paso a paso.", style = MaterialTheme.typography.labelSmall, color = VexoraRose)
                        }
                    }
                }
            }
        }
    }
}

private fun evaluateSafeCode(challenge: CodeChallenge, lang: String, source: String): Pair<String, Boolean> {
    val clean = source.trim()
    if (clean.isEmpty()) return "✕ El editor está vacío. Escribe tu código primero." to false

    // Extract printed literals and basic math expressions safely (no dynamic eval!)
    val lines = mutableListOf<String>()
    val printRegex = Regex("""(?:print|console\.log)\s*\(\s*["']([^"']*)["']\s*\)""")
    printRegex.findAll(clean).forEach { lines.add(it.groupValues[1]) }

    // Evaluate simple sumar(a, b) calls safely
    val sumCall = Regex("""sumar\s*\(\s*(\d+)\s*,\s*(\d+)\s*\)""").find(clean)
    if (sumCall != null && clean.contains("+")) {
        val a = sumCall.groupValues[1].toIntOrNull() ?: 0
        val b = sumCall.groupValues[2].toIntOrNull() ?: 0
        lines.add("Resultado sumar($a, $b) = ${a + b}")
    }

    // HTML tag preview summary
    if (lang.equals("HTML", ignoreCase = true)) {
        val h1 = Regex("""<h1>(.*?)</h1>""", RegexOption.IGNORE_CASE).find(clean)?.groupValues?.get(1)
        val p = Regex("""<p>(.*?)</p>""", RegexOption.IGNORE_CASE).find(clean)?.groupValues?.get(1)
        if (h1 != null) lines.add("[Título H1] $h1")
        if (p != null) lines.add("[Párrafo] $p")
    }

    // CSS rule preview summary
    if (lang.equals("CSS", ignoreCase = true)) {
        if (clean.contains("display:", ignoreCase = true)) lines.add("[CSS] Propiedad display configurada")
        if (clean.contains("border-radius", ignoreCase = true)) lines.add("[CSS] Bordes redondeados aplicados")
        if (clean.contains("padding", ignoreCase = true)) lines.add("[CSS] Espaciado interno aplicado")
    }

    // SQL query preview summary
    if (lang.equals("SQL", ignoreCase = true)) {
        val tbl = Regex("""FROM\s+(\w+)""", RegexOption.IGNORE_CASE).find(clean)?.groupValues?.get(1)
        if (clean.contains("SELECT", ignoreCase = true) && tbl != null) {
            lines.add("[SQL] Consulta válida sobre la tabla '$tbl'")
        }
    }

    // Simple Python range() loop preview
    if (lang.equals("Python", ignoreCase = true)) {
        val rangeMatch = Regex("""range\(\s*(\d+)\s*,\s*(\d+)\s*\)""").find(clean)
        if (rangeMatch != null) {
            val start = (rangeMatch.groupValues[1].toIntOrNull() ?: 1).coerceIn(0, 20)
            val end = (rangeMatch.groupValues[2].toIntOrNull() ?: 1).coerceIn(start, start + 10)
            lines.add("Secuencia: ${(start until end).joinToString(", ")}")
        }
    }

    val missing = challenge.requiredTokens.filter { token -> !clean.contains(token, ignoreCase = lang.equals("SQL", ignoreCase = true)) }
    return if (missing.isEmpty()) {
        val rendered = if (lines.isEmpty()) "Código validado correctamente." else lines.joinToString("\n")
        "✓ ¡Desafío superado!\n\n$rendered\n\nRecompensa: +${challenge.xpReward} XP • +${challenge.coinsReward} monedas" to true
    } else {
        "✕ Faltan elementos clave para completar el reto:\n• ${missing.joinToString("\n• ")}\n\nRevisa la pista e inténtalo de nuevo." to false
    }
}
