package com.iscroat.vitae

import com.iscroat.vitae.data.Education
import com.iscroat.vitae.data.Experience
import com.iscroat.vitae.data.LanguageSkill
import com.iscroat.vitae.data.PersonalInfo
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.pdf.DocxExporter
import com.iscroat.vitae.pdf.ExportNames
import com.iscroat.vitae.pdf.TxtExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

class ExportersTest {
    private val resume = Resume(
        id = "r1",
        personal = PersonalInfo(
            fullName = "Ana Souza & Filhos <LTDA>",
            jobTitle = "Analista de Marketing",
            email = "ana@example.com",
            city = "Goiânia/GO",
        ),
        summary = "Profissional com 5 anos de experiência.",
        experiences = listOf(
            Experience(
                id = "e1", role = "Analista", company = "ACME", start = "01/2020", current = true,
                bullets = listOf("Aumentei as vendas em 20%"),
            ),
        ),
        education = listOf(Education(id = "f1", degree = "Publicidade", institution = "UFG", start = "2015", end = "2019")),
        skills = listOf("Excel", "SEO"),
        languages = listOf(LanguageSkill(id = "l1", name = "Inglês", level = "Avançado")),
    )

    // ---- TXT --------------------------------------------------------------------------

    @Test fun txtContemTodasAsSecoes() {
        val txt = TxtExporter.build(resume)
        assertTrue(txt.contains("Ana Souza & Filhos <LTDA>"))
        assertTrue(txt.contains("RESUMO PROFISSIONAL"))
        assertTrue(txt.contains("EXPERIÊNCIA PROFISSIONAL"))
        assertTrue(txt.contains("FORMAÇÃO ACADÊMICA"))
        assertTrue(txt.contains("HABILIDADES"))
        assertTrue(txt.contains("IDIOMAS"))
        assertTrue(txt.contains("- Aumentei as vendas em 20%"))
        assertTrue(txt.contains("Excel, SEO"))
        assertTrue(txt.contains("atual"))
    }

    @Test fun txtDeResumeVazioNaoQuebra() {
        val txt = TxtExporter.build(Resume(id = "vazio"))
        assertTrue(txt.contains("Seu nome"))
        assertFalse(txt.contains("EXPERIÊNCIA"))
    }

    // ---- DOCX -------------------------------------------------------------------------

    @Test fun docxEhZipComPartesObrigatorias() {
        val entries = mutableSetOf<String>()
        ZipInputStream(ByteArrayInputStream(DocxExporter.bytes(resume))).use { zip ->
            var e = zip.nextEntry
            while (e != null) {
                entries.add(e.name)
                e = zip.nextEntry
            }
        }
        assertTrue(entries.contains("[Content_Types].xml"))
        assertTrue(entries.contains("_rels/.rels"))
        assertTrue(entries.contains("word/document.xml"))
    }

    @Test fun docxEscapaXml() {
        val bytes = DocxExporter.bytes(resume)
        val doc = readEntry(bytes, "word/document.xml")
        assertTrue(doc.contains("Ana Souza &amp; Filhos &lt;LTDA&gt;"))
        assertFalse(doc.contains("& Filhos <LTDA>"))
    }

    @Test fun docxContemConteudoEConfiguracaoA4() {
        val doc = readEntry(DocxExporter.bytes(resume), "word/document.xml")
        assertTrue(doc.contains("RESUMO PROFISSIONAL"))
        assertTrue(doc.contains("Aumentei as vendas em 20%"))
        assertTrue(doc.contains("w:pgSz"))
        assertTrue(doc.contains("11906"))
    }

    private fun readEntry(bytes: ByteArray, name: String): String =
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var e = zip.nextEntry
            while (e != null) {
                if (e.name == name) return@use zip.readBytes().toString(Charsets.UTF_8)
                e = zip.nextEntry
            }
            error("entrada $name não encontrada")
        }

    // ---- Nomes de arquivo ---------------------------------------------------------------

    @Test fun nomeSanitizado() =
        assertEquals("Ana_Souza_Filhos_LTDA", ExportNames.base(resume))

    @Test fun nomeVazioUsaFallback() =
        assertEquals("curriculo", ExportNames.base(Resume(id = "x")))

    @Test fun nomeSoComSimbolosUsaFallback() =
        assertEquals("curriculo", ExportNames.base(Resume(id = "x", personal = PersonalInfo(fullName = "@@@ ###"))))
}
