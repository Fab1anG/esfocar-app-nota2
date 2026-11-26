package com.duoc.esfocar.app.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.duoc.esfocar.app.data.local.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Verifica que las migraciones de Room conserven los datos del alumno. */
@RunWith(AndroidJUnit4::class)
class MigracionRoomTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migracion_2_a_3_conserva_resultados_y_agrega_fuente_y_reportes() {
        helper.createDatabase(NOMBRE, 2).apply {
            execSQL("INSERT INTO asignatura (id, nombre, descripcion) VALUES (1, 'Asignatura', 'Desc')")
            execSQL("INSERT INTO unidad (id, asignaturaId, nombre, orden) VALUES (1, 1, 'Unidad', 1)")
            execSQL("INSERT INTO contenido (id, unidadId, titulo, texto) VALUES (1, 1, 'Titulo', 'Texto')")
            execSQL("INSERT INTO resultado (id, referenciaId, tipo, esCorrecta, fecha) VALUES (1, 7, 'trivia', 1, 1000)")
            execSQL("INSERT INTO resultado (id, referenciaId, tipo, esCorrecta, fecha) VALUES (2, 8, 'trivia', 0, 2000)")
            execSQL("INSERT INTO anotacion (contenidoId, favorito, nota, fecha) VALUES (1, 1, 'mi nota', 3000)")
            close()
        }

        val db = helper.runMigrationsAndValidate(
            NOMBRE, 3, true, AppDatabase.MIGRACION_2_3
        )

        db.query("SELECT COUNT(*) FROM resultado").use {
            it.moveToFirst()
            assertEquals("los resultados del alumno no se pierden", 2, it.getInt(0))
        }
        db.query("SELECT nota FROM anotacion WHERE contenidoId = 1").use {
            it.moveToFirst()
            assertEquals("mi nota", it.getString(0))
        }
        db.query("SELECT fuente FROM contenido WHERE id = 1").use {
            it.moveToFirst()
            assertEquals("la fuente nueva queda vacía por defecto", "", it.getString(0))
        }
        db.query("SELECT COUNT(*) FROM reporte").use {
            it.moveToFirst()
            assertEquals(0, it.getInt(0))
        }
        assertTrue(db.isOpen)
    }

    private companion object {
        const val NOMBRE = "migracion-test"
    }
}
