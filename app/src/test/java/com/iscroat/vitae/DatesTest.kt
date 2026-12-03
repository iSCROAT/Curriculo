package com.iscroat.vitae

import com.iscroat.vitae.domain.Dates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DatesTest {
    @Test fun mesAno() = assertEquals(3 to 2021, Dates.parse("03/2021"))
    @Test fun anoPuro() = assertEquals(0 to 2021, Dates.parse("2021"))
    @Test fun mesInvalido() = assertNull(Dates.parse("13/2021"))
    @Test fun lixo() = assertNull(Dates.parse("abc"))
    @Test fun anoForaDoIntervalo() = assertNull(Dates.parse("1800"))
    @Test fun vazioEhValido() = assertTrue(Dates.isValid(""))
    @Test fun formataMes() = assertEquals("mar 2021", Dates.format("03/2021"))
    @Test fun formataAno() = assertEquals("2021", Dates.format("2021"))
    @Test fun periodoAtual() = assertEquals("mar 2021 – atual", Dates.period("03/2021", "", current = true))
    @Test fun periodoFechado() = assertEquals("mar 2021 – dez 2023", Dates.period("03/2021", "12/2023", current = false))
    @Test fun ordemCorreta() = assertTrue(Dates.isOrdered("03/2021", "12/2023"))
    @Test fun ordemInvertida() = assertFalse(Dates.isOrdered("12/2023", "03/2021"))
    @Test fun mesmoMesEhValido() = assertTrue(Dates.isOrdered("03/2021", "03/2021"))
}
