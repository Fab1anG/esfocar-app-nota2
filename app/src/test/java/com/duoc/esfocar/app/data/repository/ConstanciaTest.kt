package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConstanciaTest {

    private val zona = ZoneId.of("UTC")
    private val hoy = LocalDate.of(2026, 10, 15)
    private var siguienteId = 1L

    private fun resultado(
        dia: LocalDate,
        ok: Boolean = true,
        tipo: String = TIPO_TRIVIA
    ) = ResultadoEntity(
        id = siguienteId++,
        referenciaId = siguienteId.toInt(),
        tipo = tipo,
        esCorrecta = ok,
        fecha = dia.atTime(12, 0).atZone(zona).toInstant().toEpochMilli()
    )

    private fun calcular(resultados: List<ResultadoEntity>, progreso: List<ProgresoAsignatura> = emptyList()) =
        Constancia.calcular(resultados, progreso, hoy, zona)

    private fun logro(e: Estudio, clave: String) = e.logros.first { it.clave == clave }.desbloqueado

    @Test
    fun sinResultados_todoEnCero() {
        val e = calcular(emptyList())
        assertEquals(0, e.rachaActual)
        assertEquals(0, e.mejorRacha)
        assertEquals(0, e.respondidasHoy)
        assertFalse(e.rachaEnRiesgo)
        assertTrue(e.logros.none { it.desbloqueado })
    }

    @Test
    fun rachaCuentaDiasSeguidosHastaHoy() {
        val e = calcular(listOf(hoy.minusDays(2), hoy.minusDays(1), hoy).map { resultado(it) })
        assertEquals(3, e.rachaActual)
        assertFalse(e.rachaEnRiesgo)
        assertTrue(logro(e, "racha_3"))
        assertFalse(logro(e, "racha_7"))
    }

    @Test
    fun rachaSigueVivaSiElUltimoDiaFueAyer() {
        val e = calcular(listOf(hoy.minusDays(2), hoy.minusDays(1)).map { resultado(it) })
        assertEquals(2, e.rachaActual)
        assertTrue(e.rachaEnRiesgo)
    }

    @Test
    fun rachaSeRompeSiPasoUnDiaSinEstudiar() {
        val e = calcular(listOf(hoy.minusDays(4), hoy.minusDays(3), hoy.minusDays(2)).map { resultado(it) })
        assertEquals(0, e.rachaActual)
        assertEquals(3, e.mejorRacha)
    }

    @Test
    fun mejorRachaEsLaMasLargaDelHistorial() {
        val dias = listOf(20, 19, 18, 17, 10, 9, 0).map { hoy.minusDays(it.toLong()) }
        val e = calcular(dias.map { resultado(it) })
        assertEquals(4, e.mejorRacha)
        assertEquals(1, e.rachaActual)
    }

    @Test
    fun metaDiariaSeCumpleConDiezRespuestasHoy() {
        val nueve = calcular(List(9) { resultado(hoy) })
        assertFalse(nueve.metaCumplida)
        assertEquals(0.9f, nueve.progresoMeta, 0.0001f)

        val diez = calcular(List(10) { resultado(hoy) })
        assertTrue(diez.metaCumplida)
        assertEquals(1f, diez.progresoMeta, 0f)
        assertTrue(logro(diez, "meta_diaria"))
    }

    @Test
    fun diezAciertosSeguidosSeReiniciaConUnError() {
        val con9 = List(9) { resultado(hoy) } + resultado(hoy, ok = false) + List(9) { resultado(hoy) }
        assertFalse(logro(calcular(con9), "diez_seguidos"))

        val con10 = List(4) { resultado(hoy) } + resultado(hoy, ok = false) + List(10) { resultado(hoy) }
        assertTrue(logro(calcular(con10), "diez_seguidos"))
    }

    @Test
    fun primerasRespuestasPorTipo() {
        val soloTrivia = calcular(listOf(resultado(hoy)))
        assertTrue(logro(soloTrivia, "primera_trivia"))
        assertFalse(logro(soloTrivia, "primer_caso"))

        val conCaso = calcular(listOf(resultado(hoy, tipo = TIPO_CASO)))
        assertTrue(logro(conCaso, "primer_caso"))
    }

    @Test
    fun asignaturaCompletadaRequiereRespondertodo() {
        val a = AsignaturaEntity(1, "Asignatura ficticia", "")
        val incompleta = ProgresoAsignatura(a, totalItems = 3, respondidos = 2, correctos = 2)
        val completa = ProgresoAsignatura(a, totalItems = 3, respondidos = 3, correctos = 1)
        assertFalse(logro(calcular(emptyList(), listOf(incompleta)), "asignatura_completa"))
        assertTrue(logro(calcular(emptyList(), listOf(completa)), "asignatura_completa"))
    }
}
