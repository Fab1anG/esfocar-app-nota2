package cl.esfocar.app.data.repository

import cl.esfocar.app.data.local.AppDatabase
import cl.esfocar.app.data.local.entity.ResultadoEntity
import cl.esfocar.app.data.local.entity.AsignaturaEntity
import cl.esfocar.app.data.local.relation.ItemEvaluable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ResultadoRepository(
    private val db: AppDatabase
) {

    suspend fun registrar(
        tipo: String,
        referenciaId: Int,
        esCorrecta: Boolean
    ) {
        db.resultadoDao().insertar(
            ResultadoEntity(
                referenciaId = referenciaId,
                tipo = tipo,
                esCorrecta = esCorrecta,
                fecha = System.currentTimeMillis()
            )
        )
    }

    fun observarProgreso(): Flow<List<ProgresoAsignatura>> =
        combine(
            db.asignaturaDao().observarTodas(),
            db.resultadoDao().observarItems(),
            db.resultadoDao().observarTodos()
        ) { asignaturas, items, resultados ->
            calcularProgreso(asignaturas, items, resultados)
        }

    companion object {
        fun calcularProgreso(
            asignaturas: List<AsignaturaEntity>,
            items: List<ItemEvaluable>,
            resultados: List<ResultadoEntity>
        ): List<ProgresoAsignatura> {

            val ultimos = resultados
                .groupBy { it.tipo to it.referenciaId }
                .mapValues { (_, lista) -> lista.maxBy { it.id } }

            return asignaturas.map { asignatura ->
                val propios = items.filter {
                    it.asignaturaId == asignatura.id
                }

                val respondidos = propios.mapNotNull {
                    ultimos[it.tipo to it.referenciaId]
                }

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
