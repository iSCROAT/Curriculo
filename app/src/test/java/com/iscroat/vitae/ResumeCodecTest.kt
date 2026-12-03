package com.iscroat.vitae

import com.iscroat.vitae.data.Experience
import com.iscroat.vitae.data.PersonalInfo
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.data.ResumeCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeCodecTest {
    @Test fun roundTrip() {
        val r = Resume(
            id = "abc",
            title = "Currículo da Ana",
            personal = PersonalInfo(fullName = "Ana Souza", email = "ana@exemplo.com"),
            summary = "Profissional dedicada.",
            experiences = listOf(Experience(id = "e1", role = "Analista", company = "ACME", bullets = listOf("Entreguei X."))),
            skills = listOf("Kotlin", "Compose"),
        )
        assertEquals(r, ResumeCodec.decode(ResumeCodec.encode(r)))
    }

    @Test fun camposDesconhecidosSaoIgnorados() {
        val text = """{"id":"x","campoFuturo":42,"personal":{"fullName":"Ana","extra":"ok"}}"""
        val r = ResumeCodec.decode(text)
        assertEquals("x", r.id)
        assertEquals("Ana", r.personal.fullName)
    }

    @Test fun defaultsPreenchidos() {
        val r = ResumeCodec.decode("""{"id":"x"}""")
        assertEquals(1, r.schemaVersion)
        assertEquals("CLASSICO", r.templateId)
        assertTrue(r.experiences.isEmpty())
        assertEquals("Meu currículo", r.title)
    }

    @Test fun jsonDaV01GanhaDefaultsDaV02() {
        val r = ResumeCodec.decode("""{"id":"antigo","title":"Antigo","templateId":"MODERNO"}""")
        assertEquals("", r.accentHex)
        assertEquals("auto", r.font)
        assertEquals("", r.photoPath)
        assertEquals("", r.jobDescription)
    }

    @Test fun roundTripComCamposDaV02() {
        val r = Resume(
            id = "v02",
            accentHex = "#C2410C",
            font = "serif",
            photoPath = "v02.jpg",
            jobDescription = "Vaga de marketing com foco em SEO.",
        )
        assertEquals(r, ResumeCodec.decode(ResumeCodec.encode(r)))
    }
}
