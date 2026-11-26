package com.duoc.esfocar.app.ui.screens.progreso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.entity.SimulacroEntity
import com.duoc.esfocar.app.data.repository.Estudio
import com.duoc.esfocar.app.data.repository.EstadisticasUi
import com.duoc.esfocar.app.data.repository.Preferencias
import com.duoc.esfocar.app.data.repository.ProgresoAsignatura
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import com.duoc.esfocar.app.data.repository.SimulacroRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ProgresoViewModel(
    resultados: ResultadoRepository,
    simulacros: SimulacroRepository,
    val preferencias: Preferencias
) : ViewModel() {

    val progreso: StateFlow<List<ProgresoAsignatura>> = resultados.observarProgreso()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val estudio: StateFlow<Estudio?> = resultados.observarEstudio()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val estadisticas: StateFlow<EstadisticasUi?> = resultados.observarEstadisticas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val simulacros: StateFlow<List<SimulacroEntity>> = simulacros.observarHistorial()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
