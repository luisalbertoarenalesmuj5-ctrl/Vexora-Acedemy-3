package com.example.data

import com.example.model.InteractiveQuestion
import com.example.model.QuestionType

/**
 * Desafíos jugables adicionales para las lecciones 6-8 de cada academia
 * y las 8 lecciones completas de Finanzas y Emprendimiento (87 preguntas).
 */
internal object LessonBankExtra {

    private fun mc(
        id: String,
        subjectId: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        hint: String,
        explanation: String,
        difficulty: String = "Intermedio",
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
        difficulty: String = "Intermedio",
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

    val extraByLesson: Map<String, List<InteractiveQuestion>> = mapOf(
        // ==================== PROGRAMACIÓN 6..8 ====================
        "prog_6" to listOf(
            mc("lp_6_1", "programacion", "¿Qué es un algoritmo en programación?", listOf("Un monitor gamer", "Una secuencia ordenada y finita de pasos", "Un error del sistema", "Una fuente de letra"), 1, "Resuelve un problema paso a paso.", "Un algoritmo tiene entrada, proceso y salida bien definidos."),
            mc("lp_6_2", "programacion", "En un diagrama de flujo, ¿qué figura representa una decisión o condición?", listOf("Círculo", "Rectángulo", "Rombo", "Triángulo"), 2, "De ella salen ramas Sí / No.", "El rombo evalúa una condición lógica en los diagramas de flujo."),
            tf("lp_6_3", "programacion", "Todo buen algoritmo debe tener pasos claros, ordenados y un final definido.", true, "Debe ser finito y preciso.", "Si un algoritmo nunca termina o es ambiguo, no resuelve correctamente el problema."),
        ),
        "prog_7" to listOf(
            mc("lp_7_1", "programacion", "¿Qué comando de Git guarda una instantánea confirmada de tus cambios locales?", listOf("git commit", "git delete", "git paint", "git format"), 0, "Registra tu progreso en el historial.", "git commit crea un punto de guardado local al que puedes volver luego."),
            mc("lp_7_2", "programacion", "¿Para qué sirven las ramas (branches) en Git?", listOf("Para apagar la PC", "Para probar cambios sin afectar la versión principal", "Para subir imágenes", "Para borrar cuentas"), 1, "Aíslan tu trabajo nuevo.", "Las ramas permiten desarrollar funciones o corregir errores de forma segura."),
            mc("lp_7_3", "programacion", "¿Qué comando sube tus commits locales al repositorio remoto en GitHub?", listOf("git down", "git push", "git print", "git close"), 1, "Literalmente 'empujar' en inglés.", "git push envía los commits confirmados a la nube."),
        ),
        "prog_8" to listOf(
            mc("lp_8_1", "programacion", "¿Qué elementos hacen mucho más efectivo un prompt para IA?", listOf("Solo una palabra", "Contexto, objetivo claro y formato esperado", "Escribir sin espacios", "Solo signos"), 1, "Dale detalles concretos a la IA.", "Especificar rol, contexto y salida esperada mejora drásticamente la respuesta.", "Avanzado"),
            tf("lp_8_2", "programacion", "Conviene verificar los datos importantes o código generado por una IA antes de usarlo en producción.", true, "La IA puede cometer errores.", "Revisar y probar siempre garantiza seguridad y precisión en tus proyectos.", "Avanzado"),
            mc("lp_8_3", "programacion", "¿Qué significan las siglas LLM en Inteligencia Artificial?", listOf("Local Link Manager", "Large Language Model (Modelo Grande de Lenguaje)", "Light Logic Machine", "Linux Loop Mode"), 1, "Son modelos entrenados con texto.", "Los LLM comprenden y generan lenguaje humano y código a partir de patrones aprendidos.", "Avanzado"),
        ),

        // ==================== MATEMÁTICAS 6..8 ====================
        "math_6" to listOf(
            mc("lm_6_1", "matematicas", "Si 4 cuadernos cuestan 20, ¿cuánto cuestan 7 cuadernos?", listOf("28", "32", "35", "40"), 2, "Cada cuaderno cuesta 5.", "20 ÷ 4 = 5 por cuaderno → 7 × 5 = 35.", "Básico"),
            mc("lm_6_2", "matematicas", "En una proporción directa, si una cantidad aumenta al doble, ¿qué pasa con la otra?", listOf("Se reduce a la mitad", "También aumenta al doble", "No cambia", "Se vuelve cero"), 1, "Ambas crecen juntas.", "Las magnitudes directamente proporcionales mantienen su razón constante.", "Básico"),
            tf("lm_6_3", "matematicas", "En una regla de tres inversa, cuando más trabajadores construyen un muro, tardan menos tiempo.", true, "Una sube y la otra baja.", "A mayor número de personas al mismo ritmo, menor tiempo requerido.", "Básico"),
        ),
        "math_7" to listOf(
            mc("lm_7_1", "matematicas", "En la función lineal y = mx + b, ¿qué representa la letra m?", listOf("La pendiente o inclinación", "El origen", "El perímetro", "El radio"), 0, "Indica cuánto sube o baja la recta.", "m es la pendiente: si m > 0 la recta sube de izquierda a derecha."),
            mc("lm_7_2", "matematicas", "En el punto (3, 7) del plano cartesiano, ¿cuál es el valor de x?", listOf("7", "3", "10", "4"), 1, "El par ordenado es (x, y).", "La primera coordenada siempre corresponde al eje horizontal X."),
            mc("lm_7_3", "matematicas", "¿En qué punto cruza el eje Y la recta y = 2x + 5?", listOf("(0, 2)", "(0, 5)", "(5, 0)", "(2, 5)"), 1, "Evalúa cuando x = 0.", "Al sustituir x = 0 se obtiene y = 5, por lo que el intercepto es (0, 5)."),
        ),
        "math_8" to listOf(
            mc("lm_8_1", "matematicas", "¿Qué representa gráficamente la solución de un sistema de ecuaciones lineales 2×2?", listOf("Un círculo", "El punto (x, y) donde se cruzan las dos rectas", "Solo el eje X", "Una curva infinita"), 1, "Ambas ecuaciones se cumplen ahí.", "La intersección cumple simultáneamente ambas ecuaciones.", "Avanzado"),
            mc("lm_8_2", "matematicas", "Si x + y = 10 y x - y = 2, ¿cuánto vale x?", listOf("4", "5", "6", "8"), 2, "Suma ambas ecuaciones.", "2x = 12 → x = 6 (y luego y = 4).", "Avanzado"),
            tf("lm_8_3", "matematicas", "Al resolver un sistema 2×2, debes comprobar que (x, y) funcione en ambas ecuaciones originales.", true, "Verificación final.", "Comprobar en ambas ecuaciones garantiza que no cometiste errores de signo.", "Avanzado"),
        ),

        // ==================== COMUNICACIÓN 6..8 ====================
        "lang_6" to listOf(
            mc("ll_6_1", "comunicacion", "¿Qué signo de puntuación se usa principalmente para separar elementos de una enumeración?", listOf("Signo de interrogación", "Coma (,)", "Paréntesis", "Guión"), 1, "Ejemplo: pan, leche, café.", "La coma ordena listas y marca pausas breves dentro de la oración.", "Básico"),
            mc("ll_6_2", "comunicacion", "¿Para qué se utilizan los dos puntos (:) en un texto?", listOf("Para finalizar un libro", "Para introducir una cita, explicación o lista", "Para gritar", "Para reemplazar la coma siempre"), 1, "Anuncian lo que sigue.", "Los dos puntos llaman la atención sobre la información que continúa.", "Básico"),
            tf("ll_6_3", "comunicacion", "Cambiar de lugar una coma puede modificar por completo el significado de una oración.", true, "Ej: 'No, espere' vs 'No espere'.", "La puntuación correcta asegura que el lector entienda tu intención exacta.", "Básico"),
        ),
        "lang_7" to listOf(
            mc("ll_7_1", "comunicacion", "¿Cuál es una característica clave de un buen orador?", listOf("Leer rápido sin mirar", "Mantener contacto visual y voz clara", "Ignorar al público", "Hablar en susurro"), 1, "Conecta con quienes te escuchan.", "La claridad, postura y contacto visual fortalecen cualquier presentación."),
            mc("ll_7_2", "comunicacion", "¿Qué debes hacer primero al participar en un debate respetuoso?", listOf("Interrumpir fuerte", "Escuchar activamente los argumentos del otro", "Burlarte de la idea contraria", "Cambiar de tema"), 1, "Escuchar permite responder mejor.", "El debate constructivo se basa en respeto, escucha y evidencia."),
            mc("ll_7_3", "comunicacion", "¿Cuál es la estructura básica de un discurso organizado?", listOf("Solo final", "Inicio, desarrollo y cierre", "Dos títulos", "Notas sueltas"), 1, "Igual que una buena historia.", "Presentar, argumentar y concluir hace tu mensaje fácil de recordar."),
        ),
        "lang_8" to listOf(
            mc("ll_8_1", "comunicacion", "¿Qué parte de una narración contiene el conflicto central?", listOf("Nudo o desarrollo", "Portada", "Índice", "Créditos"), 0, "Es el corazón de la historia.", "El nudo impulsa la acción antes de llegar al desenlace.", "Avanzado"),
            mc("ll_8_2", "comunicacion", "En escritura creativa, ¿qué hace más interesante a un personaje?", listOf("No tener emociones", "Tener motivaciones claras y evolución", "Repetir una sola palabra", "No participar"), 1, "Conecta emocionalmente.", "Las metas y conflictos vuelven creíble a cualquier protagonista.", "Avanzado"),
            tf("ll_8_3", "comunicacion", "En narrativa, mostrar emociones mediante acciones ('le temblaron las manos') suele atrapar más que solo nombrarlas.", true, "Técnica 'mostrar, no solo contar'.", "Los detalles sensoriales sumergen al lector dentro de la escena.", "Avanzado"),
        ),

        // ==================== CIENCIAS NATURALES 6..8 ====================
        "sci_6" to listOf(
            mc("ls_6_1", "ciencias_naturales", "¿Cuál es el símbolo químico del hierro en la tabla periódica?", listOf("Hi", "Fe", "Ir", "H"), 1, "Proviene del latín 'ferrum'.", "Fe representa al hierro; H es hidrógeno y O es oxígeno."),
            tf("ls_6_2", "ciencias_naturales", "En una reacción química, la masa total se conserva aunque las sustancias se transformen.", true, "Ley de conservación de la masa.", "Los átomos solo se reordenan para formar nuevas sustancias."),
            mc("ls_6_3", "ciencias_naturales", "¿Cuál de los siguientes es un cambio químico?", listOf("Cortar papel", "Derretir hielo", "Quemar madera", "Estirar una liga"), 2, "Forma sustancias nuevas irreversibles.", "La combustión transforma la madera en ceniza y gases nuevos."),
        ),
        "sci_7" to listOf(
            mc("ls_7_1", "ciencias_naturales", "¿Cuántos cromosomas tiene normalmente una célula humana somática?", listOf("12", "23", "46", "92"), 2, "Son 23 pares.", "23 provienen de la madre y 23 del padre: 46 en total.", "Avanzado"),
            mc("ls_7_2", "ciencias_naturales", "¿Qué son los genes?", listOf("Vitaminas", "Segmentos de ADN con instrucciones hereditarias", "Células sanguíneas", "Minerales"), 1, "Están dentro de los cromosomas.", "Los genes determinan características biológicas hereditarias.", "Avanzado"),
            tf("ls_7_3", "ciencias_naturales", "Un alelo recesivo necesita estar presente en dos copias para expresarse frente a uno dominante.", true, "El dominante se impone con una sola copia.", "Solo cuando ambos alelos son recesivos se manifiesta ese rasgo.", "Avanzado"),
        ),
        "sci_8" to listOf(
            mc("ls_8_1", "ciencias_naturales", "¿Qué significan las 3R del cuidado ambiental?", listOf("Romper, Retirar y Repetir", "Reducir, Reutilizar y Reciclar", "Regar, Recoger y Respetar", "Rayar, Reunir y Reservar"), 1, "Empieza reduciendo residuos.", "Las 3R disminuyen la contaminación y el desperdicio de recursos.", "Básico"),
            mc("ls_8_2", "ciencias_naturales", "¿Qué gas en exceso intensifica el efecto invernadero y el calentamiento global?", listOf("Oxígeno", "Dióxido de carbono (CO₂)", "Helio", "Neón"), 1, "Se libera al quemar combustibles fósiles.", "El exceso de CO₂ retiene más calor en la atmósfera terrestre.", "Básico"),
            tf("ls_8_3", "ciencias_naturales", "Ahorrar agua y electricidad en casa contribuye directamente a proteger los ecosistemas.", true, "Pequeños hábitos suman mucho.", "Menor consumo reduce la presión sobre los recursos naturales.", "Básico"),
        ),

        // ==================== CIENCIAS SOCIALES 6..8 ====================
        "soc_6" to listOf(
            mc("lso_6_1", "ciencias_sociales", "¿En qué año se aprobó la Declaración Universal de los Derechos Humanos?", listOf("1821", "1948", "1999", "1789"), 1, "Después de la Segunda Guerra Mundial.", "La ONU la proclamó en 1948 para proteger la dignidad humana."),
            mc("lso_6_2", "ciencias_sociales", "¿Cuál es un derecho humano fundamental?", listOf("La educación y la igualdad", "Tener un auto de lujo", "Nunca estudiar", "Ignorar las leyes"), 0, "Asegura una vida digna.", "Todas las personas tienen derecho a la vida, igualdad y educación."),
            tf("lso_6_3", "ciencias_sociales", "Los derechos humanos también van acompañados de deberes como respetar a los demás y cumplir las leyes.", true, "Convivencia ciudadana.", "La responsabilidad mutua permite que los derechos se respeten para todos."),
        ),
        "soc_7" to listOf(
            mc("lso_7_1", "ciencias_sociales", "¿Cuántos departamentos tiene actualmente Guatemala?", listOf("14", "18", "22", "28"), 2, "Pasa de 20.", "Guatemala está dividida administrativamente en 22 departamentos.", "Básico"),
            mc("lso_7_2", "ciencias_sociales", "¿Cuál es el instrumento musical nacional declarado símbolo patrio de Guatemala?", listOf("Guitarra", "Marimba", "Piano", "Violín"), 1, "Tiene teclas de hormigo.", "La marimba es un símbolo de identidad y cultura guatemalteca.", "Básico"),
            mc("lso_7_3", "ciencias_sociales", "¿Qué cuatro pueblos conviven en Guatemala?", listOf("Solo uno", "Maya, Ladino, Garífuna y Xinka", "Maya y Romano", "Inca y Azteca"), 1, "Riqueza multicultural.", "Guatemala es un país multiétnico, pluricultural y multilingüe.", "Básico"),
        ),
        "soc_8" to listOf(
            mc("lso_8_1", "ciencias_sociales", "¿En qué país inició la Revolución Industrial en el siglo XVIII?", listOf("Inglaterra", "Japón", "Brasil", "Egipto"), 0, "Allí nacieron las primeras fábricas textiles.", "Inglaterra lideró la industrialización gracias al vapor y el carbón.", "Avanzado"),
            mc("lso_8_2", "ciencias_sociales", "¿Qué invento transformó el transporte y las fábricas durante la Revolución Industrial?", listOf("Máquina de vapor", "Teléfono móvil", "Satélite", "Panel solar"), 0, "Impulsó trenes y barcos.", "La máquina de vapor permitió producir y viajar mucho más rápido.", "Avanzado"),
            tf("lso_8_3", "ciencias_sociales", "La Revolución Industrial impulsó el crecimiento de las ciudades modernas (urbanización).", true, "Muchos migraron del campo a las fábricas.", "Las industrias concentraron empleos y transformaron la vida urbana.", "Avanzado"),
        ),

        // ==================== INGLÉS 6..8 ====================
        "eng_6" to listOf(
            mc("le_6_1", "ingles", "¿Qué significa el conector 'however' en inglés?", listOf("Sin embargo", "Porque", "Primero", "También"), 0, "Expresa contraste.", "'However' introduce una idea opuesta o diferente."),
            mc("le_6_2", "ingles", "¿Qué significa 'therefore'?", listOf("Aunque", "Por lo tanto", "Nunca", "Antes"), 1, "Indica consecuencia o resultado.", "'I studied; therefore, I passed.'"),
            mc("le_6_3", "ingles", "Completa: '____ it was raining, we played soccer.'", listOf("Although", "Because", "Therefore", "And"), 0, "Significa 'aunque'.", "'Although' introduce una concesión o contraste."),
        ),
        "eng_7" to listOf(
            mc("le_7_1", "ingles", "¿Qué verbo modal usas para dar un consejo ('deberías')?", listOf("Must", "Should", "Can", "Did"), 1, "Ejemplo: You ____ practice daily.", "'Should' expresa una recomendación amable.", "Básico"),
            mc("le_7_2", "ingles", "Completa: 'I ____ speak Spanish and learn English.'", listOf("can", "mustn't", "did", "was"), 0, "Expresa habilidad.", "'Can' significa 'poder' o tener la capacidad de hacer algo.", "Básico"),
            tf("le_7_3", "ingles", "Después de 'can', 'should' y 'must' el verbo principal va en su forma base (sin 'to').", true, "Ej: She can code (no 'can to code').", "Los verbos modales siempre acompañan al verbo base.", "Básico"),
        ),
        "eng_8" to listOf(
            mc("le_8_1", "ingles", "Completa en Present Perfect: 'I ____ built three apps.'", listOf("have", "am", "was", "did"), 0, "Subject + have/has + participio.", "'I have built' conecta logros pasados con el presente.", "Avanzado"),
            mc("le_8_2", "ingles", "¿Cómo dirías '¿Alguna vez has visitado Tikal?' en inglés?", listOf("Have you ever visited Tikal?", "Did you ever visiting Tikal?", "Are you visit Tikal?", "You visit Tikal?"), 0, "Usa 'ever' en preguntas de experiencia.", "Present Perfect + 'ever' pregunta por experiencias de vida.", "Avanzado"),
            mc("le_8_3", "ingles", "En una entrevista, ¿qué significa 'I am a fast learner'?", listOf("Corro rápido", "Aprendo rápido", "Llego tarde", "No sé inglés"), 1, "Una fortaleza profesional muy común.", "'Fast learner' describe facilidad para adquirir nuevas habilidades.", "Avanzado"),
        ),

        // ==================== TECNOLOGÍA 6..8 ====================
        "tech_6" to listOf(
            mc("lt_6_1", "tecnologia", "¿Qué función cumple el DNS en Internet?", listOf("Subir el volumen", "Traducir nombres de sitios web a direcciones IP", "Limpiar la pantalla", "Cargar la batería"), 1, "Es la agenda telefónica de Internet.", "DNS convierte nombres fáciles como vexora.com en IPs numéricas."),
            mc("lt_6_2", "tecnologia", "¿Qué es un servidor?", listOf("Un teclado", "Una computadora que entrega datos o servicios a otros equipos", "Una memoria USB", "Un cable HDMI"), 1, "Responde las peticiones de tu app o navegador.", "Los servidores alojan páginas, apps, juegos y bases de datos."),
            tf("lt_6_3", "tecnologia", "El ancho de banda se relaciona con la cantidad de datos que pueden viajar por una red en cierto tiempo.", true, "Más ancho de banda = mayor capacidad.", "Permite descargas y streaming más fluidos."),
        ),
        "tech_7" to listOf(
            mc("lt_7_1", "tecnologia", "¿Qué enfoca principalmente el diseño UI (User Interface)?", listOf("Cables de red", "Colores, botones, tipografía y aspecto visual", "Velocidad del ventilador", "Copias de seguridad"), 1, "UI = cómo se ve la pantalla.", "Una UI clara guía la mirada y resalta acciones importantes."),
            mc("lt_7_2", "tecnologia", "¿Qué busca el diseño UX (User Experience)?", listOf("Que la app sea intuitiva, rápida y agradable de usar", "Usar solo letras pequeñas", "Ocultar botones", "Aumentar errores"), 0, "UX = cómo se siente usar la app.", "Buena UX reduce la fricción y ayuda al usuario a lograr su objetivo."),
            tf("lt_7_3", "tecnologia", "Un buen contraste entre texto y fondo mejora la legibilidad y accesibilidad de una aplicación.", true, "Clave para todos los usuarios.", "El contraste adecuado facilita leer en cualquier pantalla o luz."),
        ),
        "tech_8" to listOf(
            mc("lt_8_1", "tecnologia", "En un robot, ¿qué pieza funciona como sus 'ojos u oídos' para percibir el entorno?", listOf("Sensores", "Ruedas", "Batería", "Carcasa"), 0, "Miden luz, distancia o sonido.", "Los sensores convierten señales del mundo físico en datos eléctricos.", "Avanzado"),
            mc("lt_8_2", "tecnologia", "¿Qué componente se encarga de ejecutar el movimiento en un robot (motores, brazos)?", listOf("Actuadores", "Pantalla", "Cable USB", "Memoria caché"), 0, "Actúan sobre el entorno.", "Los actuadores transforman órdenes eléctricas en movimiento físico.", "Avanzado"),
            tf("lt_8_3", "tecnologia", "Un microcontrolador actúa como el 'cerebro' que procesa datos de los sensores y ordena acciones.", true, "Ejemplo: Arduino o ESP32.", "Recibe entradas, evalúa lógica y controla actuadores.", "Avanzado"),
        ),

        // ==================== FINANZAS Y EMPRENDIMIENTO 1..8 ====================
        "fin_1" to listOf(
            mc("lf_1_1", "finanzas", "Según la regla 50/30/20, ¿qué porcentaje se recomienda destinar al ahorro o metas?", listOf("5%", "10%", "20%", "50%"), 2, "Es la última cifra de la regla.", "50% necesidades, 30% deseos y 20% ahorro/metas futuras.", "Básico"),
            mc("lf_1_2", "finanzas", "En la regla 50/30/20, ¿a qué corresponde el 50%?", listOf("Lujos y videojuegos", "Necesidades esenciales", "Multas", "Solo regalos"), 1, "Lo básico para vivir y estudiar.", "Alimentación, vivienda, transporte y servicios básicos.", "Básico"),
            tf("lf_1_3", "finanzas", "Llevar un presupuesto te permite saber exactamente en qué gastas tu dinero cada mes.", true, "Control financiero personal.", "El presupuesto evita fugas de dinero y acelera tus metas.", "Básico"),
        ),
        "fin_2" to listOf(
            mc("lf_2_1", "finanzas", "¿Cuántos meses de gastos básicos se recomienda tener en un fondo de emergencia?", listOf("0 meses", "1 semana", "3 a 6 meses", "50 años"), 2, "Te da tranquilidad ante imprevistos.", "Cubre emergencias reales sin recurrir a deudas caras.", "Básico"),
            mc("lf_2_2", "finanzas", "¿Qué significa 'págate a ti mismo primero'?", listOf("Gastar todo al inicio", "Apartar tu ahorro apenas recibes un ingreso", "Pedir prestado", "No pagar cuentas"), 1, "Ahorra antes de gastar.", "Automatizar o separar primero tu ahorro asegura cumplir tus metas.", "Básico"),
            tf("lf_2_3", "finanzas", "Tener una meta con monto y fecha clara facilita mantener el hábito del ahorro.", true, "Ej: ahorrar para una laptop en 6 meses.", "Las metas concretas motivan mucho más que ahorrar sin propósito.", "Básico"),
        ),
        "fin_3" to listOf(
            mc("lf_3_1", "finanzas", "¿Cuál de los siguientes es un ejemplo de NECESIDAD?", listOf("Alimentación básica", "Skin cosmética de juego", "Reloj de lujo", "Suscripción que no usas"), 0, "Es esencial para vivir.", "Las necesidades son indispensables; los deseos son opcionales.", "Básico"),
            mc("lf_3_2", "finanzas", "¿Qué buen hábito ayuda a evitar compras impulsivas?", listOf("Comprar en 2 segundos", "Esperar 24 horas antes de decidir", "Ignorar el precio", "Pedir siempre a crédito"), 1, "Reflexiona antes de pagar.", "La regla de 24 horas frena gastos que no necesitas realmente.", "Básico"),
            mc("lf_3_3", "finanzas", "Si tus ingresos son 1,000 y tus gastos son 750, ¿cuánto saldo disponible te queda?", listOf("150", "250", "350", "1,750"), 1, "Resta gastos a ingresos.", "1,000 − 750 = 250 disponibles para ahorrar o invertir.", "Básico"),
        ),
        "fin_4" to listOf(
            mc("lf_4_1", "finanzas", "¿Qué diferencia al interés compuesto del interés simple?", listOf("No genera ganancias", "Calcula intereses sobre el capital más intereses anteriores", "Solo sirve un mes", "Siempre resta dinero"), 1, "Interés sobre interés.", "Reinvertir las ganancias hace crecer tu capital de forma acelerada."),
            tf("lf_4_2", "finanzas", "En el interés compuesto, empezar a ahorrar o invertir más temprano aumenta el resultado final.", true, "El tiempo es tu mayor aliado.", "Más periodos permiten más rondas de crecimiento compuesto."),
            mc("lf_4_3", "finanzas", "¿Qué pasa con el capital inicial en el interés simple?", listOf("El interés se calcula solo sobre el capital inicial", "Se borra cada año", "Se duplica cada día", "No existe"), 0, "Sin reinversión de intereses.", "En interés simple el monto ganado cada periodo es constante."),
        ),
        "fin_5" to listOf(
            mc("lf_5_1", "finanzas", "¿Qué ocurre si pagas el saldo TOTAL de tu tarjeta de crédito antes de la fecha límite?", listOf("Pagas el doble", "Evitas pagar intereses por esas compras", "Te bloquean la cuenta", "Pierdes historial"), 1, "Uso inteligente de tarjeta.", "Pagar el total cada mes te protege de intereses altos y mejora tu historial."),
            mc("lf_5_2", "finanzas", "¿Qué peligro tiene pagar únicamente el 'pago mínimo' de una tarjeta?", listOf("Desaparece la deuda", "La deuda se alarga y pagas mucho más en intereses", "Regalan dinero", "No afecta nada"), 1, "Los intereses se acumulan.", "Pagar solo el mínimo puede mantener una deuda durante años."),
            tf("lf_5_3", "finanzas", "Un buen historial crediticio te ayuda a obtener mejores condiciones en préstamos futuros.", true, "Refleja puntualidad de pago.", "Pagar a tiempo genera confianza ante bancos e instituciones."),
        ),
        "fin_6" to listOf(
            mc("lf_6_1", "finanzas", "¿Qué es un MVP (Producto Mínimo Viable) al emprender?", listOf("Una versión simple para probar tu idea con clientes reales", "El edificio más grande", "Un préstamo", "Un logotipo caro"), 0, "Valida antes de gastar mucho.", "El MVP reduce riesgos al comprobar si la gente realmente necesita tu solución."),
            mc("lf_6_2", "finanzas", "¿Qué debes calcular antes de fijar el precio de venta de un producto?", listOf("Solo tu edad", "Tus costos de producción y el valor percibido", "El color del cielo", "Nada"), 1, "Precio debe cubrir costos y dejar margen.", "Conocer tus costos evita vender con pérdidas."),
            tf("lf_6_3", "finanzas", "Un emprendimiento exitoso suele nacer al resolver una necesidad o problema real de las personas.", true, "Aporta valor concreto.", "Cuando solucionas un problema importante, los clientes valoran tu producto."),
        ),
        "fin_7" to listOf(
            mc("lf_7_1", "finanzas", "¿Por qué es clave definir tu 'público objetivo' en marketing?", listOf("Para ignorar clientes", "Para dirigir tus mensajes y soluciones a quienes más las necesitan", "Para subir gastos", "Para no vender"), 1, "Habla directo a tu cliente ideal.", "Conocer a tu público hace tu comunicación mucho más efectiva.", "Avanzado"),
            mc("lf_7_2", "finanzas", "¿Qué efecto suele tener una excelente atención al cliente?", listOf("El cliente regresa y recomienda tu negocio", "Pierdes ventas", "Se borra la marca", "Ninguno"), 0, "Recomendación boca a boca.", "La confianza y buen trato fidelizan a los clientes.", "Avanzado"),
            tf("lf_7_3", "finanzas", "Escuchar la retroalimentación de tus clientes ayuda a mejorar tu producto o servicio.", true, "Mejora continua.", "Los usuarios reales muestran qué funciona bien y qué conviene ajustar.", "Avanzado"),
        ),
        "fin_8" to listOf(
            mc("lf_8_1", "finanzas", "¿Qué significa 'diversificar' tus inversiones?", listOf("Poner todo en un solo lugar", "Repartir tu dinero en distintas opciones para reducir riesgo", "No ahorrar nunca", "Comprar por impulso"), 1, "No pongas todos los huevos en una canasta.", "La diversificación equilibra pérdidas y ganancias posibles.", "Avanzado"),
            mc("lf_8_2", "finanzas", "¿Qué efecto tiene la inflación sobre el dinero guardado sin rendimiento?", listOf("Aumenta su poder de compra", "Reduce lo que puedes comprar con la misma cantidad", "Lo convierte en oro", "No cambia nada"), 1, "Los precios suben con el tiempo.", "Invertir ayuda a proteger tu capital frente a la pérdida de poder adquisitivo.", "Avanzado"),
            tf("lf_8_3", "finanzas", "Conviene desconfiar de promesas de 'ganancias enormes y garantizadas sin ningún riesgo'.", true, "Señal típica de estafa.", "A mayor rendimiento prometido siempre existe mayor riesgo.", "Avanzado"),
        ),
    )
}
