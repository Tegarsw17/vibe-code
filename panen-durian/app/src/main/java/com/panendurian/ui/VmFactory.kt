package com.panendurian.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.panendurian.PanenDurianApp
import com.panendurian.data.DurianRepository

/** Pembuat ViewModel sederhana tanpa pustaka DI. */
inline fun <reified VM : ViewModel> pabrikVm(
    crossinline buat: (repo: DurianRepository, handle: SavedStateHandle) -> VM,
) = viewModelFactory {
    initializer {
        buat(repo(), createSavedStateHandle())
    }
}

fun CreationExtras.repo(): DurianRepository = (this[APPLICATION_KEY] as PanenDurianApp).repository
