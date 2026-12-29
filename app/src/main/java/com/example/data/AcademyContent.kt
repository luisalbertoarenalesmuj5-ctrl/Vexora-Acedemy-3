package com.example.data

import com.example.model.AcademySubject
import com.example.model.AchievementItem
import com.example.model.CodeChallenge
import com.example.model.InteractiveQuestion
import com.example.model.LessonContent
import com.example.model.LevelCalculator
import com.example.model.MissionItem
import com.example.model.MissionPeriod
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
import com.example.ui.theme.SubjectFinance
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
        AcademySubject(
            id = "finanzas",
            name = "Finanzas y Emprendimiento",
            shortName = "Finanzas",
            description = "Presupuesto, ahorro, interés compuesto, crédito, inversión básica, marketing y negocios.",
            color = SubjectFinance,
            accentColor = VexoraGold,
            iconKey = "finance",
            topics = listOf("Presupuesto", "Ahorro", "Interés compuesto", "Crédito", "Emprendimiento", "Marketing", "Inversión básica"),
            worldZoneName = "Distrito Financiero",
            worldNpcName = "Aura, Estratega de Negocios",
            unlockLevel = 2,
        ),
    )

    val lessons: List<LessonContent> = listOf(
        // Programación (8)
        LessonContent("prog_1", "programacion", "Tu Primer Código en HTML y CSS", "HTML", "Crea la estructura y el estilo de tu primera página web moderna.", "HTML define la estructura de un sitio mediante etiquetas como <h1>, <p> y <button>. CSS le da vida con colores, tipografía y diseño responsive.", listOf("<h1> define títulos principales", "CSS controla colores, bordes y sombras", "Siempre cierra las etiquetas abiertas"), "Básico", 120, 80),
        LessonContent("prog_2", "programacion", "Variables y Lógica en JavaScript", "JavaScript", "Aprende const, let, condicionales y funciones interactivas.", "JavaScript hace que una web responda al usuario. Usa 'const' para valores fijos, 'let' para valores que cambian y 'if/else' para tomar decisiones.", listOf("const es inmutable, let puede cambiar", "Las funciones reutilizan código", "console.log() ayuda a depurar"), "Básico", 140, 90),
        LessonContent("prog_3", "programacion", "Fundamentos de Python", "Python", "Descubre por qué Python es el lenguaje rey de la IA y la ciencia de datos.", "Python destaca por su sintaxis limpia usando indentación. Con print(), listas, diccionarios y def puedes crear programas poderosos en pocas líneas.", listOf("print() muestra resultados en pantalla", "La indentación define bloques de código", "Ideal para automatización e IA"), "Intermedio", 180, 120, isPythonLesson = true),
        LessonContent("prog_5", "programacion", "Ciclos, Listas y APIs Modernas", "Apps", "Automatiza tareas repetitivas y conecta apps con servidores.", "Los ciclos for/while repiten instrucciones sin copiar código. Las listas agrupan datos indexados desde 0 y las APIs permiten intercambiar información JSON entre apps y la nube.", listOf("Los índices de lista inician en 0", "for automatiza tareas repetitivas", "Las APIs conectan cliente y servidor"), "Intermedio", 190, 130),
        LessonContent("prog_6", "programacion", "Algoritmos y Diagramas de Flujo", "JavaScript", "Piensa como programador dividiendo problemas en pasos claros.", "Un algoritmo es una secuencia ordenada y finita de pasos para resolver un problema. Los diagramas de flujo usan óvalos para inicio/fin, rectángulos para procesos y rombos para decisiones.", listOf("Todo algoritmo tiene entrada, proceso y salida", "Rombo = condición o decisión", "Un buen algoritmo es claro y eficiente"), "Intermedio", 195, 135),
        LessonContent("prog_7", "programacion", "Control de Versiones con Git y GitHub", "Web", "Guarda el historial de tus proyectos y trabaja en equipo sin perder código.", "Git registra cambios mediante commits, permite experimentar en ramas (branches) y subir tu código a GitHub con git push para colaborar de forma segura.", listOf("git commit guarda un punto en el historial", "Las ramas permiten probar sin romper main", "git push sube tus cambios a la nube"), "Intermedio", 205, 145),
        LessonContent("prog_4", "programacion", "Java, C++ y Bases de Datos SQL", "Bases de Datos", "Comprende programación orientada a objetos y consultas relacionales.", "Java y C++ impulsan videojuegos y sistemas de alto rendimiento. SQL permite guardar y consultar millones de registros con SELECT, INSERT y WHERE.", listOf("Las clases agrupan atributos y métodos", "C++ gestiona memoria para máxima velocidad", "SELECT * FROM estudiantes WHERE nivel > 5"), "Avanzado", 220, 160),
        LessonContent("prog_8", "programacion", "Inteligencia Artificial y Prompts Pro", "IA", "Integra modelos inteligentes y aprende a diseñar instrucciones efectivas.", "Un buen prompt especifica rol, contexto, tarea y formato de salida. Los modelos de lenguaje (LLM) predicen secuencias útiles a partir de patrones aprendidos y siempre conviene verificar sus datos.", listOf("Contexto + objetivo + formato = mejor respuesta", "Verifica siempre datos críticos", "La IA potencia tu creatividad al programar"), "Avanzado", 240, 170),
        // Matemáticas (8)
        LessonContent("math_1", "matematicas", "Operaciones, Fracciones y Porcentajes", "Porcentajes", "Domina el cálculo mental rápido para resolver problemas diarios.", "Una fracción representa partes de un todo. Para hallar un porcentaje, multiplica por el número dividido entre 100. Ejemplo: 25% de 200 = 200 × 0.25 = 50.", listOf("1/2 = 0.5 = 50%", "Para sumar fracciones iguales, suma numeradores", "10% se calcula dividiendo entre 10"), "Básico", 120, 80),
        LessonContent("math_4", "matematicas", "Números Enteros y Potencias", "Álgebra", "Domina signos negativos, multiplicación y leyes de exponentes.", "Al sumar enteros con distinto signo se restan sus valores absolutos y queda el signo del mayor. En potencias de igual base: a² · a³ = a⁵. Menos por menos siempre da más.", listOf("(-4) × (-6) = +24", "aᵐ · aⁿ = aᵐ⁺ⁿ", "(-5) + 12 = +7"), "Básico", 135, 90),
        LessonContent("math_6", "matematicas", "Regla de Tres y Proporcionalidad", "Porcentajes", "Resuelve descuentos, recetas y escalas en segundos.", "En una proporción directa, si una magnitud crece la otra también. Si 4 cuadernos cuestan 20, entonces 1 cuesta 5 y 7 cuestan 35 mediante multiplicación cruzada.", listOf("Directa: ambas suben o bajan juntas", "Inversa: una sube y la otra baja", "Multiplica en cruz y divide por el restante"), "Básico", 145, 95),
        LessonContent("math_2", "matematicas", "Álgebra y Ecuaciones Lineales", "Álgebra", "Despeja incógnitas x paso a paso como un maestro.", "En una ecuación, lo que haces a un lado debes hacerlo al otro. En 2x + 4 = 12, resta 4 (2x = 8) y divide entre 2 (x = 4).", listOf("Mantén la balanza equilibrada", "Invierte operaciones: +↔- y ×↔÷", "Comprueba sustituyendo tu respuesta"), "Intermedio", 160, 110),
        LessonContent("math_5", "matematicas", "Probabilidad y Estadística Práctica", "Estadística", "Analiza datos reales con moda, media y probabilidades.", "La probabilidad mide qué tan posible es un evento: casos favorables ÷ casos totales. La moda es el dato que más se repite y la media es el promedio.", listOf("Moneda justa: cara = 50%", "Dado de 6 caras: cada número = 1/6", "La moda es el valor más frecuente"), "Intermedio", 175, 120),
        LessonContent("math_7", "matematicas", "Funciones Lineales y Plano Cartesiano", "Geometría", "Grafica rectas y comprende pendiente e intercepto.", "En y = mx + b, m es la pendiente (inclinación) y b es el punto donde la recta cruza el eje Y. En el plano cartesiano cada punto es un par ordenado (x, y).", listOf("El eje horizontal es X y el vertical es Y", "m > 0 significa recta creciente", "b es el valor de y cuando x = 0"), "Intermedio", 190, 130),
        LessonContent("math_3", "matematicas", "Geometría, Estadística y Trigonometría", "Trigonometría", "Áreas, promedios y relaciones de triángulos rectángulos.", "En un triángulo rectángulo, sen(θ) = opuesto/hipotenusa y cos(θ) = adyacente/hipotenusa. El teorema de Pitágoras establece a² + b² = c².", listOf("Área del círculo = πr²", "Promedio = suma total ÷ cantidad", "Pitágoras: a² + b² = c²"), "Avanzado", 210, 150),
        LessonContent("math_8", "matematicas", "Sistemas de Ecuaciones 2×2", "Ecuaciones", "Encuentra dos incógnitas a la vez con sustitución o eliminación.", "Un sistema 2×2 resuelve dos ecuaciones con x e y simultáneamente. La solución es el punto (x, y) donde se cruzan ambas rectas en el plano.", listOf("Sustitución: despeja una variable y reemplaza", "Eliminación: suma ecuaciones para cancelar una letra", "Comprueba en ambas ecuaciones"), "Avanzado", 230, 165),
        // Comunicación y Lenguaje (8)
        LessonContent("lang_1", "comunicacion", "Acentuación: Agudas, Graves y Esdrújulas", "Acentuación", "Las reglas de oro para no fallar nunca una tilde.", "Las palabras agudas llevan tilde si terminan en n, s o vocal. Las graves si NO terminan en n, s o vocal. ¡Todas las esdrújulas llevan tilde!", listOf("Agudas: café, canción", "Graves: árbol, lápiz", "Esdrújulas: música, rápido"), "Básico", 110, 75),
        LessonContent("lang_4", "comunicacion", "Redacción Clara y Comprensión Lectora", "Redacción", "Construye oraciones correctas y capta la idea central rápido.", "La concordancia entre sujeto y verbo da claridad a tus textos. El punto y seguido separa ideas de un mismo párrafo y la idea principal resume el mensaje central.", listOf("Cuida sujeto + verbo en número", "Punto y seguido mantiene el mismo tema", "Pregunta siempre: ¿de qué trata el texto?"), "Básico", 125, 85),
        LessonContent("lang_6", "comunicacion", "Signos de Puntuación Esenciales", "Ortografía", "Domina coma, punto y coma y dos puntos para escribir con precisión.", "La coma indica pausas breves y enumera elementos. Los dos puntos introducen explicaciones, citas o listas, mientras el punto y coma separa ideas complejas relacionadas.", listOf("Coma separa elementos en una lista", "Dos puntos anuncian citas o enumeraciones", "Una coma mal puesta cambia el sentido"), "Básico", 135, 90),
        LessonContent("lang_2", "comunicacion", "Gramática, Sinónimos y Conectores", "Gramática", "Mejora tu redacción con vocabulario preciso y conectores.", "Identificar la idea principal de un texto y usar sinónimos evita repeticiones y hace tu escritura clara, convincente y profesional.", listOf("Sinónimos tienen significado similar", "Antónimos tienen significado opuesto", "Usa conectores: sin embargo, además, por lo tanto"), "Intermedio", 150, 100),
        LessonContent("lang_3", "comunicacion", "Categorías Gramaticales y Figuras Literarias", "Literatura", "Domina verbos, metáforas y símiles en textos creativos.", "El verbo expresa la acción principal de la oración. La metáfora identifica dos ideas directamente ('ojos de lucero') y el símil compara usando 'como' o 'parece'.", listOf("El verbo indica acción o estado", "Metáfora: comparación directa sin 'como'", "Símil: usa 'como' o 'parece'"), "Intermedio", 165, 110),
        LessonContent("lang_7", "comunicacion", "Oratoria, Expresión Oral y Debate", "Redacción", "Habla en público con seguridad, voz clara y buenos argumentos.", "Una buena presentación combina contacto visual, ritmo pausado, postura segura y respeto hacia las ideas contrarias durante un debate constructivo.", listOf("Estructura: inicio, desarrollo y cierre", "Escucha activa antes de responder", "Modula el tono y la velocidad de voz"), "Intermedio", 175, 120),
        LessonContent("lang_5", "comunicacion", "Ensayo Argumentativo y Lectura Rápida", "Lectura rápida", "Defiende tus ideas con evidencia y lee el doble de rápido.", "Un ensayo presenta tesis en la introducción, argumentos con datos en el desarrollo y cierre en la conclusión. La lectura rápida evita la subvocalización y amplía el campo visual.", listOf("Introducción presenta la tesis", "Usa hechos y datos como respaldo", "Evita leer palabra por palabra en voz mental"), "Avanzado", 200, 140),
        LessonContent("lang_8", "comunicacion", "Escritura Creativa y Narrativa", "Escritura creativa", "Construye historias memorables con personajes, conflicto y desenlace.", "Toda historia efectiva sigue inicio (presentación), nudo (conflicto central) y desenlace (resolución). Mostrar emociones mediante acciones atrapa más al lector.", listOf("Inicio, nudo y desenlace", "Cada personaje debe tener una motivación", "Muestra en lugar de solo contar"), "Avanzado", 215, 150),
        // Ciencias Naturales (8)
        LessonContent("sci_1", "ciencias_naturales", "Cuerpo Humano y Biología Celular", "Cuerpo humano", "Explora los sistemas que te mantienen con energía cada día.", "La célula es la unidad básica de la vida. Los órganos trabajan en sistemas: circulatorio, respiratorio, nervioso, digestivo y muscular.", listOf("Las mitocondrias producen energía ATP", "El corazón bombea sangre con oxígeno", "El ADN guarda nuestra información genética"), "Básico", 130, 85),
        LessonContent("sci_3", "ciencias_naturales", "Plantas, Fotosíntesis y Ecosistemas", "Ecosistemas", "Comprende cómo la vida produce oxígeno y se equilibra.", "Con luz solar, agua y CO₂, las plantas generan alimento y liberan oxígeno gracias a la clorofila. Un ecosistema integra seres vivos (bióticos) y entorno físico (abióticos).", listOf("Clorofila da color verde y capta luz", "Fotosíntesis libera oxígeno", "Ecosistema = factores bióticos + abióticos"), "Básico", 140, 95),
        LessonContent("sci_2", "ciencias_naturales", "Física, Química y Sistema Solar", "Sistema solar", "Desde el átomo hasta los planetas que orbitan nuestro Sol.", "La fuerza se calcula con F = m·a (Segunda Ley de Newton). El agua es H₂O, y la Tierra es el tercer planeta del sistema solar.", listOf("Mercurio, Venus, Tierra y Marte son rocosos", "F = masa × aceleración", "La tabla periódica organiza todos los elementos"), "Intermedio", 170, 115),
        LessonContent("sci_4", "ciencias_naturales", "Átomos, Estados del Agua y Energía", "Química", "Conoce la estructura atómica y las energías limpias.", "Los átomos contienen protones (+), neutrones (0) y electrones (-). Al calentarse, el agua líquida pasa a vapor (evaporación). La energía solar y eólica son renovables.", listOf("Electrón = carga negativa", "Líquido → gas = evaporación", "Solar y eólica no se agotan"), "Intermedio", 180, 120),
        LessonContent("sci_6", "ciencias_naturales", "Reacciones Químicas y Tabla Periódica", "Química", "Identifica elementos, símbolos y cambios químicos reales.", "La tabla periódica agrupa elementos como H (hidrógeno), O (oxígeno) y C (carbono). En una reacción química la materia se transforma, pero la masa total siempre se conserva.", listOf("Símbolos: O = oxígeno, C = carbono, Fe = hierro", "Cambio químico crea nuevas sustancias", "Ley de conservación de la masa"), "Intermedio", 185, 125),
        LessonContent("sci_8", "ciencias_naturales", "Cambio Climático y Reciclaje Inteligente", "Medio ambiente", "Acciones reales para cuidar el planeta y reducir residuos.", "El exceso de gases de efecto invernadero eleva la temperatura global. Aplicar las 3R (reducir, reutilizar y reciclar) y cuidar el agua protege los ecosistemas.", listOf("CO₂ en exceso intensifica el efecto invernadero", "3R: Reducir, Reutilizar y Reciclar", "Ahorrar energía ayuda a todos"), "Básico", 150, 100),
        LessonContent("sci_5", "ciencias_naturales", "Espacio Profundo, Ozono y Neurociencia", "Biología", "Del planeta más grande al impulso eléctrico de tus neuronas.", "Júpiter es el gigante mayor del sistema solar. La capa de ozono protege contra radiación UV excesiva, y las neuronas envían señales eléctricas y químicas por sinapsis.", listOf("Júpiter es el planeta más grande", "Ozono filtra radiación UV", "Las neuronas comunican todo el cuerpo"), "Avanzado", 210, 150),
        LessonContent("sci_7", "ciencias_naturales", "Genética Básica y Herencia", "Biología", "Descubre cómo se transmiten rasgos de padres a hijos.", "Los genes son segmentos de ADN organizados en cromosomas. Un rasgo dominante se manifiesta incluso con una sola copia, mientras el recesivo requiere dos copias.", listOf("Genes = instrucciones dentro del ADN", "Humanos tienen 46 cromosomas (23 pares)", "Dominante se impone sobre recesivo"), "Avanzado", 225, 160),
        // Ciencias Sociales (8)
        LessonContent("soc_1", "ciencias_sociales", "Historia de Guatemala y Civilización Maya", "Historia de Guatemala", "Descubre los aportes científicos, astronómicos y culturales mayas.", "Guatemala es corazón del mundo maya. Tikal fue una gran metrópoli, los mayas crearon el concepto del cero y calendarios precisos. La independencia se proclamó el 15 de septiembre de 1821.", listOf("Los mayas inventaron el número cero", "El Popol Vuh es patrimonio literario universal", "Independencia: 15 de septiembre de 1821"), "Básico", 140, 95),
        LessonContent("soc_3", "ciencias_sociales", "Símbolos Patrios, Tikal y Volcanes", "Historia de Guatemala", "Recorre las maravillas naturales y culturales de Guatemala.", "Tikal en Petén es Patrimonio de la Humanidad. El Volcán de Fuego es uno de los más activos del país y el quetzal resplandeciente es el ave nacional, símbolo de libertad.", listOf("Tikal está en el departamento de Petén", "Volcán de Fuego: actividad volcánica frecuente", "Quetzal = ave nacional y moneda"), "Básico", 145, 95),
        LessonContent("soc_7", "ciencias_sociales", "Culturas y Departamentos de Guatemala", "Culturas", "Valora la riqueza multicultural de los 22 departamentos del país.", "Guatemala cuenta con 22 departamentos y conviven cuatro pueblos: Maya, Ladino, Garífuna y Xinka. La marimba es el instrumento nacional declarado símbolo patrio.", listOf("Guatemala tiene 22 departamentos", "4 pueblos: Maya, Ladino, Garífuna y Xinka", "La marimba es símbolo patrio musical"), "Básico", 150, 100),
        LessonContent("soc_2", "ciencias_sociales", "Geografía, Continentes y Culturas", "Geografía", "Recorre los 6 continentes y aprende cómo interactúan las civilizaciones.", "Nuestro planeta alberga una enorme diversidad cultural. Conocer mapas, capitales, ríos y relieves ayuda a comprender el mundo actual.", listOf("América, Europa, Asia, África, Oceanía y Antártida", "El océano Pacífico es el más extenso", "El respeto cultural fortalece la sociedad"), "Intermedio", 160, 105),
        LessonContent("soc_4", "ciencias_sociales", "Civilizaciones Antiguas y Democracia", "Historia universal", "De las pirámides de Egipto a la Revolución Francesa.", "Egipto floreció junto al río Nilo construyendo las pirámides de Giza. En 1789 la Revolución Francesa impulsó derechos ciudadanos y la base de la democracia moderna.", listOf("Egipto se desarrolló junto al Nilo", "Revolución Francesa inició en 1789", "Democracia = participación ciudadana y voto"), "Intermedio", 175, 120),
        LessonContent("soc_6", "ciencias_sociales", "Derechos Humanos y Valores Ciudadanos", "Culturas", "Conoce tus derechos fundamentales y deberes en la comunidad.", "La Declaración Universal de los Derechos Humanos (1948) protege la vida, la igualdad y la educación. Ejercer derechos va acompañado de respetar a los demás y cumplir las leyes.", listOf("Aprobada por la ONU en 1948", "La educación y la igualdad son derechos clave", "Respeto y responsabilidad hacen buena ciudadanía"), "Intermedio", 180, 125),
        LessonContent("soc_5", "ciencias_sociales", "Mapas, Coordenadas y Grandes Ríos", "Mapas interactivos", "Ubica cualquier lugar del planeta usando latitud y longitud.", "Los paralelos miden la latitud al norte o sur del Ecuador. El océano Atlántico separa América de Europa y África, y el Nilo es el río más largo de África.", listOf("Paralelos = latitud norte/sur", "El Atlántico conecta América y Europa", "El Nilo recorre África hasta Egipto"), "Avanzado", 200, 140),
        LessonContent("soc_8", "ciencias_sociales", "Revolución Industrial y Mundo Global", "Historia universal", "Cómo las máquinas de vapor cambiaron el trabajo y la sociedad.", "La Revolución Industrial inició en Inglaterra en el siglo XVIII con la máquina de vapor, las fábricas y el ferrocarril, impulsando la urbanización y la economía moderna.", listOf("Inició en Inglaterra en el siglo XVIII", "La máquina de vapor aceleró el transporte", "Dio paso a las ciudades industriales"), "Avanzado", 215, 150),
        // Inglés (8)
        LessonContent("eng_1", "ingles", "Essential Vocabulary & Greetings", "Vocabulario", "Domina frases clave para conversaciones cotidianas en inglés.", "Usa 'Hello, how are you?' para saludar, 'I am learning coding' para presentarte, y practica pronunciar en voz alta cada día.", listOf("Knowledge = Conocimiento", "Challenge = Desafío", "Keep going! = ¡Sigue adelante!"), "Básico", 120, 80),
        LessonContent("eng_3", "ingles", "Past Simple & Present Continuous", "Conversaciones", "Habla sobre lo que hiciste ayer y lo que haces ahora mismo.", "En pasado simple muchos verbos cambian (go → went). Para acciones en este momento usa Present Continuous: subject + am/is/are + verbo-ing.", listOf("Yesterday I went to the academy", "We are learning English right now", "Because = Porque"), "Básico", 135, 90),
        LessonContent("eng_7", "ingles", "Modal Verbs: Can, Must & Should", "Gramática", "Expresa habilidades, consejos y obligaciones como un hablante real.", "'Can' indica habilidad (I can code), 'should' da un consejo (You should practice) y 'must' expresa una obligación fuerte. Siempre van seguidos del verbo en forma base.", listOf("Can = poder / habilidad", "Should = consejo (deberías)", "Must = obligación fuerte"), "Básico", 145, 95),
        LessonContent("eng_2", "ingles", "Present Simple & Future (Will / Going to)", "Gramática", "Construye oraciones correctas en presente y futuro.", "En presente simple, agrega '-s' para he/she/it ('She studies math'). Para planes futuros usa 'I am going to build an app'.", listOf("He/She/It lleva -s en afirmativo", "Do/Does se usan para preguntas", "Will expresa decisiones rápidas o predicciones"), "Intermedio", 160, 110),
        LessonContent("eng_4", "ingles", "Polite Requests, Since/For & False Friends", "Pronunciación", "Suena natural y evita errores comunes de traducción.", "Usa 'Could you help me, please?' para pedir ayuda con cortesía. 'Since' marca una fecha inicial (since 2020) y 'actually' significa 'en realidad'.", listOf("Could you... = forma cortés", "Since + fecha / For + duración", "Actually = en realidad"), "Intermedio", 175, 120),
        LessonContent("eng_6", "ingles", "Reading Comprehension & Connectors", "Escritura", "Une tus ideas con fluidez usando however, although y therefore.", "Los conectores dan coherencia en inglés: 'however' (sin embargo) expresa contraste, 'therefore' (por lo tanto) muestra consecuencia y 'although' significa 'aunque'.", listOf("However = sin embargo", "Therefore = por lo tanto", "Although = aunque"), "Intermedio", 185, 125),
        LessonContent("eng_5", "ingles", "First Conditional, Phrasal Verbs & Comparatives", "Escritura", "Eleva tu nivel con expresiones reales usadas por nativos.", "Usa primer condicional para planes probables: 'If I study, I will pass'. Recuerda 'give up' (rendirse) y el comparativo irregular 'good → better → best'.", listOf("If + presente, will + verbo", "Never give up! = ¡Nunca te rindas!", "Good → Better → Best"), "Avanzado", 210, 145),
        LessonContent("eng_8", "ingles", "Present Perfect & Real Interviews", "Conversaciones", "Cuenta experiencias de vida usando have/has + participio.", "El Present Perfect conecta el pasado con el presente: 'I have built three apps'. En entrevistas di tus fortalezas con seguridad: 'I am a fast learner and team player.'", listOf("Subject + have/has + past participle", "Ever = alguna vez / Never = nunca", "Describe tus logros con ejemplos concretos"), "Avanzado", 230, 160),
        // Tecnología (8)
        LessonContent("tech_1", "tecnologia", "Hardware, Software y Redes", "Hardware", "Entiende cómo funcionan por dentro las computadoras e Internet.", "El hardware son los componentes físicos (CPU, RAM, SSD). El software son las instrucciones y aplicaciones. Las redes conectan dispositivos mediante protocolos como TCP/IP y HTTPS.", listOf("CPU procesa, RAM recuerda temporalmente", "SSD almacena datos con rapidez", "HTTPS cifra tu conexión en la web"), "Básico", 130, 85),
        LessonContent("tech_3", "tecnologia", "Sistemas Operativos y Almacenamiento", "Software", "Descubre cómo Android, Windows y Linux controlan todo.", "El sistema operativo administra hardware, memoria y aplicaciones. El software es la parte lógica intangible y las unidades crecen de KB → MB → GB → TB.", listOf("Software = programas y apps", "SO coordina recursos del equipo", "1 TB ≈ 1,024 GB"), "Básico", 140, 90),
        LessonContent("tech_6", "tecnologia", "Redes WiFi, IP, DNS y Servidores", "Redes", "Comprende qué ocurre en milisegundos cuando abres una página web.", "El DNS traduce nombres como vexora.com a direcciones IP numéricas. Los servidores responden tus solicitudes y el ancho de banda determina qué tan rápido viajan tus datos.", listOf("DNS = agenda telefónica de Internet", "IP identifica cada dispositivo en red", "Servidor = computadora que entrega datos"), "Intermedio", 170, 115),
        LessonContent("tech_4", "tecnologia", "La Nube (Cloud), Routers y Backups", "Internet", "Aprende cómo viajan tus archivos y cómo protegerlos.", "Trabajar en la nube significa almacenar en servidores remotos por Internet. El router conecta tu red local al mundo y el backup te salva si se daña un dispositivo.", listOf("Cloud = servidores por Internet", "Router distribuye tu red WiFi", "Backup protege tus proyectos"), "Intermedio", 165, 110),
        LessonContent("tech_7", "tecnologia", "Diseño Digital, UI/UX y Productividad", "Software", "Crea interfaces claras, accesibles y fáciles de usar.", "UI (Interfaz) se enfoca en colores, botones y tipografía. UX (Experiencia) asegura que la app sea intuitiva, rápida y agradable para cualquier usuario.", listOf("UI = aspecto visual de la pantalla", "UX = qué tan fácil es usar la app", "Contraste y orden mejoran la lectura"), "Intermedio", 180, 120),
        LessonContent("tech_2", "tecnologia", "Ciberseguridad e Inteligencia Artificial", "Ciberseguridad", "Protege tus cuentas y aprende cómo piensan los modelos de IA.", "Usa contraseñas únicas y autenticación en dos pasos (2FA). Nunca compartas tus claves ni datos personales en enlaces sospechosos (phishing).", listOf("Activa siempre 2FA en tus cuentas", "Desconfía de correos urgentes (phishing)", "La IA aprende patrones a partir de datos"), "Avanzado", 190, 130),
        LessonContent("tech_5", "tecnologia", "Código Binario, Seguridad e IoT", "Inteligencia artificial", "Comprende los ceros y unos que mueven el mundo conectado.", "Las computadoras procesan todo en binario (0 y 1). Usa contraseñas largas y únicas; el Internet de las Cosas (IoT) conecta relojes, sensores y hogares a la red.", listOf("Binario usa bits 0 y 1", "Contraseña fuerte: larga y única", "IoT = objetos físicos conectados"), "Avanzado", 215, 150),
        LessonContent("tech_8", "tecnologia", "Robótica, Sensores y Automatización", "Hardware", "Descubre cómo los robots perciben su entorno y actúan.", "Un robot integra sensores (ojos y oídos), un controlador (cerebro como Arduino o microcontrolador) y actuadores (motores y brazos) para ejecutar tareas automatizadas.", listOf("Sensores captan luz, distancia o temperatura", "Controlador decide qué hacer", "Actuadores generan movimiento real"), "Avanzado", 235, 165),
        // Finanzas y Emprendimiento (8)
        LessonContent("fin_1", "finanzas", "Presupuesto Personal y Regla 50/30/20", "Presupuesto", "Organiza tu dinero con un método simple y efectivo.", "La regla 50/30/20 divide tus ingresos en: 50% para necesidades básicas, 30% para deseos personales y 20% para ahorro o metas futuras.", listOf("50% necesidades esenciales", "30% deseos y entretenimiento", "20% ahorro y metas futuras"), "Básico", 130, 90),
        LessonContent("fin_2", "finanzas", "El Ahorro y tu Fondo de Emergencia", "Ahorro", "Protégete contra imprevistos guardando con disciplina.", "Un fondo de emergencia cubre de 3 a 6 meses de gastos básicos para afrontar imprevistos sin endeudarte. Págate a ti mismo primero apenas recibes ingresos.", listOf("Ahorra antes de gastar, no al final", "Fondo de emergencia = 3 a 6 meses", "Define metas claras y fechas"), "Básico", 140, 95),
        LessonContent("fin_3", "finanzas", "Ingresos, Gastos: Necesidad vs Deseo", "Presupuesto", "Toma decisiones inteligentes diferenciando lo urgente de lo impulsivo.", "El ingreso es el dinero que entra y el gasto es el que sale. Distinguir entre una necesidad (alimentación, educación) y un deseo (lujo opcional) evita gastar de más.", listOf("Ingreso − gastos = saldo disponible", "Necesidad es esencial para vivir/estudiar", "Espera 24 horas antes de compras impulsivas"), "Básico", 145, 100),
        LessonContent("fin_4", "finanzas", "Interés Simple vs Interés Compuesto", "Interés compuesto", "Descubre cómo el tiempo multiplica tus ahorros.", "El interés simple se calcula solo sobre el capital inicial. El interés compuesto reinvierte las ganancias generando intereses sobre intereses: el gran motor del crecimiento a largo plazo.", listOf("Simple: solo sobre capital inicial", "Compuesto: interés sobre interés", "Entre más pronto empiezas, más crece"), "Intermedio", 175, 120),
        LessonContent("fin_5", "finanzas", "Crédito, Tarjetas y Deudas Inteligentes", "Crédito", "Usa el crédito a tu favor y evita trampas de intereses altos.", "El crédito es dinero prestado que debes devolver con interés si te atrasas. Pagar el saldo total de la tarjeta cada mes evita intereses y construye un buen historial.", listOf("Paga el total, no solo el mínimo", "Tasa de interés alta encarece la deuda", "Un buen historial abre oportunidades"), "Intermedio", 185, 130),
        LessonContent("fin_6", "finanzas", "Emprendimiento: De Idea a Negocio Real", "Emprendimiento", "Identifica un problema real y crea una propuesta de valor.", "Todo negocio exitoso resuelve una necesidad real. Con un Producto Mínimo Viable (MVP) validas tu idea gastando poco antes de crecer.", listOf("Resuelve un problema concreto del cliente", "MVP = versión simple para probar tu idea", "Calcula costos antes de fijar precio"), "Intermedio", 195, 135),
        LessonContent("fin_7", "finanzas", "Marketing Digital y Servicio al Cliente", "Marketing", "Haz crecer tu proyecto conectando con clientes en línea.", "El marketing explica por qué tu producto aporta valor. Conocer a tu público objetivo, escuchar retroalimentación y brindar atención excelente genera recomendaciones.", listOf("Define quién es tu cliente ideal", "Valor real supera a la publicidad vacía", "Un cliente feliz vuelve y recomienda"), "Avanzado", 215, 150),
        LessonContent("fin_8", "finanzas", "Inversión Básica y Diversificación", "Inversión básica", "Haz que tu dinero trabaje reduciendo el riesgo inteligentemente.", "Invertir busca hacer crecer tu capital frente a la inflación. Diversificar significa no poner todos los huevos en una sola canasta para equilibrar riesgo y rendimiento.", listOf("La inflación reduce el valor del dinero quieto", "Diversificar reparte el riesgo", "Desconfía de ganancias 'mágicas' rápidas"), "Avanzado", 240, 170),
    )

    val questions: List<InteractiveQuestion> = ExamBank.allQuestions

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
        CodeChallenge(
            id = "code_loop_py",
            title = "Ciclo for en Python",
            language = "Python",
            description = "Recorre los números del 1 al 5 usando for y range() e imprímelos.",
            starterCode = "for i in range(1, 6):\n    print(\"Nivel:\", i)\n",
            requiredTokens = listOf("for ", "in ", "range(", "print("),
            expectedOutputHint = "Usa for i in range(1, 6): junto con print().",
            xpReward = 240,
            coinsReward = 170,
            difficulty = "Intermedio",
        ),
        CodeChallenge(
            id = "code_css_card",
            title = "Estilo neón en CSS",
            language = "CSS",
            description = "Crea una clase .tarjeta con background y border-radius moderno.",
            starterCode = ".tarjeta {\n  background: #0B1636;\n  color: #22D3EE;\n  border-radius: 16px;\n}\n",
            requiredTokens = listOf("{", "background", "border-radius", "}"),
            expectedOutputHint = "Define background y border-radius dentro de { }.",
            xpReward = 210,
            coinsReward = 150,
            difficulty = "Básico",
        ),
        CodeChallenge(
            id = "code_sql_query",
            title = "Consulta SQL de campeones",
            language = "SQL",
            description = "Consulta los estudiantes con nivel mayor a 10 ordenados por experiencia.",
            starterCode = "SELECT nombre, xp\nFROM estudiantes\nWHERE nivel > 10\nORDER BY xp DESC;\n",
            requiredTokens = listOf("SELECT", "FROM", "WHERE"),
            expectedOutputHint = "Incluye SELECT, FROM y WHERE en tu consulta SQL.",
            xpReward = 300,
            coinsReward = 210,
            difficulty = "Avanzado",
        ),
    )

    val missions: List<MissionItem> = listOf(
        MissionItem("mis_math_2", "Completa 2 lecciones de Matemáticas", "Avanza en el Reino de Matemáticas", MissionPeriod.DIARIA, 2, 200, 500, 10) { it.mathLessonsCompleted.toInt() },
        MissionItem("mis_python_1", "Aprende sobre Python", "Completa la lección de Fundamentos de Python", MissionPeriod.DIARIA, 1, 250, 750, 15) { it.pythonLessonsCompleted.toInt() },
        MissionItem("mis_exam_1", "Haz un examen rápido", "Aprueba cualquier examen interactivo", MissionPeriod.DIARIA, 1, 180, 500, 10) { it.examsCompleted.toInt() },
        MissionItem("mis_fin_2", "Estratega Financiero", "Supera 2 lecciones de Finanzas y Emprendimiento", MissionPeriod.DIARIA, 2, 260, 650, 15) { p -> p.completedLessonIds.count { it.startsWith("fin_") } },
        MissionItem("mis_code_2", "Supera 2 retos de código", "Ejecuta desafíos en el Code Lab", MissionPeriod.SEMANAL, 2, 400, 900, 25) { it.codeChallengesCompleted.toInt() },
        MissionItem("mis_lessons_5", "Explorador de Academias", "Completa 5 lecciones en total", MissionPeriod.SEMANAL, 5, 500, 1200, 30) { it.completedLessonIds.size },
        MissionItem("mis_lessons_12", "Conquistador del Saber", "Completa 12 lecciones en total", MissionPeriod.SEMANAL, 12, 750, 1600, 40) { it.completedLessonIds.size },
        MissionItem("mis_streak_7", "Racha Legendaria", "Alcanza 7 días de estudio", MissionPeriod.ESPECIAL, 7, 800, 2000, 50) { it.streakDays.toInt() },
    )

    val achievements: List<AchievementItem> = listOf(
        AchievementItem("ach_first_lesson", "Primer Paso", "Completa tu primera lección", "star", VexoraCyan, "1 lección") { it.completedLessonIds.isNotEmpty() },
        AchievementItem("ach_coder", "Arquitecto de Código", "Completa 1 reto en el Code Lab", "code", VexoraElectricBlue, "1 reto de código") { it.codeChallengesCompleted >= 1 },
        AchievementItem("ach_exam_master", "Mente Brillante", "Aprueba 2 exámenes interactivos", "quiz", VexoraGold, "2 exámenes") { it.examsCompleted >= 2 },
        AchievementItem("ach_finance_pro", "Mente Emprendedora", "Supera 3 lecciones de Finanzas", "finance", SubjectFinance, "3 lecciones de Finanzas") { p -> p.completedLessonIds.count { it.startsWith("fin_") } >= 3 },
        AchievementItem("ach_rich", "Coleccionista Dorado", "Acumula 2,000 monedas virtuales", "coin", VexoraAmber, "2,000 monedas") { it.coins >= 2000 },
        AchievementItem("ach_level_5", "Guerrero Nivel 5", "Alcanza el nivel 5 en Vexora Academy", "trophy", VexoraPurple, "Nivel 5") { LevelCalculator.levelFromXp(it.xp.toInt()) >= 5 },
        AchievementItem("ach_polymath", "Erudito Vexora", "Completa 6 lecciones distintas", "crown", VexoraEmerald, "6 lecciones") { it.completedLessonIds.size >= 6 },
        AchievementItem("ach_legend_20", "Leyenda Ultra Pro", "Completa 20 lecciones o retos", "legend", VexoraGold, "20 lecciones/retos") { it.completedLessonIds.size >= 20 },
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
        WorldZone("programacion", "Ciudad de Programación", "Torre Binaria", "Byte", "¡Bienvenido, coder! Supera desafíos de Python, HTML, JS, Git e IA aquí.", 1, 0.24f, 0.09f, SubjectCode),
        WorldZone("special_codelab", "Arena de Código", "Laboratorio Interactivo", "Byte Pro", "Escribe, ejecuta y corrige código real para ganar grandes recompensas.", 1, 0.74f, 0.13f, VexoraElectricBlue),
        WorldZone("matematicas", "Reino de Matemáticas", "Ciudadela Sigma", "Sigma", "Desbloquea portales resolviendo álgebra, funciones, sistemas y geometría.", 1, 0.26f, 0.24f, SubjectMath),
        WorldZone("comunicacion", "Biblioteca de Comunicación", "Gran Archivo", "Lira", "Las palabras son poder. Aprende ortografía, oratoria, literatura y escritura.", 1, 0.76f, 0.29f, SubjectLang),
        WorldZone("special_ai", "Santuario Prof. Vexor", "Templo Maestro IA", "Prof. Vexor", "¡Entra a clase! Pregúntame por voz, escúchame en vivo o genera exámenes IA.", 1, 0.50f, 0.42f, VexoraGold),
        WorldZone("finanzas", "Distrito Financiero", "Bóveda Estratégica", "Aura", "Domina presupuesto, ahorro, interés compuesto, emprendimiento e inversión.", 2, 0.24f, 0.53f, SubjectFinance),
        WorldZone("ciencias_naturales", "Laboratorio de Ciencias", "Domo Bio-Solar", "Dr. Nova", "Experimenta con biología, genética, química, física, ecología y planetas.", 2, 0.76f, 0.57f, SubjectScience),
        WorldZone("ciencias_sociales", "Mundo de Historia", "Templo del Tiempo", "Crono", "Viaja desde la civilización maya en Guatemala hasta la Revolución Industrial.", 2, 0.24f, 0.69f, SubjectSocial),
        WorldZone("ingles", "Ciudad del Inglés", "Puente Global", "Alex", "Ready? Practice grammar, modal verbs, present perfect and interviews!", 3, 0.76f, 0.73f, SubjectEnglish),
        WorldZone("tecnologia", "Centro Tecnológico", "Núcleo Cyber", "Vex", "Descubre redes, UI/UX, ciberseguridad, IA y robótica automatizada.", 3, 0.30f, 0.83f, SubjectTech),
        WorldZone("special_exam", "Torre de Exámenes", "Coliseo Final Vexora", "Oráculo", "¡Demuestra todo lo que sabes en el Gran Examen Mixto de 8 academias!", 1, 0.54f, 0.93f, VexoraPurple),
    )

    fun subjectById(id: String): AcademySubject = subjects.firstOrNull { it.id == id } ?: subjects.first()
    fun lessonsForSubject(id: String): List<LessonContent> = lessons.filter { it.subjectId == id }
    fun questionsForSubject(id: String): List<InteractiveQuestion> =
        if (id == "all") questions else questions.filter { it.subjectId == id }
}
