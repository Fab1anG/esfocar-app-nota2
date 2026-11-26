package com.duoc.esfocar.app.ui.screens.asistente

import com.duoc.esfocar.app.data.local.relation.Conocimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AsistenteEngineTest {

    private val ctx = ContextoAsistente(
        conocimiento = listOf(
            Conocimiento("Valores institucionales", "Disciplina, integridad y respeto por la dignidad.", 1, "Proyecto Educativo", "Formación Institucional"),
            Conocimiento("Función del carabinero", "Resguardar el orden público y la seguridad pública.", 1, "Proyecto Educativo", "Formación Institucional"),
            Conocimiento("Concepto", "El control de identidad es una diligencia regulada.", 3, "Control de Identidad", "Procedimientos Policiales")
        ),
        resumen = listOf(
            ResumenAsignatura("Formación Institucional", 0.5f, 4.959),
            ResumenAsignatura("Procedimientos Policiales", 0f, null)
        ),
        falladas = 2
    )

    @Test
    fun normalizar_quitaTildesSignosYMayusculas() {
        assertEquals("como voy", AsistenteEngine.normalizar("¿Cómo VOY?"))
    }

    @Test
    fun saludo_respondeConElSaludoInicial() {
        assertEquals(AsistenteEngine.saludoInicial().texto, AsistenteEngine.responder("Hola", ctx).texto)
    }

    @Test
    fun progreso_muestraNotasTruncadasSinAproximar() {
        val r = AsistenteEngine.responder("¿Cómo voy?", ctx)
        assertTrue(r.texto, r.texto.contains("4.95"))
        assertTrue(r.texto.contains("sin nota"))
        assertTrue(AccionAsistente.VerProgreso in r.acciones)
    }

    @Test
    fun contenido_encuentraElTemaYOfreceAbrirLaUnidad() {
        val r = AsistenteEngine.responder("¿Qué valores tiene la escuela?", ctx)
        assertTrue(r.texto, r.texto.contains("Valores institucionales"))
        assertTrue(r.acciones.any { it is AccionAsistente.AbrirUnidad && it.unidadId == 1 })
    }

    @Test
    fun contenido_calzaPorRaizSingularPlural() {
        val r = AsistenteEngine.responder("explícame el control de identidad", ctx)
        assertTrue(r.acciones.any { it is AccionAsistente.AbrirUnidad && it.unidadId == 3 })
    }

    @Test
    fun falladas_ofreceRepasarSoloSiHay() {
        assertTrue(AccionAsistente.RepasarFalladas in AsistenteEngine.responder("quiero repasar", ctx).acciones)
        val sinFalladas = AsistenteEngine.responder("quiero repasar", ctx.copy(falladas = 0))
        assertTrue(AccionAsistente.RepasarFalladas !in sinFalladas.acciones)
    }

    @Test
    fun pedirPregunta_ofreceElQuiz() {
        assertTrue(AccionAsistente.Preguntame in AsistenteEngine.responder("preguntame algo", ctx).acciones)
    }

    @Test
    fun offline_explicaQueFuncionaSinConexion() {
        assertTrue(AsistenteEngine.responder("¿funciona sin conexión?", ctx).texto.contains("sin conexión"))
    }

    @Test
    fun funcionDelCarabinero_seResponde() {
        val r = AsistenteEngine.responder("¿cuál es la función de un carabinero?", ctx)
        assertTrue(r.texto, r.texto.contains("Función del carabinero"))
        assertTrue(r.texto.contains("orden público"))
    }

    @Test
    fun desconocido_noInventaYSugiereAlternativas() {
        val r = AsistenteEngine.responder("zzzzqqqq", ctx)
        assertTrue(r.texto.contains("no está en mi material"))
        assertTrue(r.texto.contains("Función del carabinero"))
        assertTrue(AccionAsistente.Preguntame in r.acciones)
    }

    private val ctxAmpliado = ContextoAsistente(
        conocimiento = ctx.conocimiento + listOf(
            Conocimiento("Derechos del detenido", "Debe ser informado del motivo de su detención y de sus derechos.", 4, "Procedimiento de Detención", "Procedimientos Policiales"),
            Conocimiento("Qué es la probidad", "Conducta honesta que antepone el interés general al personal.", 6, "Integridad y Probidad", "Ética y Valores")
        ),
        resumen = emptyList(),
        falladas = 0
    )

    @Test
    fun contenidoNuevo_derechosDelDetenido() {
        val r = AsistenteEngine.responder("¿qué derechos tiene un detenido?", ctxAmpliado)
        assertTrue(r.texto, r.texto.contains("Derechos del detenido"))
        assertTrue(r.acciones.any { it is AccionAsistente.AbrirUnidad && it.unidadId == 4 })
    }

    @Test
    fun contenidoNuevo_probidad() {
        val r = AsistenteEngine.responder("explícame la probidad", ctxAmpliado)
        assertTrue(r.texto, r.texto.contains("interés general"))
    }

    @Test
    fun entradaVacia_muestraLaAyuda() {
        assertTrue(AsistenteEngine.responder("   ", ctx).texto.contains("Puedes pedirme"))
    }

    @Test
    fun despedida_respondeAmable() {
        assertTrue(AsistenteEngine.responder("gracias, chao", ctx).texto.contains("Para servirte"))
    }

    @Test
    fun progresoSinDatos_loDiceSinInventar() {
        assertTrue(AsistenteEngine.responder("¿cómo voy?", ctxAmpliado).texto.contains("Aún no tengo datos"))
    }

    @Test
    fun sinFalladas_felicitaYOfreceUnaPregunta() {
        val r = AsistenteEngine.responder("quiero repasar mis errores", ctxAmpliado)
        assertTrue(r.texto.contains("No tienes preguntas falladas"))
        assertTrue(AccionAsistente.RepasarFalladas !in r.acciones)
    }

    @Test
    fun toleraErroresDeTipeo() {
        val progreso = AsistenteEngine.responder("como voy con mi progrso", ctx)
        assertTrue(progreso.texto, progreso.texto.contains("4.95"))
        val valores = AsistenteEngine.responder("dime los valroes institucionales", ctx)
        assertTrue(valores.texto, valores.texto.contains("Disciplina"))
    }

    @Test
    fun entiendeSinonimos() {
        val r = AsistenteEngine.responder("quiero ver mi rendimiento", ctx)
        assertTrue(AccionAsistente.VerProgreso in r.acciones)
    }

    @Test
    fun siNoSePareceANadaNoAdivina() {
        val r = AsistenteEngine.responder("cuentame de astronomia avanzada", ctx)
        assertTrue(r.texto, r.texto.contains("no está en mi material"))
    }

    @Test
    fun distanciaDeEdicion() {
        assertEquals(0, AsistenteEngine.distancia("valores", "valores"))
        assertEquals(1, AsistenteEngine.distancia("progrso", "progreso"))
        assertEquals(2, AsistenteEngine.distancia("valroes", "valores"))
    }
}
