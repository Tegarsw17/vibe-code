package com.panendurian.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.panendurian.R
import com.panendurian.ui.components.Ikon
import com.panendurian.ui.components.Pemisah
import com.panendurian.ui.panen.DaftarPanenScreen
import com.panendurian.ui.panen.FormPanenScreen
import com.panendurian.ui.pohon.DaftarPohonScreen
import com.panendurian.ui.pohon.DetailPohonScreen
import com.panendurian.ui.pohon.FormPohonScreen
import com.panendurian.ui.theme.HijauLembut
import com.panendurian.ui.theme.HijauTua
import com.panendurian.ui.theme.PanenDurianTheme
import com.panendurian.ui.theme.Putih
import com.panendurian.ui.theme.TintaRedup

/** Kembali satu layar, hanya bila layar ini masih aktif (mencegah kembali dua kali). */
private fun NavHostController.kembaliDari(entri: NavBackStackEntry) {
    if (entri.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) popBackStack()
}

private data class Tab(val rute: Any, val label: String, val ikon: Int)

private val tabs = listOf(
    Tab(RutePanen, "Panen", R.drawable.ic_clipboard_list),
    Tab(RutePohon, "Pohon", R.drawable.ic_tree),
)

@Composable
fun AplikasiPanenDurian() {
    PanenDurianTheme {
        val nav = rememberNavController()
        val entri by nav.currentBackStackEntryAsState()
        val tujuan = entri?.destination
        val diPanen = tujuan?.hasRoute<RutePanen>() == true
        val diPohon = tujuan?.hasRoute<RutePohon>() == true

        Scaffold(
            containerColor = Putih,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                if (diPanen || diPohon) {
                    Column {
                        Pemisah()
                        NavigationBar(containerColor = Putih, tonalElevation = 0.dp) {
                            tabs.forEach { tab ->
                                val dipilih = (tab.rute == RutePanen && diPanen) || (tab.rute == RutePohon && diPohon)
                                NavigationBarItem(
                                    selected = dipilih,
                                    onClick = {
                                        nav.navigate(tab.rute) {
                                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Ikon(tab.ikon, deskripsi = null, warna = if (dipilih) HijauTua else TintaRedup)
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = HijauLembut,
                                        selectedTextColor = HijauTua,
                                        unselectedTextColor = TintaRedup,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = RutePanen,
                modifier = Modifier.padding(padding).consumeWindowInsets(padding),
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
            ) {
                composable<RutePanen> {
                    DaftarPanenScreen(
                        onCatatPanen = { nav.navigate(RuteFormPanen()) },
                        onUbahPanen = { nav.navigate(RuteFormPanen(panenId = it)) },
                        onTambahPohon = { nav.navigate(RuteFormPohon()) },
                    )
                }
                composable<RutePohon> {
                    DaftarPohonScreen(
                        onTambahPohon = { nav.navigate(RuteFormPohon()) },
                        onBukaPohon = { nav.navigate(RuteDetailPohon(it)) },
                    )
                }
                composable<RuteDetailPohon> { entri ->
                    DetailPohonScreen(
                        onKembali = { nav.kembaliDari(entri) },
                        onUbahPohon = { nav.navigate(RuteFormPohon(pohonId = it)) },
                        onCatatPanen = { nav.navigate(RuteFormPanen(pohonId = it)) },
                        onUbahPanen = { nav.navigate(RuteFormPanen(panenId = it)) },
                    )
                }
                composable<RuteFormPanen> { entri ->
                    FormPanenScreen(onSelesai = { nav.kembaliDari(entri) })
                }
                composable<RuteFormPohon> { entri ->
                    FormPohonScreen(onSelesai = { nav.kembaliDari(entri) })
                }
            }
        }
    }
}
