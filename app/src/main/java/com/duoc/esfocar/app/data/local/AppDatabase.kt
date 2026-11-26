package com.duoc.esfocar.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.duoc.esfocar.app.data.local.dao.AnotacionDao
import com.duoc.esfocar.app.data.local.dao.BusquedaDao
import com.duoc.esfocar.app.data.local.dao.SimulacroDao
import com.duoc.esfocar.app.data.local.entity.AnotacionEntity
import com.duoc.esfocar.app.data.local.entity.ReporteEntity
import com.duoc.esfocar.app.data.local.entity.SimulacroEntity
import com.duoc.esfocar.app.data.local.dao.ReporteDao
import com.duoc.esfocar.app.data.local.dao.AlternativaCasoDao
import com.duoc.esfocar.app.data.local.dao.AlternativaDao
import com.duoc.esfocar.app.data.local.dao.AsignaturaDao
import com.duoc.esfocar.app.data.local.dao.CasoDao
import com.duoc.esfocar.app.data.local.dao.ContenidoDao
import com.duoc.esfocar.app.data.local.dao.PreguntaDao
import com.duoc.esfocar.app.data.local.dao.ResultadoDao
import com.duoc.esfocar.app.data.local.dao.UnidadDao
import com.duoc.esfocar.app.data.local.entity.AlternativaCasoEntity
import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.local.entity.CasoEntity
import com.duoc.esfocar.app.data.local.entity.ContenidoEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.entity.UnidadEntity

/**
 * Base de datos local (Room). Room es la fuente de verdad (offline-first).
 *
 * Se instancia desde [com.duoc.esfocar.app.EsfocarApplication], se puebla con
 * el dataset ficticio (ContenidoImporter) y se consulta desde los repositorios.
 */
@Database(
    entities = [
        AsignaturaEntity::class,
        UnidadEntity::class,
        ContenidoEntity::class,
        PreguntaEntity::class,
        AlternativaEntity::class,
        CasoEntity::class,
        AlternativaCasoEntity::class,
        ResultadoEntity::class,
        AnotacionEntity::class,
        SimulacroEntity::class,
        ReporteEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun asignaturaDao(): AsignaturaDao
    abstract fun unidadDao(): UnidadDao
    abstract fun contenidoDao(): ContenidoDao
    abstract fun preguntaDao(): PreguntaDao
    abstract fun alternativaDao(): AlternativaDao
    abstract fun casoDao(): CasoDao
    abstract fun alternativaCasoDao(): AlternativaCasoDao
    abstract fun resultadoDao(): ResultadoDao
    abstract fun anotacionDao(): AnotacionDao
    abstract fun simulacroDao(): SimulacroDao
    abstract fun busquedaDao(): BusquedaDao
    abstract fun reporteDao(): ReporteDao

    companion object {
        /** v2 -> v3: fuente de cada contenido y reportes de error en preguntas. Los datos del alumno no se tocan. */
        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `contenido` ADD COLUMN `fuente` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reporte` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `preguntaId` INTEGER NOT NULL, " +
                        "`enunciado` TEXT NOT NULL, `motivo` TEXT NOT NULL, `comentario` TEXT NOT NULL, `fecha` INTEGER NOT NULL)"
                )
            }
        }

        /** v1 -> v2: agrega anotaciones y simulacros sin tocar los resultados del alumno. */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `anotacion` (`contenidoId` INTEGER NOT NULL, " +
                        "`favorito` INTEGER NOT NULL, `nota` TEXT NOT NULL, `fecha` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`contenidoId`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `simulacro` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fecha` INTEGER NOT NULL, " +
                        "`correctas` INTEGER NOT NULL, `total` INTEGER NOT NULL, `segundos` INTEGER NOT NULL)"
                )
            }
        }
    }
}
