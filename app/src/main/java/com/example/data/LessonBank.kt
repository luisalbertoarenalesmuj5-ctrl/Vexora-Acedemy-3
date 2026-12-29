package com.example.data

import com.example.model.InteractiveQuestion
import com.example.model.QuestionType

/**
 * Banco de desafíos jugables vinculados a cada lección de Vexora Academy.
 * Ninguna lección regala XP: el estudiante debe superar el desafío interactivo.
 */
object LessonBank {

    private fun mc(
        id: String,
        subjectId: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        hint: String,
        explanation: String,
        difficulty: String = "Básico",
    ) = InteractiveQuestion(
        id = id,
        subjectId = subjectId,
        prompt = prompt,
        type = QuestionType.MULTIPLE_CHOICE,
        options = options,
        correctIndex = correctIndex,
        hint = hint,
        explanation = explanation,
        difficulty = difficulty,
    )

    private fun tf(
        id: String,
        subjectId: String,
        prompt: String,
        isTrue: Boolean,
        hint: String,
        explanation: String,
        difficulty: String = "Básico",
    ) = InteractiveQuestion(
        id = id,
        subjectId = subjectId,
        prompt = prompt,
        type = QuestionType.TRUE_FALSE,
        options = listOf("Verdadero", "Falso"),
        correctIndex = if (isTrue) 0 else 1,
        hint = hint,
        explanation = explanation,
        difficulty = difficulty,
    )

    private val byLesson: Map<String, List<InteractiveQuestion>> = mapOf(
        // ==================== PROGRAMACIÓN ====================
        "prog_1" to listOf(
            mc("lp_1_1", "programacion", "¿Qué etiqueta HTML se usa para el título principal de una página?", listOf("<title>", "<h1>", "<p>", "<div>"), 1, "Es el encabezado de nivel 1.", "<h1> define el encabezado principal visible en la página web."),
            mc("lp_1_2", "programacion", "¿Cuál es la función principal de CSS en un sitio web?", listOf("Guardar contraseñas", "Dar estilo, colores y diseño", "Ejecutar bases de datos", "Compilar C++"), 1, "Piensa en apariencia visual.", "CSS controla colores, tipografía, espaciados y diseño responsive."),
            tf("lp_1_3", "programacion", "En HTML es buena práctica cerrar las etiquetas que se abren (ej. <p>...</p>).", true, "Evita errores de estructura.", "Cerrar las etiquetas correctamente mantiene el documento HTML limpio y válido."),
        ),
        "prog_2" to listOf(
            mc("lp_2_1", "programacion", "¿Qué palabra clave de JavaScript se usa para un valor que NO cambiará?", listOf("var", "let", "const", "fixed"), 2, "Su nombre viene de constante.", "const crea una referencia inmutable; let se usa cuando el valor va a cambiar."),
            mc("lp_2_2", "programacion", "¿Qué instrucción sirve para tomar decisiones en JavaScript?", listOf("print()", "if / else", "style", "import"), 1, "Evalúa una condición verdadera o falsa.", "if / else permite ejecutar distintos bloques según una condición lógica."),
            tf("lp_2_3", "programacion", "console.log() en JavaScript ayuda a mostrar mensajes para depurar código.", true, "Se ve en la consola del navegador.", "console.log() imprime valores en la consola para comprobar cómo funciona el programa."),
        ),
        "prog_3" to listOf(
            mc("lp_3_1", "programacion", "¿Cómo muestra resultados en pantalla un programa en Python?", listOf("echo()", "print()", "show()", "writeLine()"), 1, "Significa imprimir en inglés.", "print() envía texto o valores a la salida estándar en Python.", "Intermedio"),
            mc("lp_3_2", "programacion", "¿Qué define los bloques de código dentro de un if o función en Python?", listOf("Llaves { }", "Punto y coma ;", "Indentación (espacios)", "Etiquetas <>"), 2, "Python no usa llaves.", "La indentación consistente define qué líneas pertenecen a cada bloque.", "Intermedio"),
            mc("lp_3_3", "programacion", "¿Qué palabra clave se usa para crear una función en Python?", listOf("function", "func", "def", "method"), 2, "Son 3 letras.", "def nombre_funcion(): define una función reutilizable en Python.", "Intermedio"),
        ),
        "prog_4" to listOf(
            mc("lp_4_1", "programacion", "¿Qué consulta SQL selecciona estudiantes con nivel mayor a 5?", listOf("GET * estudiantes > 5", "SELECT * FROM estudiantes WHERE nivel > 5", "FIND estudiantes nivel > 5", "SHOW estudiantes IF nivel > 5"), 1, "Usa SELECT ... FROM ... WHERE.", "SELECT obtiene columnas, FROM indica la tabla y WHERE filtra los registros.", "Avanzado"),
            tf("lp_4_2", "programacion", "En programación orientada a objetos, una clase agrupa atributos y métodos.", true, "Es como un plano o molde.", "Las clases definen los datos (atributos) y comportamientos (métodos) de los objetos.", "Avanzado"),
            mc("lp_4_3", "programacion", "¿Cuál lenguaje es famoso por su control de memoria y velocidad en videojuegos 3D?", listOf("HTML", "CSS", "C++", "SQL"), 2, "Se usa en motores como Unreal.", "C++ permite gestión precisa de memoria y máximo rendimiento.", "Avanzado"),
        ),
        "prog_5" to listOf(
            mc("lp_5_1", "programacion", "¿Para qué sirve un ciclo for en programación?", listOf("Borrar archivos", "Repetir una tarea varias veces", "Cambiar colores", "Crear tablas"), 1, "Automatiza repeticiones.", "Un bucle for ejecuta un bloque de código un número determinado de veces o sobre una lista.", "Intermedio"),
            mc("lp_5_2", "programacion", "¿Qué es una API en el desarrollo de apps?", listOf("Un tipo de cable", "Un puente para que dos sistemas intercambien datos", "Un antivirus", "Un monitor"), 1, "Conecta tu app con servidores.", "Una API permite pedir y enviar información estructurada (como JSON) entre cliente y servidor.", "Intermedio"),
            tf("lp_5_3", "programacion", "En un arreglo o lista, el primer elemento casi siempre está en el índice 0.", true, "Empieza a contar desde cero.", "En Python, JS, Java y Kotlin la indexación de listas inicia en 0.", "Intermedio"),
        ),

        // ==================== MATEMÁTICAS ====================
        "math_1" to listOf(
            mc("lm_1_1", "matematicas", "¿Cuánto es el 25% de 200?", listOf("25", "40", "50", "100"), 2, "25% es la cuarta parte.", "200 × 0.25 = 50 (también 200 ÷ 4 = 50)."),
            mc("lm_1_2", "matematicas", "¿Cuánto es 1/4 + 2/4?", listOf("3/8", "3/4", "1/2", "2/4"), 1, "Mismo denominador: suma numeradores.", "1 + 2 = 3 y se conserva el denominador 4 → 3/4."),
            mc("lm_1_3", "matematicas", "¿Cuál es el 10% de 360?", listOf("3.6", "36", "72", "30"), 1, "Divide entre 10.", "360 ÷ 10 = 36."),
        ),
        "math_2" to listOf(
            mc("lm_2_1", "matematicas", "Resuelve: 2x + 4 = 12. ¿Cuánto vale x?", listOf("2", "3", "4", "6"), 2, "Resta 4 y luego divide entre 2.", "2x = 12 - 4 = 8 → x = 8 ÷ 2 = 4.", "Intermedio"),
            mc("lm_2_2", "matematicas", "Si x - 7 = 15, ¿cuánto vale x?", listOf("8", "20", "22", "25"), 2, "Suma 7 a ambos lados.", "x = 15 + 7 = 22.", "Intermedio"),
            tf("lm_2_3", "matematicas", "En una ecuación, si sumas un número a un lado, debes sumarlo al otro para mantener el equilibrio.", true, "Piensa en una balanza.", "Aplicar la misma operación en ambos lados preserva la igualdad.", "Intermedio"),
        ),
        "math_3" to listOf(
            mc("lm_3_1", "matematicas", "En un triángulo rectángulo con catetos 3 y 4, ¿cuánto mide la hipotenusa?", listOf("5", "6", "7", "12"), 0, "Usa a² + b² = c².", "3² + 4² = 9 + 16 = 25 → √25 = 5.", "Avanzado"),
            mc("lm_3_2", "matematicas", "¿Cuál es la fórmula del área de un círculo?", listOf("2πr", "πr²", "base × altura", "πd²"), 1, "Eleva el radio al cuadrado.", "El área del círculo es π multiplicado por el radio al cuadrado (πr²).", "Avanzado"),
            mc("lm_3_3", "matematicas", "¿Cuál es el promedio de 80, 90 y 100?", listOf("85", "90", "95", "270"), 1, "Suma y divide entre 3.", "(80 + 90 + 100) ÷ 3 = 270 ÷ 3 = 90.", "Avanzado"),
        ),
        "math_4" to listOf(
            mc("lm_4_1", "matematicas", "¿Qué resultado da (-5) + 12?", listOf("-17", "7", "-7", "17"), 1, "Imagina una recta numérica.", "Avanzas 12 unidades a la derecha desde -5 y llegas a +7."),
            mc("lm_4_2", "matematicas", "¿Cuánto es (-4) × (-6)?", listOf("-24", "24", "-10", "10"), 1, "Menos por menos da más.", "El producto de dos números negativos es positivo: 24."),
            tf("lm_4_3", "matematicas", "Al multiplicar potencias de la misma base (a² · a³), se suman los exponentes → a⁵.", true, "2 + 3 = 5.", "La ley de exponentes dice aᵐ · aⁿ = aᵐ⁺ⁿ."),
        ),
        "math_5" to listOf(
            mc("lm_5_1", "matematicas", "Al lanzar una moneda justa, ¿qué probabilidad hay de obtener cara?", listOf("25%", "50%", "75%", "100%"), 1, "1 caso favorable entre 2.", "P = 1/2 = 0.5 = 50%.", "Intermedio"),
            mc("lm_5_2", "matematicas", "En los datos {2, 4, 4, 6, 9}, ¿cuál es la moda?", listOf("2", "4", "5", "9"), 1, "Es el valor que más se repite.", "El 4 aparece dos veces, por lo que la moda es 4.", "Intermedio"),
            mc("lm_5_3", "matematicas", "Si un dado de 6 caras se lanza una vez, ¿cuál es la probabilidad de sacar 6?", listOf("1/2", "1/3", "1/6", "1/12"), 2, "Solo una cara tiene el 6.", "Hay 1 resultado favorable de 6 posibles → 1/6.", "Intermedio"),
        ),

        // ==================== COMUNICACIÓN Y LENGUAJE ====================
        "lang_1" to listOf(
            mc("ll_1_1", "comunicacion", "¿Qué tipo de palabra es 'música'?", listOf("Aguda", "Grave", "Esdrújula", "Sobreesdrújula"), 2, "Su sílaba tónica es la antepenúltima.", "Mú-si-ca tiene la fuerza en 'mú' y todas las esdrújulas llevan tilde."),
            mc("ll_1_2", "comunicacion", "¿Cuándo llevan tilde las palabras agudas?", listOf("Nunca", "Cuando terminan en n, s o vocal", "Siempre", "Solo si tienen 5 letras"), 1, "Piensa en canción, café y compás.", "Las agudas se acentúan si terminan en n, s o vocal."),
            tf("ll_1_3", "comunicacion", "La palabra 'árbol' es grave y lleva tilde porque NO termina en n, s o vocal.", true, "Termina en 'l'.", "Ár-bol tiene la fuerza en la penúltima sílaba y termina en consonante distinta de n o s."),
        ),
        "lang_2" to listOf(
            mc("ll_2_1", "comunicacion", "¿Cuál es un sinónimo de 'rápido'?", listOf("Lento", "Veloz", "Pesado", "Tarde"), 1, "Significado parecido.", "'Veloz' comparte significado con 'rápido'."),
            mc("ll_2_2", "comunicacion", "¿Cuál conector expresa contraste?", listOf("Además", "Sin embargo", "Por ejemplo", "Primero"), 1, "Opone dos ideas.", "'Sin embargo' introduce una idea contraria o matiz.", "Intermedio"),
            mc("ll_2_3", "comunicacion", "¿Cuál es un antónimo de 'abundante'?", listOf("Copioso", "Mucho", "Escaso", "Grande"), 2, "Significado opuesto.", "'Escaso' es lo contrario de 'abundante'."),
        ),
        "lang_3" to listOf(
            mc("ll_3_1", "comunicacion", "En 'La niña lee un libro', ¿cuál es el verbo?", listOf("La", "niña", "lee", "libro"), 2, "Indica la acción.", "'Lee' expresa la acción realizada por el sujeto."),
            mc("ll_3_2", "comunicacion", "¿Cuál es una metáfora?", listOf("Corre como el viento", "Sus ojos son dos luceros", "El perro ladra fuerte", "Es tan alto como un árbol"), 1, "No usa 'como'.", "La metáfora identifica directamente un elemento con otro sin nexos comparativos.", "Intermedio"),
            tf("ll_3_3", "comunicacion", "Un símil o comparación utiliza palabras como 'como' o 'parece'.", true, "Ejemplo: rápido como un rayo.", "El símil relaciona dos ideas explícitamente con nexos comparativos."),
        ),
        "lang_4" to listOf(
            mc("ll_4_1", "comunicacion", "¿Cuál oración está escrita correctamente?", listOf("Ella ban al parque", "Ellos fueron al parque", "Nosotros iba rápido", "El perros corre"), 1, "Cuida la concordancia verbal.", "'Ellos fueron al parque' tiene concordancia correcta entre sujeto y verbo."),
            mc("ll_4_2", "comunicacion", "¿Para qué sirve el punto y seguido?", listOf("Terminar el libro", "Separar oraciones de un mismo párrafo", "Hacer preguntas", "Enumerar sin coma"), 1, "Las ideas continúan relacionadas.", "El punto y seguido separa oraciones que tratan el mismo tema dentro del párrafo.", "Intermedio"),
            mc("ll_4_3", "comunicacion", "¿Qué es la idea principal de un texto?", listOf("Un adorno", "El mensaje central que resume el texto", "La última palabra", "El nombre del autor"), 1, "Responde: ¿de qué trata?", "Identificar la idea principal mejora drásticamente la comprensión lectora."),
        ),
        "lang_5" to listOf(
            mc("ll_5_1", "comunicacion", "¿Qué parte de un ensayo presenta la postura o tesis?", listOf("Introducción", "Bibliografía", "Anexo", "Índice"), 0, "Va al inicio del texto.", "La introducción ubica el tema y presenta la tesis que se defenderá.", "Avanzado"),
            mc("ll_5_2", "comunicacion", "¿Qué hace que un argumento sea sólido?", listOf("Escribir en mayúsculas", "Respaldarlo con hechos, datos o razones", "Repetir la misma frase", "Ignorar el tema"), 1, "Evidencia verificable.", "Los argumentos convincentes se apoyan en evidencia lógica y verificable.", "Avanzado"),
            tf("ll_5_3", "comunicacion", "La lectura rápida mejora al ampliar el campo visual y evitar leer en voz baja mentalmente.", true, "Reduce la subvocalización.", "Captar grupos de palabras acelera la lectura sin perder comprensión.", "Avanzado"),
        ),

        // ==================== CIENCIAS NATURALES ====================
        "sci_1" to listOf(
            mc("ls_1_1", "ciencias_naturales", "¿Qué organelo produce energía (ATP) dentro de la célula?", listOf("Mitocondria", "Núcleo", "Pared celular", "Ribosoma"), 0, "Es la central energética.", "La mitocondria transforma nutrientes en energía ATP."),
            mc("ls_1_2", "ciencias_naturales", "¿Qué órgano bombea sangre rica en oxígeno por todo el cuerpo?", listOf("Pulmón", "Hígado", "Corazón", "Estómago"), 2, "Late sin descanso.", "El corazón impulsa la sangre a través del sistema circulatorio."),
            tf("ls_1_3", "ciencias_naturales", "El ADN almacena la información genética hereditaria de los seres vivos.", true, "Está en el núcleo celular.", "El ADN contiene las instrucciones para construir y mantener el organismo."),
        ),
        "sci_2" to listOf(
            mc("ls_2_1", "ciencias_naturales", "Según la Segunda Ley de Newton, ¿a qué es igual la fuerza?", listOf("F = m + a", "F = m × a", "F = m ÷ a", "F = a ÷ m"), 1, "Masa por aceleración.", "La fórmula fundamental de Newton es F = m · a.", "Intermedio"),
            mc("ls_2_2", "ciencias_naturales", "¿Cuál es la fórmula química del agua?", listOf("CO₂", "H₂O", "O₂", "NaCl"), 1, "Dos hidrógenos y un oxígeno.", "Una molécula de agua contiene 2 átomos de hidrógeno y 1 de oxígeno."),
            mc("ls_2_3", "ciencias_naturales", "¿Qué lugar ocupa la Tierra desde el Sol?", listOf("Primero", "Segundo", "Tercero", "Cuarto"), 2, "Mercurio, Venus, Tierra...", "La Tierra es el tercer planeta del sistema solar."),
        ),
        "sci_3" to listOf(
            mc("ls_3_1", "ciencias_naturales", "¿Qué gas liberan las plantas durante la fotosíntesis?", listOf("Oxígeno", "Dióxido de carbono", "Metano", "Helio"), 0, "Lo respiramos todos los días.", "Con luz solar, agua y CO₂, las plantas producen glucosa y oxígeno."),
            mc("ls_3_2", "ciencias_naturales", "¿Qué pigmento da el color verde a las hojas?", listOf("Hemoglobina", "Clorofila", "Melanina", "Queratina"), 1, "Absorbe la luz solar.", "La clorofila capta energía lumínica para realizar la fotosíntesis."),
            tf("ls_3_3", "ciencias_naturales", "Un ecosistema está formado solo por animales, sin incluir agua ni suelo.", false, "Incluye factores bióticos y abióticos.", "Un ecosistema une seres vivos (bióticos) con su entorno físico (abióticos)."),
        ),
        "sci_4" to listOf(
            mc("ls_4_1", "ciencias_naturales", "¿Cuál es la partícula con carga negativa en un átomo?", listOf("Protón", "Neutrón", "Electrón", "Núcleo"), 2, "Orbita alrededor del núcleo.", "El electrón tiene carga negativa; protón es positivo y neutrón es neutro.", "Intermedio"),
            mc("ls_4_2", "ciencias_naturales", "¿Cómo se llama el paso del agua líquida a vapor?", listOf("Condensación", "Evaporación", "Solidificación", "Sublimación"), 1, "Ocurre con el calor.", "Al calentarse, el agua líquida se evapora convirtiéndose en gas."),
            mc("ls_4_3", "ciencias_naturales", "¿Qué es una energía renovable?", listOf("Carbón", "Petróleo", "Energía solar", "Gasolina"), 2, "No se agota con su uso.", "La energía solar y eólica se renuevan de forma natural.", "Intermedio"),
        ),
        "sci_5" to listOf(
            mc("ls_5_1", "ciencias_naturales", "¿Qué planeta del sistema solar es el más grande?", listOf("Tierra", "Marte", "Júpiter", "Saturno"), 2, "Un gigante gaseoso.", "Júpiter es el planeta más grande del sistema solar.", "Avanzado"),
            mc("ls_5_2", "ciencias_naturales", "¿Qué capa nos protege de la radiación ultravioleta excesiva del Sol?", listOf("Capa de ozono", "Litosfera", "Hidrosfera", "Manto"), 0, "Está en la estratosfera.", "La capa de ozono filtra gran parte de la radiación UV dañina.", "Avanzado"),
            tf("ls_5_3", "ciencias_naturales", "Las neuronas transmiten impulsos eléctricos y químicos en el sistema nervioso.", true, "Base del pensamiento y reflejos.", "Las neuronas se comunican mediante sinapsis para coordinar todo el cuerpo.", "Avanzado"),
        ),

        // ==================== CIENCIAS SOCIALES ====================
        "soc_1" to listOf(
            mc("lso_1_1", "ciencias_sociales", "¿Qué avance matemático fundamental desarrollaron los mayas?", listOf("El concepto del cero", "La brújula", "La imprenta", "El telescopio"), 0, "Se representaba con una concha.", "Los mayas usaron el cero posicional mucho antes que Europa."),
            mc("lso_1_2", "ciencias_sociales", "¿Cuándo se proclamó la Independencia de Guatemala?", listOf("15 de septiembre de 1821", "20 de octubre de 1944", "1 de mayo de 1886", "12 de octubre de 1492"), 0, "Se celebra cada septiembre.", "El 15 de septiembre de 1821 se firmó el Acta de Independencia de Centroamérica."),
            mc("lso_1_3", "ciencias_sociales", "¿Cómo se llama el libro sagrado y patrimonio literario maya?", listOf("Don Quijote", "Popol Vuh", "La Odisea", "Cantar de los Cantares"), 1, "Relata la creación del ser humano de maíz.", "El Popol Vuh recoge la cosmovisión y mitología k'iche'."),
        ),
        "soc_2" to listOf(
            mc("lso_2_1", "ciencias_sociales", "¿Cuál es el océano más extenso de la Tierra?", listOf("Atlántico", "Índico", "Pacífico", "Ártico"), 2, "Baña la costa oeste de América.", "El océano Pacífico cubre cerca de un tercio de la superficie terrestre."),
            mc("lso_2_2", "ciencias_sociales", "¿Cuántos continentes suelen estudiarse en el modelo tradicional de 6?", listOf("4", "5", "6", "8"), 2, "América, Europa, Asia, África, Oceanía y Antártida.", "El modelo tradicional clasifica 6 continentes."),
            tf("lso_2_3", "ciencias_sociales", "Respetar la diversidad cultural ayuda a construir sociedades más justas y pacíficas.", true, "Base de la ciudadanía.", "Reconocer el valor de cada cultura fortalece la convivencia."),
        ),
        "soc_3" to listOf(
            mc("lso_3_1", "ciencias_sociales", "¿Qué gran metrópoli maya destaca por sus pirámides en Petén, Guatemala?", listOf("Tikal", "Machu Picchu", "Chichén Itzá", "Teotihuacán"), 0, "Es Patrimonio de la Humanidad.", "Tikal fue uno de los centros políticos y culturales más importantes del periodo Clásico maya."),
            mc("lso_3_2", "ciencias_sociales", "¿Qué volcán es uno de los más activos de Guatemala?", listOf("Volcán de Fuego", "Teide", "Etna", "Fuji"), 0, "Cerca de Antigua Guatemala.", "El Volcán de Fuego presenta erupciones frecuentes y forma parte del arco volcánico guatemalteco.", "Intermedio"),
            mc("lso_3_3", "ciencias_sociales", "¿Cuál es el ave nacional de Guatemala?", listOf("Águila real", "Quetzal", "Cóndor", "Tucán"), 1, "Símbolo de libertad.", "El quetzal resplandeciente es el ave nacional y da nombre a la moneda guatemalteca."),
        ),
        "soc_4" to listOf(
            mc("lso_4_1", "ciencias_sociales", "¿Qué evento inició en 1789 y promovió los derechos ciudadanos?", listOf("Revolución Francesa", "Primera Guerra Mundial", "Guerra Fría", "Descubrimiento de América"), 0, "Ocurrió en París.", "La Revolución Francesa proclamó la Declaración de los Derechos del Hombre y del Ciudadano.", "Intermedio"),
            mc("lso_4_2", "ciencias_sociales", "¿Qué civilización construyó las pirámides de Giza?", listOf("Romana", "Egipcia", "Griega", "Inca"), 1, "A orillas del río Nilo.", "El Antiguo Egipto levantó las pirámides como monumentos funerarios.", "Intermedio"),
            tf("lso_4_3", "ciencias_sociales", "La democracia permite a los ciudadanos participar en las decisiones de su país mediante el voto.", true, "Gobierno del pueblo.", "La participación ciudadana y el respeto a las leyes son pilares democráticos.", "Intermedio"),
        ),
        "soc_5" to listOf(
            mc("lso_5_1", "ciencias_sociales", "¿Qué líneas imaginarias miden la distancia al norte o sur del Ecuador?", listOf("Meridianos", "Paralelos (Latitud)", "Isóbaras", "Ecuador"), 1, "Van de este a oeste.", "La latitud se mide mediante los paralelos respecto a la línea ecuatorial.", "Avanzado"),
            mc("lso_5_2", "ciencias_sociales", "¿Qué río es el más largo de África?", listOf("Amazonas", "Nilo", "Misisipi", "Danubio"), 1, "Cruza Egipto.", "El río Nilo fue cuna de la civilización egipcia.", "Avanzado"),
            mc("lso_5_3", "ciencias_sociales", "¿Qué océano separa América de Europa y África?", listOf("Índico", "Atlántico", "Pacífico", "Ártico"), 1, "Está al este de América.", "El océano Atlántico conecta América con Europa y África.", "Avanzado"),
        ),

        // ==================== INGLÉS ====================
        "eng_1" to listOf(
            mc("le_1_1", "ingles", "¿Qué significa 'Knowledge' en español?", listOf("Velocidad", "Conocimiento", "Ventana", "Juego"), 1, "Lo adquieres estudiando.", "Knowledge = Conocimiento."),
            mc("le_1_2", "ingles", "¿Cómo se dice '¡Sigue adelante!' en inglés?", listOf("Go sleep", "Keep going!", "Sit down", "Close it"), 1, "Frase motivadora.", "'Keep going!' anima a continuar esforzándose."),
            mc("le_1_3", "ingles", "¿Cuál es la traducción de 'Challenge'?", listOf("Desafío", "Cuaderno", "Ciudad", "Profesor"), 0, "En los juegos hay muchos.", "Challenge = Desafío / Reto."),
        ),
        "eng_2" to listOf(
            mc("le_2_1", "ingles", "Completa: 'She ____ math every day.'", listOf("study", "studies", "studying", "studied"), 1, "Con he/she/it agrega -s/-es.", "En Present Simple, con tercera persona singular se usa 'studies'.", "Intermedio"),
            mc("le_2_2", "ingles", "¿Qué auxiliar se usa para preguntas en presente simple con 'she'?", listOf("Do", "Does", "Did", "Will"), 1, "Tercera persona singular.", "'Does she like coding?' usa 'Does'.", "Intermedio"),
            tf("le_2_3", "ingles", "'I am going to build an app' expresa un plan futuro.", true, "Going to = planes.", "'Going to' se utiliza para intenciones o planes definidos en el futuro.", "Intermedio"),
        ),
        "eng_3" to listOf(
            mc("le_3_1", "ingles", "Completa: 'Yesterday I ____ to the academy.'", listOf("go", "went", "goes", "going"), 1, "Pasado irregular de 'go'.", "El pasado simple de 'go' es 'went'.", "Intermedio"),
            mc("le_3_2", "ingles", "¿Qué significa 'Because'?", listOf("Pero", "Porque", "Aunque", "Entonces"), 1, "Sirve para dar una razón.", "Because = Porque."),
            mc("le_3_3", "ingles", "Elige la traducción correcta de 'We are learning English':", listOf("Estudiaremos inglés", "Estamos aprendiendo inglés", "Aprendimos inglés", "Ellos saben inglés"), 1, "Present Continuous (am/is/are + -ing).", "'We are learning' indica una acción ocurriendo ahora."),
        ),
        "eng_4" to listOf(
            mc("le_4_1", "ingles", "¿Qué frase es más educada para pedir ayuda?", listOf("Help me now.", "Could you help me, please?", "You help.", "Give answer."), 1, "Usa 'Could' y 'please'.", "'Could you help me, please?' es formal y cortés."),
            mc("le_4_2", "ingles", "Completa: 'They have lived here ____ 2020.'", listOf("for", "since", "at", "in"), 1, "Punto exacto en el tiempo.", "Usa 'since' con una fecha o año específico y 'for' con una duración.", "Intermedio"),
            tf("le_4_3", "ingles", "La palabra 'actually' significa 'en realidad', no 'actualmente'.", true, "Es un falso amigo clásico.", "'Actually' = en realidad; 'currently' = actualmente.", "Intermedio"),
        ),
        "eng_5" to listOf(
            mc("le_5_1", "ingles", "Completa: 'If I study hard, I ____ pass the exam.'", listOf("will", "was", "did", "had"), 0, "Primer condicional (If + present, will + verb).", "El primer condicional expresa consecuencias reales probables.", "Avanzado"),
            mc("le_5_2", "ingles", "¿Qué significa el phrasal verb 'Give up'?", listOf("Rendirse", "Acelerar", "Escribir", "Despertar"), 0, "Never give up!", "'Give up' significa rendirse o dejar de intentar.", "Avanzado"),
            mc("le_5_3", "ingles", "Elige la opción correcta: 'This game is ____ than the old one.'", listOf("good", "better", "best", "more good"), 1, "Comparativo irregular de 'good'.", "El comparativo de 'good' es 'better' y el superlativo es 'best'.", "Avanzado"),
        ),

        // ==================== TECNOLOGÍA ====================
        "tech_1" to listOf(
            mc("lt_1_1", "tecnologia", "¿Qué componente es el 'cerebro' que procesa las instrucciones?", listOf("RAM", "CPU", "SSD", "Teclado"), 1, "Siglas de Central Processing Unit.", "La CPU ejecuta los cálculos y órdenes del sistema."),
            mc("lt_1_2", "tecnologia", "¿Qué protocolo cifra tu conexión para navegar seguro en sitios web?", listOf("HTTP", "HTTPS", "USB", "HTML"), 1, "La 'S' significa Seguro.", "HTTPS protege los datos enviados entre tu navegador y el servidor."),
            tf("lt_1_3", "tecnologia", "La memoria RAM guarda temporalmente los datos de las apps abiertas para acceder rápido.", true, "Se vacía al apagar el equipo.", "La RAM es rápida y volátil; el almacenamiento permanente va en SSD o HDD."),
        ),
        "tech_2" to listOf(
            mc("lt_2_1", "tecnologia", "¿Qué es el phishing?", listOf("Un tipo de impresora", "Un engaño para robar contraseñas o datos", "Un lenguaje de diseño", "Un satélite"), 1, "Suele llegar por correos o enlaces falsos.", "El phishing suplanta sitios o marcas para engañar al usuario.", "Avanzado"),
            mc("lt_2_2", "tecnologia", "¿Para qué sirve activar 2FA (autenticación en dos pasos)?", listOf("Acelerar el WiFi", "Agregar una capa extra de seguridad a tus cuentas", "Ahorrar batería", "Cambiar el idioma"), 1, "Pide un código adicional.", "Aunque alguien sepa tu clave, no puede entrar sin el segundo factor.", "Avanzado"),
            tf("lt_2_3", "tecnologia", "La Inteligencia Artificial aprende patrones a partir de grandes cantidades de datos.", true, "Entrenamiento de modelos.", "Los modelos de aprendizaje automático ajustan sus parámetros con ejemplos.", "Avanzado"),
        ),
        "tech_3" to listOf(
            mc("lt_3_1", "tecnologia", "¿Qué es el 'software' de una computadora?", listOf("La pantalla y teclado", "Los programas, apps y sistema operativo", "Los cables eléctricos", "La batería"), 1, "Es la parte intangible.", "El software son las instrucciones lógicas que ejecuta el hardware."),
            mc("lt_3_2", "tecnologia", "¿Qué hace un sistema operativo como Android o Linux?", listOf("Solo reproduce música", "Administra hardware, memoria y aplicaciones", "Solo edita fotos", "Reemplaza el WiFi"), 1, "Es el gestor central.", "El sistema operativo coordina los recursos del dispositivo y ejecuta apps."),
            mc("lt_3_3", "tecnologia", "¿Cuál unidad representa mayor almacenamiento?", listOf("1 KB", "1 MB", "1 GB", "1 TB"), 3, "Terabyte.", "1 TB equivale aproximadamente a 1,024 GB."),
        ),
        "tech_4" to listOf(
            mc("lt_4_1", "tecnologia", "¿Qué significa trabajar 'en la nube' (Cloud)?", listOf("Guardar en servidores remotos por Internet", "Usar solo USB", "No tener pantalla", "Apagar el router"), 0, "Puedes acceder desde varios dispositivos.", "La nube permite almacenar y procesar datos en servidores conectados a Internet.", "Intermedio"),
            mc("lt_4_2", "tecnologia", "¿Qué dispositivo conecta tu casa u oficina con Internet?", listOf("Router", "Monitor", "Escáner", "Micrófono"), 0, "Reparte la señal WiFi.", "El router gestiona el tráfico entre tu red local e Internet.", "Intermedio"),
            tf("lt_4_3", "tecnologia", "La copia de seguridad (backup) ayuda a recuperar archivos si el dispositivo se pierde o daña.", true, "Prevención digital.", "Mantener copias de seguridad evita perder proyectos y documentos importantes.", "Intermedio"),
        ),
        "tech_5" to listOf(
            mc("lt_5_1", "tecnologia", "¿Qué es el sistema binario que usan las computadoras?", listOf("Números del 0 al 9", "Solo ceros (0) y unos (1)", "Letras A-Z", "Colores RGB"), 1, "Dos estados: apagado y encendido.", "Todo dato digital se representa internamente como secuencias de bits (0 y 1).", "Avanzado"),
            mc("lt_5_2", "tecnologia", "¿Qué es una contraseña fuerte?", listOf("123456", "Tu nombre y año", "Larga, única y con letras, números y símbolos", "La misma en todas tus apps"), 2, "Difícil de adivinar.", "Las contraseñas largas y únicas protegen contra ataques de fuerza bruta.", "Avanzado"),
            mc("lt_5_3", "tecnologia", "¿Qué significa IoT (Internet de las Cosas)?", listOf("Objetos físicos conectados a Internet", "Un tipo de virus", "Solo videojuegos", "Correo antiguo"), 0, "Ej: relojes y focos inteligentes.", "IoT interconecta sensores y electrodomésticos a través de la red.", "Avanzado"),
        ),
    )

    fun questionsForLesson(lessonId: String, subjectId: String): List<InteractiveQuestion> {
        val exact = byLesson[lessonId] ?: LessonBankExtra.extraByLesson[lessonId]
        if (!exact.isNullOrEmpty()) return exact
        // Fallback for custom admin lessons: real questions from that subject's ExamBank!
        val pool = ExamBank.allQuestions.filter { it.subjectId == subjectId }.ifEmpty { ExamBank.allQuestions }
        return pool.shuffled().take(3)
    }

    const val MIN_PASS_CORRECT = 2
}
