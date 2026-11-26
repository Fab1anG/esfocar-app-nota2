package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

const val META_DIARIA = 10

/** Un logro del alumno; se calcula desde los Resultados, nunca se guarda ni sale del dispositivo. */
data class Logro(
    val clave: String,
    val nombre: String,
    val descripcion: String,
    val desbloqueado: Boolean
)

/** Resumen de constancia: racha de días estudiando, meta diaria y logros. */
data class Estudio(
    val rachaActual: Int,
    val mejorRacha: Int,
    val respondidasHoy: Int,
    val metaDiaria: Int,
    /** true si hoy aún no se ha respondido nada pero la racha sigue viva desde ayer. */
    val rachaEnRiesgo: Boolean,
    val logros: List<Logro>
) {
    /** Grado de Esfocarito: el más alto alcanzado, aunque la racha actual se haya roto. */
    val nivel: Nivel get() = Nivel.paraRacha(mejorRacha)

    /** Días que faltan de racha para el siguiente grado (null si ya es Oficial). */
    val diasParaSiguienteNivel: Int? get() = nivel.siguiente?.let { (it.desdeDias - rachaActual).coerceAtLeast(0) }

    /** Avance de la racha actual hacia el siguiente grado (1 si ya es Oficial). */
    val progresoNivel: Float
        get() = nivel.siguiente?.let { (rachaActual.toFloat() / it.desdeDias).coerceIn(0f, 1f) } ?: 1f

    val metaCumplida: Boolean get() = respondidasHoy >= metaDiaria
    val progresoMeta: Float get() = (respondidasHoy.toFloat() / metaDiaria).coerceAtMost(1f)

    /** Frase de Esfocarito para la pantalla de inicio, según cómo vaya el día. */
    fun mensajeMotivacional(): String = when {
        metaCumplida -> "¡Meta cumplida! Hoy ya sumaste $respondidasHoy ejercicios."
        rachaEnRiesgo -> "Tu racha de $rachaActual día(s) te espera: responde hoy para no perderla."
        respondidasHoy > 0 -> "Vas bien: te faltan ${metaDiaria - respondidasHoy} para tu meta de hoy."
        mejorRacha >= 3 -> "Ya llegaste a $mejorRacha días seguidos. ¡Vamos por más!"
        else -> "Unos minutos al día bastan. Todo funciona sin conexión."
    }
}

object Constancia {

    /**
     * Calcula racha, meta y logros. Un día cuenta para la racha si hay al menos una respuesta.
     * La racha sigue viva si el último día con respuestas fue hoy o ayer.
     */
    fun calcular(
        resultados: List<ResultadoEntity>,
        progreso: List<ProgresoAsignatura>,
        hoy: LocalDate = LocalDate.now(),
        zona: ZoneId = ZoneId.systemDefault(),
        meta: Int = META_DIARIA
    ): Estudio {
        // Agrupar las respuestas por día (fecha local del teléfono). `dias` = días con actividad.
        val porDia = resultados.groupBy { Instant.ofEpochMilli(it.fecha).atZone(zona).toLocalDate() }
        val dias = porDia.keys

        // Racha actual: se cuentan hacia atrás los días seguidos que terminan hoy; si hoy aún no
        // se estudia, se parte desde ayer (la racha sigue viva hasta que termine el día).
        val rachaActual = rachaTerminandoEn(dias, if (hoy in dias) hoy else hoy.minusDays(1))
        val mejorRacha = dias.maxOfOrNull { dia ->
            // Solo los días que inician una racha (sin día anterior) evitan recontar.
            if (dia.minusDays(1) in dias) 0 else largoDesde(dias, dia)
        } ?: 0
        val respondidasHoy = porDia[hoy]?.size ?: 0

        // Cada logro es un Logro(id, título, descripción, desbloqueado) cuyo último campo es la condición.
        val ordenados = resultados.sortedBy { it.id }
        val logros = listOf(
            Logro(
                "primera_trivia", "Primera trivia", "Responde tu primera pregunta de trivia.",
                ordenados.any { it.tipo == TIPO_TRIVIA }
            ),
            Logro(
                "primer_caso", "Primer caso", "Resuelve tu primer caso práctico.",
                ordenados.any { it.tipo == TIPO_CASO }
            ),
            Logro(
                "diez_seguidos", "10 aciertos seguidos", "Acierta 10 respuestas sin fallar.",
                maxAciertosSeguidos(ordenados) >= 10
            ),
            Logro(
                "meta_diaria", "Meta diaria", "Cumple tu meta de $meta ejercicios en un mismo día.",
                porDia.values.any { it.size >= meta }
            ),
            Logro("racha_3", "Racha de 3 días", "Estudia 3 días seguidos y asciende a Cabo 2°.", mejorRacha >= 3),
            Logro("racha_7", "Racha de 7 días", "Estudia 7 días seguidos y asciende a Cabo 1°.", mejorRacha >= 7),
            Logro("racha_14", "Racha de 14 días", "Estudia 14 días seguidos y asciende a Sargento 2°.", mejorRacha >= 14),
            Logro("racha_21", "Racha de 21 días", "Estudia 21 días seguidos y asciende a Sargento 1°.", mejorRacha >= 21),
            Logro("racha_30", "Racha de 30 días", "Estudia 30 días seguidos y asciende a Suboficial.", mejorRacha >= 30),
            Logro("racha_60", "Racha de 60 días", "Estudia 60 días seguidos y asciende a Suboficial Mayor.", mejorRacha >= 60),
            Logro(
                "asignatura_completa", "Asignatura completada",
                "Responde todos los ejercicios de una asignatura.",
                progreso.any { it.totalItems > 0 && it.respondidos == it.totalItems }
            )
        )

        return Estudio(
            rachaActual = rachaActual,
            mejorRacha = mejorRacha,
            respondidasHoy = respondidasHoy,
            metaDiaria = meta,
            rachaEnRiesgo = rachaActual > 0 && hoy !in dias, // hay racha, pero hoy todavía no estudió
            logros = logros
        )
    }

    private fun rachaTerminandoEn(dias: Set<LocalDate>, fin: LocalDate): Int {
        var n = 0
        var dia = fin
        while (dia in dias) {
            n++
            dia = dia.minusDays(1)
        }
        return n
    }

    private fun largoDesde(dias: Set<LocalDate>, inicio: LocalDate): Int {
        var n = 0
        var dia = inicio
        while (dia in dias) {
            n++
            dia = dia.plusDays(1)
        }
        return n
    }

    private fun maxAciertosSeguidos(ordenados: List<ResultadoEntity>): Int {
        var mejor = 0
        var actual = 0
        for (r in ordenados) {
            actual = if (r.esCorrecta) actual + 1 else 0
            if (actual > mejor) mejor = actual
        }
        return mejor
    }
}
