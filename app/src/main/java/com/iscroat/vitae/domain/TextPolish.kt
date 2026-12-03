package com.iscroat.vitae.domain

/**
 * Polimento de formalidade offline, inspirado no TailorCV (MIT): melhora tom e clareza
 * SEM inventar ou exagerar conteúdo — apenas normaliza espaços, capitalização e pontuação.
 * A versão com IA (v2) usará os prompts do TailorCV via SuggestionEngine.
 */
object TextPolish {
    fun polish(text: String): String {
        var t = text.trim().replace(Regex("\\s+"), " ")
        if (t.isEmpty()) return t
        t = t.replace(Regex("^(eu|Eu)\\s+"), "")
        t = t.replaceFirstChar { it.uppercase() }
        if (t.last() !in ".!?") t += "."
        return t
    }

    fun polishBullets(bullets: List<String>): List<String> = bullets.map { polish(it) }
}
