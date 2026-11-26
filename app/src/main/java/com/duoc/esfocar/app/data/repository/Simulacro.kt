package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import com.duoc.esfocar.app.data.local.relation.conAlternativasMezcladas
import kotlin.random.Random

/** Tiempo del simulacro: 30 preguntas a 1,5 minutos cada una. */
const val SIMULACRO_SEGUNDOS = 45 * 60

/** Segundos por pregunta del simulacro (1,5 minutos). */
const val SEGUNDOS_POR_PREGUNTA = 90

data class ResumenAsignatura(val asignatura: String, val correctas: Int, val total: Int)

data class ResumenSimulacro(
    val correctas: Int,
    val total: Int,
    val sinResponder: Int,
    val porAsignatura: List<ResumenAsignatura>
) {
    val nota: Double get() = notaDe(correctas, total)
}

object Simulacro {

    /** Tiempo proporcional al largo del simulacro: 30 preguntas = 45 minutos. */
    fun segundosPara(preguntas: Int): Int = preguntas * SEGUNDOS_POR_PREGUNTA

    /**
     * Hasta 30 preguntas en orden aleatorio. Con [soloIds] se limita a esas preguntas
     * (simulacro de una sola asignatura).
     */
    fun armar(
        preguntas: List<PreguntaConAlternativas>,
        random: Random = Random.Default,
        soloIds: Set<Int>? = null
    ): List<PreguntaConAlternativas> =
        preguntas.filter { soloIds == null || it.pregunta.id in soloIds }
            .shuffled(random).take(PREGUNTAS_POR_SESION)
            .map { it.conAlternativasMezcladas(random) } // la correcta no siempre en la A

    /**
     * [respuestas] mapea el id de la pregunta con el índice de la alternativa elegida. Una pregunta
     * sin responder cuenta como incorrecta, igual que en un examen real.
     */
    fun resumir(
        preguntas: List<PreguntaConAlternativas>,
        respuestas: Map<Int, Int>,
        asignaturaDe: Map<Int, String>
    ): ResumenSimulacro {
        fun acierta(p: PreguntaConAlternativas) =
            respuestas[p.pregunta.id]?.let { p.alternativas.getOrNull(it)?.esCorrecta } == true

        val porAsignatura = preguntas
            .groupBy { asignaturaDe[it.pregunta.id] ?: "Otras" }
            .map { (nombre, lista) -> ResumenAsignatura(nombre, lista.count(::acierta), lista.size) }
            .sortedBy { it.asignatura }

        return ResumenSimulacro(
            correctas = preguntas.count(::acierta),
            total = preguntas.size,
            sinResponder = preguntas.count { it.pregunta.id !in respuestas },
            porAsignatura = porAsignatura
        )
    }

    /** "mm:ss" para el cronómetro. */
    fun formatearTiempo(segundos: Int): String {
        val s = segundos.coerceAtLeast(0)
        return "%02d:%02d".format(s / 60, s % 60)
    }
}
