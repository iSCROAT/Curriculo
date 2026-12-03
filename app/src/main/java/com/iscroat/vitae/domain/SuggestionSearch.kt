package com.iscroat.vitae.domain

import com.iscroat.vitae.data.RoleSuggestion
import com.iscroat.vitae.data.SuggestionCatalog
import java.text.Normalizer

/** Busca de sugestões sem acentos e sem diferenciar maiúsculas. Pura e testável. */
object SuggestionSearch {
    fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
            .trim()

    fun roles(catalog: SuggestionCatalog, query: String): List<RoleSuggestion> {
        val q = normalize(query)
        if (q.isBlank()) return catalog.roles
        return catalog.roles
            .map { role ->
                val title = normalize(role.title)
                val score = when {
                    title == q -> 100
                    title.startsWith(q) -> 80
                    title.contains(q) -> 60
                    role.keywords.any { normalize(it).contains(q) } -> 40
                    else -> 0
                }
                role to score
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    /** Frases de realização: primeiro do cargo informado, depois busca textual global. */
    fun bullets(catalog: SuggestionCatalog, query: String, roleTitle: String = ""): List<String> {
        val role = catalog.roles.firstOrNull { normalize(it.title) == normalize(roleTitle) }
            ?: roles(catalog, roleTitle.ifBlank { query }).firstOrNull()
        val base = role?.bullets ?: catalog.roles.flatMap { it.bullets }
        val q = normalize(query)
        return if (q.isBlank()) base else base.filter { normalize(it).contains(q) }
    }

    fun skills(catalog: SuggestionCatalog, roleTitle: String): List<String> {
        val role = catalog.roles.firstOrNull { normalize(it.title) == normalize(roleTitle) }
            ?: roles(catalog, roleTitle).firstOrNull()
        return role?.skills ?: emptyList()
    }

    fun summaryFor(catalog: SuggestionCatalog, roleTitle: String): String? {
        val role = catalog.roles.firstOrNull { normalize(it.title) == normalize(roleTitle) }
            ?: roles(catalog, roleTitle).firstOrNull()
        return role?.summary?.ifBlank { null }
    }
}
