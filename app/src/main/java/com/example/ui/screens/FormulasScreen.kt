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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.StopCircle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberVexoraSpeaker
import com.example.data.AcademyContent
import com.example.ui.components.GlassCard
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraVoid
import java.util.Locale

private data class FormulaRefItem(
    val id: String,
    val subjectId: String,
    val title: String,
    val formula: String,
    val explanation: String,
)

private val FORMULAS_BANK: List<FormulaRefItem> = listOf(
    // Matemáticas
    FormulaRefItem("f_pit", "matematicas", "Teorema de Pitágoras", "a² + b² = c²", "En todo triángulo rectángulo, la suma de los cuadrados de los catetos es igual al cuadrado de la hipotenusa."),
    FormulaRefItem("f_circ", "matematicas", "Área y perímetro del círculo", "A = πr²   |   P = 2πr", "r es el radio del círculo y π ≈ 3.1416."),
    FormulaRefItem("f_quad", "matematicas", "Fórmula general cuadrática", "x = (-b ± √(b² - 4ac)) / 2a", "Resuelve cualquier ecuación cuadrática ax² + bx + c = 0."),
    FormulaRefItem("f_line", "matematicas", "Ecuación de la recta", "y = mx + b", "m es la pendiente (inclinación) y b es el corte con el eje Y."),
    FormulaRefItem("f_trig", "matematicas", "Razones trigonométricas", "sen = O/H | cos = A/H | tan = O/A", "O = cateto opuesto, A = adyacente, H = hipotenusa."),
    // Programación
    FormulaRefItem("f_py", "programacion", "Ciclo for en Python", "for i in range(1, 6):\n    print(i)", "Recorre los números del 1 al 5 automáticamente."),
    FormulaRefItem("f_js", "programacion", "Función flecha en JavaScript", "const sumar = (a, b) => a + b;", "Sintaxis corta y moderna para funciones reutilizables."),
    FormulaRefItem("f_sql", "programacion", "Consulta SQL básica", "SELECT nombre, xp FROM estudiantes\nWHERE nivel > 5 ORDER BY xp DESC;", "Filtra y ordena registros en bases de datos relacionales."),
    FormulaRefItem("f_git", "programacion", "Flujo esencial de Git", "git add . && git commit -m \"msg\" && git push", "Guarda tus cambios y súbelos al repositorio en la nube."),
    // Ciencias Naturales
    FormulaRefItem("f_newton", "ciencias_naturales", "Segunda Ley de Newton", "F = m × a", "Fuerza en Newtons = masa (kg) × aceleración (m/s²)."),
    FormulaRefItem("f_vel", "ciencias_naturales", "Velocidad media", "v = d / t", "Distancia recorrida dividida entre el tiempo empleado."),
    FormulaRefItem("f_ohm", "ciencias_naturales", "Ley de Ohm (Electricidad)", "V = I × R", "Voltaje = Corriente eléctrica × Resistencia."),
    FormulaRefItem("f_foto", "ciencias_naturales", "Fotosíntesis", "6CO₂ + 6H₂O + Luz → C₆H₁₂O₆ + 6O₂", "Las plantas fabrican glucosa y liberan oxígeno usando luz solar."),
    // Comunicación y Lenguaje
    FormulaRefItem("f_tilde", "comunicacion", "Reglas de acentuación", "Agudas: n, s, vocal | Graves: ≠ n, s, vocal | Esdrújulas: SIEMPRE", "Ejemplo: canción (aguda), árbol (grave), música (esdrújula)."),
    FormulaRefItem("f_meta", "comunicacion", "Metáfora vs Símil", "Metáfora = directa | Símil = usa 'como'", "Metáfora: 'Tus ojos son luceros'. Símil: 'Brillan como estrellas'."),
    // Ciencias Sociales
    FormulaRefItem("f_gt", "ciencias_sociales", "Fechas clave de Guatemala", "15 Sep 1821 = Independencia | 22 departamentos", "Conviven 4 pueblos: Maya, Ladino, Garífuna y Xinka."),
    FormulaRefItem("f_univ", "ciencias_sociales", "Historia universal esencial", "1789 = Rev. Francesa | 1948 = Derechos Humanos", "Hitos clave de la democracia y ciudadanía moderna."),
    // Inglés
    FormulaRefItem("f_cond", "ingles", "First Conditional", "If + Present Simple, will + Verb", "Ejemplo: If I practice every day, I will speak fluently."),
    FormulaRefItem("f_perf", "ingles", "Present Perfect", "Subject + have/has + Past Participle", "Conecta el pasado con el presente: I have learned a lot."),
    FormulaRefItem("f_conn", "ingles", "Conectores profesionales", "However (sin embargo) | Therefore (por lo tanto) | Although (aunque)", "Elevan la claridad de ensayos y conversaciones."),
    // Tecnología
    FormulaRefItem("f_units", "tecnologia", "Unidades digitales", "1 Byte = 8 bits | KB → MB → GB → TB (×1024)", "Base del almacenamiento en computadoras y celulares."),
    FormulaRefItem("f_sec", "tecnologia", "Seguridad esencial", "HTTPS + 2FA + contraseñas únicas", "Protege tus cuentas contra phishing y robos de acceso."),
    // Finanzas y Emprendimiento
    FormulaRefItem("f_503020", "finanzas", "Regla 50 / 30 / 20", "50% Necesidades | 30% Deseos | 20% Ahorro", "Método simple para organizar cualquier presupuesto mensual."),
    FormulaRefItem("f_comp", "finanzas", "Interés compuesto", "M = C × (1 + r)ⁿ", "El capital inicial C crece con intereses sobre intereses en n periodos."),
)

@Composable
fun FormulasScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var searchQuery by remember { mutableStateOf("") }
    var filterSubject by remember { mutableStateOf("all") }
    var savedIds by remember { mutableStateOf(setOf<String>()) }
    var copiedId by remember { mutableStateOf<String?>(null) }

    val visible = remember(searchQuery, filterSubject) {
        FORMULAS_BANK.filter { item ->
            val matchSub = filterSubject == "all" || item.subjectId == filterSubject
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            val matchQ = q.isEmpty() ||
                item.title.lowercase(Locale.ROOT).contains(q) ||
                item.formula.lowercase(Locale.ROOT).contains(q) ||
                item.explanation.lowercase(Locale.ROOT).contains(q)
            matchSub && matchQ
        }
    }

    fun copyText(id: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Fórmula Vexora", text))
        copiedId = id
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("formulas_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Fórmulas y Guía Pro", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraCyan)
                        Text("${FORMULAS_BANK.size} referencias rápidas en las 8 academias", style = MaterialTheme.typography.labelSmall, color = VexoraTextSecondary)
                    }
                    Icon(Icons.Default.Functions, "Fórmulas", tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = VexoraCyan) },
                    placeholder = { Text("Buscar fórmula, regla o comando...", color = VexoraTextSecondary) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = VexoraCyan,
                        unfocusedBorderColor = VexoraBorder,
                        focusedContainerColor = VexoraSurface,
                        unfocusedContainerColor = VexoraSurface,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("formulas_search_input"),
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val active = filterSubject == "all"
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VexoraCyan.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.2.dp, if (active) VexoraCyan else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { filterSubject = "all" },
                        ) {
                            Text("Todas", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                    items(AcademyContent.subjects, key = { it.id }) { s ->
                        val active = filterSubject == s.id
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) s.color.copy(alpha = 0.35f) else VexoraSurface,
                            border = BorderStroke(1.2.dp, if (active) s.color else VexoraBorder),
                            modifier = Modifier.minimumInteractiveComponentSize().clickable { filterSubject = s.id },
                        ) {
                            Text(s.shortName, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                }
            }

            items(visible, key = { it.id }) { item ->
                val subject = AcademyContent.subjectById(item.subjectId)
                val isSpeaking = speaker.speakingId == item.id
                val isSaved = item.id in savedIds
                GlassCard(glowColor = subject.color) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary, modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = subject.color.copy(alpha = 0.2f),
                            ) {
                                Text(subject.shortName, style = MaterialTheme.typography.labelSmall, color = subject.accentColor, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VexoraVoid,
                            border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = item.formula,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = VexoraGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                        Text(item.explanation, style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    speaker.speak(item.id, "${item.title}. ${item.explanation}")
                                },
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.StopCircle else Icons.Default.RecordVoiceOver,
                                    contentDescription = "Escuchar",
                                    tint = if (isSpeaking) VexoraGold else speaker.preset.accentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(onClick = { copyText(item.id, "${item.title}: ${item.formula}") }) {
                                Icon(
                                    imageVector = if (copiedId == item.id) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copiar fórmula",
                                    tint = if (copiedId == item.id) VexoraEmerald else VexoraCyan,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    VexoraStudyToolsManager.upsertNote(
                                        context = context,
                                        id = null,
                                        title = item.title,
                                        body = "${item.formula}\n\n${item.explanation}",
                                        subjectId = item.subjectId,
                                    )
                                    savedIds = savedIds + item.id
                                },
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Default.Check else Icons.Default.BookmarkAdd,
                                    contentDescription = "Guardar en Mis Notas",
                                    tint = if (isSaved) VexoraEmerald else VexoraGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
