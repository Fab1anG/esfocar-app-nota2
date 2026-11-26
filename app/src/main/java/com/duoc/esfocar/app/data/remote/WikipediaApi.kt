package com.duoc.esfocar.app.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API REST pública de Wikipedia en español (externa, sin clave). Se usa solo para la
 * función opcional "Saber más" de cada unidad; nunca se envían datos del alumno,
 * únicamente el texto de búsqueda que él escribe.
 */
interface WikipediaApi {

    /** Busca artículos por título: `{"pages":[{"key","title","description",...}]}`. */
    @GET("w/rest.php/v1/search/title")
    suspend fun buscar(
        @Query("q") consulta: String,
        @Query("limit") limite: Int = 1
    ): ResponseBody

    /** Resumen de un artículo: `{"title","extract","type","content_urls":{"desktop":{"page"}}}`. */
    @GET("api/rest_v1/page/summary/{titulo}")
    suspend fun resumen(@Path("titulo") titulo: String): ResponseBody
}
