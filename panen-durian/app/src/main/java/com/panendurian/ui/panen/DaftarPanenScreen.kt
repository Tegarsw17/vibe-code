package com.panendurian.ui.panen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.panendurian.R
import com.panendurian.data.PanenLengkap
import com.panendurian.ui.components.BatangCara
import com.panendurian.ui.components.FabTambah
import com.panendurian.ui.components.JudulLayar
import com.panendurian.ui.components.KeadaanKosong
import com.panendurian.ui.components.Pemisah
import com.panendurian.ui.components.StatBlok
import com.panendurian.ui.components.TagCara
import com.panendurian.ui.theme.Abu
import com.panendurian.ui.theme.Garis
import com.panendurian.ui.theme.HijauLembut
import com.panendurian.ui.theme.HijauTua
import com.panendurian.ui.theme.Putih
import com.panendurian.ui.theme.Tinta
import com.panendurian.ui.theme.TintaRedup
import com.panendurian.util.formatAngka
import com.panendurian.util.formatKg
import com.panendurian.util.labelHari

@Composable
fun DaftarPanenScreen(
    onCatatPanen: () -> Unit,
    onUbahPanen: (Long) -> Unit,
    onTambahPohon: () -> Unit,
    vm: DaftarPanenViewModel = viewModel(factory = DaftarPanenViewModel.Factory),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Putih,
        floatingActionButton = {
            if (state.adaPohon) FabTambah("Catat Panen", onCatatPanen)
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
        ) {
            item(key = "judul") {
                JudulLayar("Panen Durian", "Catatan hasil panen per buah")
            }
            when {
                state.memuat -> Unit
                !state.adaPohon -> item(key = "kosong-pohon") {
                    KeadaanKosong(
                        ikon = R.drawable.ic_tree,
                        judul = "Belum ada pohon",
                        pesan = "Daftarkan nomor pohon dan varietasnya dulu, lalu catat panennya di sini.",
                        teksTombol = "Tambah Pohon",
                        onTombol = onTambahPohon,
                    )
                }
                !state.adaPanen -> item(key = "kosong-panen") {
                    KeadaanKosong(
                        ikon = R.drawable.ic_clipboard_list,
                        judul = "Belum ada catatan panen",
                        pesan = "Catat setiap buah yang dipanen: beratnya, tanggalnya, dan apakah dipetik atau jatuhan.",
                        teksTombol = "Catat Panen",
                        onTombol = onCatatPanen,
                    )
                }
                else -> {
                    item(key = "ringkasan") { KartuRingkasan(state.ringkasan) }
                    item(key = "filter") {
                        BarisFilter(state.filter, vm::pilihFilter)
                    }
                    if (state.grup.isEmpty()) {
                        item(key = "kosong-filter") {
                            Text(
                                "Tidak ada panen ${state.filter.label.lowercase()}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TintaRedup,
                                modifier = Modifier.padding(20.dp),
                            )
                        }
                    }
                    state.grup.forEach { grup ->
                        item(key = "hari-${grup.tanggal}") {
                            KepalaHari(
                                judul = labelHari(grup.tanggal),
                                info = "${grup.daftar.size} buah · ${formatKg(grup.totalKg)}",
                            )
                        }
                        items(grup.daftar, key = { it.panen.id }) { p ->
                            BarisPanen(p, onClick = { onUbahPanen(p.panen.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuRingkasan(r: Ringkasan) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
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

@Composable
private fun BarisFilter(terpilih: FilterCara, onPilih: (FilterCara) -> Unit) {
    Row(
        Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterCara.entries.forEach { f ->
            val dipilih = f == terpilih
            FilterChip(
                selected = dipilih,
                onClick = { onPilih(f) },
                label = { Text(f.label, style = MaterialTheme.typography.labelMedium) },
                shape = MaterialTheme.shapes.small,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Putih,
                    labelColor = Tinta,
                    selectedContainerColor = HijauLembut,
                    selectedLabelColor = HijauTua,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = dipilih,
                    borderColor = Garis,
                    selectedBorderColor = com.panendurian.ui.theme.HijauMuda,
                ),
                modifier = Modifier.heightIn(min = 40.dp),
            )
        }
    }
}

@Composable
fun KepalaHari(judul: String, info: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Abu)
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            judul,
            style = MaterialTheme.typography.labelMedium,
            color = Tinta,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(info, style = MaterialTheme.typography.labelMedium, color = TintaRedup)
    }
}

@Composable
fun BarisPanen(p: PanenLengkap, onClick: () -> Unit, tampilkanPohon: Boolean = true) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 64.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                if (tampilkanPohon) {
                    Text("Pohon ${p.nomorPohon}", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        p.varietas,
                        style = MaterialTheme.typography.bodySmall,
                        color = TintaRedup,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(formatKg(p.panen.beratKg), style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.width(12.dp))
            Box(contentAlignment = Alignment.CenterEnd) {
                Column(horizontalAlignment = Alignment.End) {
                    if (tampilkanPohon) {
                        Text(formatKg(p.panen.beratKg), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                    }
                    TagCara(p.panen.cara)
                }
            }
        }
        Pemisah(Modifier.padding(start = 20.dp))
    }
}
