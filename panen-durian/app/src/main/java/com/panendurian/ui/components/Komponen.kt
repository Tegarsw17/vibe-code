package com.panendurian.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.panendurian.R
import com.panendurian.data.CaraPanen
import com.panendurian.ui.theme.Abu
import com.panendurian.ui.theme.Garis
import com.panendurian.ui.theme.GarisHalus
import com.panendurian.ui.theme.Hijau
import com.panendurian.ui.theme.HijauLembut
import com.panendurian.ui.theme.HijauMuda
import com.panendurian.ui.theme.HijauTua
import com.panendurian.ui.theme.Merah
import com.panendurian.ui.theme.Putih
import com.panendurian.ui.theme.Tinta
import com.panendurian.ui.theme.TintaRedup

@Composable
fun Ikon(
    @DrawableRes res: Int,
    deskripsi: String?,
    modifier: Modifier = Modifier,
    warna: Color = Tinta,
    ukuran: Int = 22,
) {
    Icon(
        painter = painterResource(res),
        contentDescription = deskripsi,
        tint = warna,
        modifier = modifier.size(ukuran.dp),
    )
}

/** Judul besar untuk layar utama (Panen, Pohon). */
@Composable
fun JudulLayar(judul: String, subjudul: String?, modifier: Modifier = Modifier) {
    Column(modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
        Text(
            judul,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        if (subjudul != null) {
            Spacer(Modifier.height(2.dp))
            Text(subjudul, style = MaterialTheme.typography.bodyMedium, color = TintaRedup)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilahAtas(
    judul: String,
    onKembali: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    aksi: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = { Text(judul, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            IconButton(onClick = onKembali) {
                Ikon(R.drawable.ic_arrow_left, deskripsi = "Kembali")
            }
        },
        actions = { aksi() },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Putih,
            scrolledContainerColor = Putih,
        ),
    )
}

@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes ikon: Int? = null,
    aktif: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = HijauMuda,
            contentColor = HijauTua,
            disabledContainerColor = GarisHalus,
            disabledContentColor = TintaRedup,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    ) {
        if (ikon != null) {
            Ikon(ikon, deskripsi = null, warna = HijauTua, ukuran = 20)
            Spacer(Modifier.width(8.dp))
        }
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun TombolSekunder(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes ikon: Int? = null,
    aktif: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = aktif,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, Garis),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Tinta),
    ) {
        if (ikon != null) {
            Ikon(ikon, deskripsi = null, ukuran = 20)
            Spacer(Modifier.width(8.dp))
        }
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

/** Tombol tambah melayang berwarna hijau muda, tanpa bayangan. */
@Composable
fun FabTambah(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = HijauMuda,
        contentColor = HijauTua,
        shape = MaterialTheme.shapes.large,
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
        icon = { Ikon(R.drawable.ic_plus, deskripsi = null, warna = HijauTua) },
        text = { Text(teks, style = MaterialTheme.typography.labelLarge) },
    )
}

@Composable
fun warnaIsian() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Hijau,
    unfocusedBorderColor = Garis,
    errorBorderColor = Merah,
    focusedContainerColor = Putih,
    unfocusedContainerColor = Putih,
    cursorColor = Hijau,
    focusedLabelColor = Hijau,
    unfocusedLabelColor = TintaRedup,
    focusedPlaceholderColor = com.panendurian.ui.theme.Placeholder,
    unfocusedPlaceholderColor = com.panendurian.ui.theme.Placeholder,
)

/** Label di atas kolom isian (label selalu terlihat, bukan hanya placeholder). */
@Composable
fun LabelIsian(teks: String, modifier: Modifier = Modifier) {
    Text(
        teks,
        style = MaterialTheme.typography.titleSmall,
        color = Tinta,
        modifier = modifier.padding(bottom = 6.dp),
    )
}

@Composable
fun PesanGalat(teks: String?) {
    if (teks != null) {
        Text(
            teks,
            style = MaterialTheme.typography.bodySmall,
            color = Merah,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp),
        )
    }
}

/** Penanda cara panen: ikon + teks, tidak hanya warna. */
@Composable
fun TagCara(cara: CaraPanen, modifier: Modifier = Modifier) {
    val dipetik = cara == CaraPanen.DIPETIK
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (dipetik) HijauLembut else Abu)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Ikon(
            if (dipetik) R.drawable.ic_hand else R.drawable.ic_arrow_down_to_line,
            deskripsi = null,
            warna = if (dipetik) Hijau else TintaRedup,
            ukuran = 12,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            cara.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (dipetik) HijauTua else TintaRedup,
        )
    }
}

@Composable
fun StatBlok(label: String, nilai: String, modifier: Modifier = Modifier, satuan: String? = null) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TintaRedup)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(nilai, style = MaterialTheme.typography.headlineSmall)
            if (satuan != null) {
                Spacer(Modifier.width(3.dp))
                Text(
                    satuan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TintaRedup,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
        }
    }
}

/** Batang tipis perbandingan dipetik vs jatuhan. */
@Composable
fun BatangCara(dipetik: Int, jatuhan: Int, modifier: Modifier = Modifier) {
    val total = dipetik + jatuhan
    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(GarisHalus),
        ) {
            if (dipetik > 0) {
                Spacer(
                    Modifier
                        .weight(dipetik.toFloat())
                        .height(6.dp)
                        .background(com.panendurian.ui.theme.HijauTerang),
                )
            }
            if (jatuhan > 0) Spacer(Modifier.weight(jatuhan.toFloat()))
            if (total == 0) Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(8.dp).clip(CircleShape).background(com.panendurian.ui.theme.HijauTerang))
            Spacer(Modifier.width(6.dp))
            Text("Dipetik $dipetik", style = MaterialTheme.typography.bodySmall, color = TintaRedup)
            Spacer(Modifier.width(16.dp))
            Spacer(Modifier.size(8.dp).clip(CircleShape).background(Garis))
            Spacer(Modifier.width(6.dp))
            Text("Jatuhan $jatuhan", style = MaterialTheme.typography.bodySmall, color = TintaRedup)
        }
    }
}

@Composable
fun Pemisah(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier, thickness = 1.dp, color = GarisHalus)
}

/** Tampilan kosong dengan ajakan bertindak. */
@Composable
fun KeadaanKosong(
    @DrawableRes ikon: Int,
    judul: String,
    pesan: String,
    modifier: Modifier = Modifier,
    teksTombol: String? = null,
    onTombol: () -> Unit = {},
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(shape = CircleShape, color = HijauLembut, modifier = Modifier.size(64.dp)) {
            Ikon(ikon, deskripsi = null, warna = Hijau, ukuran = 28, modifier = Modifier.padding(18.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(judul, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = TintaRedup,
            textAlign = TextAlign.Center,
        )
        if (teksTombol != null) {
            Spacer(Modifier.height(20.dp))
            TombolUtama(teksTombol, onTombol, ikon = R.drawable.ic_plus, modifier = Modifier.width(220.dp))
        }
    }
}

@Composable
fun DialogHapus(
    judul: String,
    pesan: String,
    teksHapus: String,
    onHapus: () -> Unit,
    onBatal: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onBatal,
        containerColor = Putih,
        shape = MaterialTheme.shapes.large,
        title = { Text(judul, style = MaterialTheme.typography.titleLarge) },
        text = { Text(pesan, style = MaterialTheme.typography.bodyMedium, color = TintaRedup) },
        confirmButton = {
            TextButton(onClick = onHapus, colors = ButtonDefaults.textButtonColors(contentColor = Merah)) {
                Text(teksHapus, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, colors = ButtonDefaults.textButtonColors(contentColor = Tinta)) {
                Text("Batal", style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

/** Wadah tombol di bagian bawah layar formulir; tetap terlihat di atas keyboard. */
@Composable
fun AreaTombolBawah(modifier: Modifier = Modifier, isi: @Composable () -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(Putih)
            .padding(PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp)),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        isi()
    }
}
