package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class SavedCodeProject(
    val id: String,
    val name: String,
    val language: String,
    val html: String,
    val css: String,
    val js: String,
    val updatedAt: Long,
)

data class CodeInsightReport(
    val score: Int,
    val linesCount: Int,
    val summary: String,
    val detectedConcepts: List<String>,
    val tips: List<String>,
    val hasSyntaxWarning: Boolean,
)

/**
 * Local storage for custom Web/App projects built inside the Vexora IDE Console.
 */
object SavedProjectsStore {
    private const val PREFS = "vexora_ide_projects"
    private const val KEY_LIST = "projects_json"
    private const val MAX_PROJECTS = 20

    fun loadAll(context: Context, userId: String): List<SavedCodeProject> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString("${KEY_LIST}_$userId", null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                SavedCodeProject(
                    id = obj.optString("id"),
                    name = obj.optString("name").ifBlank { "Mi Proyecto" },
                    language = obj.optString("language").ifBlank { "HTML" },
                    html = obj.optString("html"),
                    css = obj.optString("css"),
                    js = obj.optString("js"),
                    updatedAt = obj.optLong("updatedAt", 0L),
                )
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    fun saveProject(context: Context, userId: String, project: SavedCodeProject): List<SavedCodeProject> {
        val current = loadAll(context, userId).filterNot { it.id == project.id }.toMutableList()
        current.add(0, project.copy(id = project.id.ifBlank { UUID.randomUUID().toString().take(8) }, updatedAt = System.currentTimeMillis()))
        val trimmed = current.take(MAX_PROJECTS)
        persist(context, userId, trimmed)
        return trimmed
    }

    fun deleteProject(context: Context, userId: String, projectId: String): List<SavedCodeProject> {
        val updated = loadAll(context, userId).filterNot { it.id == projectId }
        persist(context, userId, updated)
        return updated
    }

    private fun persist(context: Context, userId: String, list: List<SavedCodeProject>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("language", p.language)
                    put("html", p.html)
                    put("css", p.css)
                    put("js", p.js)
                    put("updatedAt", p.updatedAt)
                }
            )
        }
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("${KEY_LIST}_$userId", arr.toString())
            .apply()
    }
}

object WebIdeHelper {
    fun mergeHtmlCssJs(html: String, css: String, js: String): String {
        val trimmedHtml = html.trim()
        val styleBlock = if (css.isNotBlank()) "<style>\n$css\n</style>" else ""
        val scriptBlock = if (js.isNotBlank()) "<script>\n$js\n</script>" else ""

        return if (trimmedHtml.contains("<html", ignoreCase = true)) {
            var doc = trimmedHtml
            if (styleBlock.isNotEmpty()) {
                doc = if (doc.contains("</head>", ignoreCase = true)) {
                    doc.replaceFirst(Regex("</head>", RegexOption.IGNORE_CASE), "$styleBlock\n</head>")
                } else {
                    "$styleBlock\n$doc"
                }
            }
            if (scriptBlock.isNotEmpty()) {
                doc = if (doc.contains("</body>", ignoreCase = true)) {
                    doc.replaceFirst(Regex("</body>", RegexOption.IGNORE_CASE), "$scriptBlock\n</body>")
                } else {
                    "$doc\n$scriptBlock"
                }
            }
            doc
        } else {
            """<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  $styleBlock
</head>
<body>
$html
$scriptBlock
</body>
</html>"""
        }
    }

    fun splitTemplate(template: IdeTemplate): Triple<String, String, String> {
        val raw = template.code
        if (!template.language.equals("HTML", ignoreCase = true) &&
            !template.language.equals("CSS", ignoreCase = true) &&
            !template.language.equals("JavaScript", ignoreCase = true)
        ) {
            return Triple(raw, "", "")
        }
        val styleRegex = Regex("<style[^>]*>([\\s\\S]*?)</style>", RegexOption.IGNORE_CASE)
        val scriptRegex = Regex("<script[^>]*>([\\s\\S]*?)</script>", RegexOption.IGNORE_CASE)
        val bodyRegex = Regex("<body[^>]*>([\\s\\S]*?)</body>", RegexOption.IGNORE_CASE)

        val css = styleRegex.find(raw)?.groupValues?.get(1)?.trim().orEmpty()
        val js = scriptRegex.find(raw)?.groupValues?.get(1)?.trim().orEmpty()
        val body = bodyRegex.find(raw)?.groupValues?.get(1)?.trim()
            ?.replace(scriptRegex, "")
            ?.trim()
            ?: raw
        return Triple(body, css, js)
    }
}

object IdeSnippetBarItems {
    fun forLanguage(language: String): List<Pair<String, String>> = when (language.uppercase()) {
        "HTML" -> listOf(
            "<h1>" to "<h1>Título</h1>",
            "<div>" to "<div class=\"card\">\n  \n</div>",
            "<section>" to "<section>\n  <h2>Sección</h2>\n</section>",
            "<button>" to "<button onclick=\"console.log('Clic')\">Pulsar</button>",
            "<p>" to "<p>Texto aquí</p>",
            "<input>" to "<input placeholder=\"Escribe...\" />",
            "<ul>" to "<ul>\n  <li>Elemento 1</li>\n</ul>",
        )
        "CSS" -> listOf(
            "flex" to "display: flex;\nalign-items: center;\njustify-content: center;",
            "grid" to "display: grid;\ngap: 12px;",
            "radius" to "border-radius: 14px;",
            "padding" to "padding: 16px;",
            "gradiente" to "background: linear-gradient(135deg, #2563eb, #06b6d4);",
            "borde" to "border: 1px solid #38bdf8;",
            "sombra" to "box-shadow: 0 10px 25px rgba(34,211,238,0.25);",
        )
        "JAVASCRIPT", "JS" -> listOf(
            "const" to "const valor = 10;",
            "let" to "let contador = 0;",
            "log()" to "console.log('Resultado:', valor);",
            "fn()" to "function accion() {\n  console.log('Ejecutado');\n}",
            "flecha" to "const sumar = (a, b) => a + b;",
            "DOM" to "document.getElementById('out').innerText = 'Listo!';",
            "if" to "if (contador > 0) {\n  console.log('Positivo');\n}",
        )
        "KOTLIN" -> listOf(
            "fun" to "fun saludar(nombre: String): String {\n    return \"Hola ${'$'}nombre\"\n}",
            "val" to "val resultado = 42",
            "println" to "println(resultado)",
            "when" to "when (resultado) {\n    in 1..50 -> println(\"Medio\")\n    else -> println(\"Alto\")\n}",
            "data" to "data class Usuario(val nombre: String, val xp: Int)",
            "{}" to "{ }",
        )
        "PYTHON" -> listOf(
            "def" to "def calcular(x):\n    return x * 2",
            "print" to "print(\"Hola Vexora\")",
            "for" to "for i in range(1, 6):\n    print(i)",
            "if" to "if x > 0:\n    print(\"Positivo\")",
            "list" to "items = [1, 2, 3, 4]",
        )
        "SQL" -> listOf(
            "SELECT" to "SELECT id, nombre FROM estudiantes",
            "WHERE" to "WHERE nivel >= 3",
            "ORDER" to "ORDER BY nivel DESC",
            "LIMIT" to "LIMIT 10;",
            "JOIN" to "INNER JOIN diplomas ON estudiantes.id = diplomas.user_id",
            "GROUP" to "GROUP BY academia",
        )
        else -> listOf("{}" to "{}", "()" to "()", "log" to "console.log('Hola');")
    }
}

object CodeLearningAnalyzer {
    fun analyze(code: String, language: String): CodeInsightReport {
        val clean = code.trim()
        val lines = if (clean.isEmpty()) 0 else clean.lines().size
        val concepts = mutableListOf<String>()
        val tips = mutableListOf<String>()
        var score = 0
        var hasWarning = false

        if (clean.isEmpty()) {
            return CodeInsightReport(
                score = 0,
                linesCount = 0,
                summary = "Editor vacío",
                detectedConcepts = emptyList(),
                tips = listOf("Usa una plantilla o los botones de fragmentos para empezar a programar."),
                hasSyntaxWarning = false,
            )
        }

        // Balance checks
        val openBraces = clean.count { it == '{' }
        val closeBraces = clean.count { it == '}' }
        val openParens = clean.count { it == '(' }
        val closeParens = clean.count { it == ')' }
        if (openBraces != closeBraces) {
            hasWarning = true
            tips.add("Llaves desbalanceadas: tienes $openBraces '{' y $closeBraces '}'.")
        } else if (openBraces > 0) {
            score += 15
        }
        if (openParens != closeParens) {
            hasWarning = true
            tips.add("Paréntesis desbalanceados: tienes $openParens '(' y $closeParens ')'.")
        } else if (openParens > 0) {
            score += 10
        }

        val lower = clean.lowercase()
        when (language.uppercase()) {
            "HTML" -> {
                if ("<h1" in lower || "<h2" in lower) { concepts.add("Encabezados"); score += 15 } else tips.add("Agrega <h1> o <h2> para dar jerarquía clara a tu app web.")
                if ("<section" in lower || "<main" in lower || "<nav" in lower) { concepts.add("Semántica"); score += 20 } else tips.add("Usa etiquetas semánticas (<main>, <section>) para mejor estructura.")
                if ("<button" in lower) { concepts.add("Interacción"); score += 15 }
                if ("onclick" in lower || "addeventlistener" in lower) { concepts.add("Eventos JS"); score += 20 }
                if ("class=" in lower || "style=" in lower) { concepts.add("Estilos CSS"); score += 15 }
                if (Regex("<div\\b").findAll(lower).count() != Regex("</div>").findAll(lower).count()) {
                    hasWarning = true
                    tips.add("Revisa que cada <div> tenga su cierre </div>.")
                }
            }
            "CSS" -> {
                if ("display:" in lower) { concepts.add("Layout display"); score += 25 } else tips.add("Prueba display: flex o display: grid para alinear elementos.")
                if ("border-radius" in lower) { concepts.add("Bordes modernos"); score += 20 }
                if ("padding" in lower || "margin" in lower) { concepts.add("Espaciado"); score += 20 }
                if ("gradient" in lower || "box-shadow" in lower) { concepts.add("Profundidad visual"); score += 20 }
                if ("@media" in lower) { concepts.add("Responsivo"); score += 15 }
            }
            "JAVASCRIPT", "JS" -> {
                if ("const " in lower || "let " in lower) { concepts.add("Variables modernas"); score += 20 } else tips.add("Prefiere 'const' o 'let' en vez de 'var'.")
                if ("function" in lower || "=>" in lower) { concepts.add("Funciones"); score += 25 } else tips.add("Encapsula tu lógica dentro de una función o arrow function.")
                if ("console.log" in lower) { concepts.add("Depuración"); score += 15 }
                if ("getelementbyid" in lower || "queryselector" in lower) { concepts.add("DOM"); score += 25 }
                if ("if (" in lower || "if(" in lower) { concepts.add("Condicionales"); score += 15 }
            }
            "KOTLIN" -> {
                if ("fun " in lower) { concepts.add("Funciones"); score += 25 } else tips.add("Declara al menos una función con 'fun'.")
                if ("val " in lower) { concepts.add("Inmutabilidad val"); score += 25 }
                if ("println(" in lower) { concepts.add("Salida consola"); score += 20 }
                if ("when" in lower || "data class" in lower || "@composable" in lower) { concepts.add("Kotlin Pro"); score += 30 }
            }
            "PYTHON" -> {
                if ("def " in lower) { concepts.add("Funciones def"); score += 30 } else tips.add("Organiza tu script en funciones con 'def'.")
                if ("return" in lower) { concepts.add("Retorno"); score += 20 }
                if ("print(" in lower) { concepts.add("Salida print"); score += 20 }
                if ("for " in lower || "while " in lower || "class " in lower) { concepts.add("Estructuras"); score += 30 }
            }
            "SQL" -> {
                if ("select" in lower) { concepts.add("SELECT"); score += 30 }
                if ("from" in lower) { concepts.add("FROM"); score += 20 }
                if ("where" in lower) { concepts.add("Filtro WHERE"); score += 25 } else tips.add("Agrega WHERE para filtrar solo los registros necesarios.")
                if ("join" in lower || "group by" in lower || "order by" in lower) { concepts.add("Consulta Pro"); score += 25 }
            }
            else -> score += 40
        }

        val finalScore = score.coerceIn(10, 100)
        if (tips.isEmpty()) {
            tips.add("¡Código limpio y bien estructurado! Intenta añadir una función extra o cambiar colores.")
        }
        val summary = when {
            hasWarning -> "Revisa advertencias"
            finalScore >= 85 -> "Calidad Ultra Pro"
            finalScore >= 60 -> "Buen avance"
            else -> "En progreso"
        }
        return CodeInsightReport(
            score = finalScore,
            linesCount = lines,
            summary = summary,
            detectedConcepts = concepts,
            tips = tips.take(3),
            hasSyntaxWarning = hasWarning,
        )
    }
}
