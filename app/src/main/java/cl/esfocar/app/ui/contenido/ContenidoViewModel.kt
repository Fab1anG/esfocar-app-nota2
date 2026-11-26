package cl.esfocar.app.ui.contenido

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esfocar.app.data.local.entity.CasoEntity
import cl.esfocar.app.data.local.entity.ContenidoEntity
import cl.esfocar.app.data.local.relation.UnidadResumen
import cl.esfocar.app.data.repository.CatalogoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ContenidoUiState(
    val unidad: UnidadResumen?,
    val contenidos: List<ContenidoEntity>,
    val totalPreguntas: Int,
    val casos: List<CasoEntity>
)

class ContenidoViewModel(
    unidadId: Int,
    catalogo: CatalogoRepository
) : ViewModel() {

    val estado: StateFlow<ContenidoUiState?> = combine(
        catalogo.observarUnidad(unidadId),
        catalogo.observarContenidos(unidadId),
        catalogo.observarPreguntas(unidadId).map { it.size },
        catalogo.observarCasosDeUnidad(unidadId)
    ) { unidad, contenidos, totalPreguntas, casos ->

        ContenidoUiState(
            unidad,
            contenidos,
            totalPreguntas,
            casos
        )

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        null
    )
}
