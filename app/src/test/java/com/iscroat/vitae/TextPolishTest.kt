package com.iscroat.vitae

import com.iscroat.vitae.domain.TextPolish
import org.junit.Assert.assertEquals
import org.junit.Test

class TextPolishTest {
    @Test fun normalizaEspacos() =
        assertEquals("Atendi clientes com cordialidade.", TextPolish.polish("  atendi   clientes  com cordialidade  "))

    @Test fun removeEuInicial() =
        assertEquals("Gerenciei a equipe de vendas.", TextPolish.polish("eu gerenciei a equipe de vendas"))

    @Test fun capitalizaPrimeiraLetra() =
        assertEquals("Organizei o estoque.", TextPolish.polish("organizei o estoque"))

    @Test fun preservaPontuacaoExistente() {
        assertEquals("Resultados acima da meta!", TextPolish.polish("resultados acima da meta!"))
        assertEquals("Atuei em projetos ágeis?", TextPolish.polish("atuei em projetos ágeis?"))
    }

    @Test fun vazioPermaneceVazio() = assertEquals("", TextPolish.polish("   "))

    @Test fun naoInventaConteudo() {
        val original = "vendi software para pequenas empresas"
        val polished = TextPolish.polish(original)
        // Apenas capitalização e ponto final — nenhuma palavra nova.
        assertEquals("Vendi software para pequenas empresas.", polished)
    }

    @Test fun polimentoDeLista() =
        assertEquals(
            listOf("Aumentei as vendas.", "Reduzi custos."),
            TextPolish.polishBullets(listOf(" aumentei as vendas ", "reduzi custos")),
        )
}
