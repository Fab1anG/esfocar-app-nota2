package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.remote.WikipediaApi
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

/** Artículo de apoyo para estudiar un tema. */
data class Referencia(val titulo: String, val extracto: String, val url: String)

sealed interface ResultadoReferencia {
    data class Encontrada(val referencia: Referencia) : ResultadoReferencia
    data object SinResultados : ResultadoReferencia

    /** Sin conexión o servicio no disponible. */
    data class Error(val motivo: String) : ResultadoReferencia
}

/** Interpreta las respuestas JSON de Wikipedia; separado del repositorio para poder probarlo. */
object WikipediaParser {

    /** Clave del primer artículo encontrado, o null si no hay resultados. */
    fun clavePrimerResultado(json: String): String? {
        // El JSON es {"pages":[{"key":"...","title":"..."}, ...]}; `opt*` devuelve null en vez de fallar si falta algo.
        val paginas = JSONObject(json).optJSONArray("pages") ?: return null
        if (paginas.length() == 0) return null
        return paginas.getJSONObject(0).optString("key").takeIf { it.isNotBlank() }
    }

    /** Resumen del artículo, o null si es una página de desambiguación o no tiene texto. */
    fun resumen(json: String): Referencia? {
        val o = JSONObject(json)
        if (o.optString("type") == "disambiguation") return null
        val extracto = o.optString("extract").trim()
        if (extracto.isEmpty()) return null
        val url = o.optJSONObject("content_urls")?.optJSONObject("desktop")?.optString("page").orEmpty()
        return Referencia(titulo = o.optString("title"), extracto = extracto, url = url)
    }
}

/** Consulta a la API externa de Wikipedia. Toda falla se informa como [ResultadoReferencia.Error]. */
class ReferenciaRepository(private val api: WikipediaApi) {

    suspend fun buscar(consulta: String): ResultadoReferencia = try {
        // 1) Buscar el tema: Wikipedia devuelve una lista de artículos; se toma la clave del primero.
        val clave = WikipediaParser.clavePrimerResultado(api.buscar(consulta.trim()).string())
        // 2) Si hubo resultado, pedir el resumen de ese artículo y convertirlo en un objeto Referencia.
        val referencia = clave?.let { WikipediaParser.resumen(api.resumen(it).string()) }
        // 3) Sin artículo (o desambiguación) -> SinResultados; con artículo -> Encontrada.
        if (referencia == null) ResultadoReferencia.SinResultados else ResultadoReferencia.Encontrada(referencia)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ResultadoReferencia.Error(e.message ?: e.javaClass.simpleName)
    }
}
