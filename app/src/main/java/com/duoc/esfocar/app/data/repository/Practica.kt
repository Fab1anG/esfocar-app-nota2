package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import com.duoc.esfocar.app.data.local.relation.conAlternativasMezcladas
import kotlin.random.Random

/** Formato de examen real de ESFOCAR: 30 preguntas de selección múltiple. */
const val PREGUNTAS_POR_SESION = 30

/** Cómo se arma una sesión de trivia. */
enum class ModoPractica(val clave: String, val titulo: String) {
    /** Preguntas de una unidad (id > 0), en orden. */
    Unidad("unidad", "Trivia de la unidad"),

    /** HU-10: preguntas de todo el contenido, en orden aleatorio. */
    Aleatoria("aleatoria", "Práctica aleatoria"),

    /** HU-09: preguntas cuya última respuesta fue incorrecta. */
    Falladas("falladas", "Repaso de falladas"),

    /** Repetición espaciada: preguntas falladas que ya toca repasar (a 1, 3 y 7 días). */
    Espaciado("espaciado", "Repaso del día");

    companion object {
        fun desde(clave: String?): ModoPractica = entries.firstOrNull { it.clave == clave } ?: Unidad
    }
}

object Practica {

    /** Ids de preguntas cuya respuesta más reciente fue incorrecta. */
    fun idsFalladas(resultados: List<ResultadoEntity>): Set<Int> =
        resultados.asSequence()
            .filter { it.tipo == TIPO_TRIVIA }            // solo preguntas de trivia
            .groupBy { it.referenciaId }                  // agrupar las respuestas por pregunta
            .filterValues { lista -> !lista.maxBy { it.id }.esCorrecta } // última respuesta incorrecta
            .keys

    /** Cuántas veces se falló cada pregunta de trivia (solo las que se han fallado alguna vez). */
    fun frecuenciaErrores(resultados: List<ResultadoEntity>): Map<Int, Int> =
        resultados.asSequence()
            .filter { it.tipo == TIPO_TRIVIA && !it.esCorrecta }
            .groupingBy { it.referenciaId }
            .eachCount()

    /** Días que deben pasar antes de cada repaso de una pregunta fallada. */
    val INTERVALOS_REPASO_DIAS = listOf(1, 3, 7)

    private const val MS_POR_DIA = 24L * 60 * 60 * 1000

    /**
     * Repetición espaciada: una pregunta fallada vuelve a los 1, 3 y 7 días. Cada acierto hecho
     * después de cumplido el plazo avanza un paso; un nuevo error reinicia. Tras el tercer paso
     * la pregunta queda dominada y deja de aparecer. Los aciertos hechos antes de tiempo
     * (por ejemplo en "Repasar falladas") no adelantan el plan.
     */
    fun idsParaRepasar(resultados: List<ResultadoEntity>, ahora: Long): Set<Int> =
        resultados.asSequence()
            .filter { it.tipo == TIPO_TRIVIA }
            .groupBy { it.referenciaId }
            .filter { (_, lista) ->
                // Se recorre el historial de la pregunta en orden, como una máquina de estados:
                //   paso -1 = nunca fallada; 0,1,2 = esperando el repaso de 1, 3 o 7 días; 3 = dominada.
                var paso = -1 // -1: nunca fallada
                var referencia = 0L
                for (r in lista.sortedBy { it.id }) {
                    if (!r.esCorrecta) {
                        paso = 0                // un fallo reinicia el plan desde el primer repaso
                        referencia = r.fecha
                    } else if (paso in 0 until INTERVALOS_REPASO_DIAS.size &&
                        r.fecha >= referencia + INTERVALOS_REPASO_DIAS[paso] * MS_POR_DIA
                    ) {
                        paso++                  // acierto con el plazo cumplido: avanza al siguiente paso
                        referencia = r.fecha
                    }
                }
                // Toca repasar si aún no está dominada Y ya pasó el plazo del paso actual.
                paso in 0 until INTERVALOS_REPASO_DIAS.size &&
                    ahora >= referencia + INTERVALOS_REPASO_DIAS[paso] * MS_POR_DIA
            }
            .keys

    /**
     * Arma la sesión. [dificultad] null = todas (HU-08). Para [ModoPractica.Unidad] se filtra
     * por [unidadId]; el resultado se limita a [limite] preguntas.
     */
    fun seleccionar(
        preguntas: List<PreguntaConAlternativas>,
        resultados: List<ResultadoEntity>,
        modo: ModoPractica,
        unidadId: Int = 0,
        dificultad: String? = null,
        limite: Int = PREGUNTAS_POR_SESION,
        random: Random = Random.Default,
        ahora: Long = System.currentTimeMillis()
    ): List<PreguntaConAlternativas> {
        // 1) Filtrar por dificultad (null = todas).  2) Elegir según el modo.  3) Cortar a `limite`.
        val base = preguntas.filter { dificultad == null || it.pregunta.dificultad == dificultad }
        return when (modo) {
            ModoPractica.Unidad -> base.filter { it.pregunta.unidadId == unidadId }
            ModoPractica.Aleatoria -> base.shuffled(random)
            ModoPractica.Falladas -> {
                // Primero las que más se han fallado; entre iguales, en orden aleatorio.
                val falladas = idsFalladas(resultados)
                val errores = frecuenciaErrores(resultados)
                base.filter { it.pregunta.id in falladas }
                    .shuffled(random)
                    .sortedByDescending { errores[it.pregunta.id] ?: 0 }
            }
            ModoPractica.Espaciado -> {
                val pendientes = idsParaRepasar(resultados, ahora)
                base.filter { it.pregunta.id in pendientes }.shuffled(random)
            }
        }.take(limite)
            // Mezclar las alternativas de cada pregunta: la correcta no debe quedar siempre en la A.
            .map { it.conAlternativasMezcladas(random) }
    }
}
