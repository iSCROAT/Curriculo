package com.iscroat.vitae

import com.iscroat.vitae.data.RoleSuggestion
import com.iscroat.vitae.data.SuggestionCatalog
import com.iscroat.vitae.domain.SuggestionSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionSearchTest {
    private val catalog = SuggestionCatalog(
        listOf(
            RoleSuggestion(
                title = "Assistente de Marketing",
                keywords = listOf("mídias sociais", "conteúdo"),
                summary = "Resumo de marketing.",
                bullets = listOf("Criei conteúdos para redes sociais.", "Monitorei métricas de alcance."),
                skills = listOf("Redes sociais", "Canva"),
            ),
            RoleSuggestion(
                title = "Estágio / Primeiro Emprego",
                keywords = listOf("estagiário", "trainee"),
                summary = "Resumo de estágio.",
                bullets = listOf("Apoiei a equipe na organização de tarefas."),
                skills = listOf("Vontade de aprender"),
            ),
        ),
    )

    @Test fun normalizaAcentos() = assertEquals("assistencia", SuggestionSearch.normalize("Assistência"))
    @Test fun buscaPorTitulo() = assertEquals("Assistente de Marketing", SuggestionSearch.roles(catalog, "marketing").first().title)
    @Test fun buscaSemAcento() = assertEquals("Estágio / Primeiro Emprego", SuggestionSearch.roles(catalog, "estagio").first().title)
    @Test fun buscaPorKeyword() = assertEquals("Assistente de Marketing", SuggestionSearch.roles(catalog, "conteudo").first().title)
    @Test fun buscaVaziaRetornaTudo() = assertEquals(2, SuggestionSearch.roles(catalog, "").size)
    @Test fun buscaSemResultado() = assertTrue(SuggestionSearch.roles(catalog, "astronauta").isEmpty())
    @Test fun bulletsDoCargo() = assertEquals(2, SuggestionSearch.bullets(catalog, "", "Assistente de Marketing").size)
    @Test fun bulletsFiltrados() = assertEquals(1, SuggestionSearch.bullets(catalog, "métricas", "Assistente de Marketing").size)
    @Test fun skillsDoCargo() = assertEquals(listOf("Redes sociais", "Canva"), SuggestionSearch.skills(catalog, "Assistente de Marketing"))
    @Test fun resumoDoCargo() = assertEquals("Resumo de marketing.", SuggestionSearch.summaryFor(catalog, "marketing"))

    @Test fun parseCatalogoJson() {
        val parsed = SuggestionCatalog.parse("""{"roles":[{"title":"Vendedor","bullets":["Vendi."]}]}""")
        assertEquals(1, parsed.roles.size)
        assertEquals("Vendedor", parsed.roles[0].title)
    }
}
