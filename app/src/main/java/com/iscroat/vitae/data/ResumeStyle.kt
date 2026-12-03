package com.iscroat.vitae.data

/** Resolve a cor/fonte efetivas combinando o modelo com as escolhas do usuário. */
object ResumeStyle {
    val ACCENT_OPTIONS = listOf(
        "#14335C", "#0F766E", "#7C2D3E", "#1F2937",
        "#37474F", "#1B5E20", "#C2410C", "#4338CA",
    )

    fun parseHex(hex: String): Long? {
        val h = hex.trim().removePrefix("#")
        if (!Regex("^[0-9A-Fa-f]{6}$").matches(h)) return null
        return 0xFF000000L or h.toLong(16)
    }

    fun accent(resume: Resume, spec: TemplateSpec): Long = parseHex(resume.accentHex) ?: spec.accent

    fun serif(resume: Resume, spec: TemplateSpec): Boolean = when (resume.font) {
        "sans" -> false
        "serif" -> true
        else -> spec.serif
    }
}
