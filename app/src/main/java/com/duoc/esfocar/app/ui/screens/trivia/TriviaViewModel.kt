package com.duoc.esfocar.app.ui.screens.trivia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import com.duoc.esfocar.app.data.repository.CatalogoRepository
import com.duoc.esfocar.app.data.repository.ModoPractica
import com.duoc.esfocar.app.data.repository.PracticaRepository
import com.duoc.esfocar.app.data.repository.ReporteRepository
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import com.duoc.esfocar.app.data.repository.TIPO_TRIVIA
import com.duoc.esfocar.app.data.repository.notaDe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TriviaUiState(
    val cargando: Boolean = true,
    val titulo: String = "Trivia",
    val subtitulo: String? = null,
    val preguntas: List<PreguntaConAlternativas> = emptyList(),
    val indice: Int = 0,
    val seleccionada: Int? = null,
    val aciertos: Int = 0,
    val terminado: Boolean = false,
    val falladas: List<String> = emptyList()
) {
    val preguntaActual: PreguntaConAlternativas? get() = preguntas.getOrNull(indice)
    val nota: Double get() = notaDe(aciertos, preguntas.size)

    /** Estado tras elegir una alternativa; ignora la elección si ya se respondió o no existe. */
    fun conRespuesta(indiceAlternativa: Int): TriviaUiState {
        if (seleccionada != null) return this
        val pregunta = preguntaActual ?: return this
        val alternativa = pregunta.alternativas.getOrNull(indiceAlternativa) ?: return this
        return copy(
            seleccionada = indiceAlternativa,
            aciertos = aciertos + if (alternativa.esCorrecta) 1 else 0,
            falladas = if (alternativa.esCorrecta) falladas else falladas + pregunta.pregunta.enunciado
        )
    }

    /** Pasa a la pregunta siguiente o termina la sesión; no avanza sin haber respondido. */
    fun avanzar(): TriviaUiState = when {
        seleccionada == null -> this
        indice < preguntas.lastIndex -> copy(indice = indice + 1, seleccionada = null)
        else -> copy(terminado = true)
    }
}

class TriviaViewModel(
    private val modo: ModoPractica,
    private val unidadId: Int,
    private val dificultad: String?,
    private val catalogo: CatalogoRepository,
    private val practica: PracticaRepository,
    private val resultados: ResultadoRepository,
    private val reportes: ReporteRepository
) : ViewModel() {

    // Patrón de estado: `_estado` es privado y modificable; `estado` se expone solo de lectura.
    // La pantalla observa `estado` y se redibuja cada vez que cambia.
    private val _estado = MutableStateFlow(TriviaUiState())
    val estado: StateFlow<TriviaUiState> = _estado

    init {
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            val unidad = if (modo == ModoPractica.Unidad) catalogo.observarUnidad(unidadId).first() else null
            // Arma la lista de preguntas según el modo (unidad, aleatoria, falladas o repaso del día).
            val preguntas = practica.armarSesion(modo, unidadId, dificultad)
            _estado.value = TriviaUiState(
                cargando = false,
                titulo = if (modo == ModoPractica.Unidad) "Trivia" else modo.titulo,
                subtitulo = unidad?.nombre ?: dificultad?.let { "Dificultad: $it" },
                preguntas = preguntas
            )
        }
    }

    /** Registra la respuesta de inmediato en Room (retroalimentación inmediata + progreso). */
    fun responder(indiceAlternativa: Int) {
        val actual = _estado.value
        if (actual.seleccionada != null) return
        val pregunta = actual.preguntaActual ?: return
        val alternativa = pregunta.alternativas.getOrNull(indiceAlternativa) ?: return

        // 1) Actualizar el estado al tiro (marca la elegida y suma el acierto) para dar retroalimentación inmediata.
        // 2) Guardar la respuesta en Room en segundo plano: eso alimenta progreso, racha y estadísticas.
        _estado.update { it.conRespuesta(indiceAlternativa) }
        viewModelScope.launch {
            resultados.registrar(TIPO_TRIVIA, pregunta.pregunta.id, alternativa.esCorrecta)
        }
    }

    /** Guarda en el dispositivo el reporte de la pregunta que se está viendo. */
    fun reportar(motivo: String, comentario: String) {
        val pregunta = _estado.value.preguntaActual?.pregunta ?: return
        viewModelScope.launch { reportes.reportar(pregunta.id, pregunta.enunciado, motivo, comentario) }
    }

    fun siguiente() {
        _estado.update { it.avanzar() }
    }

    /** Nueva sesión con el mismo modo (en aleatoria/falladas vuelve a sortear). */
    fun reintentar() {
        _estado.value = TriviaUiState()
        cargar()
    }
}
