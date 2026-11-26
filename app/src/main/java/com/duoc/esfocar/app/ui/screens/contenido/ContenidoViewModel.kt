package com.duoc.esfocar.app.ui.screens.contenido

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.entity.AnotacionEntity
import com.duoc.esfocar.app.data.local.entity.CasoEntity
import com.duoc.esfocar.app.data.local.entity.ContenidoEntity
import com.duoc.esfocar.app.data.local.relation.UnidadResumen
import com.duoc.esfocar.app.data.repository.AnotacionRepository
import com.duoc.esfocar.app.data.repository.CatalogoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ContenidoUiState(
    val unidad: UnidadResumen?,
    val contenidos: List<ContenidoEntity>,
    val totalPreguntas: Int,
    val casos: List<CasoEntity>,
    val anotaciones: Map<Int, AnotacionEntity>
)

class ContenidoViewModel(
    unidadId: Int,
    catalogo: CatalogoRepository,
    private val anotaciones: AnotacionRepository
) : ViewModel() {

    /** null mientras carga; [ContenidoUiState.unidad] null si la unidad no existe. */
    val estado: StateFlow<ContenidoUiState?> = combine(
        catalogo.observarUnidad(unidadId),
        catalogo.observarContenidos(unidadId),
        catalogo.observarPreguntas(unidadId).map { it.size },
        catalogo.observarCasosDeUnidad(unidadId),
        anotaciones.observarTodas()
    ) { unidad, contenidos, totalPreguntas, casos, notas ->
        ContenidoUiState(unidad, contenidos, totalPreguntas, casos, notas)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun alternarFavorito(contenidoId: Int) {
        viewModelScope.launch { anotaciones.alternarFavorito(contenidoId) }
    }

    fun guardarNota(contenidoId: Int, nota: String) {
        viewModelScope.launch { anotaciones.guardarNota(contenidoId, nota) }
    }
}
