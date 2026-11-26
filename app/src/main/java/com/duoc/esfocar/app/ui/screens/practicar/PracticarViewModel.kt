package com.duoc.esfocar.app.ui.screens.practicar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.repository.CatalogoRepository
import com.duoc.esfocar.app.data.repository.PracticaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PracticarViewModel(practica: PracticaRepository, catalogo: CatalogoRepository) : ViewModel() {

    val asignaturas: StateFlow<List<AsignaturaEntity>> = catalogo.observarAsignaturas()
        .map { lista -> lista.map { it.asignatura } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dificultades: StateFlow<List<String>> = practica.observarDificultades()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val paraRepasar: StateFlow<Int> = practica.observarCantidadParaRepasar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val falladas: StateFlow<Int> = practica.observarCantidadFalladas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _dificultad = MutableStateFlow<String?>(null)

    /** Filtro de dificultad activo (HU-08); null = todas. */
    val dificultad: StateFlow<String?> = _dificultad

    fun elegirDificultad(valor: String?) {
        _dificultad.value = valor
    }
}
