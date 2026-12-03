package com.iscroat.vitae

import com.iscroat.vitae.data.Education
import com.iscroat.vitae.data.Experience
import com.iscroat.vitae.data.LanguageSkill
import com.iscroat.vitae.data.PersonalInfo
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.domain.Validation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {
    @Test fun emailValido() = assertTrue(Validation.isValidEmail("ana.souza@exemplo.com.br"))
    @Test fun emailInvalido() = assertFalse(Validation.isValidEmail("ana@"))
    @Test fun emailVazioAceito() = assertTrue(Validation.isValidEmail(""))
    @Test fun telefoneValido() = assertTrue(Validation.isValidPhone("(64) 99999-1234"))
    @Test fun telefoneCurto() = assertFalse(Validation.isValidPhone("123"))
    @Test fun telefoneComLetras() = assertFalse(Validation.isValidPhone("abc12345678"))

    @Test fun completudeVazia() = assertEquals(0, Validation.completeness(Resume(id = "x")))

    @Test fun completudeCheia() {
        val r = Resume(
            id = "x",
            personal = PersonalInfo(fullName = "Ana Souza", jobTitle = "Analista", email = "a@b.com"),
            summary = "Resumo",
            experiences = listOf(Experience(id = "e1", role = "Analista", company = "ACME")),
            education = listOf(Education(id = "f1", degree = "Bacharelado", institution = "UFG")),
            skills = listOf("Organização"),
            languages = listOf(LanguageSkill(id = "l1", name = "Inglês", level = "Avançado")),
        )
        assertEquals(100, Validation.completeness(r))
        assertTrue(Validation.missingSections(r).isEmpty())
    }

    @Test fun faltantesDoVazio() {
        val missing = Validation.missingSections(Resume(id = "x"))
        assertTrue(missing.contains("nome completo"))
        assertTrue(missing.contains("experiência"))
        assertEquals(8, missing.size)
    }
}
