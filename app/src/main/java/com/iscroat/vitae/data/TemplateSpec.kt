package com.iscroat.vitae.data

enum class TemplateId { CLASSICO, MODERNO, ELEGANTE, ATS, EXECUTIVO, ACADEMICO, VIBRANTE }

enum class TemplateLayout { TWO_COLUMN_LEFT, SIDEBAR, SINGLE_CENTERED, SINGLE_PLAIN }

/** Especificação visual de um modelo. Compartilhada pelo preview Compose e pelo exportador de PDF. */
data class TemplateSpec(
    val id: TemplateId,
    val displayName: String,
    val description: String,
    val accent: Long,
    val layout: TemplateLayout,
    val serif: Boolean,
)

object Templates {
    val all: List<TemplateSpec> = listOf(
        TemplateSpec(
            id = TemplateId.CLASSICO,
            displayName = "Clássico",
            description = "Cabeçalho azul-marinho e duas colunas. Equilíbrio entre tradição e organização.",
            accent = 0xFF14335C,
            layout = TemplateLayout.TWO_COLUMN_LEFT,
            serif = false,
        ),
        TemplateSpec(
            id = TemplateId.MODERNO,
            displayName = "Moderno",
            description = "Barra lateral colorida com contato e habilidades em destaque.",
            accent = 0xFF0F766E,
            layout = TemplateLayout.SIDEBAR,
            serif = false,
        ),
        TemplateSpec(
            id = TemplateId.ELEGANTE,
            displayName = "Elegante",
            description = "Tipografia serifada e cabeçalho centralizado. Sóbrio e acadêmico.",
            accent = 0xFF7C2D3E,
            layout = TemplateLayout.SINGLE_CENTERED,
            serif = true,
        ),
        TemplateSpec(
            id = TemplateId.ATS,
            displayName = "Essencial (ATS)",
            description = "Uma coluna, sem gráficos. Máxima compatibilidade com robôs de triagem.",
            accent = 0xFF1F2937,
            layout = TemplateLayout.SINGLE_PLAIN,
            serif = false,
        ),
        TemplateSpec(
            id = TemplateId.EXECUTIVO,
            displayName = "Executivo",
            description = "Duas colunas em grafite sóbrio. Para liderança e gestão.",
            accent = 0xFF37474F,
            layout = TemplateLayout.TWO_COLUMN_LEFT,
            serif = false,
        ),
        TemplateSpec(
            id = TemplateId.ACADEMICO,
            displayName = "Acadêmico",
            description = "Serifado e centralizado em verde profundo. Pesquisa e docência.",
            accent = 0xFF1B5E20,
            layout = TemplateLayout.SINGLE_CENTERED,
            serif = true,
        ),
        TemplateSpec(
            id = TemplateId.VIBRANTE,
            displayName = "Vibrante",
            description = "Barra lateral em laranja criativo. Marketing, design e comunicação.",
            accent = 0xFFC2410C,
            layout = TemplateLayout.SIDEBAR,
            serif = false,
        ),
    )

    fun byId(id: String): TemplateSpec = all.firstOrNull { it.id.name == id } ?: all.first()

    fun byId(id: TemplateId): TemplateSpec = all.first { it.id == id }
}
