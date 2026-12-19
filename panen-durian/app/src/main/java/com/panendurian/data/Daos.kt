package com.panendurian.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PohonDao {
    @Query(
        """
        SELECT p.*, COUNT(h.id) AS jumlah_buah, COALESCE(SUM(h.berat_kg), 0) AS total_berat
        FROM pohon p LEFT JOIN panen h ON h.pohon_id = p.id
        GROUP BY p.id
        """,
    )
    fun amatiSemuaRingkas(): Flow<List<PohonRingkas>>

    @Query("SELECT * FROM pohon")
    fun amatiSemua(): Flow<List<Pohon>>

    @Query("SELECT * FROM pohon WHERE id = :id")
    fun amati(id: Long): Flow<Pohon?>

    @Query("SELECT * FROM pohon WHERE id = :id")
    suspend fun ambil(id: Long): Pohon?

    @Query("SELECT COUNT(*) FROM pohon WHERE nomor = :nomor COLLATE NOCASE AND id != :kecualiId")
    suspend fun hitungNomor(nomor: String, kecualiId: Long): Int

    @Query("SELECT DISTINCT varietas FROM pohon ORDER BY varietas COLLATE NOCASE")
    fun amatiVarietas(): Flow<List<String>>

    @Insert
    suspend fun tambah(pohon: Pohon): Long

    @Update
    suspend fun ubah(pohon: Pohon)

    @Delete
    suspend fun hapus(pohon: Pohon)
}

@Dao
interface PanenDao {
    @Query(
        """
        SELECT h.*, p.nomor AS nomor_pohon, p.varietas AS varietas
        FROM panen h JOIN pohon p ON p.id = h.pohon_id
        ORDER BY h.tanggal DESC, h.id DESC
        """,
    )
    fun amatiSemua(): Flow<List<PanenLengkap>>

    @Query(
        """
        SELECT h.*, p.nomor AS nomor_pohon, p.varietas AS varietas
        FROM panen h JOIN pohon p ON p.id = h.pohon_id
        WHERE h.pohon_id = :pohonId
        ORDER BY h.tanggal DESC, h.id DESC
        """,
    )
    fun amatiPerPohon(pohonId: Long): Flow<List<PanenLengkap>>

    @Query("SELECT * FROM panen WHERE id = :id")
    suspend fun ambil(id: Long): Panen?

    @Insert
    suspend fun tambah(panen: Panen): Long

    @Update
    suspend fun ubah(panen: Panen)

    @Delete
    suspend fun hapus(panen: Panen)
}
