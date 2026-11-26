package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** El dataset trae la correcta siempre en la posición A: las sesiones deben mezclarla. */
class MezclaAlternativasTest {

    private fun pregunta(id: Int) = PreguntaConAlternativas(
        pregunta = PreguntaEntity(id, 1, "Enunciado $id", "Fácil"),
        alternativas = listOf(
            AlternativaEntity(id * 10 + 1, id, "Correcta", true, "ok"),
            AlternativaEntity(id * 10 + 2, id, "Incorrecta 1", false, "no"),
            AlternativaEntity(id * 10 + 3, id, "Incorrecta 2", false, "no"),
            AlternativaEntity(id * 10 + 4, id, "Incorrecta 3", false, "no")
        )
    )

    private val banco = (1..30).map(::pregunta)

    @Test
    fun la_mezcla_conserva_las_mismas_alternativas_y_una_sola_correcta() {
        val mezcladas = Practica.seleccionar(banco, emptyList(), ModoPractica.Aleatoria, random = Random(7))
        mezcladas.forEach { p ->
            assertEquals(4, p.alternativas.size)
            assertEquals(1, p.alternativas.count { it.esCorrecta })
            assertEquals(setOf("Correcta", "Incorrecta 1", "Incorrecta 2", "Incorrecta 3"), p.alternativas.map { it.texto }.toSet())
        }
    }

    @Test
    fun la_correcta_deja_de_estar_siempre_en_la_primera_posicion() {
        val sesion = Practica.seleccionar(banco, emptyList(), ModoPractica.Aleatoria, random = Random(42))
        val posiciones = sesion.map { p -> p.alternativas.indexOfFirst { it.esCorrecta } }.toSet()
        assertTrue("la correcta aparece en varias posiciones: $posiciones", posiciones.size >= 3)
    }

    @Test
    fun tambien_se_mezcla_en_modo_unidad_y_en_el_simulacro() {
        val unidad = Practica.seleccionar(banco, emptyList(), ModoPractica.Unidad, unidadId = 1, random = Random(1))
        assertTrue(unidad.map { p -> p.alternativas.indexOfFirst { it.esCorrecta } }.toSet().size >= 3)

        val simulacro = Simulacro.armar(banco, Random(3))
        assertTrue(simulacro.map { p -> p.alternativas.indexOfFirst { it.esCorrecta } }.toSet().size >= 3)
    }
}
