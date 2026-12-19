package com.panendurian.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Satu pohon durian di kebun. Nomor pohon unik, mis. "A-01" atau "12". */
@Entity(
    tableName = "pohon",
    indices = [Index(value = ["nomor"], unique = true)],
)
data class Pohon(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nomor: String,
    val varietas: String,
    @ColumnInfo(name = "dibuat_pada") val dibuatPada: Long = System.currentTimeMillis(),
)

enum class CaraPanen(val label: String) {
    DIPETIK("Dipetik"),
    JATUHAN("Jatuhan"),
}

/** Satu buah durian yang dipanen dari sebuah pohon. */
@Entity(
    tableName = "panen",
    foreignKeys = [
        ForeignKey(
            entity = Pohon::class,
            parentColumns = ["id"],
            childColumns = ["pohon_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("pohon_id"), Index("tanggal")],
)
data class Panen(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "pohon_id") val pohonId: Long,
    @ColumnInfo(name = "berat_kg") val beratKg: Double,
    val tanggal: LocalDate,
    val cara: CaraPanen,
    @ColumnInfo(name = "dibuat_pada") val dibuatPada: Long = System.currentTimeMillis(),
)

/** Pohon beserta ringkasan hasil panennya. */
data class PohonRingkas(
    @Embedded val pohon: Pohon,
    @ColumnInfo(name = "jumlah_buah") val jumlahBuah: Int,
    @ColumnInfo(name = "total_berat") val totalBerat: Double,
)

/** Data panen beserta nomor dan varietas pohonnya. */
data class PanenLengkap(
    @Embedded val panen: Panen,
    @ColumnInfo(name = "nomor_pohon") val nomorPohon: String,
    @ColumnInfo(name = "varietas") val varietas: String,
)
