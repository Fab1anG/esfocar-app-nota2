package cl.esfocar.app.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Hash con sal (SHA-256). Suficiente para esta entrega académica con datos
 * solo locales; en producción se usaría un KDF (PBKDF2/Argon2) y backend.
 */
object PasswordHasher {

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest((salt + password).toByteArray(Charsets.UTF_8)).toHex()
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
