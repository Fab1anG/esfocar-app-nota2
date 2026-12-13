package com.duoc.esfocar.app.data.repository

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/** Los mensajes de error de sincronización deben decirle al alumno qué pasó, no mostrar una excepción cruda. */
class MotivoRedTest {

    @Test
    fun sin_internet() {
        assertTrue(MotivoRed.describir(UnknownHostException("10.0.2.2")).contains("conexión a internet"))
    }

    @Test
    fun servidor_lento() {
        assertTrue(MotivoRed.describir(SocketTimeoutException()).contains("tardó demasiado"))
    }

    @Test
    fun servidor_apagado_o_direccion_incorrecta() {
        assertTrue(MotivoRed.describir(ConnectException("refused")).contains("No se pudo conectar"))
    }

    @Test
    fun http_sin_cifrar_bloqueado_por_android() {
        val e = IOException("CLEARTEXT communication to 192.168.1.5 not permitted by network security policy")
        assertTrue(MotivoRed.describir(e).contains("https://"))
    }

    @Test
    fun error_http_del_servidor_incluye_el_codigo() {
        val respuesta = Response.error<Any>(503, ResponseBody.create(null, ""))
        assertEquals("El servidor respondió con error 503.", MotivoRed.describir(HttpException(respuesta)))
    }

    @Test
    fun otros_errores_conservan_su_mensaje() {
        assertEquals("JSON roto", MotivoRed.describir(IllegalStateException("JSON roto")))
    }
}
