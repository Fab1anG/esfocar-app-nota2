package com.duoc.esfocar.app.ui.screens.asistente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import com.duoc.esfocar.app.data.repository.CatalogoRepository
import com.duoc.esfocar.app.data.repository.ModoPractica
import com.duoc.esfocar.app.data.repository.PracticaRepository
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import com.duoc.esfocar.app.data.repository.TIPO_TRIVIA
import com.duoc.esfocar.app.ui.components.MascotMood
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MensajeChat {
    val id: Long

    data class Usuario(override val id: Long, val texto: String) : MensajeChat

    data class Asistente(
        override val id: Long,
        val texto: String,
        val acciones: List<AccionAsistente> = emptyList()
    ) : MensajeChat

    /** Pregunta de práctica dentro de la conversación; [seleccion] null hasta que el alumno responda. */
    data class Quiz(
        override val id: Long,
        val pregunta: PreguntaConAlternativas,
        val seleccion: Int? = null
    ) : MensajeChat
}

data class ChatUiState(
    val mensajes: List<MensajeChat> = emptyList(),
    val escribiendo: Boolean = false,
    val mood: MascotMood = MascotMood.Saludo
)

class AsistenteViewModel(
    private val catalogo: CatalogoRepository,
    private val practica: PracticaRepository,
    private val resultados: ResultadoRepository
) : ViewModel() {

    private var siguienteId = 0L
    private val _estado = MutableStateFlow(ChatUiState())
    val estado: StateFlow<ChatUiState> = _estado

    init {
        val saludo = AsistenteEngine.saludoInicial()
        _estado.value = ChatUiState(
            mensajes = listOf(MensajeChat.Asistente(siguienteId++, saludo.texto, saludo.acciones)),
            mood = saludo.mood
        )
    }

    fun enviar(texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty() || _estado.value.escribiendo) return
        agregar(MensajeChat.Usuario(siguienteId++, limpio))
        responderAsync { AsistenteEngine.responder(limpio, contexto()) }
    }

    /** Ejecuta las acciones que se resuelven dentro del chat; el resto las navega la pantalla. */
    fun ejecutar(accion: AccionAsistente) {
        if (accion is AccionAsistente.Preguntame) preguntar()
    }

    fun preguntar() {
        if (_estado.value.escribiendo) return
        _estado.update { it.copy(escribiendo = true, mood = MascotMood.Pensando) }
        viewModelScope.launch {
            delay(RETARDO_MS)
            val pregunta = practica.armarSesion(ModoPractica.Aleatoria).firstOrNull()
            if (pregunta == null) {
                agregar(MensajeChat.Asistente(siguienteId++, "Todavía no tengo preguntas cargadas."))
                _estado.update { it.copy(escribiendo = false, mood = MascotMood.Sorprendido) }
            } else {
                agregar(MensajeChat.Asistente(siguienteId++, "Pregunta de práctica:"))
                agregar(MensajeChat.Quiz(siguienteId++, pregunta))
                _estado.update { it.copy(escribiendo = false, mood = MascotMood.Neutral) }
            }
        }
    }

    fun responderQuiz(mensajeId: Long, indice: Int) {
        val quiz = _estado.value.mensajes.firstOrNull { it.id == mensajeId } as? MensajeChat.Quiz ?: return
        if (quiz.seleccion != null) return
        val alternativa = quiz.pregunta.alternativas.getOrNull(indice) ?: return

        _estado.update { s ->
            s.copy(mensajes = s.mensajes.map { if (it.id == mensajeId) quiz.copy(seleccion = indice) else it })
        }
        viewModelScope.launch {
            resultados.registrar(TIPO_TRIVIA, quiz.pregunta.pregunta.id, alternativa.esCorrecta)
        }
        val correcta = alternativa.esCorrecta
        agregar(
            MensajeChat.Asistente(
                siguienteId++,
                (if (correcta) "¡Correcto! " else "Casi. ") + alternativa.retroalimentacion,
                listOf(AccionAsistente.Preguntame)
            )
        )
        _estado.update { it.copy(mood = if (correcta) MascotMood.Acierto else MascotMood.Error) }
    }

    private fun responderAsync(respuesta: suspend () -> RespuestaAsistente) {
        _estado.update { it.copy(escribiendo = true, mood = MascotMood.Pensando) }
        viewModelScope.launch {
            delay(RETARDO_MS) // pequeña pausa para que se note que "piensa"
            val r = respuesta()
            agregar(MensajeChat.Asistente(siguienteId++, r.texto, r.acciones))
            _estado.update { it.copy(escribiendo = false, mood = r.mood) }
        }
    }

    private suspend fun contexto(): ContextoAsistente {
        val progreso = resultados.observarProgreso().first()
        return ContextoAsistente(
            conocimiento = catalogo.observarConocimiento().first(),
            resumen = progreso.map { ResumenAsignatura(it.asignatura.nombre, it.progreso, it.nota) },
            falladas = practica.observarCantidadFalladas().first()
        )
    }

    private fun agregar(m: MensajeChat) = _estado.update { it.copy(mensajes = it.mensajes + m) }

    private companion object {
        const val RETARDO_MS = 600L
    }
}
