package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.remote.WikipediaApi
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Repositorio de Wikipedia con una API falsa: prueba el modo sin conexión (caché) sin usar la red. */
class ReferenciaRepositoryTest {

    private val busquedaOk = """{"pages":[{"key":"Carabineros_de_Chile","title":"Carabineros de Chile"}]}"""
    private val resumenOk = """{"title":"Carabineros de Chile","extract":"Policía uniformada.",
        "content_urls":{"desktop":{"page":"https://es.wikipedia.org/wiki/Carabineros_de_Chile"}}}"""

    private class ApiFalsa(
        private val busqueda: String? = null,
        private val resumen: String? = null
    ) : WikipediaApi {
        var llamadas = 0
        override suspend fun buscar(consulta: String, limite: Int): ResponseBody {
            llamadas++
            return ResponseBody.create(null, busqueda ?: throw IOException("sin conexión"))
        }

        override suspend fun resumen(titulo: String): ResponseBody =
            ResponseBody.create(null, resumen ?: throw IOException("sin conexión"))
    }

    private class CacheEnMemoria : CacheReferencias {
        val datos = mutableMapOf<String, Referencia>()
        override fun obtener(consulta: String) = datos[consulta.trim().lowercase()]
        override fun guardar(consulta: String, referencia: Referencia) {
            datos[consulta.trim().lowercase()] = referencia
        }
    }

    @Test
    fun consulta_exitosa_devuelve_la_referencia_y_la_guarda() = runTest {
        val cache = CacheEnMemoria()
        val r = ReferenciaRepository(ApiFalsa(busquedaOk, resumenOk), cache).buscar("Carabineros")

        assertTrue(r is ResultadoReferencia.Encontrada)
        assertEquals("Carabineros de Chile", (r as ResultadoReferencia.Encontrada).referencia.titulo)
        assertEquals("Policía uniformada.", cache.obtener("carabineros")?.extracto)
    }

    @Test
    fun sin_conexion_y_tema_ya_consultado_responde_desde_la_cache() = runTest {
        val cache = CacheEnMemoria()
        ReferenciaRepository(ApiFalsa(busquedaOk, resumenOk), cache).buscar("Carabineros")

        // Misma consulta (con otras mayúsculas y espacios) pero ahora la API falla.
        val r = ReferenciaRepository(ApiFalsa(), cache).buscar("  CARABINEROS ")

        assertTrue(r is ResultadoReferencia.Encontrada)
        assertEquals("Carabineros de Chile", (r as ResultadoReferencia.Encontrada).referencia.titulo)
    }

    @Test
    fun sin_conexion_y_tema_nuevo_informa_error() = runTest {
        val r = ReferenciaRepository(ApiFalsa(), CacheEnMemoria()).buscar("Tema nunca visto")

        assertTrue(r is ResultadoReferencia.Error)
        assertEquals("sin conexión", (r as ResultadoReferencia.Error).motivo)
    }

    @Test
    fun sin_cache_configurada_un_fallo_sigue_siendo_error() = runTest {
        assertTrue(ReferenciaRepository(ApiFalsa()).buscar("Carabineros") is ResultadoReferencia.Error)
    }

    @Test
    fun busqueda_sin_articulos_es_sin_resultados_y_no_guarda_nada() = runTest {
        val cache = CacheEnMemoria()
        val r = ReferenciaRepository(ApiFalsa("""{"pages":[]}""", resumenOk), cache).buscar("xyzxyz")

        assertEquals(ResultadoReferencia.SinResultados, r)
        assertNull(cache.obtener("xyzxyz"))
    }
}
