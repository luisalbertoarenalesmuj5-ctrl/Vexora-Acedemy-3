package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CodeInsightReport
import com.example.data.CodeLearningAnalyzer
import com.example.data.CodeTrack
import com.example.data.GeneratedCodeLesson
import com.example.data.IdeSnippetBarItems
import com.example.data.IdeTemplate
import com.example.data.MassiveCodeLabEngine
import com.example.data.SavedCodeProject
import com.example.data.WebIdeHelper
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.components.WebAppPreviewConsole
import com.example.ui.components.XpProgressBar
import com.example.ui.components.formatAiMarkdown
import com.example.ui.components.formatNumber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VexoraAmber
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

@Composable
private fun SnippetInsertStrip(
    language: String,
    accentColor: Color,
    onInsert: (String) -> Unit,
) {
    val snippets = remember(language) { IdeSnippetBarItems.forLanguage(language) }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(snippets, key = { "${language}_${it.first}" }) { (label, code) ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onInsert(code) },
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ProCodeEditorFrame(
    label: String,
    language: String,
    value: String,
    accentColor: Color,
    heightDp: Int,
    testTag: String,
    onValueChange: (String) -> Unit,
    onReset: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val lines = remember(value) { if (value.isEmpty()) 1 else value.lines().size }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VexoraVoid, RoundedCornerShape(14.dp))
            .padding(2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0E1B36), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(7.dp).background(VexoraRose, CircleShape))
                    Box(Modifier.size(7.dp).background(VexoraGold, CircleShape))
                    Box(Modifier.size(7.dp).background(VexoraEmerald, CircleShape))
                }
                Text(
                    text = "$label • $lines líns",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = VexoraTextSecondary,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.16f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            val cm = context.getSystemService(ClipboardManager::class.java)
                            cm?.setPrimaryClip(ClipData.newPlainText(language, value))
                            Toast.makeText(context, "Código copiado", Toast.LENGTH_SHORT).show()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(Icons.Default.ContentCopy, "Copiar código", tint = accentColor, modifier = Modifier.size(11.dp))
                        Text("Copiar", style = MaterialTheme.typography.labelSmall, color = accentColor)
                    }
                }
                if (onReset != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VexoraGold.copy(alpha = 0.14f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onReset() },
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Restablecer",
                            tint = VexoraGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).size(13.dp),
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .testTag(testTag),
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = VexoraCyan,
            ),
            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = VexoraBorder,
                focusedContainerColor = VexoraVoid,
                unfocusedContainerColor = VexoraVoid,
            ),
        )
    }
}

@Composable
private fun CodeInsightCoachCard(report: CodeInsightReport) {
    val accent = when {
        report.hasSyntaxWarning -> VexoraRose
        report.score >= 85 -> VexoraEmerald
        report.score >= 60 -> VexoraCyan
        else -> VexoraGold
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (report.hasSyntaxWarning) Icons.Default.Warning else Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Tutor de Código • ${report.summary}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent,
                    )
                }
                Text(
                    text = "${report.score}/100",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = accent,
                )
            }
            if (report.detectedConcepts.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(report.detectedConcepts) { tag ->
                        Surface(shape = RoundedCornerShape(50), color = VexoraVoid) {
                            Text(
                                text = "✓ $tag",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = VexoraEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
            report.tips.forEach { tip ->
                Text(
                    text = "• $tip",
                    style = MaterialTheme.typography.labelSmall,
                    color = VexoraTextSecondary,
                )
            }
        }
    }
}

@Composable
fun CodeLessons500kSection(
    currentLesson: GeneratedCodeLesson,
    lessonCode: String,
    jumpInput: String,
    completedCount: Int,
    isCurrentDone: Boolean,
    consoleOutput: String,
    lastPassed: Boolean,
    onJumpInputChange: (String) -> Unit,
    onSelectLessonNumber: (Int) -> Unit,
    onCodeChange: (String) -> Unit,
    onVerifyLesson: () -> Unit,
    onOpenInConsole: (String, String) -> Unit,
    onAskAiHelp: (String) -> Unit,
) {
    var trackFilter by remember { mutableStateOf("Todas") } // Todas | Web | App
    val visibleTracks = remember(trackFilter) {
        when (trackFilter) {
            "Web" -> MassiveCodeLabEngine.tracks.filter { it.category == "Web" }
            "App" -> MassiveCodeLabEngine.tracks.filter { it.category == "App" }
            else -> MassiveCodeLabEngine.tracks
        }
    }
    val insight = remember(lessonCode, currentLesson.track.language) {
        CodeLearningAnalyzer.analyze(lessonCode, currentLesson.track.language)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Track summary banner + Web/App filter
        GlassCard(glowColor = VexoraCyan) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "500,000 Lecciones de Código",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = VexoraGold,
                        )
                        Text(
                            text = "10 rutas Web & App • 50,000 lecciones cada una",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraTextSecondary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VexoraEmerald.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, VexoraEmerald.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = "$completedCount / ${formatNumber(MassiveCodeLabEngine.TOTAL_CODE_LESSONS.toLong())}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VexoraEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                XpProgressBar(
                    progress = (completedCount.toFloat() / 100f).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    startColor = VexoraCyan,
                    endColor = VexoraEmerald,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Todas", "Web", "App").forEach { cat ->
                        val active = trackFilter == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraCyan.copy(alpha = 0.24f) else VexoraVoid,
                            border = BorderStroke(1.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { trackFilter = cat },
                        ) {
                            Text(
                                text = when (cat) {
                                    "Web" -> "Web (250K)"
                                    "App" -> "App (250K)"
                                    else -> "Todas (500K)"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                color = if (active) VexoraCyan else VexoraTextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }

        // Filtered Web & App Track Selector Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visibleTracks, key = { it.id }) { track: CodeTrack ->
                val selected = track.id == currentLesson.track.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) track.color.copy(alpha = 0.26f) else VexoraSurface,
                    border = BorderStroke(1.2.dp, if (selected) track.color else VexoraBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("codelab_track_${track.id}")
                        .clickable { onSelectLessonNumber(track.startLesson) },
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = "${track.category} • ${track.shortName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (selected) Color.White else track.color,
                        )
                        Text(
                            text = "#${formatNumber(track.startLesson.toLong())}-${formatNumber(track.endLesson.toLong())}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = VexoraTextSecondary,
                        )
                    }
                }
            }
        }

        // Jump to lesson bar (#1 - #500,000)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                onClick = { onSelectLessonNumber((currentLesson.number - 1).coerceAtLeast(1)) },
                enabled = currentLesson.number > 1,
                modifier = Modifier.testTag("codelab_prev_lesson"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Anterior", tint = VexoraCyan)
            }
            OutlinedTextField(
                value = jumpInput,
                onValueChange = { raw -> onJumpInputChange(raw.filter { it.isDigit() }.take(6)) },
                modifier = Modifier.weight(1f).testTag("codelab_jump_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Ir a lección (1 - 500000)", style = MaterialTheme.typography.labelSmall) },
                textStyle = TextStyle(color = Color.White, fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VexoraCyan,
                    unfocusedBorderColor = VexoraBorder,
                    focusedContainerColor = VexoraVoid,
                    unfocusedContainerColor = VexoraVoid,
                ),
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VexoraCyan,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable {
                        val n = jumpInput.toIntOrNull() ?: currentLesson.number
                        onSelectLessonNumber(n.coerceIn(1, MassiveCodeLabEngine.TOTAL_CODE_LESSONS))
                    },
            ) {
                Text(
                    text = "Ir",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = VexoraVoid,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
            IconButton(
                onClick = { onSelectLessonNumber((currentLesson.number + 1).coerceAtMost(MassiveCodeLabEngine.TOTAL_CODE_LESSONS)) },
                enabled = currentLesson.number < MassiveCodeLabEngine.TOTAL_CODE_LESSONS,
                modifier = Modifier.testTag("codelab_next_lesson"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, "Siguiente", tint = VexoraCyan)
            }
        }

        // Active 500K Lesson Card + IDE Frame + Snippet Bar + Coach
        GlassCard(glowColor = currentLesson.track.color) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${formatNumber(currentLesson.number.toLong())} • ${currentLesson.title}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = VexoraTextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${currentLesson.track.title} • ${currentLesson.tier} • +${currentLesson.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraGold,
                        )
                    }
                    if (isCurrentDone) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VexoraEmerald.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, VexoraEmerald),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(Icons.Default.CheckCircle, "Completada", tint = VexoraEmerald, modifier = Modifier.size(14.dp))
                                Text("Hecha", style = MaterialTheme.typography.labelSmall, color = VexoraEmerald)
                            }
                        }
                    }
                }

                Text(
                    text = formatAiMarkdown(currentLesson.explanation, boldColor = VexoraGold, codeColor = VexoraCyan),
                    style = MaterialTheme.typography.bodySmall,
                    color = VexoraTextSecondary,
                )
                Text("Pista: ${currentLesson.hint}", style = MaterialTheme.typography.labelSmall, color = VexoraCyan)

                SnippetInsertStrip(
                    language = currentLesson.track.language,
                    accentColor = currentLesson.track.color,
                    onInsert = { snippet ->
                        onCodeChange(if (lessonCode.isBlank()) snippet else "$lessonCode\n$snippet")
                    },
                )

                ProCodeEditorFrame(
                    label = currentLesson.track.language,
                    language = currentLesson.track.language,
                    value = lessonCode,
                    accentColor = currentLesson.track.color,
                    heightDp = 215,
                    testTag = "codelab_500k_editor",
                    onValueChange = onCodeChange,
                    onReset = { onCodeChange(currentLesson.starterCode) },
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonGameButton(
                        text = if (isCurrentDone) "Re-verificar" else "Verificar Reto",
                        icon = Icons.Default.PlayArrow,
                        startColor = VexoraEmerald,
                        endColor = VexoraCyan,
                        textColor = VexoraVoid,
                        modifier = Modifier.weight(1f),
                        testTag = "codelab_500k_verify_button",
                        onClick = onVerifyLesson,
                    )
                    if (currentLesson.isWebPreviewable) {
                        NeonGameButton(
                            text = "En Vivo",
                            icon = Icons.Default.Web,
                            startColor = VexoraElectricBlue,
                            endColor = VexoraPurple,
                            testTag = "codelab_500k_preview_button",
                            onClick = { onOpenInConsole(lessonCode, currentLesson.track.language) },
                        )
                    } else {
                        NeonGameButton(
                            text = "Maestro IA",
                            icon = Icons.Default.AutoAwesome,
                            startColor = VexoraViolet,
                            endColor = VexoraPurple,
                            testTag = "codelab_500k_ai_button",
                            onClick = {
                                onAskAiHelp("Explícame paso a paso la lección de ${currentLesson.track.title}: ${currentLesson.title}\n```${currentLesson.track.language.lowercase()}\n$lessonCode\n```")
                            },
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VexoraVoid, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                ) {
                    Text(
                        text = consoleOutput,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = if (lastPassed) VexoraEmerald else VexoraTextPrimary,
                        ),
                    )
                }

                if (lastPassed && currentLesson.number < MassiveCodeLabEngine.TOTAL_CODE_LESSONS) {
                    NeonGameButton(
                        text = "Siguiente Lección (#${formatNumber((currentLesson.number + 1).toLong())})",
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        startColor = VexoraGold,
                        endColor = VexoraAmber,
                        textColor = VexoraVoid,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSelectLessonNumber(currentLesson.number + 1) },
                    )
                }

                CodeInsightCoachCard(report = insight)
            }
        }
    }
}

@Composable
fun IdeConsolePlaygroundSection(
    htmlCode: String,
    cssCode: String,
    jsCode: String,
    ideLanguage: String,
    activeWebTab: String, // "HTML" | "CSS" | "JS"
    runVersion: Int,
    consoleLogs: String,
    showPreview: Boolean,
    savedProjects: List<SavedCodeProject>,
    onWebTabChange: (String) -> Unit,
    onHtmlChange: (String) -> Unit,
    onCssChange: (String) -> Unit,
    onJsChange: (String) -> Unit,
    onTogglePreview: (Boolean) -> Unit,
    onSelectTemplate: (IdeTemplate) -> Unit,
    onLoadProject: (SavedCodeProject) -> Unit,
    onSaveProject: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onRunInLiveConsole: () -> Unit,
    onClearLogs: () -> Unit,
    onConsoleLog: (String) -> Unit,
    onAskAiHelp: (String) -> Unit,
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var projectNameInput by remember { mutableStateOf("") }

    val isWebProject = ideLanguage.equals("HTML", ignoreCase = true) ||
        ideLanguage.equals("CSS", ignoreCase = true) ||
        ideLanguage.equals("JavaScript", ignoreCase = true)

    val activeEditorLang = if (isWebProject) activeWebTab else ideLanguage
    val activeEditorCode = if (isWebProject) {
        when (activeWebTab) {
            "CSS" -> cssCode
            "JS" -> jsCode
            else -> htmlCode
        }
    } else {
        htmlCode
    }
    val onActiveCodeChange: (String) -> Unit = { updated ->
        if (isWebProject) {
            when (activeWebTab) {
                "CSS" -> onCssChange(updated)
                "JS" -> onJsChange(updated)
                else -> onHtmlChange(updated)
            }
        } else {
            onHtmlChange(updated)
        }
    }
    val insight = remember(activeEditorCode, activeEditorLang) {
        CodeLearningAnalyzer.analyze(activeEditorCode, activeEditorLang)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Template gallery + Saved Projects
        GlassCard(glowColor = VexoraViolet) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Consola Studio App & Web",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = VexoraTextPrimary,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VexoraGold.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, VexoraGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ide_save_project_button")
                            .clickable {
                                projectNameInput = ""
                                showSaveDialog = true
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Default.Save, "Guardar proyecto", tint = VexoraGold, modifier = Modifier.size(13.dp))
                            Text("Guardar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraGold)
                        }
                    }
                }
                Text(
                    text = "Construye apps y sitios reales con pestañas HTML, CSS y JS separadas, tutor inteligente y vista previa en vivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VexoraTextSecondary,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MassiveCodeLabEngine.templates, key = { it.id }) { tpl ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraVoid,
                            border = BorderStroke(1.dp, VexoraPurple.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ide_template_${tpl.id}")
                                .clickable { onSelectTemplate(tpl) },
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                Text(tpl.title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraTextPrimary)
                                Text("${tpl.tag} • ${tpl.language}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = VexoraGold)
                            }
                        }
                    }
                }

                if (savedProjects.isNotEmpty()) {
                    Text(
                        text = "Mis Proyectos Guardados (${savedProjects.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VexoraEmerald,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedProjects, key = { it.id }) { proj ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VexoraEmerald.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, VexoraEmerald.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onLoadProject(proj) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Default.FolderOpen, null, tint = VexoraEmerald, modifier = Modifier.size(14.dp))
                                    Column {
                                        Text(proj.name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VexoraTextPrimary, maxLines = 1)
                                        Text(proj.language, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = VexoraEmerald)
                                    }
                                    IconButton(onClick = { onDeleteProject(proj.id) }) {
                                        Icon(Icons.Default.Delete, "Borrar ${proj.name}", tint = VexoraRose, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Multi-Tab Editor Card
        GlassCard(glowColor = VexoraCyan) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isWebProject) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "HTML" to VexoraAmber,
                            "CSS" to VexoraElectricBlue,
                            "JS" to VexoraGold,
                        ).forEach { (tab, color) ->
                            val active = activeWebTab == tab
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) color.copy(alpha = 0.24f) else VexoraVoid,
                                border = BorderStroke(1.2.dp, if (active) color else VexoraBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("ide_web_tab_${tab.lowercase()}")
                                    .clickable { onWebTabChange(tab) },
                            ) {
                                Text(
                                    text = tab,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium),
                                    color = if (active) color else VexoraTextSecondary,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                SnippetInsertStrip(
                    language = activeEditorLang,
                    accentColor = when (activeEditorLang) {
                        "HTML" -> VexoraAmber
                        "CSS" -> VexoraElectricBlue
                        "JS", "JavaScript" -> VexoraGold
                        else -> VexoraCyan
                    },
                    onInsert = { snippet ->
                        onActiveCodeChange(if (activeEditorCode.isBlank()) snippet else "$activeEditorCode\n$snippet")
                    },
                )

                ProCodeEditorFrame(
                    label = when (activeEditorLang) {
                        "HTML" -> "index.html"
                        "CSS" -> "styles.css"
                        "JS", "JavaScript" -> "app.js"
                        "Kotlin" -> "Main.kt"
                        "Python" -> "main.py"
                        else -> "query.sql"
                    },
                    language = activeEditorLang,
                    value = activeEditorCode,
                    accentColor = when (activeEditorLang) {
                        "HTML" -> VexoraAmber
                        "CSS" -> VexoraElectricBlue
                        "JS", "JavaScript" -> VexoraGold
                        else -> VexoraCyan
                    },
                    heightDp = 230,
                    testTag = "ide_code_editor",
                    onValueChange = onActiveCodeChange,
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonGameButton(
                        text = "Ejecutar en Vivo",
                        icon = Icons.Default.PlayArrow,
                        startColor = VexoraEmerald,
                        endColor = VexoraCyan,
                        textColor = VexoraVoid,
                        modifier = Modifier.weight(1f),
                        testTag = "ide_run_live_button",
                        onClick = onRunInLiveConsole,
                    )
                    IconButton(onClick = onClearLogs, modifier = Modifier.testTag("ide_clear_logs")) {
                        Icon(Icons.Default.Refresh, "Limpiar consola", tint = VexoraGold)
                    }
                    NeonGameButton(
                        text = "IA",
                        icon = Icons.Default.AutoAwesome,
                        startColor = VexoraViolet,
                        endColor = VexoraPurple,
                        testTag = "ide_ask_ai_button",
                        onClick = {
                            val bundle = if (isWebProject) {
                                "HTML:\n```html\n$htmlCode\n```\nCSS:\n```css\n$cssCode\n```\nJS:\n```js\n$jsCode\n```"
                            } else {
                                "```${ideLanguage.lowercase()}\n$htmlCode\n```"
                            }
                            onAskAiHelp("Revisa y mejora este proyecto de mi Consola Studio:\n$bundle")
                        },
                    )
                }

                // Switch between Live WebView Preview and Console Log
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (showPreview) VexoraCyan.copy(alpha = 0.24f) else VexoraVoid,
                        border = BorderStroke(1.dp, if (showPreview) VexoraCyan else VexoraBorder),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { onTogglePreview(true) },
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Web, null, tint = if (showPreview) VexoraCyan else VexoraTextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Vista Previa", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (showPreview) VexoraCyan else VexoraTextSecondary)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (!showPreview) VexoraEmerald.copy(alpha = 0.24f) else VexoraVoid,
                        border = BorderStroke(1.dp, if (!showPreview) VexoraEmerald else VexoraBorder),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clickable { onTogglePreview(false) },
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Terminal, null, tint = if (!showPreview) VexoraEmerald else VexoraTextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Consola Log", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (!showPreview) VexoraEmerald else VexoraTextSecondary)
                        }
                    }
                }
            }
        }

        if (showPreview && isWebProject) {
            val mergedHtml = remember(htmlCode, cssCode, jsCode, runVersion) {
                WebIdeHelper.mergeHtmlCssJs(htmlCode, cssCode, jsCode)
            }
            WebAppPreviewConsole(
                htmlContent = mergedHtml,
                runVersion = runVersion,
                onConsoleLog = onConsoleLog,
            )
        } else {
            GlassCard(glowColor = VexoraEmerald) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Terminal, "Salida de consola", tint = VexoraEmerald, modifier = Modifier.size(16.dp))
                            Text("Salida de Consola", style = MaterialTheme.typography.titleSmall, color = VexoraTextPrimary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(Modifier.size(8.dp).background(VexoraRose, CircleShape))
                            Box(Modifier.size(8.dp).background(VexoraGold, CircleShape))
                            Box(Modifier.size(8.dp).background(VexoraEmerald, CircleShape))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VexoraVoid, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                    ) {
                        val styledLogs = buildAnnotatedString {
                            val lines = consoleLogs.ifBlank { "Consola lista. Pulsa «Ejecutar en Vivo» para ver resultados y mensajes console.log." }.lines()
                            lines.forEachIndexed { idx, line ->
                                val col = when {
                                    line.startsWith("[ERROR]") || line.startsWith("✕") -> VexoraRose
                                    line.startsWith("[WARN]") -> VexoraGold
                                    line.startsWith("[log]") || line.startsWith("✓") -> VexoraEmerald
                                    else -> VexoraCyan
                                }
                                withStyle(SpanStyle(color = col)) {
                                    append(line)
                                }
                                if (idx < lines.lastIndex) append("\n")
                            }
                        }
                        Text(
                            text = styledLogs,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            ),
                        )
                    }
                }
            }
        }

        CodeInsightCoachCard(report = insight)
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = VexoraSurface,
            title = { Text("Guardar proyecto", color = VexoraGold) },
            text = {
                OutlinedTextField(
                    value = projectNameInput,
                    onValueChange = { projectNameInput = it.take(36) },
                    singleLine = true,
                    label = { Text("Nombre de tu app o web") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VexoraCyan,
                        unfocusedBorderColor = VexoraBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val finalName = projectNameInput.trim().ifBlank { "Proyecto ${savedProjects.size + 1}" }
                        onSaveProject(finalName)
                        showSaveDialog = false
                    },
                ) { Text("Guardar", color = VexoraEmerald) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancelar", color = VexoraTextSecondary) }
            },
        )
    }
}
