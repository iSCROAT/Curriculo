package com.iscroat.vitae.data

import kotlinx.serialization.Serializable

/** Documento de currículo. Todo o estado do usuário vive offline, em arquivos JSON. */
@Serializable
data class Resume(
    val schemaVersion: Int = 1,
    val id: String,
    val title: String = "Meu currículo",
    val templateId: String = TemplateId.CLASSICO.name,
    val personal: PersonalInfo = PersonalInfo(),
    val summary: String = "",
    val experiences: List<Experience> = emptyList(),
    val education: List<Education> = emptyList(),
    val skills: List<String> = emptyList(),
    val languages: List<LanguageSkill> = emptyList(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

@Serializable
data class PersonalInfo(
    val fullName: String = "",
    val jobTitle: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val address: String = "",
    val linkedin: String = "",
    val website: String = "",
)

@Serializable
data class Experience(
    val id: String,
    val role: String = "",
    val company: String = "",
    val location: String = "",
    val start: String = "",
    val end: String = "",
    val current: Boolean = false,
    val bullets: List<String> = emptyList(),
)

@Serializable
data class Education(
    val id: String,
    val degree: String = "",
    val institution: String = "",
    val start: String = "",
    val end: String = "",
    val current: Boolean = false,
)

@Serializable
data class LanguageSkill(
    val id: String,
    val name: String = "",
    val level: String = LEVELS[1],
) {
    companion object {
        val LEVELS = listOf("Básico", "Intermediário", "Avançado", "Fluente", "Nativo")
    }
}
