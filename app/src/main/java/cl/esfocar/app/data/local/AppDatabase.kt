
package cl.esfocar.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

import cl.esfocar.app.data.local.dao.*
import cl.esfocar.app.data.local.entity.*
import cl.esfocar.app.data.local.relation.*

@Database(
    entities = [
        UserEntity::class,
        DocumentEntity::class,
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
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun documentDao(): DocumentDao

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
}
