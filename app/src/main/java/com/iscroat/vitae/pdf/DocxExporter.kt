package com.iscroat.vitae.pdf

import android.content.Context
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.domain.Dates
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Exportação DOCX (OOXML) gerada manualmente com java.util.zip — sem bibliotecas pesadas.
 * Produz um .docx válido abrível no Word/Google Docs/LibreOffice.
 */
object DocxExporter {
    private const val CONTENT_TYPES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/></Types>"""

    private const val RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""

    fun bytes(r: Resume): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            fun put(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            put("[Content_Types].xml", CONTENT_TYPES)
            put("_rels/.rels", RELS)
            put("word/document.xml", documentXml(r))
        }
        return out.toByteArray()
    }

    fun export(context: Context, r: Resume): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "${ExportNames.base(r)}.docx")
        FileOutputStream(file).use { it.write(bytes(r)) }
        return file
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun p(text: String, bold: Boolean = false, size: Int = 22, color: String? = null): String {
        val rpr = buildString {
            append("<w:rPr>")
            if (bold) append("<w:b/>")
            if (color != null) append("<w:color w:val=\"$color\"/>")
            append("<w:sz w:val=\"$size\"/>")
            append("</w:rPr>")
        }
        return "<w:p><w:r>$rpr<w:t xml:space=\"preserve\">${esc(text)}</w:t></w:r></w:p>"
    }

    private fun documentXml(r: Resume): String {
        val body = StringBuilder()
        body.append(p(r.personal.fullName.ifBlank { "Seu nome" }, bold = true, size = 40))
        if (r.personal.jobTitle.isNotBlank()) body.append(p(r.personal.jobTitle, size = 24, color = "6B7280"))
        val contact = listOf(r.personal.email, r.personal.phone, r.personal.city, r.personal.linkedin, r.personal.website)
            .filter { it.isNotBlank() }.joinToString("  |  ")
        if (contact.isNotBlank()) body.append(p(contact, size = 18, color = "6B7280"))
        if (r.summary.isNotBlank()) {
            body.append(p("RESUMO PROFISSIONAL", bold = true, size = 24))
            body.append(p(r.summary))
        }
        if (r.experiences.isNotEmpty()) {
            body.append(p("EXPERIÊNCIA PROFISSIONAL", bold = true, size = 24))
            r.experiences.forEach { e ->
                body.append(p(e.role.ifBlank { "Cargo" }, bold = true))
                val meta = listOf(e.company, e.location, Dates.period(e.start, e.end, e.current)).filter { it.isNotBlank() }.joinToString("  ·  ")
                if (meta.isNotBlank()) body.append(p(meta, size = 18, color = "6B7280"))
                e.bullets.filter { it.isNotBlank() }.forEach { body.append(p("•  $it")) }
            }
        }
        if (r.education.isNotEmpty()) {
            body.append(p("FORMAÇÃO ACADÊMICA", bold = true, size = 24))
            r.education.forEach { e ->
                body.append(p(e.degree.ifBlank { "Curso" }, bold = true))
                val meta = listOf(e.institution, Dates.period(e.start, e.end, e.current)).filter { it.isNotBlank() }.joinToString("  ·  ")
                if (meta.isNotBlank()) body.append(p(meta, size = 18, color = "6B7280"))
            }
        }
        if (r.skills.isNotEmpty()) {
            body.append(p("HABILIDADES", bold = true, size = 24))
            body.append(p(r.skills.joinToString("  •  ")))
        }
        val langs = r.languages.filter { it.name.isNotBlank() }
        if (langs.isNotEmpty()) {
            body.append(p("IDIOMAS", bold = true, size = 24))
            langs.forEach { body.append(p("${it.name} — ${it.level}")) }
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>$body<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1134" w:right="1134" w:bottom="1134" w:left="1134"/></w:sectPr></w:body></w:document>"""
    }
}
