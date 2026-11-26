package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.entity.CasoEntity
import com.duoc.esfocar.app.data.local.entity.ContenidoEntity
import com.duoc.esfocar.app.data.local.relation.CasoConAlternativas
import com.duoc.esfocar.app.data.local.relation.Conocimiento
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import com.duoc.esfocar.app.data.local.relation.UnidadResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Lectura del contenido académico (asignaturas, unidades, material, trivia y casos) desde Room. */
class CatalogoRepository(private val db: AppDatabase) {

    fun observarAsignaturas(): Flow<List<AsignaturaConUnidades>> =
        combine(
            db.asignaturaDao().observarTodas(),
            db.unidadDao().observarTodas()
        ) { asignaturas, unidades ->
            asignaturas.map { a ->
                AsignaturaConUnidades(a, unidades.filter { it.asignaturaId == a.id })
            }
        }

    fun observarUnidad(unidadId: Int): Flow<UnidadResumen?> =
        db.unidadDao().observarResumen(unidadId)

    fun observarContenidos(unidadId: Int): Flow<List<ContenidoEntity>> =
        db.contenidoDao().observarPorUnidad(unidadId)

    fun observarPreguntas(unidadId: Int): Flow<List<PreguntaConAlternativas>> =
        db.preguntaDao().observarConAlternativas(unidadId)

    fun observarCasosDeUnidad(unidadId: Int): Flow<List<CasoEntity>> =
        db.casoDao().observarPorUnidad(unidadId)

    fun observarCaso(casoId: Int): Flow<CasoConAlternativas?> =
        db.casoDao().observarConAlternativas(casoId)

    /** Todo el material de estudio con su ubicación; lo usa el asistente para responder. */
    fun observarConocimiento(): Flow<List<Conocimiento>> =
        db.contenidoDao().observarConocimiento()
}
