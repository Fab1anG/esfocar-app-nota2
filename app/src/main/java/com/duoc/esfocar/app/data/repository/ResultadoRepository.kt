package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.relation.ItemEvaluable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

/** Guarda las respuestas del alumno y calcula el progreso por asignatura a partir de ellas. */
class ResultadoRepository(
    private val db: AppDatabase,
    private val meta: Flow<Int> = flowOf(META_DIARIA)
) {

    /** Guarda UNA respuesta (trivia o caso) con la hora actual. El progreso se calcula después a partir de estas filas. */
    suspend fun registrar(tipo: String, referenciaId: Int, esCorrecta: Boolean) {
        db.resultadoDao().insertar(
            ResultadoEntity(
                referenciaId = referenciaId,
                tipo = tipo,
                esCorrecta = esCorrecta,
                fecha = System.currentTimeMillis()
            )
        )
    }

    // `combine` junta 3 flujos de Room; cuando cambia cualquiera (por ejemplo, entra un resultado
    // nuevo) se recalcula el progreso y la pantalla se actualiza sola.
    fun observarProgreso(): Flow<List<ProgresoAsignatura>> =
        combine(
            db.asignaturaDao().observarTodas(),
            db.resultadoDao().observarItems(),
            db.resultadoDao().observarTodos()
        ) { asignaturas, items, resultados ->
            calcularProgreso(asignaturas, items, resultados)
        }

    /** Racha, meta diaria y logros; se recalcula con cada respuesta nueva. */
    fun observarEstudio(): Flow<Estudio> =
        combine(observarProgreso(), db.resultadoDao().observarTodos(), meta) { progreso, resultados, metaDiaria ->
            Constancia.calcular(resultados, progreso, meta = metaDiaria)
        }

    /** Evolución de la nota y rendimiento por unidad. */
    fun observarEstadisticas(): Flow<EstadisticasUi> =
        combine(db.resultadoDao().observarItemsUnidad(), db.resultadoDao().observarTodos()) { items, resultados ->
            val unidades = Estadisticas.rendimientoPorUnidad(items, resultados)
            EstadisticasUi(
                evolucion = Estadisticas.evolucion(resultados),
                debiles = Estadisticas.masDebiles(unidades),
                fuertes = Estadisticas.masFuertes(unidades)
            )
        }

    companion object {
        /**
         * Progreso por asignatura: un ítem cuenta como respondido si tiene al menos un
         * resultado, y como correcto según su respuesta más reciente.
         */
        fun calcularProgreso(
            asignaturas: List<AsignaturaEntity>,
            items: List<ItemEvaluable>,
            resultados: List<ResultadoEntity>
        ): List<ProgresoAsignatura> {
            // Para cada ítem (tipo + id) quedarse solo con su respuesta MÁS RECIENTE (id más alto).
            val ultimo = resultados
                .groupBy { it.tipo to it.referenciaId }
                .mapValues { (_, lista) -> lista.maxBy { it.id } }

            // Por cada asignatura: sus ítems -> cuáles ya tienen respuesta -> cuántas son correctas.
            return asignaturas.map { asignatura ->
                val propios = items.filter { it.asignaturaId == asignatura.id }
                val respondidos = propios.mapNotNull { ultimo[it.tipo to it.referenciaId] }
                ProgresoAsignatura(
                    asignatura = asignatura,
                    totalItems = propios.size,
                    respondidos = respondidos.size,
                    correctos = respondidos.count { it.esCorrecta }
                )
            }
        }
    }
}
