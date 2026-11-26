package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.relation.ItemEvaluable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgresoTest {

    private val asignatura = AsignaturaEntity(1, "Asignatura ficticia", "")
    private val items = listOf(
        ItemEvaluable(TIPO_TRIVIA, 1, 1),
        ItemEvaluable(TIPO_TRIVIA, 2, 1),
        ItemEvaluable(TIPO_CASO, 1, 1),
        ItemEvaluable(TIPO_TRIVIA, 3, 2)
    )

    private fun resultado(id: Long, tipo: String, ref: Int, ok: Boolean) =
        ResultadoEntity(id, ref, tipo, ok, fecha = id)

    @Test
    fun sinResultados_progresoCeroYSinNota() {
        val p = ResultadoRepository.calcularProgreso(listOf(asignatura), items, emptyList()).single()
        assertEquals(3, p.totalItems)
        assertEquals(0f, p.progreso, 0f)
        assertNull(p.nota)
    }

    @Test
    fun cuentaSoloItemsDeLaAsignaturaYUsaLaRespuestaMasReciente() {
        val resultados = listOf(
            resultado(1, TIPO_TRIVIA, 1, false),
            resultado(2, TIPO_TRIVIA, 1, true), // reintento correcto
            resultado(3, TIPO_CASO, 1, false),
            resultado(4, TIPO_TRIVIA, 3, true) // otra asignatura
        )
        val p = ResultadoRepository.calcularProgreso(listOf(asignatura), items, resultados).single()
        assertEquals(2, p.respondidos)
        assertEquals(1, p.correctos)
        assertEquals(2f / 3f, p.progreso, 0.0001f)
        assertEquals("4.00", formatearNota(p.nota!!))
    }

    @Test
    fun notaSeTruncaSinAproximar() {
        // 1 + 6*0.659 = 4.954 -> "4.95" (no 4.96)
        assertEquals("4.95", formatearNota(4.959))
        assertEquals("4.95", formatearNota(notaDe(659, 1000)))
        assertEquals("7.00", formatearNota(notaDe(3, 3)))
        assertEquals("1.00", formatearNota(notaDe(0, 3)))
    }
}
