package com.duoc.esfocar.app.data.repository

import android.content.SharedPreferences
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

/** Almacén de las referencias ya consultadas, para poder mostrarlas sin conexión. */
interface CacheReferencias {
    fun obtener(consulta: String): Referencia?
    fun guardar(consulta: String, referencia: Referencia)
}

/** Caché en SharedPreferences: una entrada JSON por consulta, con tope para no crecer sin límite. */
class CacheReferenciasPrefs(private val prefs: SharedPreferences) : CacheReferencias {
    override fun obtener(consulta: String): Referencia? =
        prefs.getString(consulta.trim().lowercase(), null)?.let {
            runCatching {
                val o = JSONObject(it)
                Referencia(o.getString("titulo"), o.getString("extracto"), o.optString("url"))
            }.getOrNull()
        }

    override fun guardar(consulta: String, referencia: Referencia) {
        val json = JSONObject()
            .put("titulo", referencia.titulo).put("extracto", referencia.extracto).put("url", referencia.url)
        val editor = prefs.edit()
        if (prefs.all.size >= MAXIMO) editor.clear()
        editor.putString(consulta.trim().lowercase(), json.toString()).apply()
    }

    private companion object {
        const val MAXIMO = 50
    }
}

/**
 * Consulta a la API externa de Wikipedia. Toda falla se informa como [ResultadoReferencia.Error],
 * salvo que ese tema ya se haya consultado antes: entonces se responde desde la [cache] (sin conexión).
 */
class ReferenciaRepository(
    private val api: WikipediaApi,
    private val cache: CacheReferencias? = null
) {

    suspend fun buscar(consulta: String): ResultadoReferencia = try {
        // 1) Buscar el tema: Wikipedia devuelve una lista de artículos; se toma la clave del primero.
        val clave = WikipediaParser.clavePrimerResultado(api.buscar(consulta.trim()).string())
        // 2) Si hubo resultado, pedir el resumen de ese artículo y convertirlo en un objeto Referencia.
        val referencia = clave?.let { WikipediaParser.resumen(api.resumen(it).string()) }
        // 3) Sin artículo (o desambiguación) -> SinResultados; con artículo -> Encontrada (y se guarda).
        if (referencia == null) {
            ResultadoReferencia.SinResultados
        } else {
            cache?.guardar(consulta, referencia)
            ResultadoReferencia.Encontrada(referencia)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // Sin conexión: si el tema ya se vio antes, se muestra la copia guardada.
        cache?.obtener(consulta)?.let { ResultadoReferencia.Encontrada(it) }
            ?: ResultadoReferencia.Error(e.message ?: e.javaClass.simpleName)
    }
}
