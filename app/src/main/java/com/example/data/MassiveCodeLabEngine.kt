package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraEmerald
import com.example.ui.theme.VexoraGold
import com.example.ui.theme.VexoraPurple
import com.example.ui.theme.VexoraRose
import com.example.ui.theme.VexoraViolet

/**
 * 500,000-lesson deterministic, zero-memory-overhead Code-Only curriculum engine
 * covering Web development (HTML/CSS/JS/DOM/React/TS) and App development
 * (Kotlin/Jetpack Compose/Python/SQL/Full-Stack).
 */
data class CodeTrack(
    val id: String,
    val title: String,
    val shortName: String,
    val language: String,
    val category: String, // "Web" or "App"
    val startLesson: Int,
    val endLesson: Int,
    val color: Color,
    val concepts: List<String>,
)

data class GeneratedCodeLesson(
    val number: Int, // 1..500_000
    val track: CodeTrack,
    val title: String,
    val tier: String, // Básico, Intermedio, Avanzado, Experto, Ultra Experto
    val objective: String,
    val explanation: String,
    val starterCode: String,
    val requiredTokens: List<String>,
    val hint: String,
    val isWebPreviewable: Boolean,
    val xpReward: Int,
    val coinsReward: Int,
)

data class IdeTemplate(
    val id: String,
    val title: String,
    val language: String,
    val tag: String,
    val code: String,
)

object MassiveCodeLabEngine {
    const val TOTAL_CODE_LESSONS = 500_000
    const val LESSONS_PER_TRACK = 50_000

    val tracks: List<CodeTrack> = listOf(
        CodeTrack(
            id = "html5",
            title = "HTML5 & Semántica Web",
            shortName = "HTML5",
            language = "HTML",
            category = "Web",
            startLesson = 1,
            endLesson = 50_000,
            color = VexoraAmber,
            concepts = listOf(
                "Encabezados H1-H3", "Secciones semánticas", "Tarjetas de producto",
                "Formularios accesibles", "Botones de acción", "Navegación web",
                "Tablas responsivas", "Galerías visuales", "Listas ordenadas", "Footer profesional",
            ),
        ),
        CodeTrack(
            id = "css3",
            title = "CSS3, Flexbox & Grid",
            shortName = "CSS3",
            language = "CSS",
            category = "Web",
            startLesson = 50_001,
            endLesson = 100_000,
            color = VexoraElectricBlue,
            concepts = listOf(
                "Flexbox centrado", "CSS Grid moderno", "Gradientes neón",
                "Bordes cristalinos", "Animación hover", "Tipografía fluida",
                "Variables CSS", "Media Queries", "Sombras profundas", "Botones 3D",
            ),
        ),
        CodeTrack(
            id = "javascript",
            title = "JavaScript Interactivo",
            shortName = "JS",
            language = "JavaScript",
            category = "Web",
            startLesson = 100_001,
            endLesson = 150_000,
            color = VexoraGold,
            concepts = listOf(
                "Variables let y const", "Funciones flecha", "Contador dinámico",
                "Eventos click", "Arrays y map", "Filtros en vivo",
                "LocalStorage web", "Promesas async", "Temporizador JS", "Validación de inputs",
            ),
        ),
        CodeTrack(
            id = "webapp_dom",
            title = "Apps Web & DOM + APIs",
            shortName = "WebApp",
            language = "HTML",
            category = "Web",
            startLesson = 150_001,
            endLesson = 200_000,
            color = VexoraCyan,
            concepts = listOf(
                "App To-Do interactiva", "Mini calculadora DOM", "Buscador instantáneo",
                "Modal flotante", "Tema oscuro/claro", "Consumo JSON mock",
                "Barra de progreso UI", "Tabs dinámicos", "Notificación toast", "Dashboard escolar",
            ),
        ),
        CodeTrack(
            id = "react_ts",
            title = "TypeScript & React UI",
            shortName = "React",
            language = "JavaScript",
            category = "Web",
            startLesson = 200_001,
            endLesson = 250_000,
            color = VexoraViolet,
            concepts = listOf(
                "Componentes reutilizables", "Estado useState", "Props tipadas",
                "Listas con key", "Render condicional", "Efectos useEffect",
                "Formularios controlados", "Custom Hooks", "Context API", "Rutas SPA",
            ),
        ),
        CodeTrack(
            id = "kotlin",
            title = "Kotlin & Lógica de Apps",
            shortName = "Kotlin",
            language = "Kotlin",
            category = "App",
            startLesson = 250_001,
            endLesson = 300_000,
            color = VexoraPurple,
            concepts = listOf(
                "Val y var seguros", "Data classes", "Funciones de extensión",
                "Null safety ?", "When avanzado", "Colecciones filter/map",
                "Sealed interfaces", "Coroutines async", "StateFlow reactivo", "Testing unitario",
            ),
        ),
        CodeTrack(
            id = "compose",
            title = "Jetpack Compose Android",
            shortName = "Compose",
            language = "Kotlin",
            category = "App",
            startLesson = 300_001,
            endLesson = 350_000,
            color = VexoraEmerald,
            concepts = listOf(
                "Column y Row", "Surface y Card M3", "Botón interactivo",
                "LazyColumn veloz", "Estado remember", "Animación spring",
                "Navegación entre telas", "Formularios OutlinedTextField", "Tema oscuro M3", "Accesibilidad 48dp",
            ),
        ),
        CodeTrack(
            id = "python",
            title = "Python Backend & Scripts",
            shortName = "Python",
            language = "Python",
            category = "App",
            startLesson = 350_001,
            endLesson = 400_000,
            color = VexoraCyan,
            concepts = listOf(
                "Listas y diccionarios", "Funciones def", "Bucles for y while",
                "Comprensiones de lista", "Clases OOP", "Manejo try/except",
                "Lectura JSON", "Algoritmos de búsqueda", "API REST básica", "Automatización CLI",
            ),
        ),
        CodeTrack(
            id = "sql",
            title = "SQL & Bases de Datos",
            shortName = "SQL",
            language = "SQL",
            category = "App",
            startLesson = 400_001,
            endLesson = 450_000,
            color = VexoraRose,
            concepts = listOf(
                "SELECT y WHERE", "ORDER BY y LIMIT", "GROUP BY y COUNT",
                "INNER JOIN tablas", "INSERT seguro", "UPDATE controlado",
                "Índices rápidos", "Relaciones 1:N", "Subconsultas SQL", "Vistas analíticas",
            ),
        ),
        CodeTrack(
            id = "fullstack",
            title = "Arquitectura Full-Stack & Git",
            shortName = "FullStack",
            language = "JavaScript",
            category = "App",
            startLesson = 450_001,
            endLesson = 500_000,
            color = VexoraGold,
            concepts = listOf(
                "Rutas REST GET/POST", "Validación de datos", "Autenticación tokens",
                "Variables de entorno", "Git branch y merge", "Arquitectura MVVM",
                "Manejo de errores", "Paginación API", "Optimización caché", "Despliegue seguro",
            ),
        ),
    )

    private val scenarios = listOf(
        "para una app de estudio", "para un portafolio web", "para una tienda móvil",
        "para un panel de control", "para un registro escolar", "para un reto de lógica",
        "para un chat interactivo", "para una agenda diaria", "para un buscador rápido",
        "para un sistema de diplomas",
    )

    private val difficultyTiers = listOf(
        Triple("Básico", 25, 15),
        Triple("Intermedio", 35, 22),
        Triple("Avanzado", 45, 30),
        Triple("Experto", 60, 40),
        Triple("Ultra Experto", 80, 55),
    )

    fun trackForLesson(lessonNumber: Int): CodeTrack {
        val safe = lessonNumber.coerceIn(1, TOTAL_CODE_LESSONS)
        val idx = ((safe - 1) / LESSONS_PER_TRACK).coerceIn(0, tracks.lastIndex)
        return tracks[idx]
    }

    fun lessonAt(lessonNumber: Int): GeneratedCodeLesson {
        val num = lessonNumber.coerceIn(1, TOTAL_CODE_LESSONS)
        val track = trackForLesson(num)
        val local = num - track.startLesson // 0..49_999
        val concept = track.concepts[local % track.concepts.size]
        val scenario = scenarios[(local / track.concepts.size) % scenarios.size]
        val tierIdx = ((local * difficultyTiers.size) / LESSONS_PER_TRACK).coerceIn(0, difficultyTiers.lastIndex)
        val (tier, xp, coins) = difficultyTiers[tierIdx]
        val variant = (local / (track.concepts.size * scenarios.size)) + 1

        val (starter, tokens, hint, isWeb) = buildSnippet(track, concept, scenario, num, variant)
        return GeneratedCodeLesson(
            number = num,
            track = track,
            title = "$concept #$variant",
            tier = tier,
            objective = "Implementa y verifica $concept $scenario (Lección #$num).",
            explanation = "En el módulo **${track.title}** (nivel $tier), dominarás '$concept' aplicado $scenario. Edita el código, pruébalo en la consola en vivo y verifica tu solución para sumar XP real.",
            starterCode = starter,
            requiredTokens = tokens,
            hint = hint,
            isWebPreviewable = isWeb,
            xpReward = xp,
            coinsReward = coins,
        )
    }

    private data class SnippetSpec(
        val code: String,
        val tokens: List<String>,
        val hint: String,
        val isWeb: Boolean,
    )

    private fun buildSnippet(
        track: CodeTrack,
        concept: String,
        scenario: String,
        num: Int,
        variant: Int,
    ): SnippetSpec {
        return when (track.id) {
            "html5", "webapp_dom" -> {
                val safeTitle = "$concept • V$variant"
                SnippetSpec(
                    code = """<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8" />
  <style>
    body { font-family: system-ui, sans-serif; background: #071226; color: #f8fafc; padding: 20px; }
    .card { background: #10203d; border: 1px solid #38bdf8; border-radius: 16px; padding: 18px; }
    button { background: linear-gradient(90deg, #2563eb, #06b6d4); color: white; border: 0; border-radius: 10px; padding: 10px 16px; font-weight: bold; }
  </style>
</head>
<body>
  <section class="card">
    <h1>$safeTitle</h1>
    <p>Práctica #$num: $scenario</p>
    <button onclick="document.getElementById('out').innerText='¡Completado #$num!'">Probar acción</button>
    <p id="out"></p>
  </section>
</body>
</html>""",
                    tokens = listOf("<section", "<h1", "<button"),
                    hint = "Asegúrate de conservar <section>, <h1> y <button> en tu HTML.",
                    isWeb = true,
                )
            }
            "css3" -> SnippetSpec(
                code = """<!DOCTYPE html>
<html lang="es">
<head>
  <style>
    body { background: #060d1f; color: #fff; font-family: system-ui; display: flex; justify-content: center; padding: 24px; }
    .box { display: grid; gap: 10px; padding: 20px; border-radius: 18px; background: linear-gradient(135deg, #1e293b, #0f172a); border: 1px solid #22d3ee; }
    .pill { background: #22d3ee; color: #020617; padding: 8px 14px; border-radius: 999px; font-weight: 700; text-align: center; }
  </style>
</head>
<body>
  <div class="box">
    <h2>$concept</h2>
    <div class="pill">Estilo #$num • V$variant</div>
  </div>
</body>
</html>""",
                tokens = listOf("display:", "border-radius", "padding"),
                hint = "Incluye display:, border-radius y padding para aprobar el diseño CSS.",
                isWeb = true,
            )
            "javascript", "react_ts", "fullstack" -> SnippetSpec(
                code = """<!DOCTYPE html>
<html lang="es">
<head>
  <style>
    body { background: #071226; color: #f8fafc; font-family: system-ui; padding: 20px; }
    .btn { background: #10b981; color: #052e16; border: 0; padding: 10px 16px; border-radius: 10px; font-weight: bold; }
  </style>
</head>
<body>
  <h2>$concept (#$num)</h2>
  <p>Estado actual: <strong id="count">0</strong></p>
  <button class="btn" onclick="incrementar()">Sumar +1</button>
  <script>
    let total = 0;
    const incrementar = () => {
      total += 1;
      document.getElementById('count').innerText = total;
      console.log('Total actualizado:', total, 'Lección $num');
    };
  </script>
</body>
</html>""",
                tokens = listOf("let ", "const ", "console.log"),
                hint = "Mantén las variables (let / const) y el registro console.log.",
                isWeb = true,
            )
            "kotlin", "compose" -> SnippetSpec(
                code = """// Lección #$num — ${track.title}
// Objetivo: $concept ($scenario)
fun ejecutarLeccion$variant(nombre: String): String {
    val estado = "Progreso verificado"
    return "Hola ${'$'}nombre • ${'$'}estado (V$variant)"
}

fun main() {
    val resultado = ejecutarLeccion$variant("Estudiante")
    println(resultado)
}""",
                tokens = listOf("fun ", "val ", "println"),
                hint = "Define una función Kotlin (fun), una variable val y muestra la salida con println.",
                isWeb = false,
            )
            "python" -> SnippetSpec(
                code = """# Lección #$num — Python Backend
# $concept ($scenario)
def resolver_reto(nivel):
    mensaje = f"Dominando $concept en nivel {nivel}"
    return mensaje

print(resolver_reto("V$variant"))""",
                tokens = listOf("def ", "return", "print("),
                hint = "Tu script Python debe contener def, return y print(.",
                isWeb = false,
            )
            else -> SnippetSpec(
                code = """-- Lección #$num — SQL Profesional
-- $concept ($scenario)
SELECT id, nombre, nivel
FROM estudiantes
WHERE nivel >= ${(variant % 5) + 1}
ORDER BY nivel DESC
LIMIT 10;""",
                tokens = listOf("SELECT", "FROM", "WHERE"),
                hint = "Tu consulta SQL necesita SELECT, FROM y WHERE.",
                isWeb = false,
            )
        }
    }

    val templates: List<IdeTemplate> = listOf(
        IdeTemplate(
            id = "tpl_landing",
            title = "Landing Web",
            language = "HTML",
            tag = "Web",
            code = """<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8" />
  <style>
    body { margin: 0; font-family: system-ui, sans-serif; background: radial-gradient(circle at top, #172554, #030712); color: #f8fafc; min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 18px; }
    .hero { max-width: 360px; background: rgba(15, 23, 42, 0.85); border: 1px solid #38bdf8; border-radius: 22px; padding: 24px; text-align: center; box-shadow: 0 18px 40px rgba(6,182,212,0.22); }
    h1 { margin: 0 0 8px; background: linear-gradient(90deg, #38bdf8, #a855f7); -webkit-background-clip: text; color: transparent; font-size: 24px; }
    p { color: #cbd5e1; font-size: 14px; }
    .cta { margin-top: 14px; background: linear-gradient(90deg, #2563eb, #06b6d4); color: white; border: 0; padding: 12px 20px; border-radius: 12px; font-weight: bold; font-size: 14px; }
  </style>
</head>
<body>
  <main class="hero">
    <h1>Mi Primera Web Pro</h1>
    <p>Creada desde la Consola Vexora. Edita los colores y el texto para probar cambios al instante.</p>
    <button class="cta" onclick="alert('¡Excelente trabajo programando!'); console.log('Botón CTA activado')">¡Empezar!</button>
  </main>
</body>
</html>""",
        ),
        IdeTemplate(
            id = "tpl_counter",
            title = "App Contador JS",
            language = "JavaScript",
            tag = "WebApp",
            code = """<!DOCTYPE html>
<html lang="es">
<head>
  <style>
    body { background: #070f24; color: #f8fafc; font-family: system-ui; text-align: center; padding: 24px; }
    .card { background: #0f1c38; border: 1px solid #22d3ee; border-radius: 20px; padding: 20px; }
    .num { font-size: 52px; font-weight: 900; color: #facc15; margin: 12px 0; }
    .row { display: flex; gap: 10px; justify-content: center; }
    button { border: 0; padding: 12px 18px; border-radius: 12px; font-weight: bold; font-size: 15px; }
    .add { background: #10b981; color: #052e16; }
    .sub { background: #f43f5e; color: white; }
    .rst { background: #334155; color: white; }
  </style>
</head>
<body>
  <div class="card">
    <h2>Contador Pro</h2>
    <div id="val" class="num">0</div>
    <div class="row">
      <button class="sub" onclick="update(-1)">-1</button>
      <button class="rst" onclick="reset()">0</button>
      <button class="add" onclick="update(1)">+1</button>
    </div>
  </div>
  <script>
    let n = 0;
    const val = document.getElementById('val');
    function update(d) { n += d; val.innerText = n; console.log('Contador:', n); }
    function reset() { n = 0; val.innerText = n; console.log('Reiniciado'); }
  </script>
</body>
</html>""",
        ),
        IdeTemplate(
            id = "tpl_todo",
            title = "App Tareas",
            language = "HTML",
            tag = "App Web",
            code = """<!DOCTYPE html>
<html lang="es">
<head>
  <style>
    body { background: #050d20; color: #f8fafc; font-family: system-ui; padding: 16px; }
    h2 { color: #38bdf8; margin-top: 0; }
    .row { display: flex; gap: 8px; margin-bottom: 12px; }
    input { flex: 1; padding: 10px; border-radius: 10px; border: 1px solid #334155; background: #0f172a; color: white; }
    button { background: #22d3ee; color: #020617; border: 0; padding: 10px 14px; border-radius: 10px; font-weight: bold; }
    ul { list-style: none; padding: 0; }
    li { background: #0f1c38; margin-bottom: 8px; padding: 10px 12px; border-radius: 10px; border-left: 3px solid #10b981; }
  </style>
</head>
<body>
  <h2>Mis Tareas App</h2>
  <div class="row">
    <input id="task" placeholder="Nueva tarea..." />
    <button onclick="addTask()">+</button>
  </div>
  <ul id="list"><li>Practicar HTML, CSS y JS</li></ul>
  <script>
    function addTask() {
      const inp = document.getElementById('task');
      if (!inp.value.trim()) return;
      const li = document.createElement('li');
      li.innerText = inp.value.trim();
      document.getElementById('list').appendChild(li);
      console.log('Tarea agregada:', inp.value.trim());
      inp.value = '';
    }
  </script>
</body>
</html>""",
        ),
        IdeTemplate(
            id = "tpl_calc",
            title = "Calculadora",
            language = "JavaScript",
            tag = "WebApp",
            code = """<!DOCTYPE html>
<html lang="es">
<head>
  <style>
    body { background: #060d1f; color: #fff; font-family: system-ui; padding: 18px; }
    .box { background: #0f172a; border: 1px solid #a855f7; border-radius: 18px; padding: 16px; }
    input { width: 44%; padding: 10px; border-radius: 10px; border: 1px solid #475569; background: #1e293b; color: white; font-size: 16px; }
    .ops { display: flex; gap: 8px; margin-top: 12px; }
    button { flex: 1; padding: 10px; border-radius: 10px; border: 0; background: #7c3aed; color: white; font-weight: bold; font-size: 16px; }
    h3 { color: #facc15; }
  </style>
</head>
<body>
  <div class="box">
    <h2>Mini Calculadora</h2>
    <input id="a" type="number" value="12" />
    <input id="b" type="number" value="8" />
    <div class="ops">
      <button onclick="calc('+')">+</button>
      <button onclick="calc('-')">-</button>
      <button onclick="calc('*')">×</button>
      <button onclick="calc('/')">÷</button>
    </div>
    <h3 id="res">Resultado: 20</h3>
  </div>
  <script>
    function calc(op) {
      const a = Number(document.getElementById('a').value);
      const b = Number(document.getElementById('b').value);
      let r = 0;
      if (op === '+') r = a + b;
      if (op === '-') r = a - b;
      if (op === '*') r = a * b;
      if (op === '/') r = b === 0 ? 'Error' : (a / b).toFixed(2);
      document.getElementById('res').innerText = 'Resultado: ' + r;
      console.log(a, op, b, '=', r);
    }
  </script>
</body>
</html>""",
        ),
        IdeTemplate(
            id = "tpl_compose",
            title = "App Compose",
            language = "Kotlin",
            tag = "Android",
            code = """@Composable
fun SaludoAppCard(nombre: String, xp: Int) {
    val rango = when {
        xp >= 5000 -> "Ultra Experto"
        xp >= 2000 -> "Experto"
        else -> "Básico"
    }
    println("Hola ${'$'}nombre • Rango: ${'$'}rango • ${'$'}xp XP")
}

fun main() {
    SaludoAppCard("Estudiante", 2400)
}""",
        ),
    )
}

/**
 * Lightweight local persistence tracking which of the 500,000 code lessons were verified.
 * Ensures zero free XP (rewards only fire once per completed lesson number).
 */
object CodeLabProgressStore {
    private const val PREFS = "vexora_codelab_500k"
    private const val KEY_DONE = "completed_nums"
    private const val KEY_LAST = "last_lesson_num"

    fun loadCompleted(context: Context, userId: String): Set<Int> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getStringSet("${KEY_DONE}_$userId", emptySet()).orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun loadLastLesson(context: Context, userId: String): Int {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt("${KEY_LAST}_$userId", 1).coerceIn(1, MassiveCodeLabEngine.TOTAL_CODE_LESSONS)
    }

    fun saveLastLesson(context: Context, userId: String, lessonNum: Int) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt("${KEY_LAST}_$userId", lessonNum.coerceIn(1, MassiveCodeLabEngine.TOTAL_CODE_LESSONS))
            .apply()
    }

    fun markCompleted(context: Context, userId: String, lessonNum: Int): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = "${KEY_DONE}_$userId"
        val current = prefs.getStringSet(key, emptySet()).orEmpty().toMutableSet()
        val added = current.add(lessonNum.toString())
        if (added) {
            prefs.edit().putStringSet(key, current).apply()
        }
        return added
    }
}
