package com.iscroat.vitae.domain

/** Datas de currículo em pt-BR: "MM/AAAA" ou "AAAA". Funções puras e testáveis. */
object Dates {
    private val MONTHS = listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")

    /** Retorna (mês, ano) ou (0, ano) para ano puro; null se inválido. */
    fun parse(value: String): Pair<Int, Int>? {
        val v = value.trim()
        if (v.isEmpty()) return null
        val yearOnly = Regex("^(\\d{4})$").find(v)
        if (yearOnly != null) {
            val year = yearOnly.groupValues[1].toInt()
            return if (year in 1950..2100) 0 to year else null
        }
        val m = Regex("^(\\d{1,2})/(\\d{4})$").find(v) ?: return null
        val month = m.groupValues[1].toInt()
        val year = m.groupValues[2].toInt()
        return if (month in 1..12 && year in 1950..2100) month to year else null
    }

    fun isValid(value: String): Boolean = value.isBlank() || parse(value) != null

    fun format(value: String): String {
        val (month, year) = parse(value) ?: return value
        return if (month == 0) year.toString() else "${MONTHS[month - 1]} $year"
    }

    fun period(start: String, end: String, current: Boolean): String {
        val s = format(start)
        val e = if (current) "atual" else format(end)
        return when {
            s.isBlank() && e.isBlank() -> ""
            s.isBlank() -> e
            e.isBlank() -> s
            else -> "$s – $e"
        }
    }

    fun isOrdered(start: String, end: String): Boolean {
        val s = parse(start) ?: return true
        val e = parse(end) ?: return true
        val sv = s.second * 12 + s.first
        val ev = e.second * 12 + e.first
        return ev >= sv
    }
}
