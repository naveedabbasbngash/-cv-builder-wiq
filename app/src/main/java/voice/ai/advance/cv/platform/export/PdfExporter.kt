package voice.ai.advance.cv.platform.export

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import voice.ai.advance.cv.domain.model.*
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

@Singleton
class PdfExporter @Inject constructor() {

    // Drop-in: replace your current PDF building logic for PDF format
    public fun exportPdfPretty(cv: CV): ByteArray {
        val pdf = android.graphics.pdf.PdfDocument()
        val pageWidth = 595  // A4 ~ 72dpi: 595x842
        val pageHeight = 842
        val margin = 40
        val contentWidth = pageWidth - margin * 2

        val titlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.BLACK
        }
        val h1 = Paint(titlePaint).apply { textSize = 14f }
        val body = Paint().apply {
            isAntiAlias = true
            textSize = 11f
            color = Color.BLACK
        }
        val bullet = Paint(body)

        fun newPage(): PdfDocument.Page {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pdf.pages.size + 1).create()
            return pdf.startPage(pageInfo)
        }

        var page = newPage()
        val canvas = page.canvas
        var y = margin

        fun ensureSpace(linesNeeded: Int = 1, lineH: Int = 16) {
            if (y + linesNeeded * lineH > pageHeight - margin) {
                pdf.finishPage(page)
                page = newPage()
                y = margin
            }
        }

        fun drawTextLine(text: String, p: Paint) {
            ensureSpace()
            canvas.drawText(text, margin.toFloat(), y.toFloat(), p)
            y += (p.textSize + 6).toInt()
        }

        fun drawParagraph(text: String, p: Paint) {
            if (text.isBlank()) return
            val static = android.text.StaticLayout.Builder
                .obtain(text, 0, text.length, android.text.TextPaint(p), contentWidth)
                .setLineSpacing(0f, 1.2f)
                .build()

            for (i in 0 until static.lineCount) {
                ensureSpace()
                val start = static.getLineStart(i)
                val end = static.getLineEnd(i)
                val line = text.substring(start, end)
                canvas.drawText(line, margin.toFloat(), y.toFloat(), p)
                y += (p.textSize + 4).toInt()
            }
            y += 4
        }

        fun drawBullets(lines: List<String>, p: Paint) {
            lines.forEach { l ->
                ensureSpace()
                canvas.drawText("• $l", margin.toFloat(), y.toFloat(), p)
                y += (p.textSize + 4).toInt()
            }
            y += 4
        }

        // Header
        drawTextLine(cv.title.ifBlank { "Untitled CV" }, titlePaint)
        cv.templateId?.let { drawTextLine("Template: $it", body) }
        y += 4

        // Summary
        (cv.sections.find { it is SummarySection } as? SummarySection)?.let {
            drawTextLine("Summary", h1)
            drawParagraph(it.summary, body)
        }

        // Experience
        (cv.sections.find { it is ExperienceSection } as? ExperienceSection)?.let { sec ->
            drawTextLine("Experience", h1)
            if (sec.items.isEmpty()) drawTextLine("—", body)
            sec.items.forEach { e ->
                drawTextLine("${e.title} — ${e.company}", body)
                val period = buildString {
                    append(e.start)
                    append(" - ")
                    append(e.end ?: "Present")
                    e.location?.let { append(" · $it") }
                }
                drawTextLine(period, body)
                drawBullets(e.bullets, body)
            }
        }

        // Education
        (cv.sections.find { it is EducationSection } as? EducationSection)?.let { sec ->
            drawTextLine("Education", h1)
            if (sec.items.isEmpty()) drawTextLine("—", body)
            sec.items.forEach { ed ->
                drawTextLine("${ed.degree} — ${ed.school}", body)
                val period = listOfNotNull(ed.start, ed.end).joinToString(" - ").ifBlank { "—" }
                drawTextLine(period, body)
                drawBullets(ed.details, body)
            }
        }

        // Skills
        (cv.sections.find { it is SkillsSection } as? SkillsSection)?.let { sec ->
            drawTextLine("Skills", h1)
            if (sec.skills.isEmpty()) drawTextLine("—", body)
            val names = sec.skills.map { it.name }
            drawParagraph(names.joinToString(", "), body)
        }

        pdf.finishPage(page)

        val baos = java.io.ByteArrayOutputStream()
        pdf.writeTo(baos)
        pdf.close()
        return baos.toByteArray()
    }}