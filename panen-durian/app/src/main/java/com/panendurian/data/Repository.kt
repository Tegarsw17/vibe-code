package com.panendurian.data

import com.panendurian.util.urutanAlami
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NomorPohonSudahAda : Exception()

/** Satu-satunya pintu ke penyimpanan lokal (database Room di perangkat). */
class DurianRepository(
    private val pohonDao: PohonDao,
    private val panenDao: PanenDao,
) {
    val semuaPohon: Flow<List<Pohon>> =
        pohonDao.amatiSemua().map { daftar -> daftar.sortedWith(compareBy(urutanAlami) { it.nomor }) }

    val semuaPohonRingkas: Flow<List<PohonRingkas>> =
        pohonDao.amatiSemuaRingkas().map { daftar ->
            daftar.sortedWith(compareBy(urutanAlami) { it.pohon.nomor })
        }

    val semuaVarietas: Flow<List<String>> = pohonDao.amatiVarietas()

    val semuaPanen: Flow<List<PanenLengkap>> = panenDao.amatiSemua()

    fun pohon(id: Long): Flow<Pohon?> = pohonDao.amati(id)

    fun panenPohon(pohonId: Long): Flow<List<PanenLengkap>> = panenDao.amatiPerPohon(pohonId)

    suspend fun ambilPohon(id: Long): Pohon? = pohonDao.ambil(id)

    suspend fun ambilPanen(id: Long): Panen? = panenDao.ambil(id)

    /** Simpan pohon baru atau perubahan. Melempar [NomorPohonSudahAda] bila nomor bentrok. */
    suspend fun simpanPohon(pohon: Pohon): Long {
        if (pohonDao.hitungNomor(pohon.nomor, pohon.id) > 0) throw NomorPohonSudahAda()
        return if (pohon.id == 0L) {
            pohonDao.tambah(pohon)
        } else {
            pohonDao.ubah(pohon)
            pohon.id
        }
    }

    suspend fun hapusPohon(pohon: Pohon) = pohonDao.hapus(pohon)

    suspend fun simpanPanen(panen: Panen): Long =
        if (panen.id == 0L) {
            panenDao.tambah(panen)
        } else {
            panenDao.ubah(panen)
            panen.id
        }

    suspend fun hapusPanen(panen: Panen) = panenDao.hapus(panen)
}
