package cl.esfocar.app.util

/** Reglas de validación de formularios. Cada función devuelve el mensaje de error o null si es válido. */
object Validators {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val NAME_REGEX = Regex("^[\\p{L}][\\p{L} .'-]{2,59}$")

    fun nombre(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Ingresa tu nombre"
            !NAME_REGEX.matches(v) -> "Usa solo letras (mínimo 3 caracteres)"
            else -> null
        }
    }

    fun email(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Ingresa tu correo"
            !EMAIL_REGEX.matches(v) -> "Correo no válido"
            else -> null
        }
    }

    fun password(value: String): String? = when {
        value.isEmpty() -> "Ingresa una contraseña"
        value.length < 8 -> "Mínimo 8 caracteres"
        value.none { it.isLetter() } -> "Debe incluir al menos una letra"
        value.none { it.isDigit() } -> "Debe incluir al menos un número"
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Repite tu contraseña"
        password != confirm -> "Las contraseñas no coinciden"
        else -> null
    }

    /** Puntaje de 0 a 4 para el indicador de fortaleza. */
    fun passwordStrength(value: String): Int {
        var score = 0
        if (value.length >= 8) score++
        if (value.any { it.isUpperCase() } && value.any { it.isLowerCase() }) score++
        if (value.any { it.isDigit() }) score++
        if (value.any { !it.isLetterOrDigit() }) score++
        return score
    }
}
