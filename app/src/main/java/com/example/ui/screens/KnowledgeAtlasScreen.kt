package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary

private data class AtlasFact(
    val id: String,
    val category: String,
    val subjectId: String,
    val title: String,
    val summary: String,
    val accent: Color,
)

private val atlasFacts = listOf(
    AtlasFact("a1", "Ciencia", "ciencias", "La luz del Sol tarda 8 min 20 s", "Aunque parece instantánea, la luz solar recorre 150 millones de km antes de tocar tu piel.", VexoraEmerald),
    AtlasFact("a2", "Tecnología", "programacion", "El primer bug fue real", "En 1947 una polilla quedó atrapada en el relé de la computadora Harvard Mark II, popularizando el término debugging.", VexoraCyan),
    AtlasFact("a3", "Matemáticas", "matematicas", "La sucesión de Fibonacci en la naturaleza", "Las espirales de los girasoles, piñas y conchas siguen la secuencia 1, 1, 2, 3, 5, 8, 13, 21...", VexoraGold),
    AtlasFact("a4", "Espacio", "ciencias", "Un día en Venus dura más que su año", "Venus gira tan lento sobre su eje que completa una vuelta en 243 días terrestres, pero órbita al Sol en 225.", VexoraPurple),
    AtlasFact("a5", "Idiomas", "ingles", "Por qué el inglés tiene tantas palabras", "Combina raíces germánicas, latinas y francesas, superando el millón de vocablos incluyendo términos técnicos.", VexoraElectricBlue),
    AtlasFact("a6", "Finanzas", "finanzas", "La regla del 72", "Divide 72 entre tu tasa anual de interés compuesto para estimar cuántos años tardará tu dinero en duplicarse.", VexoraGold),
    AtlasFact("a7", "Historia", "sociales", "La Gran Biblioteca de Alejandría", "Llegó a reunir cientos de miles de papiros de ciencia, astronomía, medicina y literatura del mundo antiguo.", VexoraAmber),
    AtlasFact("a8", "Tecnología", "tecnologia", "Tu teléfono supera al Apolo 11", "Un smartphone moderno tiene millones de veces más memoria y capacidad de cálculo que la nave que llegó a la Luna en 1969.", VexoraCyan),
    AtlasFact("a9", "Ciencia", "ciencias", "El cerebro consume ~20% de tu energía", "Aunque solo representa alrededor del 2% de tu peso corporal, requiere glucosa y oxígeno constantes para pensar y aprender.", VexoraEmerald),
    AtlasFact("a10", "Matemáticas", "matematicas", "El número cero revolucionó la humanidad", "Formalizado en la India y difundido por matemáticos árabes, permitió el álgebra, la contabilidad y la informática moderna.", VexoraGold),
    AtlasFact("a11", "Idiomas", "lenguaje", "El poder de la lectura activa", "Resumir un párrafo con tus propias palabras aumenta la retención de memoria mucho más que releerlo tres veces.", VexoraAmber),
    AtlasFact("a12", "Finanzas", "finanzas", "Ahorrar primero es clave", "Separar un porcentaje fijo apenas recibes ingresos convierte el ahorro en un hábito automático y sin esfuerzo.", VexoraEmerald),
    AtlasFact("a13", "Tecnología", "programacion", "Algoritmos en tu vida diaria", "Desde elegir la ruta más rápida hasta buscar una palabra, un algoritmo es una serie finita y ordenada de pasos.", VexoraPurple),
    AtlasFact("a14", "Historia", "sociales", "La imprenta aceleró el saber", "Hacia 1440 Gutenberg masificó los libros, permitiendo que el conocimiento saliera de unos pocos monasterios hacia todo el mundo.", VexoraElectricBlue),
    AtlasFact("a15", "Espacio", "ciencias", "Estrellas de neutrones ultradensas", "Una sola cucharadita de materia de una estrella de neutrones pesaría millones de toneladas en la Tierra.", VexoraPurple),
    AtlasFact("a16", "Estudio", "lenguaje", "Repetición espaciada", "Repasar hoy, en 3 días, en 7 días y en un mes fortalece las conexiones neuronales para recordar a largo plazo.", VexoraCyan),
)

@Composable
fun KnowledgeAtlasScreen(
    onBack: () -> Unit,
    onSavedToNotes: (String) -> Unit = {},
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("Todos") }
    var toast by remember { mutableStateOf<String?>(null) }

    val cats = remember { listOf("Todos", "Favoritos") + atlasFacts.map { it.category }.distinct() }
    val filtered = remember(query, selectedCat, studyState.favoriteAtlasIds) {
        val q = query.trim().lowercase()
        atlasFacts.filter { f ->
            val catOk = when (selectedCat) {
                "Todos" -> true
                "Favoritos" -> f.id in studyState.favoriteAtlasIds
                else -> f.category == selectedCat
            }
            val qOk = q.isEmpty() || f.title.lowercase().contains(q) || f.summary.lowercase().contains(q) || f.category.lowercase().contains(q)
            catOk && qOk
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("atlas_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Atlas del Saber",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = VexoraTextPrimary,
                        )
                        Text(
                            text = "${atlasFacts.size} cápsulas • ${studyState.favoriteAtlasIds.size} guardadas",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                        )
                    }
                    Icon(Icons.Default.Explore, null, tint = VexoraGold, modifier = Modifier.size(28.dp))
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar ciencia, historia, tecnología, finanzas...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = VexoraCyan) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, "Limpiar", tint = VexoraTextMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("atlas_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VexoraCyan,
                        unfocusedBorderColor = VexoraBorder,
                        focusedTextColor = VexoraTextPrimary,
                        unfocusedTextColor = VexoraTextPrimary,
                        focusedContainerColor = VexoraSurface,
                        unfocusedContainerColor = VexoraSurface,
                    ),
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cats) { c ->
                        val active = selectedCat == c
                        val accent = if (c == "Favoritos") VexoraGold else VexoraCyan
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) accent.copy(alpha = 0.25f) else VexoraSurface,
                            border = BorderStroke(1.dp, if (active) accent else VexoraBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { selectedCat = c },
                        ) {
                            Text(
                                text = c,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Normal),
                                color = if (active) accent else VexoraTextSecondary,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }

            toast?.let { msg ->
                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = VexoraEmerald.copy(alpha = 0.18f), border = BorderStroke(1.dp, VexoraEmerald)) {
                        Text(msg, color = VexoraEmerald, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    GlassCard(glowColor = VexoraBorder) {
                        Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No se encontraron cápsulas.", color = VexoraTextPrimary, style = MaterialTheme.typography.titleSmall)
                            Text("Prueba otra búsqueda o agrega favoritos con el marcador.", color = VexoraTextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { fact ->
                    val isFav = fact.id in studyState.favoriteAtlasIds
                    GlassCard(glowColor = fact.accent, cornerRadius = 20.dp) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = fact.accent.copy(alpha = 0.18f),
                                    border = BorderStroke(0.8.dp, fact.accent.copy(alpha = 0.55f)),
                                ) {
                                    Text(fact.category, color = fact.accent, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                                }
                                Row {
                                    IconButton(onClick = { speaker.speak("atlas_${fact.id}", "${fact.title}. ${fact.summary}") }) {
                                        Icon(Icons.Default.RecordVoiceOver, "Escuchar", tint = VexoraCyan, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText(fact.title, "${fact.title}\n${fact.summary}"))
                                        toast = "Copiado: ${fact.title}"
                                    }) {
                                        Icon(Icons.Default.ContentCopy, "Copiar", tint = VexoraTextSecondary, modifier = Modifier.size(19.dp))
                                    }
                                    IconButton(onClick = {
                                        VexoraStudyToolsManager.upsertNote(
                                            context = context,
                                            id = null,
                                            title = fact.title,
                                            body = fact.summary,
                                            subjectId = fact.subjectId,
                                        )
                                        toast = "Guardado en Mis Notas"
                                        onSavedToNotes(fact.title)
                                    }) {
                                        Icon(Icons.Default.NoteAdd, "Guardar en notas", tint = VexoraEmerald, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { VexoraStudyToolsManager.toggleAtlasFavorite(context, fact.id) }) {
                                        Icon(
                                            if (isFav) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            "Favorito",
                                            tint = if (isFav) VexoraGold else VexoraTextMuted,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                            Text(fact.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                            Text(fact.summary, style = MaterialTheme.typography.bodyMedium, color = VexoraTextSecondary)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
