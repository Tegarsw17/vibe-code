package com.panendurian.ui.pohon

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.panendurian.data.DurianRepository
import com.panendurian.data.NomorPohonSudahAda
import com.panendurian.data.PanenLengkap
import com.panendurian.data.Pohon
import com.panendurian.data.PohonRingkas
import com.panendurian.ui.RuteDetailPohon
import com.panendurian.ui.RuteFormPohon
import com.panendurian.ui.pabrikVm
import com.panendurian.ui.panen.GrupHari
import com.panendurian.ui.panen.Ringkasan
import com.panendurian.ui.panen.kelompokkanPerHari
import com.panendurian.ui.panen.ringkas
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ---------- Daftar pohon ----------

data class DaftarPohonUiState(
    val memuat: Boolean = true,
    val totalPohon: Int = 0,
    val cari: String = "",
    val daftar: List<PohonRingkas> = emptyList(),
)

class DaftarPohonViewModel(repo: DurianRepository) : ViewModel() {
    private val cari = MutableStateFlow("")

    val uiState: StateFlow<DaftarPohonUiState> =
        combine(repo.semuaPohonRingkas, cari) { semua, q ->
            val kata = q.trim()
            DaftarPohonUiState(
                memuat = false,
                totalPohon = semua.size,
                cari = q,
                daftar = if (kata.isEmpty()) {
                    semua
                } else {
                    semua.filter {
                        it.pohon.nomor.contains(kata, ignoreCase = true) ||
                            it.pohon.varietas.contains(kata, ignoreCase = true)
                    }
                },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DaftarPohonUiState())

    fun ubahCari(q: String) {
        cari.value = q
    }

    companion object {
        val Factory = pabrikVm { repo, _ -> DaftarPohonViewModel(repo) }
    }
}

// ---------- Detail pohon ----------

data class DetailPohonUiState(
    val memuat: Boolean = true,
    val pohon: Pohon? = null,
    val ringkasan: Ringkasan = Ringkasan(),
    val grup: List<GrupHari> = emptyList(),
)

class DetailPohonViewModel(
    private val repo: DurianRepository,
    handle: SavedStateHandle,
) : ViewModel() {
    val pohonId: Long = handle.toRoute<RuteDetailPohon>().pohonId

    val uiState: StateFlow<DetailPohonUiState> =
        combine(repo.pohon(pohonId), repo.panenPohon(pohonId)) { pohon, panen: List<PanenLengkap> ->
            DetailPohonUiState(
                memuat = false,
                pohon = pohon,
                ringkasan = panen.ringkas(),
                grup = panen.kelompokkanPerHari(),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailPohonUiState())

    private val _terhapus = Channel<Unit>(Channel.BUFFERED)
    val terhapus = _terhapus.receiveAsFlow()

    fun hapus() {
        val p = uiState.value.pohon ?: return
        viewModelScope.launch {
            repo.hapusPohon(p)
            _terhapus.send(Unit)
        }
    }

    companion object {
        val Factory = pabrikVm { repo, handle -> DetailPohonViewModel(repo, handle) }
    }
}

// ---------- Formulir pohon ----------

/** Varietas durian yang umum di Indonesia, sebagai saran cepat. */
val VARIETAS_UMUM = listOf(
    "Musang King",
    "Bawor",
    "Montong",
    "Duri Hitam",
    "Matahari",
    "Petruk",
    "Super Tembaga",
    "Sukun",
    "Pelangi",
    "Lokal",
)

class FormPohonViewModel(
    private val repo: DurianRepository,
    handle: SavedStateHandle,
) : ViewModel() {
    private val pohonId = handle.toRoute<RuteFormPohon>().pohonId
    private var pohonLama: Pohon? = null

    val modeUbah = pohonId != 0L

    val saranVarietas: StateFlow<List<String>> = repo.semuaVarietas
        .map { tersimpan ->
            (tersimpan + VARIETAS_UMUM).distinctBy { it.lowercase() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VARIETAS_UMUM)

    var nomor by mutableStateOf("")
        private set
    var varietas by mutableStateOf("")
        private set
    var galatNomor by mutableStateOf<String?>(null)
        private set
    var galatVarietas by mutableStateOf<String?>(null)
        private set
    var menyimpan by mutableStateOf(false)
        private set

    private val _selesai = Channel<Long>(Channel.BUFFERED)

    /** Mengirim id pohon yang tersimpan. */
    val selesai = _selesai.receiveAsFlow()

    init {
        if (modeUbah) {
            viewModelScope.launch {
                repo.ambilPohon(pohonId)?.let {
                    pohonLama = it
                    nomor = it.nomor
                    varietas = it.varietas
                }
            }
        }
    }

    fun ubahNomor(teks: String) {
        nomor = teks.take(20)
        galatNomor = null
    }

    fun ubahVarietas(teks: String) {
        varietas = teks.take(40)
        galatVarietas = null
    }

    fun simpan() {
        if (menyimpan) return
        val n = nomor.trim()
        val v = varietas.trim()
        galatNomor = if (n.isEmpty()) "Isi nomor pohon" else null
        galatVarietas = if (v.isEmpty()) "Isi varietas pohon" else null
        if (galatNomor != null || galatVarietas != null) return

        menyimpan = true
        viewModelScope.launch {
            try {
                val data = pohonLama?.copy(nomor = n, varietas = v) ?: Pohon(nomor = n, varietas = v)
                val id = repo.simpanPohon(data)
                _selesai.send(id)
            } catch (e: NomorPohonSudahAda) {
                galatNomor = "Nomor pohon \"$n\" sudah dipakai"
            } finally {
                menyimpan = false
            }
        }
    }

    companion object {
        val Factory = pabrikVm { repo, handle -> FormPohonViewModel(repo, handle) }
    }
}
