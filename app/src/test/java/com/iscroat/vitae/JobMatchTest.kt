package com.iscroat.vitae

import com.iscroat.vitae.data.RoleSuggestion
import com.iscroat.vitae.data.SuggestionCatalog
import com.iscroat.vitae.domain.JobMatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JobMatchTest {
    private val catalog = SuggestionCatalog(
        listOf(
            RoleSuggestion(
                title = "Assistente de Marketing",
                skills = listOf("Redes sociais", "Excel", "Copywriting", "SEO"),
            ),
            RoleSuggestion(title = "Vendedor", skills = listOf("Negociação", "CRM")),
        ),
    )

    @Test fun extraiPalavrasRelevantes() {
        val kw = JobMatch.keywords("Buscamos profissional de marketing digital com experiência em marketing de conteúdo")
        assertTrue(kw.contains("marketing"))
        assertFalse(kw.contains("com"))
        assertFalse(kw.contains("de"))
    }

    @Test fun ordenaPorFrequencia() {
        val kw = JobMatch.keywords("excel excel excel planilhas planilhas")
        assertEquals("excel", kw.first())
        assertEquals("planilhas", kw[1])
    }

    @Test fun ignoraAcentos() {
        val kw = JobMatch.keywords("Experiência com experiência em EXPERIENCIA")
        assertEquals("experiencia", kw.first())
    }

    @Test fun limiteRespeitado() = assertTrue(JobMatch.keywords("a b c um dois tres quatro cinco seis sete oito nove dez onze doze treze quatorze", limit = 5).size <= 5)

    @Test fun relevanciaContaOcorrencias() {
        val kw = JobMatch.keywords("marketing digital seo")
        assertEquals(2, JobMatch.relevance("Marketing e SEO", kw))
        assertEquals(0, JobMatch.relevance("Culinária", kw))
    }

    @Test fun sugereHabilidadesDoCatalogo() {
        val suggested = JobMatch.suggestSkills(catalog, "vaga com foco em seo e redes sociais", existing = emptyList())
        assertTrue(suggested.contains("SEO"))
        assertTrue(suggested.contains("Redes sociais"))
        assertFalse(suggested.contains("Negociação"))
    }

    @Test fun naoSugereHabilidadeJaListada() {
        val suggested = JobMatch.suggestSkills(catalog, "seo", existing = listOf("seo"))
        assertFalse(suggested.any { it.equals("SEO", ignoreCase = true) })
    }

    @Test fun vagaVaziaNaoSugereNada() =
        assertTrue(JobMatch.suggestSkills(catalog, "", existing = emptyList()).isEmpty())
}
