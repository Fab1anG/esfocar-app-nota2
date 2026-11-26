package com.duoc.esfocar.app.ui.screens.asistente

import com.duoc.esfocar.app.data.local.relation.Conocimiento
import com.duoc.esfocar.app.data.repository.PREGUNTAS_POR_SESION
import com.duoc.esfocar.app.data.repository.formatearNota
import com.duoc.esfocar.app.ui.components.MascotMood
import java.text.Normalizer

/** Resumen del avance de una asignatura, para que el asistente lo cuente. */
data class ResumenAsignatura(val nombre: String, val progreso: Float, val nota: Double?)

/** Lo que el asistente sabe en este momento (todo viene de Room, nada de la red). */
data class ContextoAsistente(
    val conocimiento: List<Conocimiento>,
    val resumen: List<ResumenAsignatura>,
    val falladas: Int
)

/** Atajos que el asistente ofrece junto a su respuesta. */
sealed interface AccionAsistente {
    val etiqueta: String

    data class AbrirUnidad(val unidadId: Int, val nombreUnidad: String) : AccionAsistente {
        override val etiqueta get() = "Abrir «$nombreUnidad»"
    }

    data object Preguntame : AccionAsistente {
        override val etiqueta get() = "Pregúntame algo"
    }

    data object VerProgreso : AccionAsistente {
        override val etiqueta get() = "Ver mi progreso"
    }

    data object RepasarFalladas : AccionAsistente {
        override val etiqueta get() = "Repasar falladas"
    }
}

data class RespuestaAsistente(
    val texto: String,
    val mood: MascotMood,
    val acciones: List<AccionAsistente> = emptyList()
)

/**
 * Asistente conversacional "parametrizado": reconoce la intención por palabras clave y
 * responde con el contenido y el progreso reales de la app. Funciona 100 % sin conexión y
 * sin IA externa (alternativa "todo parametrizado sin IA" del caso para este MVP).
 */
object AsistenteEngine {

    val SUGERENCIAS = listOf("¿Cómo voy?", "Pregúntame algo", "¿Qué valores tiene la escuela?", "Ayuda")

    fun saludoInicial() = RespuestaAsistente(
        texto = "¡A sus órdenes! Soy Esfocarito, tu asistente de repaso. " +
            "Puedo explicarte el contenido, tomarte preguntas y contarte cómo vas. " +
            "Funciono sin conexión.",
        mood = MascotMood.Saludo,
        acciones = listOf(AccionAsistente.Preguntame, AccionAsistente.VerProgreso)
    )

    fun responder(entrada: String, ctx: ContextoAsistente): RespuestaAsistente {
        // 1) Normalizar (minúsculas, sin tildes) y corregir errores de tipeo. 2) Si queda vacío, mostrar la ayuda.
        // 3) El `when` revisa las intenciones en orden y responde la primera que coincida.
        val n = corregir(normalizar(entrada), ctx)
        if (n.isBlank()) return ayuda()

        return when {
            tiene(n, "gracias", "chao", "adios", "hasta luego") -> RespuestaAsistente(
                "¡Para servirte! Sigue repasando, cada práctica cuenta.", MascotMood.Saludo
            )

            n.split(" ").size <= 4 && tiene(n, "hola", "buenas", "buen dia", "buenos dias", "saludos", "hey") ->
                saludoInicial()

            tiene(n, "ayuda", "que puedes", "que sabes", "como funciona", "para que sirves", "que haces") -> ayuda()

            tiene(n, "preguntame", "hazme una pregunta", "trivia", "ponme a prueba", "evaluame", "quiz", "tomame") ->
                RespuestaAsistente(
                    "¡Vamos! Te hago una pregunta de práctica. Responde y te doy retroalimentación al tiro.",
                    MascotMood.Neutral,
                    listOf(AccionAsistente.Preguntame)
                )

            tiene(n, "progreso", "avance", "como voy", "cuanto llevo", "mi nota", "mis notas", "mi puntaje") ->
                progreso(ctx)

            tiene(n, "fallad", "repasar", "equivoq", "errores") -> falladas(ctx)

            tiene(n, "sin conexion", "offline", "internet", "wifi", "sincroniz", "senal", "cobertura") ->
                RespuestaAsistente(
                    "Todo el estudio y la autoevaluación funcionan sin conexión: el contenido está guardado en tu " +
                        "dispositivo. Solo sincronizar contenido nuevo (en Inicio) necesita conexión, y es opcional.",
                    MascotMood.Saludo
                )

            tiene(n, "examen", "30 preguntas", "formato de la prueba", "simulacro") -> RespuestaAsistente(
                "El examen real es de $PREGUNTAS_POR_SESION preguntas de selección múltiple. La práctica aleatoria " +
                    "arma sesiones de hasta $PREGUNTAS_POR_SESION preguntas para que te acostumbres.",
                MascotMood.Pensando,
                listOf(AccionAsistente.Preguntame)
            )

            tiene(n, "decimal", "aproxim", "redonde", "puntaje exacto") -> RespuestaAsistente(
                "Las notas se muestran con 2 decimales exactos, sin aproximar: por ejemplo, 4.95 no se transforma en 4.96.",
                MascotMood.Pensando
            )

            tiene(n, "caso", "situacion simulada", "analizar") -> RespuestaAsistente(
                "Los casos son situaciones simuladas: lees la situación, eliges la actuación más adecuada y recibes " +
                    "retroalimentación inmediata. Los encuentras dentro de cada unidad, en «Analizar caso».",
                MascotMood.Pensando,
                listOf(AccionAsistente.Preguntame)
            )

            // Si no es ninguna intención conocida: buscar el tema en el material de Room; si tampoco está,
            // decir que no lo sabe (nunca inventa una respuesta).
            else -> buscarContenido(n, ctx) ?: noEntendi(ctx)
        }
    }

    // ---- intenciones ----

    private fun ayuda() = RespuestaAsistente(
        "Puedes pedirme:\n" +
            "• «Pregúntame algo»: te tomo una pregunta de práctica.\n" +
            "• «¿Cómo voy?»: te cuento tu progreso y tus notas.\n" +
            "• Preguntar por el contenido: misión, valores, control de identidad, probidad…\n" +
            "• «Repasar falladas»: vuelves a las preguntas que fallaste.",
        MascotMood.Saludo,
        listOf(AccionAsistente.Preguntame, AccionAsistente.VerProgreso)
    )

    private fun progreso(ctx: ContextoAsistente): RespuestaAsistente {
        if (ctx.resumen.isEmpty()) {
            return RespuestaAsistente("Aún no tengo datos de tu avance.", MascotMood.Pensando)
        }
        val lineas = ctx.resumen.joinToString("\n") { r ->
            val nota = r.nota?.let { formatearNota(it) } ?: "sin nota"
            "• ${r.nombre}: ${(r.progreso * 100).toInt()}% · $nota"
        }
        val general = (ctx.resumen.map { it.progreso }.average() * 100).toInt()
        val sinEmpezar = ctx.resumen.all { it.progreso == 0f }
        val cierre = if (sinEmpezar) "¡Aún no empiezas! Una trivia corta es un buen comienzo." else "¡Sigue así!"
        return RespuestaAsistente(
            "Tu avance general es de $general%.\n$lineas\n$cierre",
            if (sinEmpezar) MascotMood.Animo else MascotMood.Acierto,
            listOf(AccionAsistente.VerProgreso, AccionAsistente.Preguntame)
        )
    }

    private fun falladas(ctx: ContextoAsistente): RespuestaAsistente =
        if (ctx.falladas == 0) {
            RespuestaAsistente(
                "¡No tienes preguntas falladas pendientes! Si quieres, te tomo una nueva.",
                MascotMood.Acierto,
                listOf(AccionAsistente.Preguntame)
            )
        } else {
            RespuestaAsistente(
                "Tienes ${ctx.falladas} pregunta(s) fallada(s). Repasarlas es la forma más rápida de mejorar.",
                MascotMood.Animo,
                listOf(AccionAsistente.RepasarFalladas, AccionAsistente.Preguntame)
            )
        }

    /** No inventa: reconoce que el tema no está en su material y muestra de qué sí puede hablar. */
    private fun noEntendi(ctx: ContextoAsistente): RespuestaAsistente {
        val temas = ctx.conocimiento.map { it.titulo }.distinct().take(5)
        val ejemplos = if (temas.isEmpty()) "" else "\nPuedo hablarte de: " + temas.joinToString(", ") { "«$it»" } + "."
        return RespuestaAsistente(
            "Eso todavía no está en mi material, y prefiero no inventarte una respuesta.$ejemplos\n" +
                "También puedo contarte tu progreso o hacerte una pregunta.",
            MascotMood.Sorprendido,
            listOf(AccionAsistente.Preguntame, AccionAsistente.VerProgreso)
        )
    }

    /** Busca en el material de estudio el contenido que mejor calza con la consulta. */
    private fun buscarContenido(n: String, ctx: ContextoAsistente): RespuestaAsistente? {
        val palabras = n.split(" ").filter { it.length >= 4 && it !in STOPWORDS }
        if (palabras.isEmpty()) return null

        val mejor = ctx.conocimiento
            .map { c ->
                val titulo = normalizar(c.titulo)
                val texto = normalizar(c.texto)
                val unidad = normalizar(c.unidad)
                val puntaje = palabras.sumOf { p ->
                    (if (titulo.contains(raiz(p))) 3 else 0) +
                        (if (unidad.contains(raiz(p))) 2 else 0) +
                        (if (texto.contains(raiz(p))) 1 else 0)
                }
                c to puntaje
            }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }
            ?.first ?: return null

        return RespuestaAsistente(
            "Sobre «${mejor.titulo}» (${mejor.asignatura} · ${mejor.unidad}):\n${mejor.texto}",
            MascotMood.Pensando,
            listOf(AccionAsistente.AbrirUnidad(mejor.unidadId, mejor.unidad), AccionAsistente.Preguntame)
        )
    }

    // ---- utilidades ----

    /** Minúsculas, sin tildes ni signos: "¿Cómo VOY?" -> "como voy". */
    fun normalizar(texto: String): String =
        Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9ñ ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    /**
     * Tolerancia a errores de tipeo y sinónimos, sin IA externa: cada palabra desconocida se cambia
     * por la del vocabulario más cercana (distancia de edición 1, o 2 si es larga). Lo que no se
     * parece a nada se deja igual, así el asistente nunca "adivina" un tema que no tiene.
     */
    fun corregir(n: String, ctx: ContextoAsistente): String {
        val vocabulario = VOCABULARIO_INTENCIONES +
            ctx.conocimiento.flatMap { normalizar(it.titulo + " " + it.unidad).split(" ") }
                .filter { it.length >= 5 && it !in STOPWORDS }
        return n.split(" ").joinToString(" ") { palabra ->
            SINONIMOS[palabra]
                ?: if (palabra.length < 6 || palabra in vocabulario || palabra in STOPWORDS) palabra
                else {
                    val maximo = if (palabra.length >= 8) 2 else 1
                    vocabulario.map { it to distancia(palabra, it) }
                        .filter { it.second <= maximo }
                        .minByOrNull { it.second }?.first ?: palabra
                }
        }
    }

    /** Distancia de Levenshtein entre dos palabras. */
    fun distancia(a: String, b: String): Int {
        if (a == b) return 0
        var anterior = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val actual = IntArray(b.length + 1)
            actual[0] = i
            for (j in 1..b.length) {
                val costo = if (a[i - 1] == b[j - 1]) 0 else 1
                actual[j] = minOf(actual[j - 1] + 1, anterior[j] + 1, anterior[j - 1] + costo)
            }
            anterior = actual
        }
        return anterior[b.length]
    }

    private val VOCABULARIO_INTENCIONES = listOf(
        "gracias", "adios", "buenas", "saludos", "ayuda", "puedes", "sabes", "funciona", "sirves",
        "preguntame", "pregunta", "trivia", "evaluame", "tomame", "progreso", "avance", "nota", "notas",
        "fallada", "falladas", "repasar", "equivoque", "errores", "offline", "internet", "sincronizar",
        "senal", "cobertura", "examen", "preguntas", "formato", "simulacro", "decimal", "decimales",
        "aproximar", "redondear", "puntaje", "situacion", "analizar", "mision", "valores", "probidad",
        "identidad", "control", "carabinero", "funcion", "principios"
    ).toSet()

    private val SINONIMOS = mapOf(
        "rendimiento" to "progreso", "desempeno" to "progreso", "calificacion" to "nota",
        "calificaciones" to "notas", "ejercicio" to "trivia", "ejercicios" to "trivia",
        "mistakes" to "errores", "fallos" to "errores", "fallas" to "errores"
    )

    private fun tiene(n: String, vararg claves: String) = claves.any { n.contains(it) }

    /** Raíz tosca para que "valores" calce con "valor" y "misiones" con "mision". */
    private fun raiz(palabra: String): String = when {
        palabra.length > 6 && palabra.endsWith("es") -> palabra.dropLast(2)
        palabra.length > 5 && palabra.endsWith("s") -> palabra.dropLast(1)
        else -> palabra
    }

    private val STOPWORDS = setOf(
        "que", "como", "cual", "cuales", "para", "pero", "porque", "sobre", "dime", "explica",
        "explicame", "quiero", "saber", "puedes", "tengo", "hablame", "cuentame", "acerca", "esto",
        "esta", "este", "donde", "cuando", "quien", "unos", "unas", "entre", "desde", "hasta",
        "tiene", "tienen", "hacer", "favor", "algo", "mas", "muy", "tambien", "son", "los", "las"
    )
}
