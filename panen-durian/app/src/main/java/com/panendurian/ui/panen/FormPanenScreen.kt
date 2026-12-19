package com.panendurian.ui.panen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.panendurian.R
import com.panendurian.data.CaraPanen
import com.panendurian.data.Pohon
import com.panendurian.ui.components.AreaTombolBawah
import com.panendurian.ui.components.BilahAtas
import com.panendurian.ui.components.DialogHapus
import com.panendurian.ui.components.Ikon
import com.panendurian.ui.components.LabelIsian
import com.panendurian.ui.components.Pemisah
import com.panendurian.ui.components.PesanGalat
import com.panendurian.ui.components.TombolSekunder
import com.panendurian.ui.components.TombolUtama
import com.panendurian.ui.components.warnaIsian
import com.panendurian.ui.theme.Abu
import com.panendurian.ui.theme.Garis
import com.panendurian.ui.theme.Hijau
import com.panendurian.ui.theme.HijauLembut
import com.panendurian.ui.theme.HijauMuda
import com.panendurian.ui.theme.HijauTua
import com.panendurian.ui.theme.Merah
import com.panendurian.ui.theme.Putih
import com.panendurian.ui.theme.Tinta
import com.panendurian.ui.theme.TintaRedup
import com.panendurian.util.formatTanggalPanjang
import com.panendurian.util.urutanAlami
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPanenScreen(
    onSelesai: () -> Unit,
    vm: FormPanenViewModel = viewModel(factory = FormPanenViewModel.Factory),
) {
    val semuaPohon by vm.semuaPohon.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val fokusBerat = remember { FocusRequester() }
    val fokus = LocalFocusManager.current
    var tampilPemilihPohon by rememberSaveable { mutableStateOf(false) }
    var tampilTanggal by rememberSaveable { mutableStateOf(false) }
    var tampilHapus by rememberSaveable { mutableStateOf(false) }
    val selesai by rememberUpdatedState(onSelesai)

    LaunchedEffect(vm) {
        vm.peristiwa.collect { e ->
            when (e) {
                PeristiwaForm.Selesai -> selesai()
                is PeristiwaForm.Tersimpan -> {
                    fokusBerat.requestFocus()
                    snackbar.showSnackbar(e.pesan)
                }
            }
        }
    }

    Scaffold(
        containerColor = Putih,
        topBar = {
            BilahAtas(
                judul = if (vm.modeUbah) "Ubah Data Panen" else "Catat Panen",
                onKembali = onSelesai,
                aksi = {
                    if (vm.modeUbah) {
                        IconButton(onClick = { tampilHapus = true }) {
                            Ikon(R.drawable.ic_trash, deskripsi = "Hapus data panen", warna = Merah)
                        }
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                Snackbar(data, containerColor = Tinta, contentColor = Putih, shape = MaterialTheme.shapes.medium)
            }
        },
        bottomBar = {
            AreaTombolBawah(Modifier.navigationBarsPadding().imePadding()) {
                if (!vm.modeUbah) {
                    TombolSekunder(
                        "Simpan & tambah lagi",
                        onClick = { vm.simpan(lanjut = true) },
                        aktif = !vm.menyimpan,
                    )
                }
                TombolUtama(
                    if (vm.modeUbah) "Simpan Perubahan" else "Simpan",
                    onClick = { vm.simpan(lanjut = false) },
                    ikon = R.drawable.ic_check,
                    aktif = !vm.menyimpan,
                )
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            if (vm.jumlahSesi > 0) {
                Surface(color = HijauLembut, shape = MaterialTheme.shapes.medium) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Ikon(R.drawable.ic_check, deskripsi = null, warna = Hijau, ukuran = 18)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${vm.jumlahSesi} buah sudah dicatat di sesi ini",
                            style = MaterialTheme.typography.bodyMedium,
                            color = HijauTua,
                        )
                    }
                }
            }

            // Nomor pohon
            Column {
                LabelIsian("Nomor pohon")
                KolomPemicu(
                    teks = vm.pohon?.let { "${it.nomor} · ${it.varietas}" },
                    placeholder = "Pilih pohon",
                    ikonKanan = R.drawable.ic_chevron_down,
                    galat = vm.galatPohon != null,
                    onClick = { tampilPemilihPohon = true },
                )
                PesanGalat(vm.galatPohon)
            }

            // Berat
            Column {
                LabelIsian("Berat buah")
                OutlinedTextField(
                    value = vm.beratTeks,
                    onValueChange = vm::ubahBerat,
                    placeholder = { Text("Contoh: 2,5") },
                    suffix = { Text("kg", color = TintaRedup) },
                    singleLine = true,
                    isError = vm.galatBerat != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { fokus.clearFocus() }),
                    shape = MaterialTheme.shapes.medium,
                    colors = warnaIsian(),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth().focusRequester(fokusBerat).testTag("isian-berat"),
                )
                PesanGalat(vm.galatBerat)
            }

            // Tanggal
            Column {
                LabelIsian("Tanggal panen")
                KolomPemicu(
                    teks = formatTanggalPanjang(vm.tanggal),
                    placeholder = "",
                    ikonKanan = R.drawable.ic_calendar,
                    galat = false,
                    onClick = { tampilTanggal = true },
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val hariIni = LocalDate.now()
                    PilihanCepat("Hari ini", vm.tanggal == hariIni) { vm.pilihTanggal(hariIni) }
                    PilihanCepat("Kemarin", vm.tanggal == hariIni.minusDays(1)) {
                        vm.pilihTanggal(hariIni.minusDays(1))
                    }
                }
            }

            // Cara panen
            Column {
                LabelIsian("Cara panen")
                Row(
                    Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PilihanCara(
                        teks = "Dipetik",
                        keterangan = "Diambil dari pohon",
                        ikon = R.drawable.ic_hand,
                        dipilih = vm.cara == CaraPanen.DIPETIK,
                        onPilih = { vm.pilihCara(CaraPanen.DIPETIK) },
                        modifier = Modifier.weight(1f),
                    )
                    PilihanCara(
                        teks = "Jatuhan",
                        keterangan = "Jatuh sendiri",
                        ikon = R.drawable.ic_arrow_down_to_line,
                        dipilih = vm.cara == CaraPanen.JATUHAN,
                        onPilih = { vm.pilihCara(CaraPanen.JATUHAN) },
                        modifier = Modifier.weight(1f),
                    )
                }
                PesanGalat(vm.galatCara)
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (tampilPemilihPohon) {
        PemilihPohon(
            daftar = semuaPohon,
            terpilihId = vm.pohon?.id,
            onPilih = {
                vm.pilihPohon(it)
                tampilPemilihPohon = false
            },
            onTutup = { tampilPemilihPohon = false },
        )
    }

    if (tampilTanggal) {
        DialogTanggal(
            awal = vm.tanggal,
            onPilih = {
                vm.pilihTanggal(it)
                tampilTanggal = false
            },
            onTutup = { tampilTanggal = false },
        )
    }

    if (tampilHapus) {
        DialogHapus(
            judul = "Hapus data panen?",
            pesan = "Catatan buah ini akan dihapus permanen dari perangkat.",
            teksHapus = "Hapus",
            onHapus = {
                tampilHapus = false
                vm.hapus()
            },
            onBatal = { tampilHapus = false },
        )
    }
}

/** Kolom yang tampak seperti isian tetapi membuka pemilih saat diketuk. */
@Composable
private fun KolomPemicu(
    teks: String?,
    placeholder: String,
    ikonKanan: Int,
    galat: Boolean,
    onClick: () -> Unit,
) {
    val interaksi = remember { MutableInteractionSource() }
    val klik by rememberUpdatedState(onClick)
    LaunchedEffect(interaksi) {
        interaksi.interactions.collect { if (it is PressInteraction.Release) klik() }
    }
    OutlinedTextField(
        value = teks ?: "",
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        isError = galat,
        placeholder = { Text(placeholder) },
        trailingIcon = { Ikon(ikonKanan, deskripsi = null, warna = TintaRedup, ukuran = 20) },
        interactionSource = interaksi,
        shape = MaterialTheme.shapes.medium,
        colors = warnaIsian(),
        textStyle = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PilihanCepat(teks: String, dipilih: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = if (dipilih) HijauLembut else Putih,
        border = BorderStroke(1.dp, if (dipilih) HijauMuda else Garis),
        modifier = Modifier.heightIn(min = 40.dp),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(teks, style = MaterialTheme.typography.labelMedium, color = if (dipilih) HijauTua else Tinta)
        }
    }
}

@Composable
private fun PilihanCara(
    teks: String,
    keterangan: String,
    ikon: Int,
    dipilih: Boolean,
    onPilih: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 88.dp)
            .selectable(selected = dipilih, onClick = onPilih, role = Role.RadioButton),
        shape = MaterialTheme.shapes.medium,
        color = if (dipilih) HijauLembut else Putih,
        border = BorderStroke(if (dipilih) 1.5.dp else 1.dp, if (dipilih) Hijau else Garis),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Ikon(ikon, deskripsi = null, warna = if (dipilih) Hijau else TintaRedup, ukuran = 20)
                Spacer(Modifier.weight(1f))
                if (dipilih) Ikon(R.drawable.ic_check, deskripsi = "Dipilih", warna = Hijau, ukuran = 18)
            }
            Spacer(Modifier.height(10.dp))
            Text(teks, style = MaterialTheme.typography.titleMedium, color = if (dipilih) HijauTua else Tinta)
            Text(keterangan, style = MaterialTheme.typography.bodySmall, color = TintaRedup)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PemilihPohon(
    daftar: List<Pohon>,
    terpilihId: Long?,
    onPilih: (Pohon) -> Unit,
    onTutup: () -> Unit,
) {
    var cari by rememberSaveable { mutableStateOf("") }
    val hasil = remember(daftar, cari) {
        val q = cari.trim()
        if (q.isEmpty()) {
            daftar
        } else {
            daftar.filter { it.nomor.contains(q, ignoreCase = true) || it.varietas.contains(q, ignoreCase = true) }
                .sortedWith(compareBy<Pohon> { !it.nomor.startsWith(q, ignoreCase = true) }.thenBy(urutanAlami) { it.nomor })
        }
    }
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = Putih,
    ) {
        Column(Modifier.fillMaxWidth().imePadding()) {
            Text(
                "Pilih pohon",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = cari,
                onValueChange = { cari = it },
                placeholder = { Text("Cari nomor atau varietas") },
                leadingIcon = { Ikon(R.drawable.ic_search, deskripsi = null, warna = TintaRedup, ukuran = 20) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = warnaIsian(),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                if (hasil.isEmpty()) {
                    item {
                        Text(
                            "Tidak ada pohon yang cocok.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TintaRedup,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
                items(hasil, key = { it.id }) { p ->
                    val dipilih = p.id == terpilihId
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onPilih(p) }
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(p.nomor, style = MaterialTheme.typography.titleMedium)
                            Text(
                                p.varietas,
                                style = MaterialTheme.typography.bodySmall,
                                color = TintaRedup,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (dipilih) Ikon(R.drawable.ic_check, deskripsi = "Terpilih", warna = Hijau, ukuran = 20)
                    }
                    Pemisah(Modifier.padding(start = 20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogTanggal(awal: LocalDate, onPilih: (LocalDate) -> Unit, onTutup: () -> Unit) {
    val batasHariIni = remember { LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = awal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= batasHariIni
        },
    )
    val warna = DatePickerDefaults.colors(
        containerColor = Putih,
        selectedDayContainerColor = HijauMuda,
        selectedDayContentColor = HijauTua,
        todayDateBorderColor = Hijau,
        todayContentColor = Hijau,
        selectedYearContainerColor = HijauMuda,
        selectedYearContentColor = HijauTua,
        dividerColor = Abu,
    )
    DatePickerDialog(
        onDismissRequest = onTutup,
        colors = warna,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let {
                    onPilih(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                } ?: onTutup()
            }) { Text("Pilih", color = Hijau, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text("Batal", color = Tinta, style = MaterialTheme.typography.labelLarge) }
        },
    ) {
        DatePicker(state = state, colors = warna, showModeToggle = false)
    }
}
