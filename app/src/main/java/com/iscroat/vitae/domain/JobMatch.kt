package com.iscroat.vitae.domain

import com.iscroat.vitae.data.SuggestionCatalog

/**
 * Extração de palavras-chave da vaga e relevância de habilidades/frases — a etapa
 * "extract job requirements / highlight relevant strengths" do TailorCV, offline.
 */
object JobMatch {
    private val STOP = setOf(
        "de", "da", "do", "das", "dos", "e", "em", "para", "com", "a", "o", "as", "os",
        "um", "uma", "que", "se", "na", "no", "nas", "nos", "por", "ao", "aos", "ou",
        "como", "mais", "ser", "ter", "sua", "seu", "suas", "seus", "the", "and", "for",
        "with", "you", "your", "will", "are", "our", "buscamos", "requisitos", "vaga",
    )

    fun keywords(job: String, limit: Int = 12): List<String> =
        SuggestionSearch.normalize(job)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 && it !in STOP }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(limit)

    fun relevance(text: String, keywords: List<String>): Int {
        val n = SuggestionSearch.normalize(text)
        return keywords.count { n.contains(it) }
    }

    fun suggestSkills(catalog: SuggestionCatalog, job: String, existing: List<String>): List<String> {
        val kw = keywords(job)
        if (kw.isEmpty()) return emptyList()
        return catalog.roles.flatMap { it.skills }.distinct()
            .filter { s -> existing.none { it.equals(s, ignoreCase = true) } }
            .map { it to relevance(it, kw) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(8)
    }
}
