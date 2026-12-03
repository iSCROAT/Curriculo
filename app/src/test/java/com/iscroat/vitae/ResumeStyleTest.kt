package com.iscroat.vitae

import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.data.ResumeStyle
import com.iscroat.vitae.data.TemplateId
import com.iscroat.vitae.data.Templates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeStyleTest {
    private val classico = Templates.byId(TemplateId.CLASSICO)
    private val elegante = Templates.byId(TemplateId.ELEGANTE)

    @Test fun parseHexValido() = assertEquals(0xFF14335CL, ResumeStyle.parseHex("#14335C"))
    @Test fun parseHexSemJogoDaVelha() = assertEquals(0xFF0F766EL, ResumeStyle.parseHex("0f766e"))
    @Test fun parseHexInvalido() {
        assertNull(ResumeStyle.parseHex(""))
        assertNull(ResumeStyle.parseHex("#12345"))
        assertNull(ResumeStyle.parseHex("zzzzzz"))
        assertNull(ResumeStyle.parseHex("#1234567"))
    }
    @Test fun semOverrideUsaCorDoModelo() {
        val r = Resume(id = "1")
        assertEquals(classico.accent, ResumeStyle.accent(r, classico))
    }
    @Test fun overrideDeCorVence() {
        val r = Resume(id = "1", accentHex = "#C2410C")
        assertEquals(0xFFC2410CL, ResumeStyle.accent(r, classico))
    }
    @Test fun hexInvalidoCaiNoModelo() {
        val r = Resume(id = "1", accentHex = "banana")
        assertEquals(classico.accent, ResumeStyle.accent(r, classico))
    }
    @Test fun fonteAutoSegueModelo() {
        val r = Resume(id = "1", font = "auto")
        assertFalse(ResumeStyle.serif(r, classico))
        assertTrue(ResumeStyle.serif(r, elegante))
    }
    @Test fun fonteSerifadaVenceModelo() {
        val r = Resume(id = "1", font = "serif")
        assertTrue(ResumeStyle.serif(r, classico))
    }
    @Test fun fonteSemSerifaVenceModelo() {
        val r = Resume(id = "1", font = "sans")
        assertFalse(ResumeStyle.serif(r, elegante))
    }
    @Test fun paletaTemOitoCoresValidas() {
        assertEquals(8, ResumeStyle.ACCENT_OPTIONS.size)
        ResumeStyle.ACCENT_OPTIONS.forEach { hex ->
            assertEquals(0xFF000000L, (ResumeStyle.parseHex(hex) ?: 0L) and 0xFF000000L)
        }
    }
}
