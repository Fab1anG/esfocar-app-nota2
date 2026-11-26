package com.duoc.esfocar.app.ui.screens.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.relation.AnotacionConContenido
import com.duoc.esfocar.app.data.repository.AnotacionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritosViewModel(private val anotaciones: AnotacionRepository) : ViewModel() {

    /** null mientras carga. */
    val guardados: StateFlow<List<AnotacionConContenido>?> = anotaciones.observarGuardados()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun alternarFavorito(contenidoId: Int) {
        viewModelScope.launch { anotaciones.alternarFavorito(contenidoId) }
    }

    fun guardarNota(contenidoId: Int, nota: String) {
        viewModelScope.launch { anotaciones.guardarNota(contenidoId, nota) }
    }
}
