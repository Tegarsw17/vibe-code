package com.panendurian.ui.pohon

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.panendurian.R
import com.panendurian.data.PohonRingkas
import com.panendurian.ui.components.FabTambah
import com.panendurian.ui.components.Ikon
import com.panendurian.ui.components.JudulLayar
import com.panendurian.ui.components.KeadaanKosong
import com.panendurian.ui.components.Pemisah
import com.panendurian.ui.components.warnaIsian
import com.panendurian.ui.theme.Putih
import com.panendurian.ui.theme.TintaRedup
import com.panendurian.util.formatKg

@Composable
fun DaftarPohonScreen(
    onTambahPohon: () -> Unit,
    onBukaPohon: (Long) -> Unit,
    vm: DaftarPohonViewModel = viewModel(factory = DaftarPohonViewModel.Factory),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Putih,
        floatingActionButton = { FabTambah("Tambah Pohon", onTambahPohon) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
        ) {
            item(key = "judul") {
                JudulLayar(
                    "Pohon",
                    if (state.totalPohon > 0) "${state.totalPohon} pohon terdaftar" else "Daftar pohon di kebun",
                )
            }
            if (!state.memuat && state.totalPohon == 0) {
                item(key = "kosong") {
                    KeadaanKosong(
                        ikon = R.drawable.ic_tree,
                        judul = "Belum ada pohon",
                        pesan = "Tambahkan pohon dengan nomor dan varietasnya, misalnya A-01 · Musang King.",
                        teksTombol = "Tambah Pohon",
                        onTombol = onTambahPohon,
                    )
                }
            }
            if (state.totalPohon > 0) {
                item(key = "cari") {
                    OutlinedTextField(
                        value = state.cari,
                        onValueChange = vm::ubahCari,
                        placeholder = { Text("Cari nomor atau varietas") },
                        leadingIcon = { Ikon(R.drawable.ic_search, deskripsi = null, warna = TintaRedup, ukuran = 20) },
                        trailingIcon = {
                            if (state.cari.isNotEmpty()) {
                                IconButton(onClick = { vm.ubahCari("") }) {
                                    Ikon(R.drawable.ic_close, deskripsi = "Hapus pencarian", warna = TintaRedup, ukuran = 18)
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = warnaIsian(),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                }
                if (state.daftar.isEmpty()) {
                    item(key = "tak-ada") {
                        Text(
                            "Tidak ada pohon yang cocok.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TintaRedup,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
                items(state.daftar, key = { it.pohon.id }) { r ->
                    BarisPohon(r, onClick = { onBukaPohon(r.pohon.id) })
                }
            }
        }
    }
}

@Composable
private fun BarisPohon(r: PohonRingkas, onClick: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 68.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(r.pohon.nomor, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(
                    r.pohon.varietas,
                    style = MaterialTheme.typography.bodySmall,
                    color = TintaRedup,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (r.jumlahBuah == 0) "Belum panen" else "${r.jumlahBuah} buah",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (r.jumlahBuah == 0) TintaRedup else MaterialTheme.colorScheme.onSurface,
                )
                if (r.jumlahBuah > 0) {
                    Text(formatKg(r.totalBerat), style = MaterialTheme.typography.bodySmall, color = TintaRedup)
                }
            }
            Spacer(Modifier.width(8.dp))
            Ikon(R.drawable.ic_chevron_right, deskripsi = null, warna = TintaRedup, ukuran = 18)
        }
        Pemisah(Modifier.padding(start = 20.dp))
    }
}
