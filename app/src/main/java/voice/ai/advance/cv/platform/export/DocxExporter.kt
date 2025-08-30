package voice.ai.advance.cv.platform.export

import voice.ai.advance.cv.domain.model.*
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocxExporter @Inject constructor() {

    fun export(cv: CV): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("[Content_Types].xml"))
            zos.write(contentTypesXml); zos.closeEntry()

            zos.putNextEntry(ZipEntry("_rels/.rels"))
            zos.write(relsRelsXml); zos.closeEntry()

            zos.putNextEntry(ZipEntry("word/_rels/document.xml.rels"))
            zos.write(wordDocumentRelsXml); zos.closeEntry()

            zos.putNextEntry(ZipEntry("word/styles.xml"))
            zos.write(stylesXml); zos.closeEntry()

            zos.putNextEntry(ZipEntry("word/document.xml"))
            zos.write(buildDocumentXml(cv).toByteArray(Charsets.UTF_8)); zos.closeEntry()
        }
        return baos.toByteArray()
    }

    private fun buildDocumentXml(cv: CV): String {
        fun xml(s: String) = s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
        val b = StringBuilder()
        fun p(text: String, style: String? = null) {
            val styleTag = style?.let { """<w:pStyle w:val="$it"/>""" } ?: ""
            b.append("""<w:p><w:pPr>$styleTag</w:pPr><w:r><w:t xml:space="preserve">${xml(text)}</w:t></w:r></w:p>""")
        }
        fun h(text: String) = p(text, "Heading2")

        b.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>""")
        p(cv.title.ifBlank { "Untitled CV" }, "Title")
        cv.templateId?.let { p("Template: $it") }

        cv.sections.forEach { s ->
            when (s) {
                is SummarySection -> { h("Summary"); p(s.summary) }
                is SkillsSection -> { h("Skills"); p(if (s.skills.isEmpty()) "—" else s.skills.joinToString(", ") { it.name }) }
                is ExperienceSection -> {
                    h("Experience")
                    s.items.forEach { e ->
                        p("• ${e.title} — ${e.company}")
                        val period = buildString {
                            append(e.start); append(if (e.end != null) " - ${e.end}" else " - Present")
                            e.location?.let { append(" · $it") }
                        }
                        p("  $period"); e.bullets.forEach { p("    - $it") }
                    }
                }
                is EducationSection -> {
                    h("Education")
                    s.items.forEach { ed ->
                        p("• ${ed.degree} — ${ed.school}")
                        p("  " + listOfNotNull(ed.start, ed.end).joinToString(" - ").ifBlank { "—" })
                        ed.details.forEach { p("    - $it") }
                    }
                }
                is ProjectsSection -> {
                    h("Projects")
                    s.items.forEach { pr ->
                        p("• ${pr.name}${pr.role?.let { " — $it" } ?: ""}")
                        if (pr.technologies.isNotEmpty()) p("  Tech: ${pr.technologies.joinToString(", ")}")
                        val period = listOfNotNull(pr.start, pr.end).joinToString(" - ")
                        if (period.isNotBlank()) p("  $period")
                        pr.impactBullets.forEach { p("    - $it") }
                    }
                }
                is CertificationsSection -> { h("Certifications"); s.items.forEach { p("• $it") } }
            }
        }
        b.append("<w:sectPr/></w:body></w:document>")
        return b.toString()
    }

    private val contentTypesXml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
          <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
          <Default Extension="xml" ContentType="application/xml"/>
          <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
          <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
        </Types>
    """.trimIndent().toByteArray(Charsets.UTF_8)

    private val relsRelsXml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
        </Relationships>
    """.trimIndent().toByteArray(Charsets.UTF_8)

    private val wordDocumentRelsXml = """
        <?xml version="1.0" encoding="UTF-8"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>
    """.trimIndent().toByteArray(Charsets.UTF_8)

    private val stylesXml = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
          <w:style w:type="paragraph" w:default="1" w:styleId="Normal"><w:name w:val="Normal"/><w:qFormat/></w:style>
          <w:style w:type="paragraph" w:styleId="Title"><w:name w:val="Title"/><w:qFormat/></w:style>
          <w:style w:type="paragraph" w:styleId="Heading2"><w:name w:val="Heading 2"/><w:qFormat/></w:style>
        </w:styles>
    """.trimIndent().toByteArray(Charsets.UTF_8)
}