package com.iscroat.vitae

import com.iscroat.vitae.data.TemplateId
import com.iscroat.vitae.data.TemplateLayout
import com.iscroat.vitae.data.Templates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplatesTest {
    @Test fun seteModelos() = assertEquals(7, Templates.all.size)
    @Test fun idsUnicos() = assertEquals(7, Templates.all.map { it.id }.toSet().size)
    @Test fun fallbackParaDesconhecido() = assertEquals(TemplateId.CLASSICO, Templates.byId("NAO_EXISTE").id)
    @Test fun eleganteEhSerifado() = assertTrue(Templates.byId(TemplateId.ELEGANTE).serif)
    @Test fun academicoEhSerifado() = assertTrue(Templates.byId(TemplateId.ACADEMICO).serif)
    @Test fun atsNaoEhSerifado() = assertFalse(Templates.byId(TemplateId.ATS).serif)
    @Test fun todosOsLayoutsSaoCobertos() {
        val usados = Templates.all.map { it.layout }.toSet()
        assertEquals(TemplateLayout.entries.toSet(), usados)
    }
    @Test fun coresSaoArgbValidas() {
        Templates.all.forEach { spec ->
            val alpha = (spec.accent shr 24) and 0xFF
            assertEquals(255L, alpha)
        }
    }
}
