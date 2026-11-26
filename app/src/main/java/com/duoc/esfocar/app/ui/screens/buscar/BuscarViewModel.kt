package com.duoc.esfocar.app.ui.screens.buscar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.relation.ItemBuscable
import com.duoc.esfocar.app.data.repository.BusquedaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

class BuscarViewModel(private val busqueda: BusquedaRepository) : ViewModel() {

    private val _consulta = MutableStateFlow("")
    val consulta: StateFlow<String> = _consulta

    @OptIn(ExperimentalCoroutinesApi::class)
    val resultados: StateFlow<List<ItemBuscable>> = _consulta
        .mapLatest { busqueda.buscar(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun cambiarConsulta(valor: String) {
        _consulta.value = valor
    }
}
