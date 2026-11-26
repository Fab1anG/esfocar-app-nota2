package com.duoc.esfocar.app.ui.screens.simulacro

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import com.duoc.esfocar.app.data.repository.ResumenSimulacro
import com.duoc.esfocar.app.data.repository.SIMULACRO_SEGUNDOS
import com.duoc.esfocar.app.data.repository.Simulacro
import com.duoc.esfocar.app.data.repository.SimulacroRepository
import com.duoc.esfocar.app.data.repository.TIPO_TRIVIA
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SimulacroUiState(
    val cargando: Boolean = true,
    val preguntas: List<PreguntaConAlternativas> = emptyList(),
    val indice: Int = 0,
    /** id de pregunta -> índice de la alternativa elegida (se puede cambiar hasta finalizar). */
    val respuestas: Map<Int, Int> = emptyMap(),
    val totalSegundos: Int = SIMULACRO_SEGUNDOS,
    val restante: Int = SIMULACRO_SEGUNDOS,
    val confirmandoFin: Boolean = false,
    val resumen: ResumenSimulacro? = null,
    val segundosUsados: Int = 0
) {
    val terminado: Boolean get() = resumen != null
    val actual: PreguntaConAlternativas? get() = preguntas.getOrNull(indice)
}

class SimulacroViewModel(
    private val asignaturaId: Int,
    private val simulacro: SimulacroRepository,
    private val resultados: ResultadoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(SimulacroUiState())
    val estado: StateFlow<SimulacroUiState> = _estado

    private var asignaturaDe: Map<Int, String> = emptyMap()
    private var cronometro: Job? = null

    init {
        iniciar()
    }

    private fun iniciar() {
        cronometro?.cancel()
        _estado.value = SimulacroUiState()
        viewModelScope.launch {
            val preguntas = simulacro.armar(asignaturaId)
            val total = Simulacro.segundosPara(preguntas.size)
            asignaturaDe = simulacro.asignaturaPorPregunta()
            _estado.value = SimulacroUiState(cargando = false, preguntas = preguntas, totalSegundos = total, restante = total)
            if (preguntas.isNotEmpty()) arrancarCronometro(total)
        }
    }

    /** Cuenta regresiva basada en el reloj del sistema, para no desfasarse si la app queda en segundo plano. */
    private fun arrancarCronometro(total: Int) {
        // Se fija el instante exacto en que termina y cada 0,5 s se calcula cuánto falta. Así el
        // tiempo es correcto aunque la app pase a segundo plano. Al llegar a 0 se finaliza sola.
        val fin = SystemClock.elapsedRealtime() + total * 1000L
        cronometro = viewModelScope.launch {
            while (!_estado.value.terminado) {
                val restante = ((fin - SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)
                _estado.update { it.copy(restante = restante) }
                if (restante == 0) {
                    finalizar()
                    return@launch
                }
                delay(500)
            }
        }
    }

    fun responder(indiceAlternativa: Int) {
        val pregunta = _estado.value.actual ?: return
        if (_estado.value.terminado) return
        // Solo se guarda la elección (id de pregunta -> alternativa); no hay retroalimentación hasta el final.
        // Se puede cambiar de respuesta mientras no se termine.
        _estado.update { it.copy(respuestas = it.respuestas + (pregunta.pregunta.id to indiceAlternativa)) }
    }

    fun irA(indice: Int) {
        _estado.update { if (indice in it.preguntas.indices) it.copy(indice = indice) else it }
    }

    fun pedirFin(pedir: Boolean) {
        _estado.update { it.copy(confirmandoFin = pedir) }
    }

    /** Corrige, guarda cada respuesta como resultado (cuenta para progreso y racha) y registra el intento. */
    fun finalizar() {
        val actual = _estado.value
        if (actual.terminado || actual.preguntas.isEmpty()) return
        // 1) Detener el reloj.  2) Corregir todo y armar el resumen (nota global y por asignatura).
        cronometro?.cancel()
        val resumen = Simulacro.resumir(actual.preguntas, actual.respuestas, asignaturaDe)
        val usados = actual.totalSegundos - actual.restante
        _estado.update { it.copy(resumen = resumen, segundosUsados = usados, confirmandoFin = false) }
        // 3) Guardar en Room: cada pregunta respondida como un resultado (para progreso y racha)
        //    y el intento en el historial. Las sin responder cuentan como incorrectas en el resumen.
        viewModelScope.launch {
            actual.preguntas.forEach { p ->
                val elegida = actual.respuestas[p.pregunta.id] ?: return@forEach
                resultados.registrar(TIPO_TRIVIA, p.pregunta.id, p.alternativas.getOrNull(elegida)?.esCorrecta == true)
            }
            simulacro.guardar(resumen, usados)
        }
    }

    fun reintentar() = iniciar()

    override fun onCleared() {
        cronometro?.cancel()
    }
}
