package cl.esfocar.app.ui.caso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esfocar.app.data.local.relation.CasoConAlternativas
import cl.esfocar.app.data.repository.CatalogoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import cl.esfocar.app.data.repository.ResultadoRepository
import cl.esfocar.app.data.repository.TIPO_CASO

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
        cargarCaso()
    }

    private fun cargarCaso() {
        viewModelScope.launch {
            val caso = catalogo.observarCaso(casoId).first()

            _estado.value = CasoUiState(
                cargando = false,
                caso = caso
            )
        }
    }

    fun responder(indiceAlternativa: Int) {
        val actual = _estado.value

        if (actual.seleccionada != null) return

        val alternativa = actual.caso?.alternativas
            ?.getOrNull(indiceAlternativa) ?: return

        _estado.value = actual.copy(
            seleccionada = indiceAlternativa
        )

        viewModelScope.launch {
            resultados.registrar(
                TIPO_CASO,
                casoId,
                alternativa.esRecomendada
            )
        }
    }
}
