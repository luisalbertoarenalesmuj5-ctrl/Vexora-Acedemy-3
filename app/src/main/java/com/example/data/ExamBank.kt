package com.example.data

import com.example.model.InteractiveQuestion
import com.example.model.QuestionType

/**
 * Banco profesional ampliado de 80 exámenes y preguntas interactivas para Vexora Academy
 * (10 preguntas por academia across Básico, Intermedio y Avanzado).
 */
object ExamBank {
    val allQuestions: List<InteractiveQuestion> = listOf(
        // ============================================================
        // A. PROGRAMACIÓN (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_prog_1", "programacion",
            "¿Qué etiqueta HTML crea el título principal más grande?",
            QuestionType.MULTIPLE_CHOICE, listOf("<p>", "<h1>", "<div>", "<title>"), 1,
            explanation = "<h1> representa el encabezado de nivel 1, el más importante y grande por defecto en HTML.",
            hint = "Significa Heading 1.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_prog_2", "programacion",
            "En Python, la indentación (espacios al inicio) define bloques de código.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "A diferencia de Java o C++ que usan llaves {}, Python usa indentación obligatoria para delimitar bloques.",
            hint = "¿Python usa llaves o espacios?", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_prog_3", "programacion",
            "Escribe la palabra clave de Python usada para definir una función:",
            QuestionType.WRITTEN, correctText = "def",
            explanation = "En Python usamos 'def nombre_funcion():' para crear funciones reutilizables.",
            hint = "Son las primeras 3 letras de 'definir'.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_prog_4", "programacion",
            "¿Qué propiedad CSS cambia el color de fondo de un elemento?",
            QuestionType.MULTIPLE_CHOICE, listOf("color", "font-bg", "background-color", "fill-style"), 2,
            explanation = "La propiedad 'background-color' define el color de fondo; 'color' solo cambia el color del texto.",
            hint = "Literalmente 'color de fondo' en inglés.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_prog_5", "programacion",
            "En JavaScript, ¿cuál palabra clave declara una constante que no se puede reasignar?",
            QuestionType.MULTIPLE_CHOICE, listOf("var", "let", "const", "fixed"), 2,
            explanation = "'const' crea una referencia inmutable (no permite reasignación), ideal para valores fijos.",
            hint = "Abreviatura de 'constant'.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_prog_6", "programacion",
            "¿Qué comando SQL se utiliza para consultar registros de una tabla?",
            QuestionType.MULTIPLE_CHOICE, listOf("FETCH", "SELECT", "READ", "PULL"), 1,
            explanation = "SELECT columnas FROM tabla WHERE condición permite obtener registros desde una base de datos relacional.",
            hint = "Significa 'seleccionar' en inglés.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_prog_7", "programacion",
            "En Git, 'git commit' guarda una instantánea confirmada de tus cambios en el repositorio local.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "'git add' prepara los cambios y 'git commit' los registra permanentemente en el historial local.",
            hint = "Es el paso después de git add.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_prog_8", "programacion",
            "¿Cuál es la complejidad temporal de una búsqueda binaria en una lista ordenada de n elementos?",
            QuestionType.MULTIPLE_CHOICE, listOf("O(1)", "O(log n)", "O(n)", "O(n²)"), 1,
            explanation = "En cada paso la búsqueda binaria descarta la mitad del arreglo, por lo que tarda log₂(n) comparaciones.",
            hint = "Divide el espacio de búsqueda a la mitad en cada paso.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_prog_9", "programacion",
            "En programación orientada a objetos, ¿cómo se llama ocultar los detalles internos y exponer solo una interfaz?",
            QuestionType.MULTIPLE_CHOICE, listOf("Herencia", "Encapsulamiento", "Compilación", "Recursión"), 1,
            explanation = "El encapsulamiento protege el estado interno de un objeto usando modificadores como private y métodos públicos.",
            hint = "Piensa en meter datos dentro de una 'cápsula'.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_prog_10", "programacion",
            "¿Qué código HTTP indica que un recurso solicitado NO fue encontrado en el servidor?",
            QuestionType.WRITTEN, correctText = "404",
            explanation = "404 Not Found indica que el servidor responde, pero la ruta o recurso no existe.",
            hint = "Es el error más famoso de la web (cuatrocientos cuatro).", difficulty = "Avanzado"
        ),

        // ============================================================
        // B. MATEMÁTICAS (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_math_1", "matematicas",
            "¿Cuál es el valor de x en la ecuación 2x + 6 = 14?",
            QuestionType.MULTIPLE_CHOICE, listOf("x = 3", "x = 4", "x = 5", "x = 8"), 1,
            explanation = "Restamos 6 en ambos lados: 2x = 8. Luego dividimos entre 2: x = 4. Comprobación: 2(4)+6 = 14.",
            hint = "Primero pasa el +6 restando al otro lado.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_math_2", "matematicas",
            "¿Cuánto es el 25% de 200?",
            QuestionType.MULTIPLE_CHOICE, listOf("25", "40", "50", "75"), 2,
            explanation = "25% equivale a 1/4. Dividir 200 entre 4 nos da 50.",
            hint = "25% es la cuarta parte del total.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_math_3", "matematicas",
            "En un triángulo rectángulo con catetos 3 y 4, la hipotenusa mide 5.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Por Pitágoras: 3² + 4² = 9 + 16 = 25, y la raíz cuadrada de 25 es 5.",
            hint = "Usa a² + b² = c².", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_math_4", "matematicas",
            "Escribe el resultado de 12 × 8:",
            QuestionType.WRITTEN, correctText = "96",
            explanation = "12 × 8 = (10 × 8) + (2 × 8) = 80 + 16 = 96.",
            hint = "10 × 8 = 80, súmale 16.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_math_5", "matematicas",
            "¿Cuánto es 3/4 + 1/4?",
            QuestionType.MULTIPLE_CHOICE, listOf("4/8", "1", "3/8", "2/4"), 1,
            explanation = "Con igual denominador se suman los numeradores: (3+1)/4 = 4/4 = 1.",
            hint = "Suma los números de arriba y mantén el 4 abajo.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_math_6", "matematicas",
            "¿Cuál es el área de un triángulo de base 10 cm y altura 6 cm?",
            QuestionType.MULTIPLE_CHOICE, listOf("60 cm²", "30 cm²", "16 cm²", "24 cm²"), 1,
            explanation = "Área = (base × altura) / 2 = (10 × 6) / 2 = 30 cm².",
            hint = "No olvides dividir entre 2.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_math_7", "matematicas",
            "¿Cuál es el promedio (media aritmética) de 8, 10, 12 y 10?",
            QuestionType.WRITTEN, correctText = "10",
            explanation = "Suma = 8+10+12+10 = 40. Dividido entre 4 datos: 40 / 4 = 10.",
            hint = "Suma todos los valores y divide entre 4.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_math_8", "matematicas",
            "La suma de los ángulos internos de cualquier triángulo en geometría euclidiana es 180°.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Todo triángulo plano tiene ángulos internos que suman exactamente 180 grados.",
            hint = "Piensa en un triángulo equilátero: 60° + 60° + 60°.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_math_9", "matematicas",
            "¿Cuál es el valor de log₁₀(1000)?",
            QuestionType.MULTIPLE_CHOICE, listOf("2", "3", "10", "100"), 1,
            explanation = "Preguntamos a qué exponente elevar 10 para obtener 1000: 10³ = 1000, así que log₁₀(1000) = 3.",
            hint = "Cuenta cuántos ceros tiene 1000.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_math_10", "matematicas",
            "¿Cuál es la derivada de f(x) = 3x² respecto a x?",
            QuestionType.MULTIPLE_CHOICE, listOf("3x", "6x", "x³", "6"), 1,
            explanation = "Por la regla de la potencia, d/dx(a·xⁿ) = a·n·xⁿ⁻¹ = 3·2·x¹ = 6x.",
            hint = "Multiplica el exponente 2 por el coeficiente 3 y réstale 1 al exponente.", difficulty = "Avanzado"
        ),

        // ============================================================
        // C. COMUNICACIÓN Y LENGUAJE (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_lang_1", "comunicacion",
            "¿Cuál palabra es esdrújula y SIEMPRE lleva tilde?",
            QuestionType.MULTIPLE_CHOICE, listOf("Canción", "Árbol", "Música", "Reloj"), 2,
            explanation = "Mú-si-ca tiene la sílaba tónica en la antepenúltima posición, por lo que es esdrújula y siempre se tilda.",
            hint = "Cuenta las sílabas desde el final: 3ra posición.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_lang_2", "comunicacion",
            "Un antónimo de 'valiente' es 'cobarde'.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Los antónimos expresan significados opuestos; valiente y cobarde son opuestos.",
            hint = "Antónimo = contrario.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_lang_3", "comunicacion",
            "¿Cuál es un sinónimo preciso de 'efímero'?",
            QuestionType.MULTIPLE_CHOICE, listOf("Eterno", "Pasajero", "Inmenso", "Ruidoso"), 1,
            explanation = "'Efímero' significa que dura muy poco tiempo; su sinónimo directo es 'pasajero' o 'fugaz'.",
            hint = "Algo que desaparece rápido.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_lang_4", "comunicacion",
            "¿En qué oración está correctamente usada la palabra 'había'?",
            QuestionType.MULTIPLE_CHOICE, listOf("Habían muchas personas", "Había muchas personas", "A habían libros", "Habían un gato"), 1,
            explanation = "El verbo impersonal 'haber' indicando existencia se conjuga siempre en singular: 'Había muchas personas'.",
            hint = "Cuando indica existencia, nunca se pluraliza.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_lang_5", "comunicacion",
            "¿Qué figura literaria compara dos elementos usando 'como' o 'cual'?",
            QuestionType.MULTIPLE_CHOICE, listOf("Metáfora", "Símil", "Hipérbole", "Aliteración"), 1,
            explanation = "El símil (comparación) usa nexos como 'como', 'parece' o 'cual'. Ej: 'Sus ojos brillaban como estrellas'.",
            hint = "Es una comparación explícita.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_lang_6", "comunicacion",
            "Las palabras agudas llevan tilde cuando terminan en n, s o vocal.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Ejemplos: canción (n), compás (s), café (vocal). En cambio 'reloj' no se tilda porque termina en j.",
            hint = "Recuerda la regla N-S-Vocal.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_lang_7", "comunicacion",
            "Escribe el nombre del autor de la novela 'Don Quijote de la Mancha' (solo apellido principal):",
            QuestionType.WRITTEN, correctText = "Cervantes",
            explanation = "Miguel de Cervantes Saavedra publicó la primera parte en 1605, obra cumbre de la literatura española.",
            hint = "Miguel de...", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_lang_8", "comunicacion",
            "¿Qué tipo de conector es 'sin embargo'?",
            QuestionType.MULTIPLE_CHOICE, listOf("Aditivo", "Adversativo", "Causal", "Temporal"), 1,
            explanation = "'Sin embargo' introduce una oposición o contraste respecto a la idea anterior, por eso es adversativo.",
            hint = "Indica contraste, similar a 'pero'.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_lang_9", "comunicacion",
            "¿Qué novela le valió a Miguel Ángel Asturias (Guatemala) reconocimiento mundial y el Nobel de Literatura?",
            QuestionType.MULTIPLE_CHOICE, listOf("Cien años de soledad", "El Señor Presidente", "Pedro Páramo", "Rayuela"), 1,
            explanation = "Miguel Ángel Asturias ganó el Premio Nobel de Literatura en 1967; 'El Señor Presidente' es una de sus obras maestras.",
            hint = "Obra cumbre guatemalteca sobre una dictadura.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_lang_10", "comunicacion",
            "¿Cuál oración contiene un diptongo en la palabra destacada?",
            QuestionType.MULTIPLE_CHOICE, listOf("Maíz", "Tierra", "Baúl", "Poeta"), 1,
            explanation = "En 'Tie-rra', la vocal cerrada (i) átona y la abierta (e) se pronuncian en la misma sílaba formando diptongo.",
            hint = "Busca dos vocales juntas en una sola sílaba.", difficulty = "Avanzado"
        ),

        // ============================================================
        // D. CIENCIAS NATURALES (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_sci_1", "ciencias_naturales",
            "¿Cuál es la fórmula química del agua?",
            QuestionType.MULTIPLE_CHOICE, listOf("CO₂", "H₂O", "O₂", "NaCl"), 1,
            explanation = "El agua está formada por 2 átomos de hidrógeno (H) y 1 de oxígeno (O): H₂O.",
            hint = "Dos hidrógenos y un oxígeno.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_sci_2", "ciencias_naturales",
            "Las mitocondrias producen la energía celular (ATP).",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Las mitocondrias actúan como las centrales energéticas de la célula mediante la respiración celular.",
            hint = "Son llamadas las 'fábricas de energía'.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_sci_3", "ciencias_naturales",
            "¿Qué planeta del sistema solar es conocido como el 'planeta rojo'?",
            QuestionType.WRITTEN, correctText = "Marte",
            explanation = "Marte luce rojizo debido al óxido de hierro abundante en su superficie.",
            hint = "Es el cuarto planeta desde el Sol.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_sci_4", "ciencias_naturales",
            "¿Qué proceso permite a las plantas convertir luz solar, agua y CO₂ en oxígeno y glucosa?",
            QuestionType.MULTIPLE_CHOICE, listOf("Respiración", "Fotosíntesis", "Digestión", "Ósmosis"), 1,
            explanation = "La fotosíntesis ocurre en los cloroplastos usando clorofila para capturar la energía solar.",
            hint = "'Foto' significa luz.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_sci_5", "ciencias_naturales",
            "¿Cuál es el órgano encargado de bombear sangre a todo el cuerpo humano?",
            QuestionType.MULTIPLE_CHOICE, listOf("Pulmón", "Corazón", "Hígado", "Riñón"), 1,
            explanation = "El corazón late unas 100,000 veces al día impulsando sangre rica en oxígeno a cada célula.",
            hint = "Pertenece al sistema circulatorio.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_sci_6", "ciencias_naturales",
            "Según la Segunda Ley de Newton, ¿cómo se calcula la fuerza?",
            QuestionType.MULTIPLE_CHOICE, listOf("F = m / a", "F = m × a", "F = d × t", "F = v / m"), 1,
            explanation = "La fuerza neta es igual a la masa por la aceleración (F = m·a), medida en Newtons (N).",
            hint = "Masa multiplicada por aceleración.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_sci_7", "ciencias_naturales",
            "En la tabla periódica, el símbolo químico 'Au' corresponde al oro.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "'Au' proviene del latín 'aurum', que significa oro.",
            hint = "Del latín 'aurum'.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_sci_8", "ciencias_naturales",
            "¿Cuál es el pH de una sustancia neutra como el agua pura?",
            QuestionType.WRITTEN, correctText = "7",
            explanation = "La escala de pH va de 0 (ácido) a 14 (básico); el punto medio neutro es 7.",
            hint = "Está justo a la mitad entre 0 y 14.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_sci_9", "ciencias_naturales",
            "¿Qué molécula transporta las instrucciones genéticas en todos los seres vivos celulares?",
            QuestionType.MULTIPLE_CHOICE, listOf("ADN", "Glucosa", "Hemoglobina", "Colesterol"), 0,
            explanation = "El ácido desoxirribonucleico (ADN) tiene estructura de doble hélice y codifica los genes.",
            hint = "Siglas de ácido desoxirribonucleico.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_sci_10", "ciencias_naturales",
            "¿Cuál es la velocidad aproximada de la luz en el vacío?",
            QuestionType.MULTIPLE_CHOICE, listOf("300 km/s", "3,000 km/s", "300,000 km/s", "30,000 km/s"), 2,
            explanation = "La luz viaja a unos 299,792 km/s (aproximadamente 300,000 km/s), el límite de velocidad cósmico.",
            hint = "Trescientos mil kilómetros por segundo.", difficulty = "Avanzado"
        ),

        // ============================================================
        // E. CIENCIAS SOCIALES (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_soc_1", "ciencias_sociales",
            "¿Qué civilización antigua inventó el concepto matemático del cero?",
            QuestionType.MULTIPLE_CHOICE, listOf("Griegos", "Romanos", "Mayas", "Vikingos"), 2,
            explanation = "La civilización maya desarrolló un sistema vigesimal posicional que incluía el cero mucho antes que Europa.",
            hint = "Es una gran civilización de Mesoamérica y Guatemala.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_soc_2", "ciencias_sociales",
            "La independencia de Guatemala se proclamó el 15 de septiembre de 1821.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "El 15 de septiembre de 1821 se firmó el Acta de Independencia de Centroamérica en la Ciudad de Guatemala.",
            hint = "Septiembre de 1821.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_soc_3", "ciencias_sociales",
            "¿Cuál es el océano más extenso de la Tierra?",
            QuestionType.MULTIPLE_CHOICE, listOf("Atlántico", "Índico", "Pacífico", "Ártico"), 2,
            explanation = "El océano Pacífico cubre aproximadamente un tercio de la superficie terrestre.",
            hint = "Baña las costas oeste de América.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_soc_4", "ciencias_sociales",
            "¿En qué departamento de Guatemala se encuentra la ciudad maya de Tikal?",
            QuestionType.WRITTEN, correctText = "Petén",
            explanation = "El Parque Nacional Tikal se ubica en el norteño departamento de Petén, Patrimonio Mundial de la UNESCO.",
            hint = "Es el departamento más grande del norte de Guatemala.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_soc_5", "ciencias_sociales",
            "¿Qué río es el más largo de América del Sur?",
            QuestionType.MULTIPLE_CHOICE, listOf("Orinoco", "Amazonas", "Paraná", "Magdalena"), 1,
            explanation = "El río Amazonas atraviesa la mayor selva tropical del planeta y es el río más caudaloso del mundo.",
            hint = "Da nombre a la gran selva sudamericana.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_soc_6", "ciencias_sociales",
            "El Popol Vuh es un libro sagrado de la cultura maya k'iche'.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "El Popol Vuh relata la creación del mundo y las leyendas heroicas del pueblo k'iche' en Guatemala.",
            hint = "Considerado la 'Biblia Maya'.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_soc_7", "ciencias_sociales",
            "¿En qué continente se encuentra Egipto y sus pirámides de Guiza?",
            QuestionType.MULTIPLE_CHOICE, listOf("Asia", "Europa", "África", "Oceanía"), 2,
            explanation = "Egipto está situado en el noreste de África, atravesado por el río Nilo.",
            hint = "El continente donde nace el río Nilo.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_soc_8", "ciencias_sociales",
            "¿En qué año llegó Cristóbal Colón a América?",
            QuestionType.WRITTEN, correctText = "1492",
            explanation = "El 12 de octubre de 1492 la expedición de Colón arribó a islas del Caribe, transformando la historia mundial.",
            hint = "Finales del siglo XV (mil cuatrocientos noventa y dos).", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_soc_9", "ciencias_sociales",
            "¿Qué acontecimiento histórico de 1789 difundió los principios de libertad, igualdad y fraternidad?",
            QuestionType.MULTIPLE_CHOICE, listOf("Revolución Industrial", "Revolución Francesa", "Primera Guerra Mundial", "Renacimiento"), 1,
            explanation = "La Revolución Francesa marcó el fin del absolutismo en Francia e impulsó la Declaración de los Derechos del Hombre.",
            hint = "Ocurrió en París con la toma de la Bastilla.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_soc_10", "ciencias_sociales",
            "¿Qué ciudad antigua de Guatemala fue capital del Reino de Guatemala hasta los terremotos de 1773?",
            QuestionType.MULTIPLE_CHOICE, listOf("Quetzaltenango", "Antigua Guatemala", "Cobán", "Huehuetenango"), 1,
            explanation = "Santiago de los Caballeros (hoy Antigua Guatemala) fue capital colonial hasta su traslado al Valle de la Ermita.",
            hint = "Famosa por su arco colonial y volcanes.", difficulty = "Avanzado"
        ),

        // ============================================================
        // F. INGLÉS (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_eng_1", "ingles",
            "¿Cómo se dice 'Ella estudia todos los días' en inglés?",
            QuestionType.MULTIPLE_CHOICE,
            listOf("She study every day", "She studies every day", "She studying every day", "She is study every day"), 1,
            explanation = "En presente simple con he/she/it, los verbos terminados en consonante + y cambian a -ies: studies.",
            hint = "Tercera persona singular en presente simple.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_eng_2", "ingles",
            "Escribe la traducción al inglés de 'conocimiento':",
            QuestionType.WRITTEN, correctText = "knowledge",
            explanation = "'Knowledge' significa conocimiento y su letra 'k' inicial es silenciosa al pronunciar.",
            hint = "Empieza con K y termina con -edge.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_eng_3", "ingles",
            "El pasado simple del verbo 'go' es 'went'.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "'Go' es un verbo irregular: go (presente) → went (pasado) → gone (participio).",
            hint = "Es uno de los verbos irregulares más comunes.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_eng_4", "ingles",
            "¿Cuál es la forma correcta de completar: 'They ___ playing soccer now'?",
            QuestionType.MULTIPLE_CHOICE, listOf("is", "am", "are", "be"), 2,
            explanation = "Con el pronombre plural 'they' usamos el auxiliar 'are' para formar el presente continuo.",
            hint = "Verbo 'to be' para plural.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_eng_5", "ingles",
            "¿Qué significa la expresión 'Piece of cake' en inglés?",
            QuestionType.MULTIPLE_CHOICE, listOf("Tengo hambre", "Algo muy fácil", "Es muy caro", "Buena suerte"), 1,
            explanation = "Es una frase idiomática muy común equivalente a 'pan comido' en español.",
            hint = "Equivale a 'pan comido'.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_eng_6", "ingles",
            "¿Cuál opción expresa un plan futuro correcto en inglés?",
            QuestionType.MULTIPLE_CHOICE,
            listOf("I am going to learn Python", "I going learn Python", "I will to learn Python", "I go learning Python"), 0,
            explanation = "La estructura 'be + going to + verbo base' se usa para planes e intenciones futuras.",
            hint = "Usa 'am going to' + verbo.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_eng_7", "ingles",
            "Escribe el plural irregular de 'child' (niño) en inglés:",
            QuestionType.WRITTEN, correctText = "children",
            explanation = "No se agrega 's'; el plural correcto de 'child' es 'children'.",
            hint = "Termina en -ren.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_eng_8", "ingles",
            "¿Cuál palabra es el opuesto (antónimo) de 'expensive'?",
            QuestionType.MULTIPLE_CHOICE, listOf("Heavy", "Cheap", "Fast", "Bright"), 1,
            explanation = "'Expensive' significa caro y 'cheap' significa barato.",
            hint = "Significa 'barato'.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_eng_9", "ingles",
            "¿Cuál oración usa correctamente el Second Conditional (situación hipotética)?",
            QuestionType.MULTIPLE_CHOICE,
            listOf("If I had wings, I would fly", "If I have wings, I would fly", "If I had wings, I will fly", "If I would have wings, I fly"), 0,
            explanation = "El Second Conditional usa 'If + pasado simple, would + verbo base'.",
            hint = "If + past simple, ... would + verb.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_eng_10", "ingles",
            "En 'I have lived in Guatemala since 2018', el uso de 'since' es correcto.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "'Since' se usa con un punto específico de inicio (2018); 'for' se usa con duraciones (for 8 years).",
            hint = "Since = desde un año o fecha exacta.", difficulty = "Avanzado"
        ),

        // ============================================================
        // G. TECNOLOGÍA (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_tech_1", "tecnologia",
            "¿Qué componente es la memoria temporal rápida de una computadora?",
            QuestionType.MULTIPLE_CHOICE, listOf("Disco duro", "RAM", "Monitor", "Fuente de poder"), 1,
            explanation = "La memoria RAM guarda temporalmente los datos de los programas activos para acceso ultrarrápido.",
            hint = "Random Access Memory.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_tech_2", "tecnologia",
            "Activar la autenticación en dos pasos (2FA) aumenta la ciberseguridad.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Incluso si alguien obtiene tu contraseña, necesitará el segundo factor para entrar.",
            hint = "Dos capas de protección siempre ayudan.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_tech_3", "tecnologia",
            "¿Qué siglas representan al 'cerebro' encargado de ejecutar instrucciones en una PC?",
            QuestionType.WRITTEN, correctText = "CPU",
            explanation = "CPU (Central Processing Unit) realiza los cálculos y controla las operaciones del sistema.",
            hint = "Tres letras: Unidad Central de Procesamiento.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_tech_4", "tecnologia",
            "¿Qué protocolo cifra la comunicación entre tu navegador y un sitio web seguro?",
            QuestionType.MULTIPLE_CHOICE, listOf("HTTP", "HTTPS", "FTP", "SMS"), 1,
            explanation = "HTTPS agrega una capa TLS/SSL que protege tus datos y contraseñas mientras viajan por Internet.",
            hint = "Lleva una 'S' de 'secure' al final.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_tech_5", "tecnologia",
            "¿Cómo se llama el engaño digital que busca robar tus contraseñas mediante correos o enlaces falsos?",
            QuestionType.MULTIPLE_CHOICE, listOf("Firewall", "Phishing", "Backup", "Caché"), 1,
            explanation = "El phishing suplanta bancos o redes conocidas para convencerte de entregar credenciales.",
            hint = "Suena como 'pesca' en inglés.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_tech_6", "tecnologia",
            "Una unidad SSD almacena datos más rápido que un disco duro mecánico HDD.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Las SSD no tienen partes móviles y usan memoria flash, ofreciendo velocidades muy superiores.",
            hint = "Sin discos giratorios = mucho más veloz.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_tech_7", "tecnologia",
            "¿Qué función cumple una dirección IP en una red?",
            QuestionType.MULTIPLE_CHOICE, listOf("Aumenta el brillo", "Identifica un dispositivo en la red", "Comprime fotos", "Elimina virus"), 1,
            explanation = "La dirección IP actúa como una dirección postal única para que los paquetes de datos lleguen al equipo correcto.",
            hint = "Es como el 'número de casa' en Internet.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_tech_8", "tecnologia",
            "¿Qué es un 'Firewall' (cortafuegos)?",
            QuestionType.MULTIPLE_CHOICE, listOf("Un teclado gamer", "Un sistema que filtra el tráfico de red", "Un tipo de RAM", "Un cable HDMI"), 1,
            explanation = "Un firewall bloquea accesos no autorizados mientras permite conexiones legítimas según reglas de seguridad.",
            hint = "Protege la frontera entre tu red e Internet.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_tech_9", "tecnologia",
            "¿Qué tipo de aprendizaje de IA entrena un modelo usando ejemplos ya etiquetados con su respuesta correcta?",
            QuestionType.MULTIPLE_CHOICE, listOf("Aprendizaje supervisado", "Compresión ZIP", "Enrutamiento DNS", "Renderizado 3D"), 0,
            explanation = "En el aprendizaje supervisado el modelo aprende de pares (entrada → etiqueta correcta) para predecir datos nuevos.",
            hint = "Tiene un 'supervisor' que le indica la respuesta correcta.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_tech_10", "tecnologia",
            "¿Cuántos bits conforman un byte en computación estándar?",
            QuestionType.WRITTEN, correctText = "8",
            explanation = "Un byte equivale a 8 bits y puede representar 256 valores distintos (desde 0 hasta 255).",
            hint = "Es una potencia de 2 menor que 16.", difficulty = "Intermedio"
        ),

        // ============================================================
        // H. FINANZAS Y EMPRENDIMIENTO (10 preguntas)
        // ============================================================
        InteractiveQuestion(
            "q_fin_1", "finanzas",
            "En la regla de presupuesto 50/30/20, ¿qué porcentaje se destina al ahorro o metas futuras?",
            QuestionType.MULTIPLE_CHOICE, listOf("10%", "20%", "30%", "50%"), 1,
            explanation = "50% va a necesidades esenciales, 30% a deseos personales y 20% a ahorro o metas.",
            hint = "Es el último número de la regla.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_fin_2", "finanzas",
            "El fondo de emergencia sirve para cubrir imprevistos sin tener que endeudarte.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Se recomienda acumular de 3 a 6 meses de gastos básicos como respaldo financiero.",
            hint = "Es tu colchón de seguridad financiera.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_fin_3", "finanzas",
            "Si tus ingresos son 800 y tus gastos son 550, escribe cuánto te queda disponible:",
            QuestionType.WRITTEN, correctText = "250",
            explanation = "Saldo disponible = Ingresos − Gastos = 800 − 550 = 250.",
            hint = "Resta 550 a 800.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_fin_4", "finanzas",
            "¿Qué característica define al interés compuesto?",
            QuestionType.MULTIPLE_CHOICE, listOf("No genera ganancia", "Genera intereses sobre el capital más intereses acumulados", "Solo dura un día", "Es igual al simple"), 1,
            explanation = "Reinvertir los intereses acelera el crecimiento de tu ahorro a largo plazo.",
            hint = "Interés sobre interés.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_fin_5", "finanzas",
            "¿Qué es lo más recomendable para evitar pagar intereses en una tarjeta de crédito?",
            QuestionType.MULTIPLE_CHOICE, listOf("Pagar solo el mínimo", "Pagar el saldo total cada mes a tiempo", "Ignorar el estado de cuenta", "Sacar más tarjetas"), 1,
            explanation = "Pagar el total antes de la fecha límite evita cargos por intereses y construye buen historial.",
            hint = "Cancela todo lo consumido en el mes.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_fin_6", "finanzas",
            "Un MVP (Producto Mínimo Viable) permite probar una idea de negocio rápido y con menor costo.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "El MVP valida si los clientes realmente valoran tu solución antes de invertir grandes recursos.",
            hint = "Ideal para empezar a emprender.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_fin_7", "finanzas",
            "¿Qué significa 'diversificar' al invertir?",
            QuestionType.MULTIPLE_CHOICE, listOf("Invertir todo en una sola opción", "Distribuir el dinero entre distintas opciones para reducir el riesgo", "Gastar todo", "No investigar"), 1,
            explanation = "Diversificar evita depender de un solo activo y ayuda a equilibrar el riesgo.",
            hint = "No pongas todos los huevos en una sola canasta.", difficulty = "Avanzado"
        ),
        InteractiveQuestion(
            "q_fin_8", "finanzas",
            "¿Cómo se llama el fenómeno por el que los precios suben y el dinero pierde poder de compra con el tiempo?",
            QuestionType.MULTIPLE_CHOICE, listOf("Ahorro", "Inflación", "Marketing", "Dividendo"), 1,
            explanation = "La inflación reduce cuánto puedes comprar con la misma cantidad de dinero si no genera rendimiento.",
            hint = "Empieza con 'I' y suena a 'inflar' precios.", difficulty = "Intermedio"
        ),
        InteractiveQuestion(
            "q_fin_9", "finanzas",
            "¿Cuál es un buen hábito para evitar compras impulsivas?",
            QuestionType.MULTIPLE_CHOICE, listOf("Esperar 24 horas antes de comprar", "Comprar inmediatamente", "No revisar el presupuesto", "Endeudarse siempre"), 0,
            explanation = "Tomarse un día para pensar ayuda a distinguir un deseo momentáneo de una necesidad real.",
            hint = "Date tiempo para evaluar si lo necesitas.", difficulty = "Básico"
        ),
        InteractiveQuestion(
            "q_fin_10", "finanzas",
            "Debes desconfiar de cualquier oferta que prometa ganancias enormes y garantizadas sin ningún riesgo.",
            QuestionType.TRUE_FALSE, listOf("Verdadero", "Falso"), 0,
            explanation = "Toda inversión legítima implica algún nivel de riesgo; las ganancias 'mágicas' suelen ser estafas.",
            hint = "Si suena demasiado bueno para ser cierto...", difficulty = "Avanzado"
        ),
    )
}
