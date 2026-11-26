package cl.esfocar.app.ui.trivia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esfocar.app.data.local.relation.PreguntaConAlternativas
import cl.esfocar.app.data.repository.CatalogoRepository
import cl.esfocar.app.data.repository.notaDe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import cl.esfocar.app.data.repository.ResultadoRepository
import cl.esfocar.app.data.repository.TIPO_TRIVIA

data class TriviaUiState(
    val cargando: Boolean = true,
    val preguntas: List<PreguntaConAlternativas> = emptyList(),
    val indice: Int = 0,
    val seleccionada: Int? = null,
    val aciertos: Int = 0,
    val terminado: Boolean = false
) {
    val preguntaActual: PreguntaConAlternativas?
        get() = preguntas.getOrNull(indice)

    val nota: Double
        get() = notaDe(aciertos, preguntas.size)
}

class TriviaViewModel(
    private val unidadId: Int,
    private val catalogo: CatalogoRepository,
    private val resultados: ResultadoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(TriviaUiState())
    val estado: StateFlow<TriviaUiState> = _estado

    init {
        cargarPreguntas()
    }

    private fun cargarPreguntas() {
        viewModelScope.launch {
            val preguntas = catalogo.observarPreguntas(unidadId).first()

            _estado.value = TriviaUiState(
                cargando = false,
                preguntas = preguntas
            )
        }
    }

    fun responder(indiceAlternativa: Int) {
        val actual = _estado.value

        if (actual.seleccionada != null) return

        val pregunta = actual.preguntaActual ?: return
        val alternativa = pregunta.alternativas.getOrNull(indiceAlternativa)
            ?: return

        _estado.value = actual.copy(
            seleccionada = indiceAlternativa,
            aciertos = actual.aciertos +
                    if (alternativa.esCorrecta) 1 else 0
        )

        viewModelScope.launch {
            resultados.registrar(
                TIPO_TRIVIA,
                pregunta.pregunta.id,
                alternativa.esCorrecta
            )
        }
    }

    fun siguiente() {
        val actual = _estado.value

        if (actual.seleccionada == null) return

        _estado.value = if (actual.indice < actual.preguntas.lastIndex) {
            actual.copy(
                indice = actual.indice + 1,
                seleccionada = null
            )
        } else {
            actual.copy(terminado = true)
        }
    }

    fun reintentar() {
        _estado.value = _estado.value.copy(
            indice = 0,
            seleccionada = null,
            aciertos = 0,
            terminado = false
        )
    }
}
