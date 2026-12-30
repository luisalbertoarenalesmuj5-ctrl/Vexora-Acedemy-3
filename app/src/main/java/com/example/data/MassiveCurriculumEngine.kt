package com.example.data

/**
 * Deterministic on-demand curriculum engine delivering 20,000 structured,
 * non-repeating lessons for EACH of the 31 Vexora options (8 academies + 23 tools = 620,000 total).
 *
 * Uses zero upfront RAM and O(1) generation per lesson index (1..20000) so the APK
 * stays compact, startup stays instant, and scrolling remains silky smooth.
 */
data class MassiveLesson(
    val subjectId: String,
    val number: Int, // 1..20000
    val moduleNumber: Int, // 1..25
    val moduleName: String,
    val formatLabel: String,
    val difficulty: String, // Básico, Intermedio, Avanzado, Experto, Maestro
    val title: String,
    val objective: String,
    val explanation: String,
    val example: String,
    val practice: String,
    val selfCheck: String,
    val proTip: String,
    val xpReward: Int,
    val coinsReward: Int,
) {
    val uniqueKey: String get() = "${subjectId}_$number"
}

object MassiveCurriculumEngine {
    const val LESSONS_PER_ACADEMY = 20000
    const val MODULES_PER_ACADEMY = 25
    const val LESSONS_PER_MODULE = LESSONS_PER_ACADEMY / MODULES_PER_ACADEMY // 800
    const val LESSONS_PER_DIFFICULTY = LESSONS_PER_ACADEMY / 5 // 4,000
    const val TOTAL_TRACK_COUNT = 8 + 23 // 31 options total
    const val TOTAL_LESSONS = LESSONS_PER_ACADEMY * TOTAL_TRACK_COUNT // 620,000

    val categories: List<String> = listOf("Todas", "Academias", "Estudio", "Ciencia", "Vida", "Juegos", "Exámenes")

    private val formats = listOf(
        "Concepto Esencial",
        "Análisis Guiado",
        "Ejemplo Práctico",
        "Reto Aplicado",
        "Laboratorio Mental",
        "Caso Real",
        "Estrategia Pro",
        "Repaso Activo",
        "Mini Proyecto",
        "Síntesis Maestra",
    )

    private val difficulties = listOf("Básico", "Intermedio", "Avanzado", "Experto", "Maestro")

    private val focusAngles = listOf(
        "fundamentos claros",
        "aplicación paso a paso",
        "resolución de errores comunes",
        "pensamiento crítico",
        "conexión con otros temas",
        "optimización y eficiencia",
        "interpretación visual",
        "síntesis ejecutiva",
        "transferencia a problemas reales",
        "dominio mediante repetición",
        "comparación de enfoques",
        "estrategia de examen",
        "construcción desde cero",
        "validación de resultados",
        "comunicación técnica",
        "precisión y detalle",
        "creatividad aplicada",
        "descomposición en subproblemas",
        "patrones y generalización",
        "dominio profesional",
    )

    private val modulesBySubject: Map<String, List<String>> = mapOf(
        "programacion" to listOf(
            "Lógica y Algoritmos", "Variables y Tipos de Datos", "Condicionales y Flujo", "Bucles e Iteración",
            "Funciones y Modularidad", "Listas y Arreglos", "Mapas y Diccionarios", "Cadenas y Expresiones",
            "Recursión y Backtracking", "Ordenamiento y Búsqueda", "Estructuras de Datos Lineales", "Árboles y Grafos",
            "Programación Orientada a Objetos", "Interfaces y Polimorfismo", "Manejo de Errores", "Programación Funcional",
            "Bases de Datos y SQL", "APIs y Redes HTTP", "HTML, CSS y Layouts", "JavaScript Interactivo",
            "Kotlin y Android UI", "Pruebas Automatizadas", "Arquitectura Limpia", "Seguridad de Software",
            "Optimización y Proyectos Finales",
        ),
        "matematicas" to listOf(
            "Aritmética Fundamental", "Fracciones y Decimales", "Razones y Proporciones", "Porcentajes Aplicados",
            "Potencias y Raíces", "Álgebra Básica", "Ecuaciones Lineales", "Sistemas de Ecuaciones",
            "Polinomios y Factorización", "Ecuaciones Cuadráticas", "Funciones y Gráficas", "Geometría Plana",
            "Triángulos y Pitágoras", "Círculos y Áreas", "Geometría Analítica", "Trigonometría",
            "Logaritmos y Exponenciales", "Sucesiones y Series", "Probabilidad", "Estadística Descriptiva",
            "Combinatoria", "Límites y Continuidad", "Derivadas", "Integrales",
            "Modelado Matemático Real",
        ),
        "lenguaje" to listOf(
            "Ortografía Esencial", "Acentuación y Tildes", "Puntuación Profesional", "Categorías Gramaticales",
            "Sujeto y Predicado", "Verbos y Tiempos Verbales", "Sinónimos y Antónimos", "Comprensión Lectora",
            "Idea Principal y Secundarias", "Inferencia y Contexto", "Cohesión y Coherencia", "Conectores Lógicos",
            "Redacción de Párrafos", "Ensayo Argumentativo", "Crónica y Narrativa", "Resumen y Síntesis",
            "Oratoria y Dicción", "Análisis Literario", "Figuras Retóricas", "Comunicación Digital",
            "Ética y Fuentes Confiables", "Redacción Académica", "Informes Profesionales", "Debate y Persuasión",
            "Escritura Creativa Avanzada",
        ),
        "ciencias" to listOf(
            "Método Científico", "La Célula y Organelos", "Genética y ADN", "Ecosistemas y Biomas",
            "Cuerpo Humano y Sistemas", "Nutrición y Salud", "Evolución y Biodiversidad", "Botánica y Fotosíntesis",
            "Microbiología", "Átomos y Partículas", "Tabla Periódica", "Enlaces Químicos",
            "Reacciones y Balanceo", "Ácidos y Bases", "Estados de la Materia", "Cinemática y Movimiento",
            "Leyes de Newton", "Energía y Trabajo", "Electricidad y Magnetismo", "Ondas, Luz y Sonido",
            "Termodinámica", "Astronomía y Sistema Solar", "Geología y Clima", "Energías Renovables",
            "Biotecnología y Futuro",
        ),
        "sociales" to listOf(
            "Geografía Física", "Continentes y Mapas", "Climas y Regiones", "Civilizaciones Antiguas",
            "Grecia y Roma", "Edad Media", "Renacimiento e Imprenta", "Era de Exploración",
            "Revoluciones Históricas", "Independencias de América", "Historia de Centroamérica", "Siglo XX y Paz",
            "Democracia y Ciudadanía", "Derechos Humanos", "Constitución y Leyes", "Economía y Comercio",
            "Cultura e Identidad", "Sociología Básica", "Medio Ambiente y Sociedad", "Urbanismo y Desarrollo",
            "Geopolítica Global", "Organismos Internacionales", "Ética Pública", "Investigación Histórica",
            "Pensamiento Cívico Global",
        ),
        "ingles" to listOf(
            "Greetings & Introductions", "Alphabet & Pronunciation", "Numbers, Dates & Time", "Verb To Be",
            "Present Simple", "Present Continuous", "Past Simple", "Future Forms",
            "Modal Verbs", "Questions & Wh- Words", "Pronouns & Possessives", "Adjectives & Comparatives",
            "Prepositions of Time & Place", "Daily Routines Vocabulary", "Food, Travel & City", "Work & Technology English",
            "Phrasal Verbs", "Idioms & Expressions", "Reading Comprehension", "Listening Strategies",
            "Writing Emails & Essays", "Speaking Fluency", "Conditionals (0-3)", "Present Perfect",
            "Professional & Interview English",
        ),
        "tecnologia" to listOf(
            "Hardware y Arquitectura PC", "Sistemas Operativos", "Redes y Dirección IP", "Internet y DNS",
            "Ciberseguridad Esencial", "Contraseñas y 2FA", "Computación en la Nube", "Almacenamiento y Backups",
            "Inteligencia Artificial", "Prompts y Productividad", "Diseño UX/UI", "Accesibilidad Digital",
            "Electrónica Básica", "Sensores e IoT", "Robótica Educativa", "Impresión 3D",
            "Multimedia y Audio", "Video y Edición Digital", "Automatización sin Código", "Hojas de Cálculo Pro",
            "Presentaciones de Impacto", "Gestión de Proyectos", "Ética Tecnológica", "Carrera en Tech",
            "Innovación y Emprendimiento",
        ),
        "finanzas" to listOf(
            "Educación Financiera Base", "Ingresos y Gastos", "Presupuesto Mensual", "Regla 50/30/20",
            "Fondo de Emergencia", "Ahorro Automático", "Interés Simple", "Interés Compuesto",
            "Inflación y Poder Adquisitivo", "Bancos y Cuentas", "Tarjetas de Débito y Crédito", "Deuda Buena vs Mala",
            "Historial Crediticio", "Inversión para Principiantes", "Riesgo y Diversificación", "Acciones y ETFs",
            "Bonos y Renta Fija", "Impuestos Básicos", "Emprendimiento y Costos", "Precios y Margen de Ganancia",
            "Flujo de Caja", "Metas Financieras SMART", "Seguros y Protección", "Consumo Inteligente",
            "Libertad Financiera",
        ),
    )

    private val subjectNames: Map<String, String> = mapOf(
        "programacion" to "Programación",
        "matematicas" to "Matemáticas",
        "lenguaje" to "Lenguaje",
        "ciencias" to "Ciencias",
        "sociales" to "Sociales",
        "ingles" to "Inglés",
        "tecnologia" to "Tecnología",
        "finanzas" to "Finanzas",
    )

    private val academyTracks: List<CurriculumTrack> by lazy {
        AcademyContent.subjects.map { sub ->
            CurriculumTrack(
                id = sub.id,
                name = sub.name,
                category = "Academias",
                color = sub.color,
                accentColor = sub.accentColor,
                fallbackSubjectId = sub.id,
                modules = modulesBySubject[sub.id] ?: modulesBySubject["programacion"]!!,
                explanationIntro = "Domina ${sub.name}",
                examplePrefix = "Ejemplo guía",
            )
        }
    }

    fun allTracks(): List<CurriculumTrack> = academyTracks + MassiveToolTracks.toolTracks

    fun allTrackIds(): List<String> = modulesBySubject.keys.toList() + MassiveToolTracks.toolTracks.map { it.id }

    fun tracksForCategory(category: String): List<CurriculumTrack> =
        if (category == "Todas") allTracks() else allTracks().filter { it.category == category }

    fun trackById(id: String): CurriculumTrack =
        allTracks().firstOrNull { it.id == id } ?: academyTracks.first()

    fun modulesFor(subjectId: String): List<String> =
        modulesBySubject[subjectId] ?: MassiveToolTracks.byId[subjectId]?.modules ?: modulesBySubject["programacion"]!!

    fun difficultyFor(lessonNumber: Int): String {
        val safe = lessonNumber.coerceIn(1, LESSONS_PER_ACADEMY)
        val idx = ((safe - 1) / LESSONS_PER_DIFFICULTY).coerceIn(0, difficulties.lastIndex)
        return difficulties[idx]
    }

    fun lessonAt(subjectId: String, lessonNumber: Int): MassiveLesson {
        val isAcademy = subjectId in modulesBySubject
        val toolTrack = if (!isAcademy) MassiveToolTracks.byId[subjectId] else null
        val safeSid = when {
            isAcademy -> subjectId
            toolTrack != null -> toolTrack.id
            else -> "programacion"
        }
        val n = lessonNumber.coerceIn(1, LESSONS_PER_ACADEMY)
        val zero = n - 1
        val modules = modulesFor(safeSid)
        val moduleIdx = (zero / LESSONS_PER_MODULE).coerceIn(0, modules.lastIndex)
        val moduleName = modules[moduleIdx]
        val withinModule = zero % LESSONS_PER_MODULE // 0..799
        val perTier = formats.size * focusAngles.size // 200
        val tier = withinModule / perTier // 0, 1, 2, 3
        val tierIdx = withinModule % perTier // 0..199
        val formatIdx = tierIdx % formats.size // 0..9
        val angleIdx = (tierIdx / formats.size) % focusAngles.size // 0..19
        val formatLabel = when (tier) {
            3 -> "${formats[formatIdx]} Leyenda"
            2 -> "${formats[formatIdx]} Élite"
            1 -> "${formats[formatIdx]} Pro"
            else -> formats[formatIdx]
        }
        val angle = when (tier) {
            3 -> "${focusAngles[angleIdx]} (Leyenda Vexora)"
            2 -> "${focusAngles[angleIdx]} (Élite Profesional)"
            1 -> "${focusAngles[angleIdx]} (Maestría Aplicada)"
            else -> focusAngles[angleIdx]
        }
        val difficulty = difficultyFor(n)

        val title = "$moduleName — $formatLabel #$n"
        val objective = "Dominar $moduleName con enfoque en $angle (nivel $difficulty)."
        val explanation = buildExplanation(safeSid, moduleName, angle, formatLabel, difficulty, n)
        val example = buildExample(safeSid, moduleName, n)
        val practice = buildPractice(safeSid, moduleName, angle, n)
        val selfCheck = "¿Puedes explicar con tus propias palabras la idea central de \"$moduleName\" enfocada en $angle y dar un ejemplo propio?"
        val proTip = "Consejo $difficulty: repasa esta lección #$n junto con tus Flashcards y guarda una nota corta de 2 líneas para reforzar la memoria a largo plazo."

        val xp = when (difficulty) {
            "Maestro" -> 25
            "Experto" -> 22
            "Avanzado" -> 18
            "Intermedio" -> 15
            else -> 12
        }
        val coins = (xp / 2).coerceAtLeast(6)

        return MassiveLesson(
            subjectId = safeSid,
            number = n,
            moduleNumber = moduleIdx + 1,
            moduleName = moduleName,
            formatLabel = formatLabel,
            difficulty = difficulty,
            title = title,
            objective = objective,
            explanation = explanation,
            example = example,
            practice = practice,
            selfCheck = selfCheck,
            proTip = proTip,
            xpReward = xp,
            coinsReward = coins,
        )
    }

    private fun buildExplanation(
        subjectId: String,
        moduleName: String,
        angle: String,
        formatLabel: String,
        difficulty: String,
        n: Int,
    ): String = when (subjectId) {
        "programacion" -> "En esta lección #$n ($formatLabel) de $moduleName, practicamos $angle. Escribir software profesional implica diseñar lógica clara, validar entradas y probar casos borde antes de optimizar. Al nivel $difficulty, tu meta es entender el porqué de cada instrucción y no solo copiar código."
        "matematicas" -> "Esta lección #$n ($formatLabel) desarrolla $moduleName mediante $angle. Cada problema matemático se vuelve manejable cuando identificas datos, incógnitas y la propiedad exacta que los conecta. Trabajarás con rigor acorde al nivel $difficulty."
        "lenguaje" -> "En la lección #$n ($formatLabel) de $moduleName fortalecerás $angle. Comunicar ideas con claridad multiplica tu impacto en ensayos, exámenes y presentaciones. Enfócate en estructura, vocabulario preciso y revisión final."
        "ciencias" -> "La lección #$n ($formatLabel) explora $moduleName desde $angle. La ciencia avanza formulando hipótesis, midiendo evidencias y conectando fenómenos naturales con tu entorno cotidiano en nivel $difficulty."
        "sociales" -> "En la lección #$n ($formatLabel) de $moduleName analizamos $angle. Comprender procesos históricos, geográficos y ciudadanos te ayuda a interpretar el presente y tomar decisiones informadas."
        "ingles" -> "In lesson #$n ($formatLabel) about $moduleName, we focus on $angle (level $difficulty). Practice reading aloud with your Virtual Maestro to build natural rhythm, accurate pronunciation, and active vocabulary."
        "tecnologia" -> "En la lección #$n ($formatLabel) sobre $moduleName estudiarás $angle. La tecnología moderna evoluciona rápido, por eso dominar principios sólidos te permite adaptarte a cualquier herramienta nueva."
        "finanzas" -> "En la lección #$n ($formatLabel) de $moduleName aplicarás $angle. Las decisiones financieras inteligentes nacen de medir hábitos, proyectar escenarios y proteger tu estabilidad a corto y largo plazo."
        else -> {
            val track = MassiveToolTracks.byId[subjectId]
            val intro = track?.explanationIntro ?: "Entrena esta habilidad clave"
            val name = track?.name ?: "Vexora Ultra Pro"
            "$intro en la lección #$n ($formatLabel) de $name. Hoy trabajamos '$moduleName' con enfoque en $angle (nivel $difficulty). Dedica 3 minutos concentrados y aplica el paso práctico para convertir la teoría en dominio real."
        }
    }

    private fun buildExample(subjectId: String, moduleName: String, n: Int): String {
        val a = (n % 17) + 3
        val b = ((n * 3) % 13) + 2
        return when (subjectId) {
            "programacion" -> "Ejemplo guía #$n ($moduleName):\nval datos = listOf($a, $b, ${a + b})\nval total = datos.filter { it >= $b }.sum()\n// Resultado esperado: verifica paso a paso cada transformación."
            "matematicas" -> "Ejemplo guía #$n ($moduleName):\nPlantea la relación entre $a y $b: si una cantidad crece $b veces desde $a, evalúa $a × $b = ${a * b} y comprueba la inversa (${a * b} ÷ $b = $a)."
            "ingles" -> "Example #$n ($moduleName):\n\"I practice $moduleName for $a minutes every day to improve step by step.\"\nTraducción: Practico $moduleName durante $a minutos cada día para mejorar paso a paso."
            "finanzas" -> "Ejemplo guía #$n ($moduleName):\nSi ahorras Q${a * 10} por semana durante $b semanas, acumularás Q${a * b * 10} antes de sumar cualquier interés adicional."
            "ciencias" -> "Caso guía #$n ($moduleName):\nObserva $a muestras bajo $b condiciones distintas. Registra cambios, identifica la variable independiente y explica la causa más probable."
            "sociales" -> "Caso guía #$n ($moduleName):\nAnaliza cómo el factor #$a en $moduleName influyó en $b comunidades distintas: compara causas, consecuencias y aprendizajes vigentes."
            "tecnologia" -> "Caso guía #$n ($moduleName):\nEvalúa una solución con $a usuarios y $b capas de seguridad. Identifica el cuello de botella principal y una mejora práctica."
            "lenguaje" -> "Ejemplo guía #$n ($moduleName):\nRedacta $b oraciones claras conectando $a ideas clave sobre $moduleName. Usa un conector lógico (por lo tanto, sin embargo, además) para mejorar la fluidez."
            else -> {
                val track = MassiveToolTracks.byId[subjectId]
                val prefix = track?.examplePrefix ?: "Aplicación modelo"
                if (subjectId == "ingles_voz") {
                    "$prefix #$n ($moduleName):\n\"I practice $moduleName for $a minutes to achieve level $b.\"\nRepite en voz alta $b veces con ritmo claro y natural."
                } else {
                    "$prefix #$n ($moduleName):\nCompleta $b repeticiones enfocadas de '$moduleName' durante $a minutos. Mide tu resultado inicial, corrige 1 detalle clave y registra tu avance."
                }
            }
        }
    }

    private fun buildPractice(subjectId: String, moduleName: String, angle: String, n: Int): String {
        return "Ejercicio práctico #$n:\n1) Identifica el concepto central de $moduleName.\n2) Aplica $angle en un caso real propio de 3 pasos.\n3) Verifica tu respuesta y resume el aprendizaje clave en una frase para tu cuaderno de Notas."
    }

    fun pageSlice(
        subjectId: String,
        moduleFilter: Int?, // 1..25 or null for all
        difficultyFilter: String?, // null = all
        page: Int,
        pageSize: Int = 25,
    ): Pair<List<MassiveLesson>, Int> {
        val indices: IntRange = when {
            moduleFilter != null -> {
                val start = ((moduleFilter - 1) * LESSONS_PER_MODULE + 1).coerceIn(1, LESSONS_PER_ACADEMY)
                val end = (start + LESSONS_PER_MODULE - 1).coerceAtMost(LESSONS_PER_ACADEMY)
                start..end
            }
            difficultyFilter != null -> {
                val dIdx = difficulties.indexOf(difficultyFilter).coerceAtLeast(0)
                val start = dIdx * LESSONS_PER_DIFFICULTY + 1
                val end = (start + LESSONS_PER_DIFFICULTY - 1).coerceAtMost(LESSONS_PER_ACADEMY)
                start..end
            }
            else -> 1..LESSONS_PER_ACADEMY
        }
        val total = indices.count()
        val totalPages = ((total + pageSize - 1) / pageSize).coerceAtLeast(1)
        val safePage = page.coerceIn(0, totalPages - 1)
        val startNum = indices.first + safePage * pageSize
        val endNum = (startNum + pageSize - 1).coerceAtMost(indices.last)
        val list = if (startNum <= endNum) {
            (startNum..endNum).map { num -> lessonAt(subjectId, num) }
        } else {
            emptyList()
        }
        return list to totalPages
    }
}
