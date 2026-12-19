package com.panendurian

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.panendurian.ui.AplikasiPanenDurian
import com.panendurian.ui.theme.Putih

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Bilah status & navigasi terang dengan ikon gelap, menyatu dengan latar putih.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Putih.toArgb(), Putih.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Putih.toArgb(), Putih.toArgb()),
        )
        super.onCreate(savedInstanceState)
        setContent { AplikasiPanenDurian() }
    }
}
