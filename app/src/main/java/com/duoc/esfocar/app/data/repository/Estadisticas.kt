package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.relation.ItemUnidad
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Nota de un día de estudio, calculada con las respuestas de ese día. */
data class PuntoEvolucion(val dia: LocalDate, val nota: Double, val respondidas: Int)

/** Rendimiento en una unidad, según la última respuesta de cada ejercicio respondido. */
data class RendimientoUnidad(
    val unidadId: Int,
    val unidad: String,
    val respondidos: Int,
    val correctos: Int
) {
    val porcentaje: Float get() = if (respondidos == 0) 0f else correctos.toFloat() / respondidos
}

data class EstadisticasUi(
    val evolucion: List<PuntoEvolucion>,
    val debiles: List<RendimientoUnidad>,
    val fuertes: List<RendimientoUnidad>
)

/** Estadísticas detalladas; todo se deriva de los resultados guardados en el dispositivo. */
object Estadisticas {

    /** Bajo este porcentaje una unidad se considera débil; desde él, fuerte. */
    const val UMBRAL = 0.6f

    /** Evolución de la nota día a día (más antiguo primero), limitada a los últimos [maxDias] días con estudio. */
    fun evolucion(
        resultados: List<ResultadoEntity>,
        maxDias: Int = 14,
        zona: ZoneId = ZoneId.systemDefault()
    ): List<PuntoEvolucion> =
        resultados
            .groupBy { Instant.ofEpochMilli(it.fecha).atZone(zona).toLocalDate() }
            .toSortedMap()
            .map { (dia, lista) -> PuntoEvolucion(dia, notaDe(lista.count { it.esCorrecta }, lista.size), lista.size) }
            .takeLast(maxDias)

    fun rendimientoPorUnidad(items: List<ItemUnidad>, resultados: List<ResultadoEntity>): List<RendimientoUnidad> {
        val ultimo = resultados
            .groupBy { it.tipo to it.referenciaId }
            .mapValues { (_, lista) -> lista.maxBy { it.id } }
        return items
            .groupBy { it.unidadId }
            .mapNotNull { (unidadId, propios) ->
                val respondidos = propios.mapNotNull { ultimo[it.tipo to it.referenciaId] }
                if (respondidos.isEmpty()) null
                else RendimientoUnidad(unidadId, propios.first().unidad, respondidos.size, respondidos.count { it.esCorrecta })
            }
    }

    fun masDebiles(unidades: List<RendimientoUnidad>, n: Int = 3): List<RendimientoUnidad> =
        unidades.filter { it.porcentaje < UMBRAL }
            .sortedWith(compareBy({ it.porcentaje }, { -it.respondidos }))
            .take(n)

    fun masFuertes(unidades: List<RendimientoUnidad>, n: Int = 3): List<RendimientoUnidad> =
        unidades.filter { it.porcentaje >= UMBRAL }
            .sortedWith(compareBy({ -it.porcentaje }, { -it.respondidos }))
            .take(n)
}
