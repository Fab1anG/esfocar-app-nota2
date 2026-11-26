package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.AnotacionEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.entity.SimulacroEntity
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Todo lo que el alumno ha generado en su dispositivo: respuestas, simulacros, favoritos y notas. */
data class DatosRespaldo(
    val resultados: List<ResultadoEntity>,
    val simulacros: List<SimulacroEntity>,
    val anotaciones: List<AnotacionEntity>
)

class RespaldoInvalidoException(mensaje: String) : Exception(mensaje)

/**
 * Copia de seguridad en JSON para cambiar de teléfono sin servidor ni cuenta. El archivo
 * lo guarda y comparte el alumno; la app nunca lo envía a ningún lado.
 */
object Respaldo {

    const val APP = "esfocar"
    const val VERSION = 1

    fun aJson(datos: DatosRespaldo, creado: Long = System.currentTimeMillis()): String =
        JSONObject().apply {
            put("app", APP)
            put("version", VERSION)
            put("creado", creado)
            put("resultados", JSONArray().apply {
                datos.resultados.forEach { r ->
                    put(
                        JSONObject()
                            .put("referenciaId", r.referenciaId).put("tipo", r.tipo)
                            .put("esCorrecta", r.esCorrecta).put("fecha", r.fecha)
                    )
                }
            })
            put("simulacros", JSONArray().apply {
                datos.simulacros.forEach { s ->
                    put(
                        JSONObject()
                            .put("fecha", s.fecha).put("correctas", s.correctas)
                            .put("total", s.total).put("segundos", s.segundos)
                    )
                }
            })
            put("anotaciones", JSONArray().apply {
                datos.anotaciones.forEach { a ->
                    put(
                        JSONObject()
                            .put("contenidoId", a.contenidoId).put("favorito", a.favorito)
                            .put("nota", a.nota).put("fecha", a.fecha)
                    )
                }
            })
        }.toString(2)

    /** Valida y lee un respaldo; ante cualquier problema lanza [RespaldoInvalidoException]. */
    fun desdeJson(texto: String): DatosRespaldo {
        try {
            val raiz = JSONObject(texto)
            if (raiz.optString("app") != APP) throw RespaldoInvalidoException("Este archivo no es un respaldo de ESFOCAR.")
            if (raiz.optInt("version", -1) !in 1..VERSION) {
                throw RespaldoInvalidoException("El respaldo es de una versión que esta app no entiende.")
            }
            val resultados = raiz.getJSONArray("resultados").objetos().map {
                val tipo = it.getString("tipo")
                if (tipo != TIPO_TRIVIA && tipo != TIPO_CASO) throw RespaldoInvalidoException("Respaldo con datos inválidos.")
                ResultadoEntity(
                    referenciaId = it.getInt("referenciaId"), tipo = tipo,
                    esCorrecta = it.getBoolean("esCorrecta"), fecha = it.getLong("fecha")
                )
            }
            val simulacros = raiz.getJSONArray("simulacros").objetos().map {
                val total = it.getInt("total")
                val correctas = it.getInt("correctas")
                if (total <= 0 || correctas !in 0..total) throw RespaldoInvalidoException("Respaldo con datos inválidos.")
                SimulacroEntity(
                    fecha = it.getLong("fecha"), correctas = correctas,
                    total = total, segundos = it.getInt("segundos")
                )
            }
            val anotaciones = raiz.getJSONArray("anotaciones").objetos().map {
                AnotacionEntity(
                    contenidoId = it.getInt("contenidoId"), favorito = it.getBoolean("favorito"),
                    nota = it.getString("nota").take(500), fecha = it.getLong("fecha")
                )
            }
            return DatosRespaldo(resultados, simulacros, anotaciones)
        } catch (e: JSONException) {
            throw RespaldoInvalidoException("No se pudo leer el archivo de respaldo.")
        }
    }

    private fun JSONArray.objetos(): List<JSONObject> = List(length()) { getJSONObject(it) }
}
