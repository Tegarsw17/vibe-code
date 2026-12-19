package com.panendurian.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun dariTanggal(tanggal: LocalDate): Long = tanggal.toEpochDay()

    @TypeConverter
    fun keTanggal(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    @TypeConverter
    fun dariCara(cara: CaraPanen): String = cara.name

    @TypeConverter
    fun keCara(nilai: String): CaraPanen = CaraPanen.valueOf(nilai)
}
