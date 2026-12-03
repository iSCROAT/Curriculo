package com.iscroat.vitae.domain

import com.iscroat.vitae.data.Resume

/** Validações puras — compartilhadas pelos campos do assistente e pelos testes unitários. */
object Validation {
    private val EMAIL = Regex("^[A-Za-z0-9+_.%-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(value: String): Boolean =
        value.isBlank() || EMAIL.matches(value.trim())

    fun isValidPhone(value: String): Boolean {
        if (value.isBlank()) return true
        val digits = value.count { it.isDigit() }
        return digits in 8..15 && value.all { it.isDigit() || it in " +()-." }
    }

    fun isFilled(value: String): Boolean = value.isNotBlank()

    /** Percentual de preenchimento ponderado, usado na home e na revisão. */
    fun completeness(resume: Resume): Int {
        var score = 0
        if (resume.personal.fullName.isNotBlank()) score += 20
        if (resume.personal.jobTitle.isNotBlank()) score += 10
        if (resume.personal.email.isNotBlank() || resume.personal.phone.isNotBlank()) score += 10
        if (resume.summary.isNotBlank()) score += 15
        if (resume.experiences.isNotEmpty()) score += 20
        if (resume.education.isNotEmpty()) score += 10
        if (resume.skills.isNotEmpty()) score += 10
        if (resume.languages.isNotEmpty()) score += 5
        return score
    }

    fun missingSections(resume: Resume): List<String> = buildList {
        if (resume.personal.fullName.isBlank()) add("nome completo")
        if (resume.personal.jobTitle.isBlank()) add("cargo/objetivo")
        if (resume.personal.email.isBlank() && resume.personal.phone.isBlank()) add("contato")
        if (resume.summary.isBlank()) add("resumo")
        if (resume.experiences.isEmpty()) add("experiência")
        if (resume.education.isEmpty()) add("formação")
        if (resume.skills.isEmpty()) add("habilidades")
        if (resume.languages.isEmpty()) add("idiomas")
    }
}
