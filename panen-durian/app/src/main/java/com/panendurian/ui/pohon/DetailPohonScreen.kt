package com.panendurian.ui.pohon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.panendurian.R
import com.panendurian.ui.components.BatangCara
import com.panendurian.ui.components.BilahAtas
import com.panendurian.ui.components.DialogHapus
import com.panendurian.ui.components.FabTambah
import com.panendurian.ui.components.Ikon
import com.panendurian.ui.components.KeadaanKosong
import com.panendurian.ui.components.StatBlok
import com.panendurian.ui.panen.BarisPanen
import com.panendurian.ui.panen.KepalaHari
import com.panendurian.ui.theme.Garis
import com.panendurian.ui.theme.Merah
import com.panendurian.ui.theme.Putih
import com.panendurian.ui.theme.TintaRedup
import com.panendurian.util.formatAngka
import com.panendurian.util.formatKg
import com.panendurian.util.labelHari

@Composable
fun DetailPohonScreen(
    onKembali: () -> Unit,
    onUbahPohon: (Long) -> Unit,
    onCatatPanen: (Long) -> Unit,
    onUbahPanen: (Long) -> Unit,
    vm: DetailPohonViewModel = viewModel(factory = DetailPohonViewModel.Factory),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var tampilHapus by rememberSaveable { mutableStateOf(false) }
    val kembali by rememberUpdatedState(onKembali)

    LaunchedEffect(vm) { vm.terhapus.collect { kembali() } }

    val pohon = state.pohon
    Scaffold(
        containerColor = Putih,
        topBar = {
            BilahAtas(
                judul = pohon?.let { "Pohon ${it.nomor}" } ?: "Pohon",
                onKembali = onKembali,
                aksi = {
                    if (pohon != null) {
                        IconButton(onClick = { onUbahPohon(pohon.id) }) {
                            Ikon(R.drawable.ic_pencil, deskripsi = "Ubah pohon")
                        }
                        IconButton(onClick = { tampilHapus = true }) {
                            Ikon(R.drawable.ic_trash, deskripsi = "Hapus pohon", warna = Merah)
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (pohon != null) FabTambah("Catat Panen", onClick = { onCatatPanen(pohon.id) })
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
        ) {
            if (pohon != null) {
                item(key = "info") {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                        Text("Varietas", style = MaterialTheme.typography.labelMedium, color = TintaRedup)
                        Spacer(Modifier.height(2.dp))
                        Text(pohon.varietas, style = MaterialTheme.typography.titleLarge)
                    }
                }
                item(key = "ringkasan") {
                    val r = state.ringkasan
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                        shape = MaterialTheme.shapes.large,
                        color = Putih,
                        border = BorderStroke(1.dp, Garis),
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Row(Modifier.fillMaxWidth()) {
                                StatBlok("Total buah", r.jumlahBuah.toString(), Modifier.weight(1f))
                                StatBlok("Total berat", formatAngka(r.totalKg), Modifier.weight(1.2f), satuan = "kg")
                                StatBlok("Rata-rata", formatAngka(r.rataKg), Modifier.weight(1f), satuan = "kg")
                            }
                            Spacer(Modifier.height(18.dp))
                            BatangCara(r.dipetik, r.jatuhan)
                        }
                    }
                }
                if (state.grup.isEmpty()) {
                    item(key = "kosong") {
                        KeadaanKosong(
                            ikon = R.drawable.ic_clipboard_list,
                            judul = "Belum ada panen",
                            pesan = "Panen dari pohon ini akan muncul di sini.",
                        )
                    }
                }
                state.grup.forEach { grup ->
                    item(key = "hari-${grup.tanggal}") {
                        KepalaHari(labelHari(grup.tanggal), "${grup.daftar.size} buah · ${formatKg(grup.totalKg)}")
                    }
                    items(grup.daftar, key = { it.panen.id }) { p ->
                        BarisPanen(p, onClick = { onUbahPanen(p.panen.id) }, tampilkanPohon = false)
                    }
                }
            }
        }
    }

    if (tampilHapus && pohon != null) {
        val jumlah = state.ringkasan.jumlahBuah
        DialogHapus(
            judul = "Hapus pohon ${pohon.nomor}?",
            pesan = if (jumlah > 0) {
                "Pohon ini punya $jumlah catatan panen yang juga akan ikut terhapus permanen."
            } else {
                "Pohon ini akan dihapus permanen dari perangkat."
            },
            teksHapus = "Hapus pohon",
            onHapus = {
                tampilHapus = false
                vm.hapus()
            },
            onBatal = { tampilHapus = false },
        )
    }
}
