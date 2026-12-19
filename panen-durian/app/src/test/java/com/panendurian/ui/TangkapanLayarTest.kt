package com.panendurian.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.panendurian.MainActivity
import com.panendurian.PanenDurianApp
import com.panendurian.data.CaraPanen
import com.panendurian.data.Panen
import com.panendurian.data.Pohon
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/**
 * Merender layar aplikasi sungguhan ke PNG (build/screenshots) tanpa emulator,
 * sekaligus memeriksa alur dasar: tambah data → tampil di daftar → buka detail.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class TangkapanLayarTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun simpan(nama: String) =
        compose.onRoot().captureRoboImage("build/screenshots/$nama.png")

    private fun tunggu(teks: String) {
        compose.waitUntilAtLeastOneExists(hasText(teks, substring = true), timeoutMillis = 10_000)
        compose.waitForIdle()
    }

    @Test
    fun alurUtama() {
        tunggu("Belum ada pohon")
        simpan("1-kosong")

        val repo = (compose.activity.application as PanenDurianApp).repository
        runBlocking {
            val hariIni = LocalDate.now()
            val pohon = listOf(
                "A-01" to "Musang King", "A-02" to "Musang King", "A-10" to "Bawor",
                "B-01" to "Duri Hitam", "B-02" to "Montong",
            ).associate { (n, v) -> n to repo.simpanPohon(Pohon(nomor = n, varietas = v)) }
            val data = listOf(
                Triple("A-01", 2.4, CaraPanen.JATUHAN) to 0L,
                Triple("A-01", 2.85, CaraPanen.JATUHAN) to 0L,
                Triple("A-10", 3.1, CaraPanen.DIPETIK) to 0L,
                Triple("B-01", 1.9, CaraPanen.JATUHAN) to 0L,
                Triple("A-02", 2.2, CaraPanen.DIPETIK) to 1L,
                Triple("B-02", 4.05, CaraPanen.DIPETIK) to 1L,
                Triple("A-01", 2.6, CaraPanen.JATUHAN) to 3L,
            )
            data.forEach { (t, mundur) ->
                repo.simpanPanen(
                    Panen(pohonId = pohon.getValue(t.first), beratKg = t.second, tanggal = hariIni.minusDays(mundur), cara = t.third),
                )
            }
        }
        tunggu("Total berat")
        simpan("2-daftar-panen")

        compose.onNodeWithText("Pohon", useUnmergedTree = true).performClick()
        tunggu("5 pohon terdaftar")
        simpan("3-daftar-pohon")

        compose.onNodeWithText("A-01", useUnmergedTree = true).performClick()
        tunggu("Pohon A-01")
        simpan("4-detail-pohon")

        compose.onNodeWithText("Catat Panen", useUnmergedTree = true).performClick()
        tunggu("Simpan & tambah lagi")
        compose.onNodeWithText("Jatuhan", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        simpan("5-form-panen")

        compose.onNodeWithText("Simpan", useUnmergedTree = true).performClick()
        tunggu("Isi berat buah")
        simpan("6-form-validasi")

        compose.onNodeWithTag("isian-berat").performTextInput("3,2")
        compose.onNodeWithText("Simpan & tambah lagi", useUnmergedTree = true).performClick()
        tunggu("1 buah sudah dicatat di sesi ini")
        tunggu("Tersimpan: Pohon A-01 · 3,2 kg")
        simpan("8-simpan-tambah-lagi")
    }

    @Test
    fun formPohon() {
        tunggu("Belum ada pohon")
        compose.onNodeWithText("Tambah Pohon", useUnmergedTree = true).performClick()
        tunggu("Pilih cepat")
        simpan("7-form-pohon")
    }
}
