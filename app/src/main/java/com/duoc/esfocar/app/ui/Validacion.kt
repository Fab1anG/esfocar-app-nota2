package com.duoc.esfocar.app.ui

/**
 * Reglas de validación de los formularios. Cada función devuelve el mensaje de error
 * para mostrar bajo el campo, o null si el valor es válido. Son puras para poder probarlas.
 */
object Validacion {
    const val NOMBRE_MIN = 2
    const val NOMBRE_MAX = 30
    const val NOTA_MAX = 500
    const val COMENTARIO_MIN = 5
    const val COMENTARIO_MAX = 300

    /** Solo letras (con tildes y ñ), espacios, guion y apóstrofo. */
    private val NOMBRE_VALIDO = Regex("^[\\p{L}][\\p{L} '\\-]*$")

    /** http(s)://host[:puerto][/] — host con letras, números, puntos o guiones (incluye IPs). */
    private val URL_SERVIDOR = Regex("^https?://[A-Za-z0-9]([A-Za-z0-9.-]*[A-Za-z0-9])?(:(\\d{1,5}))?/?$")

    /** URL del servidor de contenido: obligatoria, con esquema http/https y puerto válido (1–65535). */
    fun urlServidor(texto: String): String? {
        val limpio = texto.trim()
        val coincidencia = URL_SERVIDOR.matchEntire(limpio)
        return when {
            limpio.isEmpty() -> "Escribe la dirección del servidor."
            coincidencia == null -> "Usa el formato http://direccion:puerto (ej. http://10.0.2.2:8081)."
            coincidencia.groupValues[3].isNotEmpty() && coincidencia.groupValues[3].toInt() !in 1..65535 ->
                "El puerto debe estar entre 1 y 65535."
            else -> null
        }
    }

    /** Retrofit exige que la URL base termine en "/": se agrega si falta. */
    fun normalizarUrl(texto: String): String = texto.trim().let { if (it.endsWith("/")) it else "$it/" }

    const val BUSQUEDA_MIN = 3
    const val BUSQUEDA_MAX = 60

    /** Texto de búsqueda: obligatorio, entre [BUSQUEDA_MIN] y [BUSQUEDA_MAX] caracteres. */
    fun busqueda(texto: String): String? {
        val limpio = texto.trim() // los espacios de los bordes no cuentan
        return when {
            limpio.length < BUSQUEDA_MIN -> "Escribe al menos $BUSQUEDA_MIN letras."
            limpio.length > BUSQUEDA_MAX -> "Máximo $BUSQUEDA_MAX caracteres."
            else -> null
        }
    }

    /** El nombre es opcional: vacío es válido; si se escribe, debe tener forma de nombre. */
    fun nombre(texto: String): String? {
        val limpio = texto.trim()
        return when {
            limpio.isEmpty() -> null // el nombre es opcional: vacío es válido
            limpio.length < NOMBRE_MIN -> "Escribe al menos $NOMBRE_MIN letras."
            limpio.length > NOMBRE_MAX -> "Máximo $NOMBRE_MAX caracteres."
            // La expresión regular exige: empieza con letra y luego solo letras, espacios, guion o apóstrofo.
            !NOMBRE_VALIDO.matches(limpio) -> "Usa solo letras, sin números ni símbolos."
            else -> null
        }
    }

    /** La nota puede quedar vacía (borra la nota); solo se limita el largo. */
    fun nota(texto: String): String? =
        if (texto.length > NOTA_MAX) "Máximo $NOTA_MAX caracteres." else null

    /**
     * Comentario de un reporte: opcional, salvo en el motivo "Otro", donde es la única
     * explicación. Si se escribe, debe tener al menos [COMENTARIO_MIN] caracteres.
     */
    fun comentarioReporte(motivo: String, comentario: String): String? {
        val limpio = comentario.trim()
        return when {
            limpio.isEmpty() && motivo == "Otro" -> "Cuéntanos qué pasa para poder revisarlo."
            limpio.isNotEmpty() && limpio.length < COMENTARIO_MIN -> "Escribe al menos $COMENTARIO_MIN caracteres."
            limpio.length > COMENTARIO_MAX -> "Máximo $COMENTARIO_MAX caracteres."
            else -> null
        }
    }
}
