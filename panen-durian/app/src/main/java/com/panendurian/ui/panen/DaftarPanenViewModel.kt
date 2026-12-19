package com.panendurian.ui.panen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.panendurian.data.CaraPanen
import com.panendurian.data.DurianRepository
import com.panendurian.data.PanenLengkap
import com.panendurian.ui.pabrikVm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

enum class FilterCara(val label: String, val cara: CaraPanen?) {
    SEMUA("Semua", null),
    DIPETIK("Dipetik", CaraPanen.DIPETIK),
    JATUHAN("Jatuhan", CaraPanen.JATUHAN),
}

data class Ringkasan(
    val jumlahBuah: Int = 0,
    val totalKg: Double = 0.0,
    val dipetik: Int = 0,
    val jatuhan: Int = 0,
) {
    val rataKg: Double get() = if (jumlahBuah == 0) 0.0 else totalKg / jumlahBuah
}

data class GrupHari(val tanggal: LocalDate, val daftar: List<PanenLengkap>) {
    val totalKg: Double get() = daftar.sumOf { it.panen.beratKg }
}

data class DaftarPanenUiState(
    val memuat: Boolean = true,
    val adaPohon: Boolean = false,
    val adaPanen: Boolean = false,
    val filter: FilterCara = FilterCara.SEMUA,
    val ringkasan: Ringkasan = Ringkasan(),
    val grup: List<GrupHari> = emptyList(),
)

fun List<PanenLengkap>.ringkas() = Ringkasan(
    jumlahBuah = size,
    totalKg = sumOf { it.panen.beratKg },
    dipetik = count { it.panen.cara == CaraPanen.DIPETIK },
    jatuhan = count { it.panen.cara == CaraPanen.JATUHAN },
)

fun List<PanenLengkap>.kelompokkanPerHari(): List<GrupHari> =
    groupBy { it.panen.tanggal }.map { (tanggal, daftar) -> GrupHari(tanggal, daftar) }

class DaftarPanenViewModel(repo: DurianRepository) : ViewModel() {
    private val filter = MutableStateFlow(FilterCara.SEMUA)

    val uiState: StateFlow<DaftarPanenUiState> = combine(
        repo.semuaPanen,
        repo.semuaPohon.map { it.isNotEmpty() },
        filter,
    ) { semua, adaPohon, f ->
        val terfilter = if (f.cara == null) semua else semua.filter { it.panen.cara == f.cara }
        DaftarPanenUiState(
            memuat = false,
            adaPohon = adaPohon,
            adaPanen = semua.isNotEmpty(),
            filter = f,
            ringkasan = semua.ringkas(),
            grup = terfilter.kelompokkanPerHari(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DaftarPanenUiState())

    fun pilihFilter(f: FilterCara) {
        filter.value = f
    }

    companion object {
        val Factory = pabrikVm { repo, _ -> DaftarPanenViewModel(repo) }
    }
}
