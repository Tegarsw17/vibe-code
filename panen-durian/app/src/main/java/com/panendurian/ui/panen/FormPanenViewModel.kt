package com.panendurian.ui.panen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.panendurian.data.CaraPanen
import com.panendurian.data.DurianRepository
import com.panendurian.data.Panen
import com.panendurian.data.Pohon
import com.panendurian.ui.RuteFormPanen
import com.panendurian.ui.pabrikVm
import com.panendurian.util.formatAngka
import com.panendurian.util.formatKg
import com.panendurian.util.parseBerat
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface PeristiwaForm {
    data object Selesai : PeristiwaForm
    data class Tersimpan(val pesan: String) : PeristiwaForm
}

const val BERAT_MAKS_KG = 20.0

class FormPanenViewModel(
    private val repo: DurianRepository,
    handle: SavedStateHandle,
) : ViewModel() {
    private val rute = handle.toRoute<RuteFormPanen>()
    private var panenLama: Panen? = null

    val modeUbah: Boolean = rute.panenId != 0L

    val semuaPohon: StateFlow<List<Pohon>> =
        repo.semuaPohon.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var pohon by mutableStateOf<Pohon?>(null)
        private set
    var beratTeks by mutableStateOf("")
        private set
    var tanggal by mutableStateOf(LocalDate.now())
        private set
    var cara by mutableStateOf<CaraPanen?>(null)
        private set

    var galatPohon by mutableStateOf<String?>(null)
        private set
    var galatBerat by mutableStateOf<String?>(null)
        private set
    var galatCara by mutableStateOf<String?>(null)
        private set

    var menyimpan by mutableStateOf(false)
        private set

    /** Jumlah buah yang sudah disimpan lewat "Simpan & tambah lagi" di sesi ini. */
    var jumlahSesi by mutableIntStateOf(0)
        private set

    private val _peristiwa = Channel<PeristiwaForm>(Channel.BUFFERED)
    val peristiwa = _peristiwa.receiveAsFlow()

    init {
        viewModelScope.launch {
            if (modeUbah) {
                val p = repo.ambilPanen(rute.panenId) ?: run {
                    _peristiwa.send(PeristiwaForm.Selesai)
                    return@launch
                }
                panenLama = p
                pohon = repo.ambilPohon(p.pohonId)
                beratTeks = formatAngka(p.beratKg)
                tanggal = p.tanggal
                cara = p.cara
            } else if (rute.pohonId != 0L) {
                pohon = repo.ambilPohon(rute.pohonId)
            }
        }
    }

    fun pilihPohon(p: Pohon) {
        pohon = p
        galatPohon = null
    }

    fun ubahBerat(teks: String) {
        // Hanya angka dan satu pemisah desimal (koma atau titik).
        val bersih = teks.filter { it.isDigit() || it == ',' || it == '.' }
        if (bersih.count { it == ',' || it == '.' } > 1) return
        beratTeks = bersih.take(6)
        galatBerat = null
    }

    fun pilihTanggal(t: LocalDate) {
        tanggal = t
    }

    fun pilihCara(c: CaraPanen) {
        cara = c
        galatCara = null
    }

    fun simpan(lanjut: Boolean) {
        if (menyimpan) return
        val berat = parseBerat(beratTeks)
        galatPohon = if (pohon == null) "Pilih nomor pohon" else null
        galatBerat = when {
            beratTeks.isBlank() -> "Isi berat buah"
            berat == null -> "Format berat tidak valid"
            berat <= 0.0 -> "Berat harus lebih dari 0"
            berat > BERAT_MAKS_KG -> "Berat terlalu besar (maks. ${formatAngka(BERAT_MAKS_KG)} kg)"
            else -> null
        }
        galatCara = if (cara == null) "Pilih cara panen" else null
        if (galatPohon != null || galatBerat != null || galatCara != null) return

        val pohonTerpilih = pohon!!
        val data = Panen(
            id = panenLama?.id ?: 0,
            pohonId = pohonTerpilih.id,
            beratKg = berat!!,
            tanggal = tanggal,
            cara = cara!!,
            dibuatPada = panenLama?.dibuatPada ?: System.currentTimeMillis(),
        )
        menyimpan = true
        viewModelScope.launch {
            repo.simpanPanen(data)
            menyimpan = false
            if (lanjut) {
                jumlahSesi++
                beratTeks = ""
                _peristiwa.send(
                    PeristiwaForm.Tersimpan("Tersimpan: Pohon ${pohonTerpilih.nomor} · ${formatKg(data.beratKg)}"),
                )
            } else {
                _peristiwa.send(PeristiwaForm.Selesai)
            }
        }
    }

    fun hapus() {
        val p = panenLama ?: return
        viewModelScope.launch {
            repo.hapusPanen(p)
            _peristiwa.send(PeristiwaForm.Selesai)
        }
    }

    companion object {
        val Factory = pabrikVm { repo, handle -> FormPanenViewModel(repo, handle) }
    }
}
