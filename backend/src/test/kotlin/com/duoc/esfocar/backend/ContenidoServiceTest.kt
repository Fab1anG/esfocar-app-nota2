package com.duoc.esfocar.backend

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContenidoServiceTest {

    private val service = ContenidoService()

    @Test
    fun exponeVersionDelDataset() {
        assertTrue(service.version().version >= 1)
        assertEquals(service.contenido().version, service.version().version)
    }

    @Test
    fun losIdsSonUnicosPorTipo() {
        val unidades = service.contenido().asignaturas.flatMap { it.unidades }
        val preguntas = unidades.flatMap { it.preguntas }
        val casos = unidades.flatMap { it.casos }

        assertEquals(preguntas.size, preguntas.map { it.id }.toSet().size)
        assertEquals(casos.size, casos.map { it.id }.toSet().size)
        assertEquals(unidades.size, unidades.map { it.id }.toSet().size)
        val altIds = preguntas.flatMap { it.alternativas }.map { it.id }
        assertEquals(altIds.size, altIds.toSet().size)
    }

    @Test
    fun cadaPreguntaTieneExactamenteUnaCorrecta() {
        service.contenido().asignaturas.flatMap { it.unidades }.flatMap { it.preguntas }.forEach {
            assertEquals(1, it.alternativas.count { a -> a.correcta }, "pregunta ${it.id}")
        }
    }

    @Test
    fun cadaCasoTieneExactamenteUnaRecomendada() {
        service.contenido().asignaturas.flatMap { it.unidades }.flatMap { it.casos }.forEach {
            assertEquals(1, it.alternativas.count { a -> a.recomendada }, "caso ${it.id}")
        }
    }

    @Test
    fun losIdsDeContenidosYAlternativasDeCasoSonUnicos() {
        val unidades = service.contenido().asignaturas.flatMap { it.unidades }
        val contenidos = unidades.flatMap { it.contenidos }
        val altCaso = unidades.flatMap { it.casos }.flatMap { it.alternativas }

        assertEquals(contenidos.size, contenidos.map { it.id }.toSet().size)
        assertEquals(altCaso.size, altCaso.map { it.id }.toSet().size)
    }

    @Test
    fun cadaUnidadTieneMaterialYNingunTextoVacio() {
        service.contenido().asignaturas.flatMap { it.unidades }.forEach { u ->
            assertTrue(u.contenidos.isNotEmpty() && u.preguntas.isNotEmpty(), "unidad ${u.id}")
            assertTrue(u.contenidos.all { it.titulo.isNotBlank() && it.texto.isNotBlank() })
            assertTrue(u.preguntas.all { p ->
                p.enunciado.isNotBlank() && p.alternativas.size >= 2 &&
                    p.alternativas.all { it.texto.isNotBlank() && it.retroalimentacion.isNotBlank() }
            })
        }
    }

    @Test
    fun laAppEmpaquetaElMismoDatasetQueSirveElBackend() {
        val backend = java.io.File("src/main/resources/contenido.json").readText()
        val app = java.io.File("../app/src/main/assets/dataset_ficticio.json").readText()
        assertEquals(backend.lines(), app.lines())
    }
}
