package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Arma sesiones de trivia (por unidad, aleatoria o de falladas) desde Room. */
class PracticaRepository(private val db: AppDatabase) {

    suspend fun armarSesion(
        modo: ModoPractica,
        unidadId: Int = 0,
        dificultad: String? = null
    ): List<PreguntaConAlternativas> = Practica.seleccionar(
        preguntas = db.preguntaDao().todasConAlternativas(),
        resultados = db.resultadoDao().observarTodos().first(),
        modo = modo,
        unidadId = unidadId,
        dificultad = dificultad
    )

    /** Cantidad de preguntas falladas (para el contador de "Repasar falladas"). */
    fun observarCantidadFalladas(): Flow<Int> =
        db.resultadoDao().observarTodos().map { Practica.idsFalladas(it).size }

    /** Preguntas que ya toca repasar según la repetición espaciada (1, 3 y 7 días). */
    fun observarCantidadParaRepasar(): Flow<Int> =
        db.resultadoDao().observarTodos()
            .map { Practica.idsParaRepasar(it, System.currentTimeMillis()).size }

    /** Dificultades presentes en el dataset, de fácil a difícil. */
    fun observarDificultades(): Flow<List<String>> =
        db.preguntaDao().observarDificultades().map { lista ->
            val orden = listOf("Fácil", "Media", "Difícil")
            lista.sortedBy { orden.indexOf(it).let { i -> if (i < 0) orden.size else i } }
        }

    fun observarTotalPreguntas(): Flow<Int> =
        combine(db.resultadoDao().observarItems()) { items ->
            items[0].count { it.tipo == TIPO_TRIVIA }
        }
}
