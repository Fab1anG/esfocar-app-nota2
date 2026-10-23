package cl.esfocar.app.data.repository

import cl.esfocar.app.data.SessionManager
import cl.esfocar.app.data.local.UserDao
import cl.esfocar.app.data.local.UserEntity
import cl.esfocar.app.util.PasswordHasher
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val userDao: UserDao,
    private val session: SessionManager
) {

    suspend fun register(nombre: String, email: String, password: String): Result<Long> = runCatching {
        val mail = email.trim().lowercase()
        if (userDao.findByEmail(mail) != null) {
            throw IllegalStateException("Ya existe una cuenta con este correo")
        }
        val salt = PasswordHasher.newSalt()
        val id = userDao.insert(
            UserEntity(
                nombre = nombre.trim(),
                email = mail,
                passwordHash = PasswordHasher.hash(password, salt),
                salt = salt,
                creadoEn = System.currentTimeMillis()
            )
        )
        session.start(id)
        id
    }

    suspend fun login(email: String, password: String): Result<Long> = runCatching {
        val user = userDao.findByEmail(email.trim().lowercase())
        if (user == null || user.passwordHash != PasswordHasher.hash(password, user.salt)) {
            throw IllegalArgumentException("Correo o contraseña incorrectos")
        }
        session.start(user.id)
        user.id
    }

    fun logout() = session.end()

    fun observeUser(id: Long): Flow<UserEntity?> = userDao.observeById(id)
}
