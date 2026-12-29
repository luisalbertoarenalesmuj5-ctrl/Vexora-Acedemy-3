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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.VexoraStudyToolsManager
import com.example.core.rememberStudyToolsState
import com.example.core.rememberVexoraSpeaker
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGameButton
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraBorder
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraOrange
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraSurface
import com.example.ui.theme.VexoraTextMuted
import com.example.ui.theme.VexoraTextPrimary
import com.example.ui.theme.VexoraTextSecondary
import com.example.ui.theme.VexoraViolet
import com.example.ui.theme.VexoraVoid

private data class ChemicalElement(
    val number: Int,
    val symbol: String,
    val name: String,
    val mass: String,
    val category: String,
    val state: String,
    val config: String,
    val realUse: String,
    val funFact: String,
)

private fun elementColor(category: String): Color = when (category) {
    "No metales" -> VexoraEmerald
    "Gases nobles" -> VexoraCyan
    "Alcalinos" -> VexoraRose
    "Alcalinotérreos" -> VexoraOrange
    "Transición" -> VexoraElectricBlue
    "Metaloides" -> VexoraAmber
    "Halógenos" -> VexoraPurple
    else -> VexoraGold
}

private val periodicElements = listOf(
    ChemicalElement(1, "H", "Hidrógeno", "1.008", "No metales", "Gas", "1s¹", "Combustible limpio y agua (H₂O)", "Es el elemento más abundante del universo."),
    ChemicalElement(2, "He", "Helio", "4.003", "Gases nobles", "Gas", "1s²", "Globos y refrigeración de resonancias", "Fue descubierto en el Sol antes que en la Tierra."),
    ChemicalElement(3, "Li", "Litio", "6.94", "Alcalinos", "Sólido", "[He] 2s¹", "Baterías de teléfonos y autos eléctricos", "Es el metal más ligero que existe."),
    ChemicalElement(4, "Be", "Berilio", "9.012", "Alcalinotérreos", "Sólido", "[He] 2s²", "Espejos espaciales y aleaciones ligeras", "El espejo del telescopio James Webb usa berilio."),
    ChemicalElement(5, "B", "Boro", "10.81", "Metaloides", "Sólido", "[He] 2s² 2p¹", "Vidrio resistente al calor (borosilicato)", "Se usa también para fabricar semiconductores."),
    ChemicalElement(6, "C", "Carbono", "12.01", "No metales", "Sólido", "[He] 2s² 2p²", "Base de la vida, grafito y diamantes", "Puede formar más de 10 millones de compuestos."),
    ChemicalElement(7, "N", "Nitrógeno", "14.01", "No metales", "Gas", "[He] 2s² 2p³", "Fertilizantes y criogenia líquida", "Compone alrededor del 78% del aire que respiramos."),
    ChemicalElement(8, "O", "Oxígeno", "16.00", "No metales", "Gas", "[He] 2s² 2p⁴", "Respiración celular y medicina", "El oxígeno líquido tiene un tono azul pálido."),
    ChemicalElement(9, "F", "Flúor", "19.00", "Halógenos", "Gas", "[He] 2s² 2p⁵", "Pastas dentales para fortalecer el esmalte", "Es el elemento más electronegativo de la tabla."),
    ChemicalElement(10, "Ne", "Neón", "20.18", "Gases nobles", "Gas", "[He] 2s² 2p⁶", "Letreros luminosos y láseres", "No forma compuestos químicos estables fácilmente."),
    ChemicalElement(11, "Na", "Sodio", "22.99", "Alcalinos", "Sólido", "[Ne] 3s¹", "Sal de mesa (NaCl) y señales nerviosas", "Reacciona de forma explosiva al tocar el agua."),
    ChemicalElement(12, "Mg", "Magnesio", "24.31", "Alcalinotérreos", "Sólido", "[Ne] 3s²", "Clorofila en plantas y aleaciones ligeras", "Arde con una luz blanca sumamente brillante."),
    ChemicalElement(13, "Al", "Aluminio", "26.98", "Otros metales", "Sólido", "[Ne] 3s² 3p¹", "Aviones, envases reciclables y marcos", "Es el metal más abundante en la corteza terrestre."),
    ChemicalElement(14, "Si", "Silicio", "28.09", "Metaloides", "Sólido", "[Ne] 3s² 3p²", "Microchips, CPU y paneles solares", "Da nombre al famoso Silicon Valley."),
    ChemicalElement(15, "P", "Fósforo", "30.97", "No metales", "Sólido", "[Ne] 3s² 3p³", "ADN, energía ATP y fósforos", "Fue descubierto en 1669 por un alquimista."),
    ChemicalElement(16, "S", "Azufre", "32.07", "No metales", "Sólido", "[Ne] 3s² 3p⁴", "Vulcanización del caucho y vitaminas", "Tiene un color amarillo brillante muy distintivo."),
    ChemicalElement(17, "Cl", "Cloro", "35.45", "Halógenos", "Gas", "[Ne] 3s² 3p⁵", "Potabilización de agua y piscinas", "Junto al sodio forma la sal común."),
    ChemicalElement(18, "Ar", "Argón", "39.95", "Gases nobles", "Gas", "[Ne] 3s² 3p⁶", "Bombillas y soldadura protectora", "Su nombre proviene del griego y significa inactivo."),
    ChemicalElement(19, "K", "Potasio", "39.10", "Alcalinos", "Sólido", "[Ar] 4s¹", "Función cardíaca y fertilizantes", "Su símbolo K viene del latín kalium."),
    ChemicalElement(20, "Ca", "Calcio", "40.08", "Alcalinotérreos", "Sólido", "[Ar] 4s²", "Huesos, dientes y cemento", "Es esencial para la contracción muscular."),
    ChemicalElement(26, "Fe", "Hierro", "55.85", "Transición", "Sólido", "[Ar] 3d⁶ 4s²", "Acero, edificios y hemoglobina", "Forma gran parte del núcleo interno de la Tierra."),
    ChemicalElement(29, "Cu", "Cobre", "63.55", "Transición", "Sólido", "[Ar] 3d¹⁰ 4s¹", "Cables eléctricos y motores", "Fue uno de los primeros metales usados por el ser humano."),
    ChemicalElement(30, "Zn", "Zinc", "65.38", "Transición", "Sólido", "[Ar] 3d¹⁰ 4s²", "Protección anticorrosiva y sistema inmune", "Protege al acero de la oxidación (galvanizado)."),
    ChemicalElement(47, "Ag", "Plata", "107.87", "Transición", "Sólido", "[Kr] 4d¹⁰ 5s¹", "Electrónica, joyería y espejos", "Es el metal con mayor conductividad eléctrica."),
    ChemicalElement(53, "I", "Yodo", "126.90", "Halógenos", "Sólido", "[Kr] 4d¹⁰ 5s² 5p⁵", "Desinfectantes y salud tiroidea", "Al calentarse se convierte en vapor violeta."),
    ChemicalElement(74, "W", "Wolframio", "183.84", "Transición", "Sólido", "[Xe] 4f¹⁴ 5d⁴ 6s²", "Filamentos y herramientas ultra duras", "Tiene el punto de fusión más alto de todos los metales."),
    ChemicalElement(79, "Au", "Oro", "196.97", "Transición", "Sólido", "[Xe] 4f¹⁴ 5d¹⁰ 6s¹", "Circuitos espaciales y conectores", "Una onza puede estirarse en un hilo de más de 80 km."),
    ChemicalElement(80, "Hg", "Mercurio", "200.59", "Transición", "Líquido", "[Xe] 4f¹⁴ 5d¹⁰ 6s²", "Instrumentos científicos especiales", "Es el único metal líquido a temperatura ambiente."),
)

private data class QuizRoundQuestion(
    val element: ChemicalElement,
    val options: List<String>,
)

private fun buildQuizQuestions(): List<QuizRoundQuestion> {
    return periodicElements.shuffled().take(6).map { target ->
        val wrong = periodicElements.filter { it.number != target.number }.shuffled().take(3).map { it.name }
        QuizRoundQuestion(target, (wrong + target.name).shuffled())
    }
}

@Composable
fun PeriodicTableScreen(
    onBack: () -> Unit,
    onEarnReward: (xp: Int, coins: Int, message: String) -> Unit,
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val studyState = rememberStudyToolsState()
    val speaker = rememberVexoraSpeaker()
    DisposableEffect(Unit) { onDispose { speaker.stop() } }

    var mode by remember { mutableStateOf("explore") } // explore, quiz
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("Todos") }
    var activeElement by remember { mutableStateOf<ChemicalElement?>(null) }

    // Quiz state
    var quizQuestions by remember { mutableStateOf(buildQuizQuestions()) }
    var qIndex by remember { mutableIntStateOf(0) }
    var qScore by remember { mutableIntStateOf(0) }
    var qSelected by remember { mutableStateOf<String?>(null) }
    var qFinished by remember { mutableStateOf(false) }

    val categories = remember {
        listOf("Todos") + periodicElements.map { it.category }.distinct()
    }

    val filtered = remember(query, selectedCat) {
        val q = query.trim().lowercase()
        periodicElements.filter { el ->
            val catOk = selectedCat == "Todos" || el.category == selectedCat
            val qOk = q.isEmpty() ||
                el.name.lowercase().contains(q) ||
                el.symbol.lowercase().contains(q) ||
                el.number.toString() == q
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("periodic_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = VexoraTextPrimary)
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Tabla Periódica Pro",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = VexoraTextPrimary,
                            )
                            Text(
                                text = "${periodicElements.size} elementos clave • Récord quiz: ${studyState.bestPeriodicScore}/6",
                                style = MaterialTheme.typography.labelSmall,
                                color = VexoraCyan,
                            )
                        }
                    }
                    Icon(Icons.Default.Science, null, tint = VexoraEmerald, modifier = Modifier.size(28.dp))
                }
            }

            // Mode switcher
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (mode == "explore") VexoraCyan.copy(alpha = 0.24f) else VexoraSurface,
                        border = BorderStroke(1.dp, if (mode == "explore") VexoraCyan else VexoraBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("periodic_tab_explore")
                            .clickable { mode = "explore" },
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Science, null, tint = if (mode == "explore") VexoraCyan else VexoraTextMuted, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Explorar", color = if (mode == "explore") VexoraCyan else VexoraTextSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (mode == "quiz") VexoraGold.copy(alpha = 0.24f) else VexoraSurface,
                        border = BorderStroke(1.dp, if (mode == "quiz") VexoraGold else VexoraBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("periodic_tab_quiz")
                            .clickable {
                                mode = "quiz"
                                if (qFinished) {
                                    quizQuestions = buildQuizQuestions()
                                    qIndex = 0
                                    qScore = 0
                                    qSelected = null
                                    qFinished = false
                                }
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Quiz, null, tint = if (mode == "quiz") VexoraGold else VexoraTextMuted, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Quiz Símbolos", color = if (mode == "quiz") VexoraGold else VexoraTextSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (mode == "explore") {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Buscar por nombre, símbolo o número (ej. Fe, Oro, 79)") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = VexoraCyan) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, "Limpiar búsqueda", tint = VexoraTextMuted)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("periodic_search_input"),
                        shape = RoundedCornerShape(16.dp),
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
                        items(categories) { cat ->
                            val selected = selectedCat == cat
                            val accent = if (cat == "Todos") VexoraCyan else elementColor(cat)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) accent.copy(alpha = 0.25f) else VexoraSurface,
                                border = BorderStroke(1.dp, if (selected) accent else VexoraBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedCat = cat },
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal),
                                    color = if (selected) accent else VexoraTextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }

                // Active detail card
                activeElement?.let { el ->
                    item {
                        val accent = elementColor(el.category)
                        GlassCard(glowColor = accent, cornerRadius = 22.dp) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(62.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(accent.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("${el.number}", style = MaterialTheme.typography.labelSmall, color = accent)
                                                Text(
                                                    el.symbol,
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontWeight = FontWeight.Black,
                                                        fontFamily = FontFamily.Monospace,
                                                    ),
                                                    color = Color.White,
                                                )
                                            }
                                        }
                                        Column {
                                            Text(el.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = VexoraTextPrimary)
                                            Text("${el.category} • ${el.state} • Masa ${el.mass}", style = MaterialTheme.typography.labelSmall, color = accent)
                                            Text("Config: ${el.config}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace), color = VexoraTextSecondary)
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            speaker.speak("el_${el.symbol}", "${el.name}, símbolo ${el.symbol}, número atómico ${el.number}. Es un elemento del grupo ${el.category}. Se usa en: ${el.realUse}. Dato curioso: ${el.funFact}")
                                        }) {
                                            Icon(Icons.Default.RecordVoiceOver, "Escuchar elemento", tint = VexoraGold)
                                        }
                                        IconButton(onClick = { activeElement = null }) {
                                            Icon(Icons.Default.Close, "Cerrar detalle", tint = VexoraTextMuted)
                                        }
                                    }
                                }
                                Text("Uso real: ${el.realUse}", style = MaterialTheme.typography.bodyMedium, color = VexoraTextPrimary)
                                Text("Dato curioso: ${el.funFact}", style = MaterialTheme.typography.bodySmall, color = VexoraTextSecondary)
                            }
                        }
                    }
                }

                // 3-column element grid rendered via chunked rows inside LazyColumn
                val rows = filtered.chunked(3)
                items(rows) { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { el ->
                            val accent = elementColor(el.category)
                            val isSelected = activeElement?.number == el.number
                            GlassCard(
                                glowColor = if (isSelected) VexoraGold else accent,
                                cornerRadius = 16.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("element_card_${el.symbol}"),
                                onClick = { activeElement = el },
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text("${el.number}", style = MaterialTheme.typography.labelSmall, color = accent)
                                    Text(
                                        text = el.symbol,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                        color = VexoraTextPrimary,
                                    )
                                    Text(
                                        text = el.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = el.mass,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                        color = VexoraTextMuted,
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // Interactive Quiz mode
                item {
                    if (qFinished) {
                        GlassCard(glowColor = VexoraGold, cornerRadius = 22.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(Icons.Default.Science, null, tint = VexoraGold, modifier = Modifier.size(46.dp))
                                Text(
                                    text = "Resultado: $qScore / ${quizQuestions.size}",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = VexoraGold,
                                )
                                Text(
                                    text = if (qScore >= 5) "¡Nivel Maestro Químico!" else if (qScore >= 3) "¡Buen trabajo en el laboratorio!" else "Repasa los elementos y vuelve a intentarlo.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VexoraTextPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                NeonGameButton(
                                    text = "Nuevo Quiz",
                                    icon = Icons.Default.Refresh,
                                    startColor = VexoraEmerald,
                                    endColor = VexoraCyan,
                                    textColor = VexoraVoid,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {
                                        quizQuestions = buildQuizQuestions()
                                        qIndex = 0
                                        qScore = 0
                                        qSelected = null
                                        qFinished = false
                                    },
                                )
                            }
                        }
                    } else {
                        val current = quizQuestions[qIndex]
                        val accent = elementColor(current.element.category)
                        GlassCard(glowColor = accent, cornerRadius = 22.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Text(
                                    text = "Pregunta ${qIndex + 1} de ${quizQuestions.size} • Aciertos: $qScore",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VexoraCyan,
                                )
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.35f), VexoraSurface))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${current.element.number}", style = MaterialTheme.typography.labelMedium, color = accent)
                                        Text(
                                            current.element.symbol,
                                            style = MaterialTheme.typography.displaySmall.copy(
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace,
                                            ),
                                            color = Color.White,
                                        )
                                    }
                                }
                                Text(
                                    text = "¿A qué elemento corresponde este símbolo?",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = VexoraTextPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                current.options.forEach { option ->
                                    val isAnswered = qSelected != null
                                    val isCorrect = option == current.element.name
                                    val isPicked = option == qSelected
                                    val bg = when {
                                        !isAnswered -> VexoraVoid
                                        isCorrect -> VexoraEmerald.copy(alpha = 0.28f)
                                        isPicked -> VexoraRose.copy(alpha = 0.28f)
                                        else -> VexoraVoid
                                    }
                                    val border = when {
                                        !isAnswered -> VexoraBorder
                                        isCorrect -> VexoraEmerald
                                        isPicked -> VexoraRose
                                        else -> VexoraBorder
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        border = BorderStroke(1.2.dp, border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable(enabled = !isAnswered) {
                                                qSelected = option
                                                if (option == current.element.name) {
                                                    qScore++
                                                    speaker.speak("pq_ok_${current.element.symbol}", "Correcto, es ${current.element.name}.")
                                                } else {
                                                    speaker.speak("pq_err_${current.element.symbol}", "No, es ${current.element.name}.")
                                                }
                                            },
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = VexoraTextPrimary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
                                        )
                                    }
                                }
                                if (qSelected != null) {
                                    Text(
                                        text = current.element.funFact,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VexoraTextSecondary,
                                        textAlign = TextAlign.Center,
                                    )
                                    NeonGameButton(
                                        text = if (qIndex == quizQuestions.lastIndex) "Ver Resultado" else "Siguiente",
                                        startColor = VexoraViolet,
                                        endColor = VexoraCyan,
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = {
                                            if (qIndex == quizQuestions.lastIndex) {
                                                qFinished = true
                                                val isBest = VexoraStudyToolsManager.recordPeriodicScore(context, qScore)
                                                if (qScore >= 3) {
                                                    val xp = qScore * 8
                                                    val coins = qScore * 4
                                                    val suffix = if (isBest) " ¡Nuevo récord!" else ""
                                                    onEarnReward(xp, coins, "¡Quiz Tabla Periódica: $qScore/6!$suffix +$xp XP")
                                                }
                                            } else {
                                                qIndex++
                                                qSelected = null
                                            }
                                        },
                                    )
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
