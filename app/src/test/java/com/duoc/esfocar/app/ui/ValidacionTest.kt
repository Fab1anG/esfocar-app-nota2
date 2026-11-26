package com.duoc.esfocar.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionTest {

    @Test
    fun nombre_vacio_es_valido_porque_es_opcional() {
        assertNull(Validacion.nombre(""))
        assertNull(Validacion.nombre("   "))
    }

    @Test
    fun nombre_acepta_tildes_enie_espacios_y_guion() {
        assertNull(Validacion.nombre("José Ñuñoa"))
        assertNull(Validacion.nombre("Ana-María"))
        assertNull(Validacion.nombre("  Pía  "))
    }

    @Test
    fun nombre_rechaza_numeros_simbolos_y_largos_incorrectos() {
        assertNotNull(Validacion.nombre("A"))
        assertNotNull(Validacion.nombre("Juan123"))
        assertNotNull(Validacion.nombre("<script>"))
        assertNotNull(Validacion.nombre("1Juan"))
        assertNotNull(Validacion.nombre("a".repeat(31)))
    }

    @Test
    fun busqueda_exige_entre_3_y_60_caracteres() {
        assertNotNull(Validacion.busqueda(""))
        assertNotNull(Validacion.busqueda(" ab "))
        assertNull(Validacion.busqueda("ley"))
        assertNotNull(Validacion.busqueda("a".repeat(61)))
    }

    @Test
    fun url_servidor_acepta_emulador_localhost_e_ips() {
        assertNull(Validacion.urlServidor("http://10.0.2.2:8081"))
        assertNull(Validacion.urlServidor("http://localhost:8081/"))
        assertNull(Validacion.urlServidor(" https://miservidor.cl "))
        assertNull(Validacion.urlServidor("http://192.168.1.50:8081"))
    }

    @Test
    fun url_servidor_rechaza_formatos_y_puertos_invalidos() {
        assertNotNull(Validacion.urlServidor(""))
        assertNotNull(Validacion.urlServidor("10.0.2.2:8081"))
        assertNotNull(Validacion.urlServidor("ftp://servidor"))
        assertNotNull(Validacion.urlServidor("http://"))
        assertNotNull(Validacion.urlServidor("http://servidor:99999"))
        assertNotNull(Validacion.urlServidor("http://servidor:0"))
        assertNotNull(Validacion.urlServidor("http://ser vidor"))
        assertNotNull(Validacion.urlServidor("http://servidor/ruta"))
    }

    @Test
    fun normalizarUrl_agrega_la_barra_final_una_sola_vez() {
        assertEquals("http://10.0.2.2:8081/", Validacion.normalizarUrl("http://10.0.2.2:8081"))
        assertEquals("http://10.0.2.2:8081/", Validacion.normalizarUrl(" http://10.0.2.2:8081/ "))
    }

    @Test
    fun nota_solo_limita_el_largo() {
        assertNull(Validacion.nota(""))
        assertNull(Validacion.nota("a".repeat(500)))
        assertNotNull(Validacion.nota("a".repeat(501)))
    }

    @Test
    fun reporte_otro_exige_comentario() {
        assertNotNull(Validacion.comentarioReporte("Otro", ""))
        assertNotNull(Validacion.comentarioReporte("Otro", "   "))
        assertNull(Validacion.comentarioReporte("Otro", "La explicación no corresponde"))
    }

    @Test
    fun reporte_con_motivo_fijo_acepta_comentario_vacio_pero_no_uno_muy_corto() {
        assertNull(Validacion.comentarioReporte("Falta la explicación", ""))
        assertNotNull(Validacion.comentarioReporte("Falta la explicación", "no"))
        assertNull(Validacion.comentarioReporte("Falta la explicación", "no hay"))
    }
}
