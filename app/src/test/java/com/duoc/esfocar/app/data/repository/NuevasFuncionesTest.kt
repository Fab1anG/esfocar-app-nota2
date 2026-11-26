package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.relation.ItemBuscable
import com.duoc.esfocar.app.data.local.relation.ItemUnidad
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NuevasFuncionesTest {

    private val dia = 24L * 60 * 60 * 1000
    private var id = 1L

    private fun res(ref: Int, ok: Boolean, fecha: Long, tipo: String = TIPO_TRIVIA) =
        ResultadoEntity(id++, ref, tipo, ok, fecha)

    private fun pregunta(n: Int, correcta: Int = 0) = PreguntaConAlternativas(
        PreguntaEntity(n, unidadId = 1, enunciado = "P$n", dificultad = "Fácil"),
        List(3) { AlternativaEntity(n * 10 + it, n, "alt$it", it == correcta, "") }
    )

    // ---- Repetición espaciada ----

    @Test
    fun espaciado_preguntaFalladaToca_solo_despuesDeUnDia() {
        val r = listOf(res(1, false, 0))
        assertFalse(1 in Practica.idsParaRepasar(r, ahora = dia - 1))
        assertTrue(1 in Practica.idsParaRepasar(r, ahora = dia))
    }

    @Test
    fun espaciado_nuncaFalladaNoSeRepasa() {
        assertTrue(Practica.idsParaRepasar(listOf(res(1, true, 0)), ahora = 100 * dia).isEmpty())
    }

    @Test
    fun espaciado_avanzaA1_3_7DiasYQuedaDominada() {
        val r = mutableListOf(res(1, false, 0))
        r += res(1, true, 1 * dia) // paso 1: ahora toca a los 3 días
        assertFalse(1 in Practica.idsParaRepasar(r, ahora = 3 * dia))
        assertTrue(1 in Practica.idsParaRepasar(r, ahora = 4 * dia))
        r += res(1, true, 4 * dia) // paso 2: ahora toca a los 7 días
        assertFalse(1 in Practica.idsParaRepasar(r, ahora = 10 * dia))
        assertTrue(1 in Practica.idsParaRepasar(r, ahora = 11 * dia))
        r += res(1, true, 11 * dia) // dominada
        assertTrue(Practica.idsParaRepasar(r, ahora = 100 * dia).isEmpty())
    }

    @Test
    fun espaciado_aciertoAntesDeTiempoNoAdelantaYUnErrorReinicia() {
        val r = mutableListOf(res(1, false, 0), res(1, true, dia / 2)) // demasiado pronto: no cuenta
        assertTrue(1 in Practica.idsParaRepasar(r, ahora = dia))
        r += res(1, false, 5 * dia) // vuelve a fallar: reinicia a 1 día
        assertFalse(1 in Practica.idsParaRepasar(r, ahora = 5 * dia + dia - 1))
        assertTrue(1 in Practica.idsParaRepasar(r, ahora = 6 * dia))
    }

    @Test
    fun espaciado_seleccionaSoloLasPendientes() {
        val preguntas = listOf(pregunta(1), pregunta(2))
        val r = listOf(res(1, false, 0), res(2, false, 10 * dia))
        val sesion = Practica.seleccionar(preguntas, r, ModoPractica.Espaciado, ahora = 2 * dia)
        assertEquals(listOf(1), sesion.map { it.pregunta.id })
    }

    // ---- Simulacro ----

    @Test
    fun simulacro_armaHasta30Preguntas() {
        val muchas = List(50) { pregunta(it + 1) }
        assertEquals(30, Simulacro.armar(muchas, Random(1)).size)
        assertEquals(5, Simulacro.armar(muchas.take(5), Random(1)).size)
    }

    @Test
    fun simulacro_resumenPorAsignaturaYSinResponderCuentaComoError() {
        val ps = listOf(pregunta(1), pregunta(2), pregunta(3), pregunta(4))
        val asig = mapOf(1 to "Derecho", 2 to "Derecho", 3 to "Ética", 4 to "Ética")
        val resumen = Simulacro.resumir(ps, mapOf(1 to 0, 2 to 1, 3 to 0), asig) // 4 sin responder
        assertEquals(2, resumen.correctas)
        assertEquals(4, resumen.total)
        assertEquals(1, resumen.sinResponder)
        assertEquals(ResumenAsignatura("Derecho", 1, 2), resumen.porAsignatura[0])
        assertEquals(ResumenAsignatura("Ética", 1, 2), resumen.porAsignatura[1])
        assertEquals("4.00", formatearNota(resumen.nota))
    }

    @Test
    fun simulacro_formatoDeTiempo() {
        assertEquals("45:00", Simulacro.formatearTiempo(SIMULACRO_SEGUNDOS))
        assertEquals("00:07", Simulacro.formatearTiempo(7))
        assertEquals("00:00", Simulacro.formatearTiempo(-3))
    }

    // ---- Buscador ----

    private val items = listOf(
        ItemBuscable("contenido", "Uso de la fuerza", "Principios de legalidad y proporcionalidad", 1, "U1", "Derecho"),
        ItemBuscable("pregunta", "¿Qué es la proporcionalidad?", "¿Qué es la proporcionalidad?", 1, "U1", "Derecho"),
        ItemBuscable("contenido", "Ética policial", "Probidad y servicio", 2, "U2", "Ética")
    )

    @Test
    fun buscador_ignoraTildesYMayusculas() {
        assertEquals(1, Buscador.buscar(items, "ETICA").size)
        assertEquals(2, Buscador.buscar(items, "proporcionalidad").size)
    }

    @Test
    fun buscador_exigeTodasLasPalabrasYPriorizaTitulo() {
        assertEquals(1, Buscador.buscar(items, "legalidad proporcionalidad").size)
        val r = Buscador.buscar(items, "proporcionalidad")
        assertEquals("pregunta", r.first().tipo) // coincide en el título
    }

    @Test
    fun buscador_consultaMuyCortaNoDevuelveNada() {
        assertTrue(Buscador.buscar(items, "p").isEmpty())
        assertTrue(Buscador.buscar(items, "   ").isEmpty())
    }

    // ---- Estadísticas ----

    private val utc = ZoneId.of("UTC")
    private fun ms(d: LocalDate) = d.atTime(10, 0).atZone(utc).toInstant().toEpochMilli()

    @Test
    fun evolucion_notaPorDiaEnOrden() {
        val d1 = LocalDate.of(2026, 10, 1)
        val d2 = LocalDate.of(2026, 10, 2)
        val r = listOf(res(1, true, ms(d2)), res(2, true, ms(d1)), res(3, false, ms(d1)))
        val e = Estadisticas.evolucion(r, zona = utc)
        assertEquals(listOf(d1, d2), e.map { it.dia })
        assertEquals("4.00", formatearNota(e[0].nota))
        assertEquals("7.00", formatearNota(e[1].nota))
    }

    @Test
    fun unidades_debilesYFuertesSegunUltimaRespuesta() {
        val itemsU = listOf(
            ItemUnidad(TIPO_TRIVIA, 1, 1, "Unidad A", 1),
            ItemUnidad(TIPO_TRIVIA, 2, 1, "Unidad A", 1),
            ItemUnidad(TIPO_TRIVIA, 3, 2, "Unidad B", 1),
            ItemUnidad(TIPO_TRIVIA, 4, 3, "Unidad C", 1) // sin responder: no aparece
        )
        val r = listOf(
            res(1, false, 1), res(1, true, 2), // reintento correcto
            res(2, true, 3),
            res(3, false, 4)
        )
        val u = Estadisticas.rendimientoPorUnidad(itemsU, r)
        assertEquals(2, u.size)
        assertEquals(listOf("Unidad A"), Estadisticas.masFuertes(u).map { it.unidad })
        assertEquals(listOf("Unidad B"), Estadisticas.masDebiles(u).map { it.unidad })
    }
}
