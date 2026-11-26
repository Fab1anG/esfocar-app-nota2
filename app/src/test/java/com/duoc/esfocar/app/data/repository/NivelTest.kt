package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NivelTest {

    private val zona = ZoneId.of("UTC")
    private val hoy = LocalDate.of(2026, 10, 15)
    private var id = 1L

    private fun dia(d: LocalDate) = ResultadoEntity(
        id = id++, referenciaId = 1, tipo = TIPO_TRIVIA, esCorrecta = true,
        fecha = d.atTime(12, 0).atZone(zona).toInstant().toEpochMilli()
    )

    /** Estudio con [dias] días seguidos que terminan [terminaHaceDias] días antes de hoy. */
    private fun estudioConRacha(dias: Int, terminaHaceDias: Long = 0) =
        Constancia.calcular(
            (0 until dias).map { dia(hoy.minusDays(terminaHaceDias + it)) },
            emptyList(), hoy, zona
        )

    @Test
    fun umbralesDeCadaGrado() {
        assertEquals(Nivel.Carabinero, Nivel.paraRacha(0))
        assertEquals(Nivel.Carabinero, Nivel.paraRacha(2))
        assertEquals(Nivel.Cabo2, Nivel.paraRacha(3))
        assertEquals(Nivel.Cabo1, Nivel.paraRacha(7))
        assertEquals(Nivel.Sargento2, Nivel.paraRacha(14))
        assertEquals(Nivel.Sargento1, Nivel.paraRacha(21))
        assertEquals(Nivel.Suboficial, Nivel.paraRacha(30))
        assertEquals(Nivel.SuboficialMayor, Nivel.paraRacha(60))
        assertEquals(Nivel.SuboficialMayor, Nivel.paraRacha(400))
    }

    @Test
    fun escalaDeMenorAMayorGradoComoEnCarabineros() {
        assertEquals(
            listOf("Carabinero", "Cabo 2°", "Cabo 1°", "Sargento 2°", "Sargento 1°", "Suboficial", "Suboficial Mayor"),
            Nivel.entries.map { it.grado }
        )
        assertEquals(Nivel.entries.sortedBy { it.desdeDias }, Nivel.entries.toList())
    }

    @Test
    fun siguienteGradoYTope() {
        assertEquals(Nivel.Cabo2, Nivel.Carabinero.siguiente)
        assertNull(Nivel.SuboficialMayor.siguiente)
    }

    @Test
    fun sinHistorialEsCarabineroConTresDiasPorDelante() {
        val e = estudioConRacha(0)
        assertEquals(Nivel.Carabinero, e.nivel)
        assertEquals(3, e.diasParaSiguienteNivel)
        assertEquals(0f, e.progresoNivel, 0.0001f)
    }

    @Test
    fun alLlegarAlUmbralSubeDeGrado() {
        val e = estudioConRacha(7)
        assertEquals(Nivel.Cabo1, e.nivel)
        assertEquals(7, e.diasParaSiguienteNivel) // faltan 7 para llegar a 14
        assertEquals(0.5f, e.progresoNivel, 0.0001f)
    }

    @Test
    fun romperLaRachaConservaElGradoMasAlto() {
        // 7 días seguidos que terminaron hace 5 días: la racha actual es 0, la mejor es 7.
        val e = estudioConRacha(7, terminaHaceDias = 5)
        assertEquals(0, e.rachaActual)
        assertEquals(Nivel.Cabo1, e.nivel)
        assertEquals(0f, e.progresoNivel, 0.0001f)
    }

    @Test
    fun elGradoMasAltoNoTieneSiguienteYLaBarraVaLlena() {
        val e = estudioConRacha(60)
        assertEquals(Nivel.SuboficialMayor, e.nivel)
        assertNull(e.diasParaSiguienteNivel)
        assertEquals(1f, e.progresoNivel, 0.0001f)
    }

    @Test
    fun hayUnLogroPorGradoAscendido() {
        val e = estudioConRacha(21)
        fun logro(clave: String) = e.logros.first { it.clave == clave }.desbloqueado
        assertTrue(logro("racha_3") && logro("racha_7") && logro("racha_14") && logro("racha_21"))
        assertEquals(false, logro("racha_30"))
    }
}
