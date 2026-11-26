package com.duoc.esfocar.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.duoc.esfocar.app.EsfocarApplication

/** Crea un ViewModel con acceso a los repositorios de [EsfocarApplication]. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(
    key: String? = null,
    crossinline create: (EsfocarApplication) -> VM
): VM {
    val app = LocalContext.current.applicationContext as EsfocarApplication
    return viewModel(
        key = key,
        factory = viewModelFactory { initializer { create(app) } }
    )
}
