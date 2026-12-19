package com.panendurian.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val skemaWarna = lightColorScheme(
    primary = Hijau,
    onPrimary = Putih,
    primaryContainer = HijauMuda,
    onPrimaryContainer = HijauTua,
    secondary = TintaRedup,
    onSecondary = Putih,
    secondaryContainer = HijauLembut,
    onSecondaryContainer = HijauTua,
    tertiary = Hijau,
    background = Putih,
    onBackground = Tinta,
    surface = Putih,
    onSurface = Tinta,
    surfaceVariant = Abu,
    onSurfaceVariant = TintaRedup,
    surfaceContainerLowest = Putih,
    surfaceContainerLow = Putih,
    surfaceContainer = Putih,
    surfaceContainerHigh = Putih,
    surfaceContainerHighest = Abu,
    surfaceTint = Putih,
    outline = Garis,
    outlineVariant = GarisHalus,
    error = Merah,
    onError = Putih,
    scrim = Tinta,
)

private val bentuk = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * Tema aplikasi selalu terang (putih) sesuai permintaan desain minimalis putih.
 */
@Composable
fun PanenDurianTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = skemaWarna,
        typography = TipografiDurian,
        shapes = bentuk,
        content = content,
    )
}
