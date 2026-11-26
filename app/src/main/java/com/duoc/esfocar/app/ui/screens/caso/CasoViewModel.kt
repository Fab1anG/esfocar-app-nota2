package com.duoc.esfocar.app.ui.screens.caso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.relation.CasoConAlternativas
import com.duoc.esfocar.app.data.local.relation.conAlternativasMezcladas
import com.duoc.esfocar.app.data.repository.CatalogoRepository
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import com.duoc.esfocar.app.data.repository.TIPO_CASO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CasoUiState(
    val cargando: Boolean = true,
    val caso: CasoConAlternativas? = null,
    val seleccionada: Int? = null
)

class CasoViewModel(
    private val casoId: Int,
    private val catalogo: CatalogoRepository,
    private val resultados: ResultadoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(CasoUiState())
    val estado: StateFlow<CasoUiState> = _estado

    init {
        viewModelScope.launch {
            // Se mezcla una sola vez al cargar; así el orden no cambia al guardar la respuesta en Room.
            val caso = catalogo.observarCaso(casoId).first()?.conAlternativasMezcladas()
            _estado.update { it.copy(cargando = false, caso = caso) }
        }
    }

    fun responder(indiceAlternativa: Int) {
        val actual = _estado.value
        if (actual.seleccionada != null) return
        val alternativa = actual.caso?.alternativas?.getOrNull(indiceAlternativa) ?: return

        _estado.update { it.copy(seleccionada = indiceAlternativa) }
        viewModelScope.launch {
            resultados.registrar(TIPO_CASO, casoId, alternativa.esRecomendada)
        }
    }
}
