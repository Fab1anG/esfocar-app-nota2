package cl.esfocar.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun email_valido_e_invalido() {
        assertNull(Validators.email("alumno@esfocar.cl"))
        assertNotNull(Validators.email("alumno@"))
        assertNotNull(Validators.email(""))
    }

    @Test
    fun password_exige_largo_letra_y_numero() {
        assertNotNull(Validators.password("abc123"))
        assertNotNull(Validators.password("abcdefgh"))
        assertNotNull(Validators.password("12345678"))
        assertNull(Validators.password("abcd1234"))
    }

    @Test
    fun confirmacion_debe_coincidir() {
        assertNull(Validators.confirmPassword("abcd1234", "abcd1234"))
        assertNotNull(Validators.confirmPassword("abcd1234", "abcd12345"))
    }

    @Test
    fun nombre_minimo_tres_letras() {
        assertNull(Validators.nombre("Ana María"))
        assertNotNull(Validators.nombre("A"))
        assertNotNull(Validators.nombre("1234"))
    }

    @Test
    fun hash_es_determinista_con_la_misma_sal() {
        val salt = PasswordHasher.newSalt()
        assertEquals(PasswordHasher.hash("clave123", salt), PasswordHasher.hash("clave123", salt))
        assertNotEquals(PasswordHasher.hash("clave123", salt), PasswordHasher.hash("otra", salt))
    }
}
