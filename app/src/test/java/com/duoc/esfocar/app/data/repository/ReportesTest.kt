package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.ReporteEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportesTest {

    @Test
    fun sinReportes_dice_sinReportes() {
        assertEquals("Sin reportes.", Reportes.aTexto(emptyList()))
    }

    @Test
    fun textoIncluyePreguntaMotivoYComentario() {
        val texto = Reportes.aTexto(
            listOf(
                ReporteEntity(1, 7, "¿Cuál es el valor?", "El enunciado es confuso", "Se entiende doble", 1_700_000_000_000),
                ReporteEntity(2, 9, "Otra pregunta", "Falta la explicación", "", 1_700_000_100_000)
            )
        )
        assertTrue(texto.contains("Pregunta #7: ¿Cuál es el valor?"))
        assertTrue(texto.contains("Motivo: El enunciado es confuso"))
        assertTrue(texto.contains("Comentario: Se entiende doble"))
        assertTrue(texto.contains("Pregunta #9: Otra pregunta"))
    }

    @Test
    fun sinComentarioNoSeImprimeLaLinea() {
        val texto = Reportes.aTexto(listOf(ReporteEntity(1, 3, "P", "Otro", "  ", 0)))
        assertFalse(texto.contains("Comentario"))
    }

    @Test
    fun hayMotivosParaElegir() {
        assertTrue(MOTIVOS_REPORTE.size >= 3)
        assertTrue(MOTIVOS_REPORTE.all { it.isNotBlank() })
    }
}
