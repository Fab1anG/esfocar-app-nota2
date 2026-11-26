package cl.esfocar.app.data.repository

import cl.esfocar.app.data.local.entity.AsignaturaEntity
import cl.esfocar.app.data.local.entity.UnidadEntity
import java.math.BigDecimal
import java.math.RoundingMode

const val TIPO_TRIVIA = "trivia"
const val TIPO_CASO = "caso"

data class AsignaturaConUnidades(
    val asignatura: AsignaturaEntity,
    val unidades: List<UnidadEntity>
)

data class ProgresoAsignatura(
    val asignatura: AsignaturaEntity,
    val totalItems: Int,
    val respondidos: Int,
    val correctos: Int
) {
    val progreso: Float
        get() = if (totalItems == 0) 0f else respondidos.toFloat() / totalItems

    val nota: Double?
        get() = if (respondidos == 0) null else notaDe(correctos, respondidos)
}

fun notaDe(correctas: Int, total: Int): Double =
    if (total <= 0) 1.0 else (100 + 600 * correctas / total) / 100.0

fun formatearNota(nota: Double): String =
    BigDecimal.valueOf(nota).setScale(2, RoundingMode.DOWN).toPlainString()
