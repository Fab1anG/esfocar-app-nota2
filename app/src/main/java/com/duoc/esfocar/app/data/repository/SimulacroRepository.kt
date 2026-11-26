package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.entity.SimulacroEntity
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Simulacro cronometrado de 30 preguntas, con historial de intentos. */
class SimulacroRepository(private val db: AppDatabase) {

    /** [asignaturaId] 0 = todas las asignaturas. */
    suspend fun armar(asignaturaId: Int = 0): List<PreguntaConAlternativas> {
        val ids = if (asignaturaId == 0) null else db.resultadoDao().observarItemsUnidad().first()
            .filter { it.tipo == TIPO_TRIVIA && it.asignaturaId == asignaturaId }
            .map { it.referenciaId }.toSet()
        return Simulacro.armar(db.preguntaDao().todasConAlternativas(), soloIds = ids)
    }

    /** Nombre de la asignatura de cada pregunta (id de pregunta -> asignatura). */
    suspend fun asignaturaPorPregunta(): Map<Int, String> {
        val nombres = db.asignaturaDao().observarTodas().first().associate { it.id to it.nombre }
        return db.resultadoDao().observarItemsUnidad().first()
            .filter { it.tipo == TIPO_TRIVIA }
            .associate { it.referenciaId to (nombres[it.asignaturaId] ?: "Otras") }
    }

    suspend fun guardar(resumen: ResumenSimulacro, segundos: Int) {
        db.simulacroDao().insertar(
            SimulacroEntity(
                fecha = System.currentTimeMillis(),
                correctas = resumen.correctas,
                total = resumen.total,
                segundos = segundos
            )
        )
    }

    fun observarHistorial(): Flow<List<SimulacroEntity>> = db.simulacroDao().observarTodos()
}
