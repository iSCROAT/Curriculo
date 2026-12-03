package com.iscroat.vitae.data

import android.content.Context
import kotlinx.serialization.Serializable

@Serializable
data class RoleSuggestion(
    val title: String,
    val keywords: List<String> = emptyList(),
    val summary: String = "",
    val bullets: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
)

@Serializable
data class SuggestionData(val roles: List<RoleSuggestion> = emptyList())

/**
 * Catálogo offline de frases profissionais por cargo ("Exemplos dos nossos especialistas").
 * No MVP é 100% local; a v2 poderá implementar a mesma interface com IA (ver docs/ARCHITECTURE.md).
 */
class SuggestionCatalog(val roles: List<RoleSuggestion>) {
    companion object {
        fun parse(text: String): SuggestionCatalog =
            SuggestionCatalog(ResumeCodec.json.decodeFromString(SuggestionData.serializer(), text).roles)

        fun load(context: Context): SuggestionCatalog =
            parse(context.assets.open("suggestions.json").bufferedReader().use { it.readText() })
    }
}
