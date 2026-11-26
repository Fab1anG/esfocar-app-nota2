package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.AnotacionEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.entity.SimulacroEntity
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class RespaldoYMetaTest {

    private val datos = DatosRespaldo(
        resultados = listOf(
            ResultadoEntity(1, 5, TIPO_TRIVIA, true, 1000L),
            ResultadoEntity(2, 2, TIPO_CASO, false, 2000L)
        ),
        simulacros = listOf(SimulacroEntity(1, 3000L, 20, 30, 1500)),
        anotaciones = listOf(AnotacionEntity(7, true, "Repasar \"esto\"\ncon saltos", 4000L))
    )

    @Test
    fun respaldo_ida_y_vuelta_conserva_todo() {
        val leido = Respaldo.desdeJson(Respaldo.aJson(datos))
        assertEquals(datos.resultados.map { it.copy(id = 0) }, leido.resultados.map { it.copy(id = 0) })
        assertEquals(datos.simulacros.map { it.copy(id = 0) }, leido.simulacros.map { it.copy(id = 0) })
        assertEquals(datos.anotaciones, leido.anotaciones)
    }

    private fun assertInvalido(texto: String) {
        try {
            Respaldo.desdeJson(texto)
            fail("Debía rechazar: $texto")
        } catch (_: RespaldoInvalidoException) {
        }
    }

    @Test
    fun respaldo_rechaza_archivos_ajenos_o_danados() {
        assertInvalido("esto no es json")
        assertInvalido("""{"app":"otra","version":1}""")
        assertInvalido("""{"app":"esfocar","version":99,"resultados":[],"simulacros":[],"anotaciones":[]}""")
        assertInvalido("""{"app":"esfocar","version":1,"resultados":[{"referenciaId":1}],"simulacros":[],"anotaciones":[]}""")
        // tipo desconocido
        assertInvalido(
            """{"app":"esfocar","version":1,"resultados":[{"referenciaId":1,"tipo":"x","esCorrecta":true,"fecha":1}],""" +
                """"simulacros":[],"anotaciones":[]}"""
        )
        // simulacro imposible: más correctas que preguntas
        assertInvalido(
            """{"app":"esfocar","version":1,"resultados":[],"simulacros":[{"fecha":1,"correctas":9,"total":3,"segundos":1}],""" +
                """"anotaciones":[]}"""
        )
    }

    @Test
    fun respaldo_vacio_es_valido() {
        val vacio = Respaldo.desdeJson(Respaldo.aJson(DatosRespaldo(emptyList(), emptyList(), emptyList())))
        assertTrue(vacio.resultados.isEmpty() && vacio.simulacros.isEmpty() && vacio.anotaciones.isEmpty())
    }

    // ---- Meta diaria y mensajes ----

    private val zona = ZoneId.of("UTC")
    private val hoy = LocalDate.of(2026, 10, 15)
    private fun resultadoHoy(i: Int, dia: LocalDate = hoy) =
        ResultadoEntity(i.toLong(), i, TIPO_TRIVIA, true, dia.atTime(12, 0).atZone(zona).toInstant().toEpochMilli())

    @Test
    fun meta_configurable_cambia_cumplimiento_y_logro() {
        val seis = List(6) { resultadoHoy(it + 1) }
        val con10 = Constancia.calcular(seis, emptyList(), hoy, zona, meta = 10)
        val con5 = Constancia.calcular(seis, emptyList(), hoy, zona, meta = 5)
        assertFalse(con10.metaCumplida)
        assertTrue(con5.metaCumplida)
        assertTrue(con5.logros.first { it.clave == "meta_diaria" }.desbloqueado)
        assertFalse(con10.logros.first { it.clave == "meta_diaria" }.desbloqueado)
    }

    @Test
    fun mensajes_segun_el_dia() {
        fun mensaje(vararg dias: Pair<LocalDate, Int>): String {
            var i = 0
            val r = dias.flatMap { (d, n) -> List(n) { resultadoHoy(++i, d) } }
            return Constancia.calcular(r, emptyList(), hoy, zona).mensajeMotivacional()
        }
        assertTrue(mensaje(hoy to 10).startsWith("¡Meta cumplida!"))
        assertTrue(mensaje(hoy.minusDays(1) to 2).contains("racha"))
        assertTrue(mensaje(hoy to 3).contains("te faltan 7"))
        assertTrue(mensaje(hoy.minusDays(4) to 1, hoy.minusDays(3) to 1, hoy.minusDays(2) to 1).contains("3 días seguidos"))
        assertTrue(mensaje().contains("sin conexión"))
    }

    // ---- Simulacro por asignatura ----

    private fun pregunta(n: Int) = PreguntaConAlternativas(
        PreguntaEntity(n, 1, "P$n", "Fácil"),
        listOf(AlternativaEntity(n * 10, n, "a", true, ""))
    )

    @Test
    fun simulacro_solo_con_las_preguntas_permitidas() {
        val todas = List(40) { pregunta(it + 1) }
        val ids = setOf(1, 2, 3)
        val sesion = Simulacro.armar(todas, Random(3), soloIds = ids)
        assertEquals(ids, sesion.map { it.pregunta.id }.toSet())
        assertEquals(30, Simulacro.armar(todas, Random(3)).size)
    }

    @Test
    fun simulacro_tiempo_proporcional() {
        assertEquals(SIMULACRO_SEGUNDOS, Simulacro.segundosPara(30))
        assertEquals(10 * 90, Simulacro.segundosPara(10))
    }
}
