package com.duoc.esfocar.app.widget

import com.duoc.esfocar.app.data.repository.Estudio
import org.junit.Assert.assertEquals
import org.junit.Test

class TextosWidgetTest {

    private fun estudio(
        racha: Int = 0,
        mejor: Int = racha,
        hoy: Int = 0,
        meta: Int = 10,
        enRiesgo: Boolean = false
    ) = Estudio(racha, mejor, hoy, meta, enRiesgo, emptyList())

    @Test
    fun sinRacha_invita_a_empezar() {
        val t = TextosWidget.de(estudio(), paraRepasar = 0)
        assertEquals("Empieza tu racha hoy", t.racha)
        assertEquals("Grado: Carabinero", t.grado)
        assertEquals("Hoy: 0 de 10 ejercicios", t.meta)
        assertEquals("Sin repasos pendientes", t.repaso)
    }

    @Test
    fun singular_y_plural_de_dias_y_repasos() {
        assertEquals("1 día de racha", TextosWidget.de(estudio(racha = 1), 1).racha)
        assertEquals("1 pregunta para repasar", TextosWidget.de(estudio(racha = 1), 1).repaso)
        assertEquals("5 días de racha", TextosWidget.de(estudio(racha = 5), 4).racha)
        assertEquals("4 preguntas para repasar", TextosWidget.de(estudio(racha = 5), 4).repaso)
    }

    @Test
    fun metaCumplida_y_rachaEnRiesgo() {
        assertEquals("Meta cumplida hoy", TextosWidget.de(estudio(racha = 3, hoy = 10), 0).meta)
        val riesgo = TextosWidget.de(estudio(racha = 3, enRiesgo = true), paraRepasar = 6)
        assertEquals("Tu racha está en riesgo: estudia hoy", riesgo.repaso)
    }

    @Test
    fun grado_sigue_la_mejor_racha() {
        assertEquals("Grado: Cabo 2°", TextosWidget.de(estudio(racha = 0, mejor = 3), 0).grado)
    }
}
