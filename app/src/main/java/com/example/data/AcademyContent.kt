package com.example.data

import com.example.model.AcademySubject
import com.example.model.AchievementItem
import com.example.model.CodeChallenge
import com.example.model.InteractiveQuestion
import com.example.model.LessonContent
import com.example.model.LevelCalculator
import com.example.model.MissionItem
import com.example.model.MissionPeriod
import com.example.model.QuestionType
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.WorldZone
import com.example.ui.theme.SubjectCode
import com.example.ui.theme.SubjectEnglish
import com.example.ui.theme.SubjectLang
import com.example.ui.theme.SubjectMath
import com.example.ui.theme.SubjectScience
import com.example.ui.theme.SubjectSocial
import com.example.ui.theme.SubjectTech
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraOrange
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraViolet

object AcademyContent {
    val subjects: List<AcademySubject> = listOf(
        AcademySubject(
            id = "programacion",
            name = "Programación",
            shortName = "Código",
            description = "Domina HTML, CSS, JavaScript, Python, Java, C++, videojuegos, IA y bases de datos.",
            color = SubjectCode,
            accentColor = VexoraCyan,
            iconKey = "code",
            topics = listOf("HTML", "CSS", "JavaScript", "Python", "Java", "C++", "Apps", "Videojuegos", "IA", "Bases de Datos", "Web"),
            worldZoneName = "Ciudad de Programación",
            worldNpcName = "Byte, Arquitecto de Código",
            unlockLevel = 1,
        ),
        AcademySubject(
            id = "matematicas",
            name = "Matemáticas",
            shortName = "Mates",
            description = "Desde operaciones básicas hasta álgebra, geometría, estadística y trigonometría.",
            color = SubjectMath,
            accentColor = VexoraEmerald,
            iconKey = "math",
            topics = listOf("Sumas", "Restas", "Multiplicación", "División", "Fracciones", "Porcentajes", "Álgebra", "Ecuaciones", "Geometría", "Estadística", "Trigonometría"),
            worldZoneName = "Reino de Matemáticas",
            worldNpcName = "Sigma, Guardiana Numérica",
            unlockLevel = 1,
        ),
        AcademySubject(
            id = "comunicacion",
            name = "Comunicación y Lenguaje",
            shortName = "Lenguaje",
            description = "Ortografía, gramática, comprensión lectora, redacción, literatura y escritura creativa.",
            color = SubjectLang,
            accentColor = VexoraGold,
            iconKey = "book",
            topics = listOf("Ortografía", "Gramática", "Comprensión lectora", "Redacción", "Literatura", "Sinónimos y antónimos", "Acentuación", "Lectura rápida", "Escritura creativa"),
            worldZoneName = "Biblioteca de Comunicación",
            worldNpcName = "Lira, Maestra de Letras",
            unlockLevel = 1,
        ),
        AcademySubject(
            id = "ciencias_naturales",
            name = "Ciencias Naturales",
            shortName = "Ciencias",
            description = "Cuerpo humano, ecosistemas, biología, física, química y el sistema solar.",
            color = SubjectScience,
            accentColor = VexoraCyan,
            iconKey = "science",
            topics = listOf("Cuerpo humano", "Animales", "Plantas", "Ecosistemas", "Biología", "Física", "Química", "Medio ambiente", "Sistema solar"),
            worldZoneName = "Laboratorio de Ciencias",
            worldNpcName = "Dr. Nova, Bio-Explorador",
            unlockLevel = 2,
        ),
        AcademySubject(
            id = "ciencias_sociales",
            name = "Ciencias Sociales",
            shortName = "Sociales",
            description = "Historia universal, historia de Guatemala, geografía, continentes, culturas y civilizaciones.",
            color = SubjectSocial,
            accentColor = VexoraPurple,
            iconKey = "globe",
            topics = listOf("Historia universal", "Historia de Guatemala", "Geografía", "Continentes", "Países", "Culturas", "Civilizaciones", "Mapas interactivos"),
            worldZoneName = "Mundo de Historia",
            worldNpcName = "Crono, Cronista Maya",
            unlockLevel = 2,
        ),
        AcademySubject(
            id = "ingles",
            name = "Inglés",
            shortName = "Inglés",
            description = "Vocabulario, gramática, pronunciación, traducciones, conversaciones y escritura.",
            color = SubjectEnglish,
            accentColor = VexoraCyan,
            iconKey = "english",
            topics = listOf("Vocabulario", "Gramática", "Pronunciación", "Traducciones", "Conversaciones", "Comprensión auditiva", "Escritura"),
            worldZoneName = "Ciudad del Inglés",
            worldNpcName = "Alex, Guía Global",
            unlockLevel = 3,
        ),
        AcademySubject(
            id = "tecnologia",
            name = "Tecnología",
            shortName = "Tech",
            description = "Computadoras, hardware, software, redes, internet, ciberseguridad e inteligencia artificial.",
            color = SubjectTech,
            accentColor = VexoraElectricBlue,
            iconKey = "tech",
            topics = listOf("Computadoras", "Hardware", "Software", "Redes", "Internet", "Ciberseguridad", "Inteligencia artificial"),
            worldZoneName = "Centro Tecnológico",
            worldNpcName = "Vex, Ingeniero Cyber",
            unlockLevel = 3,
        ),
    )

    val lessons: List<LessonContent> = listOf(
        // Programación
        LessonContent("prog_1", "programacion", "Tu Primer Código en HTML y CSS", "HTML", "Crea la estructura y el estilo de tu primera página web moderna.", "HTML define la estructura de un sitio mediante etiquetas como <h1>, <p> y <button>. CSS le da vida con colores, tipografía y diseño responsive.", listOf("<h1> define títulos principales", "CSS controla colores, bordes y sombras", "Siempre cierra las etiquetas abiertas"), "Básico", 120, 80),
        LessonContent("prog_2", "programacion", "Variables y Lógica en JavaScript", "JavaScript", "Aprende const, let, condicionales y funciones interactivas.", "JavaScript hace que una web responda al usuario. Usa 'const' para valores fijos, 'let' para valores que cambian y 'if/else' para tomar decisiones.", listOf("const es inmutable, let puede cambiar", "Las funciones reutilizan código", "console.log() ayuda a depurar"), "Básico", 140, 90),
        LessonContent("prog_3", "programacion", "Fundamentos de Python", "Python", "Descubre por qué Python es el lenguaje rey de la IA y la ciencia de datos.", "Python destaca por su sintaxis limpia usando indentación. Con print(), listas, diccionarios y def puedes crear programas poderosos en pocas líneas.", listOf("print() muestra resultados en pantalla", "La indentación define bloques de código", "Ideal para automatización e IA"), "Intermedio", 180, 120, isPythonLesson = true),
        LessonContent("prog_4", "programacion", "Java, C++ y Bases de Datos SQL", "Bases de Datos", "Comprende programación orientada a objetos y consultas relacionales.", "Java y C++ impulsan videojuegos y sistemas de alto rendimiento. SQL permite guardar y consultar millones de registros con SELECT, INSERT y WHERE.", listOf("Las clases agrupan atributos y métodos", "C++ gestiona memoria para máxima velocidad", "SELECT * FROM estudiantes WHERE nivel > 5"), "Avanzado", 220, 160),
        // Matemáticas
        LessonContent("math_1", "matematicas", "Operaciones, Fracciones y Porcentajes", "Porcentajes", "Domina el cálculo mental rápido para resolver problemas diarios.", "Una fracción representa partes de un todo. Para hallar un porcentaje, multiplica por el número dividido entre 100. Ejemplo: 25% de 200 = 200 × 0.25 = 50.", listOf("1/2 = 0.5 = 50%", "Para sumar fracciones iguales, suma numeradores", "10% se calcula dividiendo entre 10"), "Básico", 120, 80),
        LessonContent("math_2", "matematicas", "Álgebra y Ecuaciones Lineales", "Álgebra", "Despeja incógnitas x paso a paso como un maestro.", "En una ecuación, lo que haces a un lado debes hacerlo al otro. En 2x + 4 = 12, resta 4 (2x = 8) y divide entre 2 (x = 4).", listOf("Mantén la balanza equilibrada", "Invierte operaciones: +↔- y ×↔÷", "Comprueba sustituyendo tu respuesta"), "Intermedio", 160, 110),
        LessonContent("math_3", "matematicas", "Geometría, Estadística y Trigonometría", "Trigonometría", "Áreas, promedios y relaciones de triángulos rectángulos.", "En un triángulo rectángulo, sen(θ) = opuesto/hipotenusa y cos(θ) = adyacente/hipotenusa. El teorema de Pitágoras establece a² + b² = c².", listOf("Área del círculo = πr²", "Promedio = suma total ÷ cantidad", "Pitágoras: a² + b² = c²"), "Avanzado", 210, 150),
        // Comunicación y Lenguaje
        LessonContent("lang_1", "comunicacion", "Acentuación: Agudas, Graves y Esdrújulas", "Acentuación", "Las reglas de oro para no fallar nunca una tilde.", "Las palabras agudas llevan tilde si terminan en n, s o vocal. Las graves si NO terminan en n, s o vocal. ¡Todas las esdrújulas llevan tilde!", listOf("Agudas: café, canción", "Graves: árbol, lápiz", "Esdrújulas: música, rápido"), "Básico", 110, 75),
        LessonContent("lang_2", "comunicacion", "Gramática, Sinónimos y Comprensión", "Gramática", "Mejora tu redacción con vocabulario preciso y conectores.", "Identificar la idea principal de un texto y usar sinónimos evita repeticiones y hace tu escritura clara, convincente y profesional.", listOf("Sinónimos tienen significado similar", "Antónimos tienen significado opuesto", "Usa conectores: sin embargo, además, por lo tanto"), "Intermedio", 150, 100),
        // Ciencias Naturales
        LessonContent("sci_1", "ciencias_naturales", "Cuerpo Humano y Biología Celular", "Cuerpo humano", "Explora los sistemas que te mantienen con energía cada día.", "La célula es la unidad básica de la vida. Los órganos trabajan en sistemas: circulatorio, respiratorio, nervioso, digestivo y muscular.", listOf("Las mitocondrias producen energía ATP", "El corazón bombea sangre con oxígeno", "El ADN guarda nuestra información genética"), "Básico", 130, 85),
        LessonContent("sci_2", "ciencias_naturales", "Física, Química y Sistema Solar", "Sistema solar", "Desde el átomo hasta los planetas que orbitan nuestro Sol.", "La fuerza se calcula con F = m·a (Segunda Ley de Newton). El agua es H₂O, y la Tierra es el tercer planeta del sistema solar.", listOf("Mercurio, Venus, Tierra y Marte son rocosos", "F = masa × aceleración", "La tabla periódica organiza todos los elementos"), "Intermedio", 170, 115),
        // Ciencias Sociales
        LessonContent("soc_1", "ciencias_sociales", "Historia de Guatemala y Civilización Maya", "Historia de Guatemala", "Descubre los aportes científicos, astronómicos y culturales mayas.", "Guatemala es corazón del mundo maya. Tikal fue una gran metrópoli, los mayas crearon el concepto del cero y calendarios precisos. La independencia se proclamó el 15 de septiembre de 1821.", listOf("Los mayas inventaron el número cero", "El Popol Vuh es patrimonio literario universal", "Independencia: 15 de septiembre de 1821"), "Básico", 140, 95),
        LessonContent("soc_2", "ciencias_sociales", "Geografía, Continentes y Culturas", "Geografía", "Recorre los 6 continentes y aprende cómo interactúan las civilizaciones.", "Nuestro planeta alberga una enorme diversidad cultural. Conocer mapas, capitales, ríos y relieves ayuda a comprender el mundo actual.", listOf("América, Europa, Asia, África, Oceanía y Antártida", "El océano Pacífico es el más extenso", "El respeto cultural fortalece la sociedad"), "Intermedio", 160, 105),
        // Inglés
        LessonContent("eng_1", "ingles", "Essential Vocabulary & Greetings", "Vocabulario", "Domina frases clave para conversaciones cotidianas en inglés.", "Usa 'Hello, how are you?' para saludar, 'I am learning coding' para presentarte, y practica pronunciar en voz alta cada día.", listOf("Knowledge = Conocimiento", "Challenge = Desafío", "Keep going! = ¡Sigue adelante!"), "Básico", 120, 80),
        LessonContent("eng_2", "ingles", "Present Simple & Future (Will / Going to)", "Gramática", "Construye oraciones correctas en presente y futuro.", "En presente simple, agrega '-s' para he/she/it ('She studies math'). Para planes futuros usa 'I am going to build an app'.", listOf("He/She/It lleva -s en afirmativo", "Do/Does se usan para preguntas", "Will expresa decisiones rápidas o predicciones"), "Intermedio", 160, 110),
        // Tecnología
        LessonContent("tech_1", "tecnologia", "Hardware, Software y Redes", "Hardware", "Entiende cómo funcionan por dentro las computadoras e Internet.", "El hardware son los componentes físicos (CPU, RAM, SSD). El software son las instrucciones y aplicaciones. Las redes conectan dispositivos mediante protocolos como TCP/IP y HTTPS.", listOf("CPU procesa, RAM recuerda temporalmente", "SSD almacena datos con rapidez", "HTTPS cifra tu conexión en la web"), "Básico", 130, 85),
        LessonContent("tech_2", "tecnologia", "Ciberseguridad e Inteligencia Artificial", "Ciberseguridad", "Protege tus cuentas y aprende cómo piensan los modelos de IA.", "Usa contraseñas únicas y autenticación en dos pasos (2FA). Nunca compartas tus claves ni datos personales en enlaces sospechosos (phishing).", listOf("Activa siempre 2FA en tus cuentas", "Desconfía de correos urgentes (phishing)", "La IA aprende patrones a partir de datos"), "Avanzado", 190, 130),
    )

    val questions: List<InteractiveQuestion> = listOf(
        // Programación
        InteractiveQuestion("q_prog_1", "programacion", "¿Qué etiqueta HTML crea el título principal más grande?", QuestionType.MULTIPLE_CHOICE, listOf("<p>", "<h1>", "<div>", "<title>"), 1, explanation = "<h1> representa el encabezado de nivel 1, el más importante y grande por defecto en HTML.", hint = "Significa Heading 1."),
        InteractiveQuestion("q_prog_2", "programacion", "En Python, la indentación (espacios al inicio) define bloques de código.", QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0, explanation = "A diferencia de Java o C++ que usan llaves {}, Python usa indentación obligatoria para delimitar bloques.", hint = "¿Python usa llaves o espacios?"),
        InteractiveQuestion("q_prog_3", "programacion", "Escribe la palabra clave de Python usada para definir una función:", QuestionType.WRITTEN, correctText = "def", explanation = "En Python usamos 'def nombre_funcion():' para crear funciones reutilizables.", hint = "Son las primeras 3 letras de 'definir'."),
        // Matemáticas
        InteractiveQuestion("q_math_1", "matematicas", "¿Cuál es el valor de x en la ecuación 2x + 6 = 14?", QuestionType.MULTIPLE_CHOICE, listOf("x = 3", "x = 4", "x = 5", "x = 8"), 1, explanation = "Restamos 6 en ambos lados: 2x = 8. Luego dividimos entre 2: x = 4. Comprobación: 2(4)+6 = 14.", hint = "Primero pasa el +6 restando al otro lado."),
        InteractiveQuestion("q_math_2", "matematicas", "¿Cuánto es el 25% de 200?", QuestionType.MULTIPLE_CHOICE, listOf("25", "40", "50", "75"), 2, explanation = "25% equivale a 1/4. Dividir 200 entre 4 nos da 50.", hint = "25% es la cuarta parte del total."),
        InteractiveQuestion("q_math_3", "matematicas", "En un triángulo rectángulo con catetos 3 y 4, la hipotenusa mide 5.", QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0, explanation = "Por Pitágoras: 3² + 4² = 9 + 16 = 25, y la raíz cuadrada de 25 es 5.", hint = "Usa a² + b² = c²."),
        InteractiveQuestion("q_math_4", "matematicas", "Escribe el resultado de 12 × 8:", QuestionType.WRITTEN, correctText = "96", explanation = "12 × 8 = (10 × 8) + (2 × 8) = 80 + 16 = 96.", hint = "10 × 8 = 80, súmale 16."),
        // Comunicación
        InteractiveQuestion("q_lang_1", "comunicacion", "¿Cuál palabra es esdrújula y SIEMPRE lleva tilde?", QuestionType.MULTIPLE_CHOICE, listOf("Canción", "Árbol", "Música", "Reloj"), 2, explanation = "Mú-si-ca tiene la sílaba tónica en la antepenúltima posición, por lo que es esdrújula y siempre se tilda.", hint = "Cuenta las sílabas desde el final: 3ra posición."),
        InteractiveQuestion("q_lang_2", "comunicacion", "Un antónimo de 'valiente' es 'cobarde'.", QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0, explanation = "Los antónimos expresan significados opuestos; valiente y cobarde son opuestos.", hint = "Antónimo = contrario."),
        // Ciencias Naturales
        InteractiveQuestion("q_sci_1", "ciencias_naturales", "¿Cuál es la fórmula química del agua?", QuestionType.MULTIPLE_CHOICE, listOf("CO₂", "H₂O", "O₂", "NaCl"), 1, explanation = "El agua está formada por 2 átomos de hidrógeno (H) y 1 de oxígeno (O): H₂O.", hint = "Dos hidrógenos y un oxígeno."),
        InteractiveQuestion("q_sci_2", "ciencias_naturales", "Las mitocondrias producen la energía celular (ATP).", QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0, explanation = "Las mitocondrias actúan como las centrales energéticas de la célula.", hint = "Son llamadas las 'fábricas de energía'."),
        // Ciencias Sociales
        InteractiveQuestion("q_soc_1", "ciencias_sociales", "¿Qué civilización antigua inventó el concepto matemático del cero?", QuestionType.MULTIPLE_CHOICE, listOf("Griegos", "Romanos", "Mayas", "Vikingos"), 2, explanation = "La civilización maya desarrolló un sistema vigesimal posicional que incluía el cero mucho antes que Europa.", hint = "Es una gran civilización de Mesoamérica y Guatemala."),
        InteractiveQuestion("q_soc_2", "ciencias_sociales", "La independencia de Guatemala se proclamó el 15 de septiembre de 1821.", QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0, explanation = "El 15 de septiembre de 1821 se firmó el Acta de Independencia de Centroamérica en la Ciudad de Guatemala.", hint = "Septiembre de 1821."),
        // Inglés
        InteractiveQuestion("q_eng_1", "ingles", "¿Cómo se dice 'Ella estudia todos los días' en inglés?", QuestionType.MULTIPLE_CHOICE, listOf("She study every day", "She studies every day", "She studying every day", "She is study every day"), 1, explanation = "En presente simple con he/she/it, los verbos terminados en consonante + y cambian a -ies: studies.", hint = "Tercera persona singular en presente simple."),
        InteractiveQuestion("q_eng_2", "ingles", "Escribe la traducción al inglés de 'conocimiento':", QuestionType.WRITTEN, correctText = "knowledge", explanation = "'Knowledge' significa conocimiento y su letra 'k' inicial es silenciosa al pronunciar.", hint = "Empieza con K y termina con -edge."),
        // Tecnología
        InteractiveQuestion("q_tech_1", "tecnologia", "¿Qué componente es la memoria temporal rápida de una computadora?", QuestionType.MULTIPLE_CHOICE, listOf("Disco duro", "RAM", "Monitor", "Fuente de poder"), 1, explanation = "La memoria RAM guarda temporalmente los datos de los programas activos para acceso ultrarrápido.", hint = "Random Access Memory."),
        InteractiveQuestion("q_tech_2", "tecnologia", "Activar la autenticación en dos pasos (2FA) aumenta la ciberseguridad.", QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0, explanation = "Incluso si alguien obtiene tu contraseña, necesitará el segundo factor para entrar.", hint = "Dos capas de protección siempre ayudan."),
    )

    val codeChallenges: List<CodeChallenge> = listOf(
        CodeChallenge(
            id = "code_first",
            title = "Escribe tu primer código",
            language = "Python",
            description = "Imprime un saludo de bienvenida a Vexora Academy usando print().",
            starterCode = "# Escribe tu primer programa\nprint(\"Hola Vexora Academy\")\n",
            requiredTokens = listOf("print("),
            expectedOutputHint = "Debe usar print() con un mensaje de saludo.",
            xpReward = 150,
            coinsReward = 100,
            difficulty = "Básico",
        ),
        CodeChallenge(
            id = "code_webpage",
            title = "Construye una página web",
            language = "HTML",
            description = "Crea una tarjeta web con un título <h1> y un párrafo <p>.",
            starterCode = "<h1>Mi Academia Futurista</h1>\n<p>Aprendiendo HTML en Vexora Academy</p>\n<button>Empezar</button>\n",
            requiredTokens = listOf("<h1>", "</h1>", "<p>"),
            expectedOutputHint = "Incluye al menos <h1>...</h1> y <p>...</p>.",
            xpReward = 200,
            coinsReward = 140,
            difficulty = "Básico",
        ),
        CodeChallenge(
            id = "code_calc",
            title = "Programa una calculadora",
            language = "JavaScript",
            description = "Crea una función sumar(a, b) que devuelva a + b y muestra el resultado.",
            starterCode = "function sumar(a, b) {\n  return a + b;\n}\nconsole.log(sumar(15, 27));\n",
            requiredTokens = listOf("function", "return", "+"),
            expectedOutputHint = "Define function sumar con return a + b.",
            xpReward = 260,
            coinsReward = 180,
            difficulty = "Intermedio",
        ),
        CodeChallenge(
            id = "code_game",
            title = "Crea un pequeño videojuego",
            language = "JavaScript",
            description = "Implementa un sistema de puntos con condición if para subir de nivel.",
            starterCode = "let puntos = 120;\nif (puntos >= 100) {\n  console.log(\"¡Subiste de nivel!\");\n}\n",
            requiredTokens = listOf("let", "if", ">="),
            expectedOutputHint = "Usa una variable puntos y un condicional if.",
            xpReward = 320,
            coinsReward = 220,
            difficulty = "Intermedio",
        ),
        CodeChallenge(
            id = "code_debug",
            title = "Encuentra y corrige errores",
            language = "Python",
            description = "Corrige el error en el condicional para que el mensaje aparezca correctamente.",
            starterCode = "edad = 16\nif edad >= 15:\n    print(\"Acceso concedido\")\n",
            requiredTokens = listOf("if ", ":", "print("),
            expectedOutputHint = "Revisa los dos puntos ':' al final del if y print().",
            xpReward = 280,
            coinsReward = 200,
            difficulty = "Avanzado",
        ),
    )

    val missions: List<MissionItem> = listOf(
        MissionItem("mis_math_2", "Completa 2 lecciones de Matemáticas", "Avanza en el Reino de Matemáticas", MissionPeriod.DIARIA, 2, 200, 500, 10) { it.mathLessonsCompleted.toInt() },
        MissionItem("mis_python_1", "Aprende sobre Python", "Completa la lección de Fundamentos de Python", MissionPeriod.DIARIA, 1, 250, 750, 15) { it.pythonLessonsCompleted.toInt() },
        MissionItem("mis_exam_1", "Haz un examen rápido", "Termina cualquier examen interactivo", MissionPeriod.DIARIA, 1, 180, 500, 10) { it.examsCompleted.toInt() },
        MissionItem("mis_code_2", "Supera 2 retos de código", "Ejecuta desafíos en el Code Lab", MissionPeriod.SEMANAL, 2, 400, 900, 25) { it.codeChallengesCompleted.toInt() },
        MissionItem("mis_lessons_5", "Explorador de Academias", "Completa 5 lecciones en total", MissionPeriod.SEMANAL, 5, 500, 1200, 30) { it.completedLessonIds.size },
        MissionItem("mis_streak_7", "Racha Legendaria", "Alcanza 7 días de estudio", MissionPeriod.ESPECIAL, 7, 800, 2000, 50) { it.streakDays.toInt() },
    )

    val achievements: List<AchievementItem> = listOf(
        AchievementItem("ach_first_lesson", "Primer Paso", "Completa tu primera lección", "star", VexoraCyan, "1 lección") { it.completedLessonIds.isNotEmpty() },
        AchievementItem("ach_coder", "Arquitecto de Código", "Completa 1 reto en el Code Lab", "code", VexoraElectricBlue, "1 reto de código") { it.codeChallengesCompleted >= 1 },
        AchievementItem("ach_exam_master", "Mente Brillante", "Completa 2 exámenes interactivos", "quiz", VexoraGold, "2 exámenes") { it.examsCompleted >= 2 },
        AchievementItem("ach_rich", "Coleccionista Dorado", "Acumula 2,000 monedas virtuales", "coin", VexoraAmber, "2,000 monedas") { it.coins >= 2000 },
        AchievementItem("ach_level_5", "Guerrero Nivel 5", "Alcanza el nivel 5 en Vexora Academy", "trophy", VexoraPurple, "Nivel 5") { LevelCalculator.levelFromXp(it.xp.toInt()) >= 5 },
        AchievementItem("ach_polymath", "Erudito Vexora", "Completa 6 lecciones distintas", "crown", VexoraEmerald, "6 lecciones") { it.completedLessonIds.size >= 6 },
    )

    val shopItems: List<ShopItem> = listOf(
        ShopItem("hero_blue", "Cadete Neon", "Avatar futurista clásico con chaqueta azul", ShopCategory.AVATAR, 0, 0, VexoraCyan, VexoraElectricBlue, "N"),
        ShopItem("cyber_mage", "Maga Cuántica", "Especialista en energía estelar y algoritmos", ShopCategory.AVATAR, 600, 0, VexoraPurple, VexoraViolet, "Q"),
        ShopItem("pixel_knight", "Caballero Pixel", "Protector de los reinos del conocimiento", ShopCategory.AVATAR, 950, 0, VexoraGold, VexoraOrange, "K"),
        ShopItem("astro_scout", "Explorador Estelar", "Viajero del Laboratorio de Ciencias", ShopCategory.AVATAR, 1200, 20, VexoraEmerald, VexoraCyan, "E"),
        ShopItem("frame_default", "Marco Básico", "Borde azul cristalino", ShopCategory.FRAME, 0, 0, VexoraElectricBlue, VexoraCyan, "F"),
        ShopItem("frame_gold", "Aura Dorada", "Marco campeón con brillo solar", ShopCategory.FRAME, 800, 0, VexoraGold, VexoraAmber, "G"),
        ShopItem("frame_galaxy", "Capa Galáctica", "Traje morado luminoso de nivel élite", ShopCategory.FRAME, 1400, 25, VexoraPurple, VexoraRose, "X"),
        ShopItem("pet_none", "Sin mascota", "Espacio libre para tu compañero", ShopCategory.PET, 0, 0, VexoraCyan, VexoraElectricBlue, "-"),
        ShopItem("pet_drone", "Mini Dron Vex", "Robot acompañante flotante", ShopCategory.PET, 700, 0, VexoraCyan, VexoraElectricBlue, "D"),
        ShopItem("pet_phoenix", "Fénix Digital", "Mascota mítica que celebra tus rachas", ShopCategory.PET, 1500, 30, VexoraOrange, VexoraGold, "P"),
        ShopItem("fx_spark", "Chispas Neon", "Efecto luminoso para tu perfil", ShopCategory.EFFECT, 550, 0, VexoraCyan, VexoraPurple, "S"),
        ShopItem("fx_aurora", "Aurora Cósmica", "Resplandor multicolor legendario", ShopCategory.EFFECT, 1100, 15, VexoraEmerald, VexoraPurple, "A"),
    )

    val worldZones: List<WorldZone> = listOf(
        WorldZone("programacion", "Ciudad de Programación", "Torre Binaria", "Byte", "¡Bienvenido, coder! Supera desafíos de Python, HTML y JS aquí.", 1, 0.22f, 0.26f, SubjectCode),
        WorldZone("matematicas", "Reino de Matemáticas", "Ciudadela Sigma", "Sigma", "Desbloquea portales resolviendo álgebra y geometría.", 1, 0.76f, 0.22f, SubjectMath),
        WorldZone("comunicacion", "Biblioteca de Comunicación", "Gran Archivo", "Lira", "Las palabras son poder. Aprende ortografía y lectura rápida.", 1, 0.50f, 0.44f, SubjectLang),
        WorldZone("ciencias_naturales", "Laboratorio de Ciencias", "Domo Bio-Solar", "Dr. Nova", "Experimenta con biología, física, química y planetas.", 2, 0.20f, 0.58f, SubjectScience),
        WorldZone("ciencias_sociales", "Mundo de Historia", "Templo del Tiempo", "Crono", "Viaja desde la civilización maya hasta la historia universal.", 2, 0.80f, 0.58f, SubjectSocial),
        WorldZone("ingles", "Ciudad del Inglés", "Puente Global", "Alex", "Ready? Practice vocabulary, grammar and conversations!", 3, 0.30f, 0.82f, SubjectEnglish),
        WorldZone("tecnologia", "Centro Tecnológico", "Núcleo Cyber", "Vex", "Descubre redes, hardware, ciberseguridad e inteligencia artificial.", 3, 0.72f, 0.82f, SubjectTech),
    )

    fun subjectById(id: String): AcademySubject = subjects.firstOrNull { it.id == id } ?: subjects.first()
    fun lessonsForSubject(id: String): List<LessonContent> = lessons.filter { it.subjectId == id }
    fun questionsForSubject(id: String): List<InteractiveQuestion> =
        if (id == "all") questions else questions.filter { it.subjectId == id }
}
