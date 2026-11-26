package com.duoc.esfocar.app.data.repository

import androidx.room.withTransaction
import com.duoc.esfocar.app.data.local.AppDatabase

/** Exporta, importa y reinicia lo que el alumno ha generado (nunca toca el contenido de estudio). */
class RespaldoRepository(private val db: AppDatabase) {

    suspend fun exportar(): String = Respaldo.aJson(
        DatosRespaldo(
            resultados = db.resultadoDao().listar(),
            simulacros = db.simulacroDao().listar(),
            anotaciones = db.anotacionDao().listar()
        )
    )

    /** Reemplaza el progreso actual por el del respaldo, todo o nada. */
    suspend fun importar(texto: String): DatosRespaldo {
        val datos = Respaldo.desdeJson(texto)
        db.withTransaction {
            borrarTodo()
            // ids nuevos en el mismo orden cronológico (la última respuesta de cada ítem manda).
            db.resultadoDao().insertarTodos(datos.resultados.sortedBy { it.fecha }.map { it.copy(id = 0) })
            db.simulacroDao().insertarTodos(datos.simulacros.map { it.copy(id = 0) })
            db.anotacionDao().guardarTodas(datos.anotaciones)
        }
        return datos
    }

    /** Borra respuestas, simulacros, favoritos y notas. */
    suspend fun reiniciar() {
        db.withTransaction { borrarTodo() }
    }

    private suspend fun borrarTodo() {
        db.resultadoDao().borrarTodos()
        db.simulacroDao().borrarTodos()
        db.anotacionDao().borrarTodas()
    }
}
