package com.panendurian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FormatTest {
    @Test
    fun nomorPohonDiurutkanSecaraAlami() {
        val acak = listOf("A-10", "B-1", "A-2", "a-1", "12", "2", "A-02")
        assertEquals(
            listOf("2", "12", "a-1", "A-2", "A-02", "A-10", "B-1"),
            acak.sortedWith(urutanAlami),
        )
    }

    @Test
    fun beratMenerimaKomaDanTitik() {
        assertEquals(2.5, parseBerat("2,5")!!, 0.0001)
        assertEquals(2.5, parseBerat(" 2.5 ")!!, 0.0001)
        assertNull(parseBerat("abc"))
    }

    @Test
    fun beratDiformatGayaIndonesia() {
        assertEquals("2,5 kg", formatKg(2.5))
        assertEquals("1.234,57 kg", formatKg(1234.567))
        assertEquals("3 kg", formatKg(3.0))
    }

    @Test
    fun labelHariUntukHariIniDanKemarin() {
        val hariIni = LocalDate.of(2026, 12, 19)
        assertEquals("Hari ini · 19 Des 2026", labelHari(hariIni, hariIni))
        assertEquals("Kemarin · 18 Des 2026", labelHari(hariIni.minusDays(1), hariIni))
    }
}
