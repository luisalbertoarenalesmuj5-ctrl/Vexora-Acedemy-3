package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.Certificate
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates museum-grade A4 landscape PDF diplomas completely offline using Android's
 * native PdfDocument API, with zero storage permissions required.
 */
object DiplomaPdfGenerator {
    private const val PAGE_WIDTH = 842  // A4 landscape in points (72 dpi)
    private const val PAGE_HEIGHT = 595

    fun suggestedFileName(cert: Certificate): String {
        val safeSubject = cert.subjectId
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "academia" }
        val safeCode = cert.certificateCode
            .replace(Regex("[^A-Za-z0-9-]+"), "")
            .ifBlank { "VX" }
        return "Diploma_Vexora_${safeSubject}_$safeCode.pdf"
    }

    /**
     * Renders the certificate PDF directly into any SAF Uri returned by
     * ActivityResultContracts.CreateDocument("application/pdf").
     */
    fun writePdfToUri(context: Context, cert: Certificate, uri: Uri): Result<Unit> = runCatching {
        val resolver = context.contentResolver
        resolver.openOutputStream(uri)?.use { out ->
            renderDiplomaPdf(cert, out)
        } ?: error("No se pudo abrir el archivo de destino para guardar el diploma.")
    }

    /**
     * Writes the certificate PDF into cache/diplomas/ and launches the Android share sheet
     * via FileProvider (zero storage permissions).
     */
    fun shareCertificatePdf(context: Context, cert: Certificate): Result<Unit> = runCatching {
        val dir = File(context.cacheDir, "diplomas")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, suggestedFileName(cert))
        FileOutputStream(file).use { out ->
            renderDiplomaPdf(cert, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Diploma Vexora Academy — ${cert.subjectName}")
            putExtra(
                Intent.EXTRA_TEXT,
                "¡Mira mi diploma digital de ${cert.subjectName} en Vexora Academy! Código: ${cert.certificateCode}",
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Compartir diploma PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun renderDiplomaPdf(cert: Certificate, outputStream: OutputStream) {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawDiploma(page.canvas, cert)
            document.finishPage(page)
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    private fun drawDiploma(canvas: Canvas, cert: Certificate) {
        val w = PAGE_WIDTH.toFloat()
        val h = PAGE_HEIGHT.toFloat()
        val cx = w / 2f

        // 1. Royal deep cosmic navy background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(
                    Color.parseColor("#04091A"),
                    Color.parseColor("#0B1638"),
                    Color.parseColor("#160E3B"),
                    Color.parseColor("#050B20"),
                ),
                floatArrayOf(0f, 0.35f, 0.72f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Subtle radial ambient glow behind crest
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(36, 34, 211, 238)
        }
        canvas.drawCircle(cx, 118f, 150f, haloPaint)
        haloPaint.color = Color.argb(28, 251, 191, 36)
        canvas.drawCircle(cx, h * 0.56f, 210f, haloPaint)

        // 2. Subtle geometric guilloche lines across background
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(18, 56, 189, 248)
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }
        for (x in 40..PAGE_WIDTH - 40 step 42) {
            canvas.drawLine(x.toFloat(), 32f, x.toFloat(), h - 32f, gridPaint)
        }
        for (y in 40..PAGE_HEIGHT - 40 step 42) {
            canvas.drawLine(32f, y.toFloat(), w - 32f, y.toFloat(), gridPaint)
        }

        // 3. Outer Gold Frame
        val goldGrad = LinearGradient(
            0f, 0f, w, h,
            intArrayOf(
                Color.parseColor("#FDE68A"),
                Color.parseColor("#F59E0B"),
                Color.parseColor("#22D3EE"),
                Color.parseColor("#FBBF24"),
            ),
            null,
            Shader.TileMode.CLAMP,
        )
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            shader = goldGrad
        }
        canvas.drawRoundRect(RectF(26f, 26f, w - 26f, h - 26f), 18f, 18f, outerBorder)

        // Inner fine Cyan-Gold Frame
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.parseColor("#FBBF24")
        }
        canvas.drawRoundRect(RectF(38f, 38f, w - 38f, h - 38f), 12f, 12f, innerBorder)

        // Corner ornamental diamonds
        drawCornerAccent(canvas, 50f, 50f)
        drawCornerAccent(canvas, w - 50f, 50f)
        drawCornerAccent(canvas, 50f, h - 50f)
        drawCornerAccent(canvas, w - 50f, h - 50f)

        // 4. Golden Star Emblem Crest Seal at top center
        drawGoldSeal(canvas, cx, 94f, 34f)

        // 5. Typography
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22D3EE")
            textSize = 14f
            letterSpacing = 0.28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("VEXORA ACADEMY • EDICIÓN ULTRA PRO", cx, 152f, brandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            textSize = 31f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("DIPLOMA DE EXCELENCIA", cx, 194f, titlePaint)

        // Decorative divider below title
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 1.8f
            shader = goldGrad
        }
        canvas.drawLine(cx - 210f, 210f, cx + 210f, 210f, divPaint)

        val grantedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BFCEEC")
            textSize = 15f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        canvas.drawText("Se otorga con honor el presente certificado a:", cx, 244f, grantedPaint)

        // Student Name (auto-sized if long)
        val cleanName = cert.studentName.trim().ifBlank { "Estudiante Vexora" }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = when {
                cleanName.length > 34 -> 28f
                cleanName.length > 24 -> 34f
                else -> 40f
            }
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(cleanName, cx, 296f, namePaint)

        // Gold underline beneath student name
        canvas.drawLine(cx - 240f, 312f, cx + 240f, 312f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 251, 191, 36)
            strokeWidth = 1.4f
        })

        // Achievement description (wrapped nicely)
        val achievementText = when {
            cert.subjectId == "codelab" ->
                "Por haber completado satisfactoriamente todos los Desafíos de Programación del Laboratorio de Código en Vexora Academy."
            cert.subjectId.startsWith("exam_") ->
                "Por demostrar dominio sobresaliente y aprobar con excelencia la evaluación de ${cert.subjectName}."
            else ->
                "Por haber completado y aprobado satisfactoriamente el plan de estudios de la Academia de ${cert.subjectName}."
        }
        val bodyTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 16f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val bodyLayout = StaticLayout.Builder
            .obtain(achievementText, 0, achievementText.length, bodyTextPaint, 580)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(4f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(cx - 290f, 332f)
        bodyLayout.draw(canvas)
        canvas.restore()

        // Highlight pill with Subject & Level
        val pillRect = RectF(cx - 230f, 396f, cx + 230f, 434f)
        canvas.drawRoundRect(
            pillRect,
            19f,
            19f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(72, 18, 35, 82)
            },
        )
        canvas.drawRoundRect(
            pillRect,
            19f,
            19f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.4f
                color = Color.parseColor("#22D3EE")
            },
        )
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE68A")
            textSize = 15f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "${cert.subjectName.uppercase()}  •  NIVEL ${cert.levelReached}",
            cx,
            420f,
            pillPaint,
        )

        // 6. Signature & Verification Footer Row
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7D95C2")
            strokeWidth = 1.2f
        }
        val metaTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 10.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        // Left: Date
        canvas.drawLine(90f, 492f, 270f, 492f, linePaint)
        canvas.drawText(cert.completedDate.ifBlank { "—" }, 180f, 484f, metaTitle)
        canvas.drawText("Fecha de Emisión", 180f, 509f, metaSub)

        // Center: Verification ID
        canvas.drawLine(cx - 105f, 492f, cx + 105f, 492f, linePaint)
        canvas.drawText(
            cert.certificateCode.ifBlank { "VX-VERIFIED" },
            cx,
            484f,
            Paint(metaTitle).apply { color = Color.parseColor("#FBBF24") },
        )
        canvas.drawText("Código de Verificación", cx, 509f, metaSub)

        // Right: Academic Signature
        canvas.drawLine(w - 270f, 492f, w - 90f, 492f, linePaint)
        canvas.drawText("Prof. Vexor", w - 180f, 482f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22D3EE")
            textSize = 16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        })
        canvas.drawText("Dirección Académica • Vexora", w - 180f, 509f, metaSub)

        // Transparent disclaimer
        val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(
            "Diploma digital de finalización de curso emitido dentro de Vexora Academy. No constituye un título académico oficial.",
            cx,
            544f,
            discPaint,
        )
    }

    private fun drawCornerAccent(canvas: Canvas, x: Float, y: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            style = Paint.Style.FILL
        }
        val path = Path().apply {
            moveTo(x, y - 8f)
            lineTo(x + 8f, y)
            lineTo(x, y + 8f)
            lineTo(x - 8f, y)
            close()
        }
        canvas.drawPath(path, p)
        p.color = Color.parseColor("#22D3EE")
        canvas.drawCircle(x, y, 2.4f, p)
    }

    private fun drawGoldSeal(canvas: Canvas, cx: Float, cy: Float, r: Float) {
        // Starburst outer ring
        val burstPath = Path()
        val spikes = 16
        for (i in 0 until spikes * 2) {
            val angle = i * PI / spikes - PI / 2
            val rad = if (i % 2 == 0) r + 5f else r - 1f
            val px = cx + (cos(angle) * rad).toFloat()
            val py = cy + (sin(angle) * rad).toFloat()
            if (i == 0) burstPath.moveTo(px, py) else burstPath.lineTo(px, py)
        }
        burstPath.close()
        canvas.drawPath(
            burstPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FBBF24")
                style = Paint.Style.FILL
            },
        )
        canvas.drawCircle(
            cx,
            cy,
            r - 7f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B1638")
                style = Paint.Style.FILL
            },
        )
        canvas.drawCircle(
            cx,
            cy,
            r - 9f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#22D3EE")
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
            },
        )
        // 5-point inner star
        val starPath = Path()
        for (i in 0 until 10) {
            val angle = i * PI / 5 - PI / 2
            val rad = if (i % 2 == 0) 14f else 6f
            val px = cx + (cos(angle) * rad).toFloat()
            val py = cy + (sin(angle) * rad).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        canvas.drawPath(
            starPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FDE68A")
                style = Paint.Style.FILL
            },
        )
    }
}
