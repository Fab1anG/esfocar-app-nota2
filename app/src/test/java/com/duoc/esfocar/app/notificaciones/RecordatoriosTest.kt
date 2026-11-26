package com.duoc.esfocar.app.notificaciones

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class RecordatoriosTest {

    @Test
    fun siLaHoraAunNoPasaSeAgendaParaHoy() {
        val ahora = LocalDateTime.of(2026, 10, 15, 17, 51)
        assertEquals(LocalDateTime.of(2026, 10, 15, 19, 0), Recordatorios.proximaEjecucion(ahora, 19, 0))
    }

    @Test
    fun siLaHoraYaPasoSeAgendaParaManana() {
        val ahora = LocalDateTime.of(2026, 10, 15, 20, 0)
        assertEquals(LocalDateTime.of(2026, 10, 16, 19, 0), Recordatorios.proximaEjecucion(ahora, 19, 0))
    }

    @Test
    fun alMinutoExactoSeAgendaParaManana() {
        val ahora = LocalDateTime.of(2026, 10, 15, 19, 0)
        assertEquals(LocalDateTime.of(2026, 10, 16, 19, 0), Recordatorios.proximaEjecucion(ahora, 19, 0))
    }

    @Test
    fun cruzaElFinDeMes() {
        val ahora = LocalDateTime.of(2026, 10, 31, 23, 30)
        assertEquals(LocalDateTime.of(2026, 11, 1, 8, 15), Recordatorios.proximaEjecucion(ahora, 8, 15))
    }
}
