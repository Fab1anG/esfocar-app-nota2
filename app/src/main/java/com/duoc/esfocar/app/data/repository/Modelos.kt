package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.local.entity.UnidadEntity
import java.math.BigDecimal
import java.math.RoundingMode

const val TIPO_TRIVIA = "trivia"
const val TIPO_CASO = "caso"

data class AsignaturaConUnidades(
    val asignatura: AsignaturaEntity,
    val unidades: List<UnidadEntity>
)

/**
 * Progreso de una asignatura, calculado desde los Resultados (no se guarda).
 *
 * [nota] es null mientras no haya respuestas.
 */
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

/**
 * Escala 1.0–7.0 según la proporción de aciertos, truncada a centésimas con
 * aritmética entera (evita errores de punto flotante tipo 4.9499999).
 */
fun notaDe(correctas: Int, total: Int): Double =
    // Ejemplo: 7 de 10 -> (100 + 600*7/10) / 100 = (100 + 420) / 100 = 5.2
    // La división es entera (se descartan decimales): así se trunca y no se aproxima.
    if (total <= 0) 1.0 else (100 + 600 * correctas / total) / 100.0

/**
 * Formatea una nota con 2 decimales exactos, truncando (4.959 → "4.95"):
 * ESFOCAR pidió que los puntajes no se aproximen.
 */
fun formatearNota(nota: Double): String =
    BigDecimal.valueOf(nota).setScale(2, RoundingMode.DOWN).toPlainString()
