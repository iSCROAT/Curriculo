package com.iscroat.vitae.pdf

import android.content.Context
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.domain.Dates
import java.io.File

/** Exportação em texto simples (ATS-friendly). */
object TxtExporter {
    fun build(r: Resume): String = buildString {
        appendLine(r.personal.fullName.ifBlank { "Seu nome" })
        if (r.personal.jobTitle.isNotBlank()) appendLine(r.personal.jobTitle)
        val contact = listOf(r.personal.email, r.personal.phone, r.personal.city, r.personal.linkedin, r.personal.website)
            .filter { it.isNotBlank() }.joinToString(" | ")
        if (contact.isNotBlank()) appendLine(contact)
        appendLine()
        if (r.summary.isNotBlank()) {
            appendLine("RESUMO PROFISSIONAL"); appendLine(r.summary); appendLine()
        }
        if (r.experiences.isNotEmpty()) {
            appendLine("EXPERIÊNCIA PROFISSIONAL")
            r.experiences.forEach { e ->
                appendLine(e.role.ifBlank { "Cargo" })
                val meta = listOf(e.company, e.location, Dates.period(e.start, e.end, e.current)).filter { it.isNotBlank() }.joinToString(" | ")
                if (meta.isNotBlank()) appendLine(meta)
                e.bullets.filter { it.isNotBlank() }.forEach { appendLine("- $it") }
                appendLine()
            }
        }
        if (r.education.isNotEmpty()) {
            appendLine("FORMAÇÃO ACADÊMICA")
            r.education.forEach { e ->
                appendLine(e.degree.ifBlank { "Curso" })
                val meta = listOf(e.institution, Dates.period(e.start, e.end, e.current)).filter { it.isNotBlank() }.joinToString(" | ")
                if (meta.isNotBlank()) appendLine(meta)
                appendLine()
            }
        }
        if (r.skills.isNotEmpty()) { appendLine("HABILIDADES"); appendLine(r.skills.joinToString(", ")); appendLine() }
        val langs = r.languages.filter { it.name.isNotBlank() }
        if (langs.isNotEmpty()) { appendLine("IDIOMAS"); langs.forEach { appendLine("${it.name} - ${it.level}") } }
    }

    fun export(context: Context, r: Resume): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "${ExportNames.base(r)}.txt")
        file.writeText(build(r))
        return file
    }
}
