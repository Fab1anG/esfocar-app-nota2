package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.remote.WikipediaApi
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReferenciaTest {

    private val busqueda = """{"pages":[{"id":1,"key":"Carabineros_de_Chile","title":"Carabineros de Chile"}]}"""
    private val resumen = """{"type":"standard","title":"Carabineros de Chile","extract":"Es una institución policial.",
        "content_urls":{"desktop":{"page":"https://es.wikipedia.org/wiki/Carabineros_de_Chile"}}}"""

    private fun cuerpo(json: String): ResponseBody = ResponseBody.create(MediaType.parse("application/json"), json)

    private class ApiFalsa(
        val respuestaBusqueda: () -> ResponseBody,
        val respuestaResumen: () -> ResponseBody = { error("no debía pedirse el resumen") }
    ) : WikipediaApi {
        var ultimaConsulta: String? = null
        override suspend fun buscar(consulta: String, limite: Int): ResponseBody {
            ultimaConsulta = consulta
            return respuestaBusqueda()
        }

        override suspend fun resumen(titulo: String): ResponseBody = respuestaResumen()
    }

    @Test
    fun parser_toma_la_clave_del_primer_resultado() {
        assertEquals("Carabineros_de_Chile", WikipediaParser.clavePrimerResultado(busqueda))
        assertNull(WikipediaParser.clavePrimerResultado("""{"pages":[]}"""))
        assertNull(WikipediaParser.clavePrimerResultado("""{}"""))
    }

    @Test
    fun parser_lee_el_resumen_y_descarta_desambiguaciones() {
        val r = WikipediaParser.resumen(resumen)!!
        assertEquals("Carabineros de Chile", r.titulo)
        assertEquals("https://es.wikipedia.org/wiki/Carabineros_de_Chile", r.url)
        assertNull(WikipediaParser.resumen("""{"type":"disambiguation","title":"X","extract":"puede ser..."}"""))
        assertNull(WikipediaParser.resumen("""{"type":"standard","title":"X","extract":"  "}"""))
    }

    @Test
    fun repositorio_devuelve_la_referencia_encontrada() = runBlocking {
        val api = ApiFalsa({ cuerpo(busqueda) }, { cuerpo(resumen) })
        val r = ReferenciaRepository(api).buscar("  carabineros  ")
        assertEquals("carabineros", api.ultimaConsulta)
        assertTrue(r is ResultadoReferencia.Encontrada)
        assertEquals("Es una institución policial.", (r as ResultadoReferencia.Encontrada).referencia.extracto)
    }

    @Test
    fun repositorio_sin_resultados_no_pide_resumen() = runBlocking {
        val r = ReferenciaRepository(ApiFalsa({ cuerpo("""{"pages":[]}""") })).buscar("zzzz")
        assertEquals(ResultadoReferencia.SinResultados, r)
    }

    @Test
    fun repositorio_convierte_fallas_de_red_en_error() = runBlocking {
        val r = ReferenciaRepository(ApiFalsa({ throw java.io.IOException("sin conexión") })).buscar("carabineros")
        assertEquals(ResultadoReferencia.Error("sin conexión"), r)
    }
}
