package com.duoc.esfocar.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.repository.Estudio
import com.duoc.esfocar.app.data.repository.PracticaRepository
import com.duoc.esfocar.app.data.repository.Preferencias
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import com.duoc.esfocar.app.data.repository.SyncRepository
import com.duoc.esfocar.app.data.repository.SyncResultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SyncUiState(
    val sincronizando: Boolean = false,
    val mensaje: String? = null
)

class HomeViewModel(
    resultados: ResultadoRepository,
    practica: PracticaRepository,
    private val sync: SyncRepository,
    preferencias: Preferencias
) : ViewModel() {

    /** Promedio del avance de todas las asignaturas (0..1). */
    val progresoGeneral: StateFlow<Float> = resultados.observarProgreso()
        .map { lista -> if (lista.isEmpty()) 0f else lista.map { it.progreso }.average().toFloat() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0f)

    val estudio: StateFlow<Estudio?> = resultados.observarEstudio()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val nombre: StateFlow<String> = preferencias.nombre

    /** Preguntas que toca repasar hoy (repetición espaciada). */
    val paraRepasar: StateFlow<Int> = practica.observarCantidadParaRepasar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    /** Cantidad de preguntas falladas pendientes de repaso (HU-09). */
    val falladas: StateFlow<Int> = practica.observarCantidadFalladas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _sync = MutableStateFlow(SyncUiState())
    val syncEstado: StateFlow<SyncUiState> = _sync

    /** Busca contenido nuevo en el backend; sin conexión, la app sigue con lo local. */
    fun sincronizar() {
        if (_sync.value.sincronizando) return
        _sync.value = SyncUiState(sincronizando = true)
        viewModelScope.launch {
            val mensaje = when (val r = sync.sincronizar()) {
                is SyncResultado.Actualizado -> "Contenido actualizado (versión ${r.version})."
                SyncResultado.YaActualizado -> "Ya tienes el contenido más reciente."
                is SyncResultado.Error ->
                    "No se pudo sincronizar: ${r.motivo} Puedes seguir estudiando sin conexión."
            }
            _sync.update { SyncUiState(sincronizando = false, mensaje = mensaje) }
        }
    }
}
