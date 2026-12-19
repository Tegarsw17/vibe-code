package com.panendurian.ui.pohon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.panendurian.R
import com.panendurian.ui.components.AreaTombolBawah
import com.panendurian.ui.components.BilahAtas
import com.panendurian.ui.components.LabelIsian
import com.panendurian.ui.components.PesanGalat
import com.panendurian.ui.components.TombolUtama
import com.panendurian.ui.components.warnaIsian
import com.panendurian.ui.theme.Garis
import com.panendurian.ui.theme.HijauLembut
import com.panendurian.ui.theme.HijauMuda
import com.panendurian.ui.theme.HijauTua
import com.panendurian.ui.theme.Putih
import com.panendurian.ui.theme.Tinta
import com.panendurian.ui.theme.TintaRedup

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormPohonScreen(
    onSelesai: () -> Unit,
    vm: FormPohonViewModel = viewModel(factory = FormPohonViewModel.Factory),
) {
    val saran by vm.saranVarietas.collectAsStateWithLifecycle()
    val fokus = LocalFocusManager.current
    val fokusNomor = remember { FocusRequester() }
    val selesai by rememberUpdatedState(onSelesai)

    LaunchedEffect(vm) { vm.selesai.collect { selesai() } }
    LaunchedEffect(Unit) { if (!vm.modeUbah) fokusNomor.requestFocus() }

    Scaffold(
        containerColor = Putih,
        topBar = {
            BilahAtas(judul = if (vm.modeUbah) "Ubah Pohon" else "Tambah Pohon", onKembali = onSelesai)
        },
        bottomBar = {
            AreaTombolBawah(Modifier.navigationBarsPadding().imePadding()) {
                TombolUtama(
                    if (vm.modeUbah) "Simpan Perubahan" else "Simpan Pohon",
                    onClick = vm::simpan,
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
            Column {
                LabelIsian("Nomor pohon")
                OutlinedTextField(
                    value = vm.nomor,
                    onValueChange = vm::ubahNomor,
                    placeholder = { Text("Contoh: A-01") },
                    singleLine = true,
                    isError = vm.galatNomor != null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next,
                    ),
                    shape = MaterialTheme.shapes.medium,
                    colors = warnaIsian(),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth().focusRequester(fokusNomor),
                )
                PesanGalat(vm.galatNomor)
                if (vm.galatNomor == null) {
                    Text(
                        "Nomor unik untuk setiap pohon, sesuai label di kebun.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TintaRedup,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                    )
                }
            }

            Column {
                LabelIsian("Varietas")
                OutlinedTextField(
                    value = vm.varietas,
                    onValueChange = vm::ubahVarietas,
                    placeholder = { Text("Contoh: Musang King") },
                    singleLine = true,
                    isError = vm.galatVarietas != null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { fokus.clearFocus() }),
                    shape = MaterialTheme.shapes.medium,
                    colors = warnaIsian(),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth(),
                )
                PesanGalat(vm.galatVarietas)
                Spacer(Modifier.height(12.dp))
                Text("Pilih cepat", style = MaterialTheme.typography.labelMedium, color = TintaRedup)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    saran.forEach { v ->
                        val dipilih = v.equals(vm.varietas.trim(), ignoreCase = true)
                        Surface(
                            onClick = { vm.ubahVarietas(v) },
                            shape = MaterialTheme.shapes.small,
                            color = if (dipilih) HijauLembut else Putih,
                            border = BorderStroke(1.dp, if (dipilih) HijauMuda else Garis),
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text(
                                v,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (dipilih) HijauTua else Tinta,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
