package cl.esfocar.app.data

import android.content.Context
import androidx.room.Room
import cl.esfocar.app.data.local.AppDatabase
import cl.esfocar.app.data.local.ContenidoImporter
import cl.esfocar.app.data.repository.AuthRepository
import cl.esfocar.app.data.repository.DocumentRepository
import cl.esfocar.app.data.repository.CatalogoRepository
import cl.esfocar.app.data.repository.ResultadoRepository

/** Contenedor de dependencias simple (inyección manual). */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase =
        Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "esfocar.db"
        )
            .fallbackToDestructiveMigration()
            .build()

    val sessionManager = SessionManager(appContext)

    val authRepository = AuthRepository(database.userDao(), sessionManager)

    val documentRepository = DocumentRepository(appContext, database.documentDao())

    val catalogoRepository = CatalogoRepository(database)

    val contenidoImporter = ContenidoImporter(database)

    val resultadoRepository = ResultadoRepository(database)

    suspend fun cargarContenidoInicial() {
        if (database.asignaturaDao().contar() == 0) {
            val json = appContext.assets
                .open("dataset_ficticio.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            contenidoImporter.importar(json)
        }
    }
}
