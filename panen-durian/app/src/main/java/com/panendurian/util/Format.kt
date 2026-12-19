package com.panendurian.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val localeId: Locale = Locale.forLanguageTag("id-ID")

private val formatAngka: NumberFormat
    get() = NumberFormat.getNumberInstance(localeId).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }

/** 2.5 → "2,5 kg" */
fun formatKg(kg: Double): String = "${formatAngka.format(kg)} kg"

fun formatAngka(nilai: Double): String = formatAngka.format(nilai)

private val tanggalPanjang = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId)
private val tanggalHari = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", localeId)
private val tanggalPendek = DateTimeFormatter.ofPattern("d MMM yyyy", localeId)

fun formatTanggalPanjang(tanggal: LocalDate): String = tanggalPanjang.format(tanggal)

fun formatTanggal(tanggal: LocalDate): String = tanggalPendek.format(tanggal)

/** Label grup tanggal: "Hari ini", "Kemarin", atau tanggal lengkap. */
fun labelHari(tanggal: LocalDate, hariIni: LocalDate = LocalDate.now()): String = when (tanggal) {
    hariIni -> "Hari ini · ${formatTanggal(tanggal)}"
    hariIni.minusDays(1) -> "Kemarin · ${formatTanggal(tanggal)}"
    else -> tanggalHari.format(tanggal)
}

/** Ubah teks berat ("2,5" atau "2.5") menjadi angka. */
fun parseBerat(teks: String): Double? = teks.trim().replace(',', '.').toDoubleOrNull()

/**
 * Urutan alami untuk nomor pohon sehingga "A-2" muncul sebelum "A-10".
 */
val urutanAlami: Comparator<String> = Comparator { a, b ->
    val bagianA = Regex("\\d+|\\D+").findAll(a.lowercase()).map { it.value }.toList()
    val bagianB = Regex("\\d+|\\D+").findAll(b.lowercase()).map { it.value }.toList()
    for (i in 0 until minOf(bagianA.size, bagianB.size)) {
        val x = bagianA[i]
        val y = bagianB[i]
        val hasil = if (x[0].isDigit() && y[0].isDigit()) {
            x.trimStart('0').length.compareTo(y.trimStart('0').length)
                .takeIf { it != 0 } ?: x.trimStart('0').compareTo(y.trimStart('0'))
        } else {
            x.compareTo(y)
        }
        if (hasil != 0) return@Comparator hasil
    }
    bagianA.size.compareTo(bagianB.size)
}
