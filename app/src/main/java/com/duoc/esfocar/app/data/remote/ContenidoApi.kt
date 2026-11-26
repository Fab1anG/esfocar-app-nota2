package com.duoc.esfocar.app.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET

/**
 * API de contenido del backend Spring Boot (solo lectura).
 * Devuelve el cuerpo crudo: el mismo parser JSON de la carga inicial lo importa a Room.
 */
interface ContenidoApi {

    @GET("api/v1/version")
    suspend fun version(): ResponseBody

    @GET("api/v1/contenido")
    suspend fun contenido(): ResponseBody
}
