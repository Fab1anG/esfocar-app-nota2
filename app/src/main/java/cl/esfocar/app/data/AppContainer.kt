package cl.esfocar.app.data

import android.content.Context
import androidx.room.Room
import cl.esfocar.app.data.local.AppDatabase
import cl.esfocar.app.data.repository.AuthRepository
import cl.esfocar.app.data.repository.DocumentRepository

/** Contenedor de dependencias simple (inyección manual). */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase =
        Room.databaseBuilder(appContext, AppDatabase::class.java, "esfocar.db").build()

    val sessionManager = SessionManager(appContext)
    val authRepository = AuthRepository(database.userDao(), sessionManager)
    val documentRepository = DocumentRepository(appContext, database.documentDao())
}
