package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.entity.AnotacionEntity
import com.duoc.esfocar.app.data.local.relation.AnotacionConContenido
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Favoritos y notas propias del alumno; viven solo en el dispositivo. */
class AnotacionRepository(private val db: AppDatabase) {

    fun observarTodas(): Flow<Map<Int, AnotacionEntity>> =
        db.anotacionDao().observarTodas().map { lista -> lista.associateBy { it.contenidoId } }

    fun observarGuardados(): Flow<List<AnotacionConContenido>> = db.anotacionDao().observarConContenido()

    suspend fun alternarFavorito(contenidoId: Int) {
        val actual = db.anotacionDao().obtener(contenidoId)
        guardarOBorrar(
            AnotacionEntity(
                contenidoId, favorito = !(actual?.favorito ?: false),
                nota = actual?.nota.orEmpty(), fecha = System.currentTimeMillis()
            )
        )
    }

    suspend fun guardarNota(contenidoId: Int, nota: String) {
        val actual = db.anotacionDao().obtener(contenidoId)
        guardarOBorrar(
            AnotacionEntity(
                contenidoId, favorito = actual?.favorito ?: false,
                nota = nota.trim(), fecha = System.currentTimeMillis()
            )
        )
    }

    /** Una anotación sin favorito ni nota no tiene sentido guardarla. */
    private suspend fun guardarOBorrar(anotacion: AnotacionEntity) {
        if (!anotacion.favorito && anotacion.nota.isEmpty()) db.anotacionDao().borrar(anotacion.contenidoId)
        else db.anotacionDao().guardar(anotacion)
    }
}
