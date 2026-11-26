package com.duoc.esfocar.app.ui.screens.trivia

import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TriviaEstadoTest {

    /** Pregunta con 3 alternativas; la correcta es la A (índice 0). */
    private fun pregunta(id: Int) = PreguntaConAlternativas(
        PreguntaEntity(id, 1, "Enunciado $id", "Fácil"),
        listOf(
            AlternativaEntity(id * 10 + 1, id, "Correcta", true, "ok"),
            AlternativaEntity(id * 10 + 2, id, "Falsa 1", false, "no"),
            AlternativaEntity(id * 10 + 3, id, "Falsa 2", false, "no")
        )
    )

    private fun sesion(n: Int) = TriviaUiState(cargando = false, preguntas = (1..n).map(::pregunta))

    @Test
    fun acertar_sumaUnAciertoYNoRegistraFallada() {
        val e = sesion(2).conRespuesta(0)
        assertEquals(0, e.seleccionada)
        assertEquals(1, e.aciertos)
        assertTrue(e.falladas.isEmpty())
    }

    @Test
    fun fallar_guardaElEnunciadoParaElResumen() {
        val e = sesion(2).conRespuesta(1)
        assertEquals(0, e.aciertos)
        assertEquals(listOf("Enunciado 1"), e.falladas)
    }

    @Test
    fun noSePuedeResponderDosVeces() {
        val primera = sesion(2).conRespuesta(1)
        val segunda = primera.conRespuesta(0)
        assertSame(primera, segunda)
        assertEquals(0, segunda.aciertos)
    }

    @Test
    fun alternativaInexistenteSeIgnora() {
        val base = sesion(2)
        assertSame(base, base.conRespuesta(7))
        assertSame(base, base.conRespuesta(-1))
    }

    @Test
    fun noSeAvanzaSinResponder() {
        val base = sesion(2)
        assertSame(base, base.avanzar())
    }

    @Test
    fun avanzar_pasaALaSiguienteYLimpiaLaSeleccion() {
        val e = sesion(2).conRespuesta(0).avanzar()
        assertEquals(1, e.indice)
        assertNull(e.seleccionada)
        assertFalse(e.terminado)
    }

    @Test
    fun alResponderLaUltimaSeTermina() {
        val e = sesion(1).conRespuesta(0).avanzar()
        assertTrue(e.terminado)
        assertEquals(7.0, e.nota, 0.0001)
    }

    @Test
    fun sesionCompleta_cuentaAciertosYFalladasEnOrden() {
        var e = sesion(3)
        e = e.conRespuesta(0).avanzar() // acierta 1
        e = e.conRespuesta(2).avanzar() // falla 2
        e = e.conRespuesta(1).avanzar() // falla 3
        assertTrue(e.terminado)
        assertEquals(1, e.aciertos)
        assertEquals(listOf("Enunciado 2", "Enunciado 3"), e.falladas)
        assertEquals(3.0, e.nota, 0.0001) // 1 de 3 → (100 + 200) / 100
    }

    @Test
    fun sinPreguntasNoHayPreguntaActualNiRespuestaPosible() {
        val vacia = TriviaUiState(cargando = false)
        assertNull(vacia.preguntaActual)
        assertSame(vacia, vacia.conRespuesta(0))
    }
}
