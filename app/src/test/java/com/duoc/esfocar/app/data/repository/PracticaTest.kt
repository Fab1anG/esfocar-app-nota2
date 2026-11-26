package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PracticaTest {

    private fun pregunta(id: Int, unidad: Int, dificultad: String) = PreguntaConAlternativas(
        PreguntaEntity(id, unidad, "Pregunta $id", dificultad),
        listOf(AlternativaEntity(id * 10, id, "A", true, "ok"))
    )

    private fun resultado(id: Long, pregunta: Int, ok: Boolean, tipo: String = TIPO_TRIVIA) =
        ResultadoEntity(id, pregunta, tipo, ok, fecha = id)

    private val banco = listOf(
        pregunta(1, 1, "Fácil"),
        pregunta(2, 1, "Media"),
        pregunta(3, 2, "Fácil"),
        pregunta(4, 2, "Media")
    )

    @Test
    fun falladas_usaLaRespuestaMasReciente() {
        val resultados = listOf(
            resultado(1, 1, false),
            resultado(2, 1, true), // 1 se corrigió
            resultado(3, 2, true),
            resultado(4, 2, false), // 2 volvió a fallar
            resultado(5, 3, false),
            resultado(6, 99, false, tipo = TIPO_CASO) // los casos no cuentan
        )
        assertEquals(setOf(2, 3), Practica.idsFalladas(resultados))
    }

    @Test
    fun modoUnidad_filtraPorUnidadYDificultad() {
        val unidad2 = Practica.seleccionar(banco, emptyList(), ModoPractica.Unidad, unidadId = 2)
        assertEquals(listOf(3, 4), unidad2.map { it.pregunta.id })

        val faciles = Practica.seleccionar(banco, emptyList(), ModoPractica.Unidad, unidadId = 2, dificultad = "Fácil")
        assertEquals(listOf(3), faciles.map { it.pregunta.id })
    }

    @Test
    fun modoAleatorio_incluyeTodasYRespetaElLimite() {
        val todas = Practica.seleccionar(banco, emptyList(), ModoPractica.Aleatoria, random = Random(7))
        assertEquals(setOf(1, 2, 3, 4), todas.map { it.pregunta.id }.toSet())

        val dos = Practica.seleccionar(banco, emptyList(), ModoPractica.Aleatoria, limite = 2, random = Random(7))
        assertEquals(2, dos.size)
    }

    @Test
    fun modoFalladas_soloDevuelveLasFalladasYAplicaDificultad() {
        val resultados = listOf(resultado(1, 2, false), resultado(2, 3, false), resultado(3, 4, true))
        val falladas = Practica.seleccionar(banco, resultados, ModoPractica.Falladas)
        assertEquals(setOf(2, 3), falladas.map { it.pregunta.id }.toSet())

        val medias = Practica.seleccionar(banco, resultados, ModoPractica.Falladas, dificultad = "Media")
        assertEquals(listOf(2), medias.map { it.pregunta.id })
    }

    @Test
    fun sesionNuncaSuperaElFormatoDeExamen() {
        val muchas = (1..80).map { pregunta(it, 1, "Media") }
        val sesion = Practica.seleccionar(muchas, emptyList(), ModoPractica.Aleatoria)
        assertEquals(PREGUNTAS_POR_SESION, sesion.size)
        assertTrue(sesion.map { it.pregunta.id }.toSet().size == PREGUNTAS_POR_SESION)
    }

    @Test
    fun modoFalladas_ordenaPorFrecuenciaDeError() {
        val resultados = listOf(
            resultado(1, 2, false),
            resultado(2, 3, false), resultado(3, 3, false), resultado(4, 3, false),
            resultado(5, 4, false), resultado(6, 4, false)
        )
        val orden = Practica.seleccionar(banco, resultados, ModoPractica.Falladas, random = Random(3))
        assertEquals(listOf(3, 4, 2), orden.map { it.pregunta.id })
        assertEquals(mapOf(2 to 1, 3 to 3, 4 to 2), Practica.frecuenciaErrores(resultados))
    }
}
