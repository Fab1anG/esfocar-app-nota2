package com.duoc.esfocar.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.duoc.esfocar.app.data.local.entity.AlternativaCasoEntity
import com.duoc.esfocar.app.data.local.entity.AnotacionEntity
import com.duoc.esfocar.app.data.local.entity.ReporteEntity
import com.duoc.esfocar.app.data.local.entity.SimulacroEntity
import com.duoc.esfocar.app.data.local.relation.AnotacionConContenido
import com.duoc.esfocar.app.data.local.relation.ItemBuscable
import com.duoc.esfocar.app.data.local.relation.ItemUnidad
import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.local.entity.CasoEntity
import com.duoc.esfocar.app.data.local.entity.ContenidoEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.entity.ResultadoEntity
import com.duoc.esfocar.app.data.local.entity.UnidadEntity
import com.duoc.esfocar.app.data.local.relation.CasoConAlternativas
import com.duoc.esfocar.app.data.local.relation.Conocimiento
import com.duoc.esfocar.app.data.local.relation.ItemEvaluable
import com.duoc.esfocar.app.data.local.relation.PreguntaConAlternativas
import com.duoc.esfocar.app.data.local.relation.UnidadResumen
import kotlinx.coroutines.flow.Flow

@Dao
interface AsignaturaDao {
    @Query("SELECT * FROM asignatura ORDER BY id")
    fun observarTodas(): Flow<List<AsignaturaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(items: List<AsignaturaEntity>)

    @Query("SELECT COUNT(*) FROM asignatura")
    suspend fun contar(): Int
}

@Dao
interface UnidadDao {
    @Query("SELECT * FROM unidad WHERE asignaturaId = :asignaturaId ORDER BY orden")
    fun observarPorAsignatura(asignaturaId: Int): Flow<List<UnidadEntity>>

    @Query("SELECT * FROM unidad ORDER BY asignaturaId, orden")
    fun observarTodas(): Flow<List<UnidadEntity>>

    @Query("SELECT * FROM unidad WHERE id = :unidadId LIMIT 1")
    suspend fun obtenerPorId(unidadId: Int): UnidadEntity?

    @Query(
        "SELECT u.id AS id, u.nombre AS nombre, a.nombre AS asignatura " +
            "FROM unidad u JOIN asignatura a ON a.id = u.asignaturaId WHERE u.id = :unidadId"
    )
    fun observarResumen(unidadId: Int): Flow<UnidadResumen?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(items: List<UnidadEntity>)
}

@Dao
interface ContenidoDao {
    @Query("SELECT * FROM contenido WHERE unidadId = :unidadId ORDER BY id")
    fun observarPorUnidad(unidadId: Int): Flow<List<ContenidoEntity>>

    @Query(
        "SELECT c.titulo AS titulo, c.texto AS texto, u.id AS unidadId, u.nombre AS unidad, " +
            "a.nombre AS asignatura FROM contenido c " +
            "JOIN unidad u ON u.id = c.unidadId JOIN asignatura a ON a.id = u.asignaturaId " +
            "ORDER BY c.id"
    )
    fun observarConocimiento(): Flow<List<Conocimiento>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(items: List<ContenidoEntity>)
}

@Dao
interface PreguntaDao {
    @Query("SELECT * FROM pregunta WHERE unidadId = :unidadId ORDER BY id")
    fun observarPorUnidad(unidadId: Int): Flow<List<PreguntaEntity>>

    @Transaction
    @Query("SELECT * FROM pregunta WHERE unidadId = :unidadId ORDER BY id")
    fun observarConAlternativas(unidadId: Int): Flow<List<PreguntaConAlternativas>>

    @Query("SELECT * FROM pregunta WHERE dificultad = :dificultad")
    fun observarPorDificultad(dificultad: String): Flow<List<PreguntaEntity>>

    @Transaction
    @Query("SELECT * FROM pregunta ORDER BY id")
    suspend fun todasConAlternativas(): List<PreguntaConAlternativas>

    @Query("SELECT DISTINCT dificultad FROM pregunta")
    fun observarDificultades(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(items: List<PreguntaEntity>)
}

@Dao
interface AlternativaDao {
    @Query("SELECT * FROM alternativa WHERE preguntaId = :preguntaId")
    fun observarPorPregunta(preguntaId: Int): Flow<List<AlternativaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(items: List<AlternativaEntity>)
}

@Dao
interface CasoDao {
    @Query("SELECT * FROM caso WHERE unidadId = :unidadId ORDER BY id")
    fun observarPorUnidad(unidadId: Int): Flow<List<CasoEntity>>

    @Transaction
    @Query("SELECT * FROM caso WHERE id = :casoId")
    fun observarConAlternativas(casoId: Int): Flow<CasoConAlternativas?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(items: List<CasoEntity>)
}

@Dao
interface AlternativaCasoDao {
    @Query("SELECT * FROM alternativa_caso WHERE casoId = :casoId")
    fun observarPorCaso(casoId: Int): Flow<List<AlternativaCasoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(items: List<AlternativaCasoEntity>)
}

@Dao
interface ResultadoDao {
    @Insert
    suspend fun insertar(resultado: ResultadoEntity): Long

    @Insert
    suspend fun insertarTodos(resultados: List<ResultadoEntity>)

    @Query("SELECT * FROM resultado ORDER BY id")
    suspend fun listar(): List<ResultadoEntity>

    @Query("DELETE FROM resultado")
    suspend fun borrarTodos()

    @Query("SELECT * FROM resultado ORDER BY fecha DESC")
    fun observarTodos(): Flow<List<ResultadoEntity>>

    @Query(
        "SELECT COUNT(*) FROM resultado " +
            "WHERE tipo = :tipo AND referenciaId = :referenciaId AND esCorrecta = 1"
    )
    suspend fun contarAciertos(tipo: String, referenciaId: Int): Int

    @Query("SELECT COUNT(*) FROM resultado WHERE tipo = :tipo")
    suspend fun contarPorTipo(tipo: String): Int

    /** Todos los ítems evaluables (preguntas y casos) con su asignatura. */
    @Query(
        "SELECT 'trivia' AS tipo, p.id AS referenciaId, u.asignaturaId AS asignaturaId " +
            "FROM pregunta p JOIN unidad u ON u.id = p.unidadId " +
            "UNION ALL " +
            "SELECT 'caso' AS tipo, c.id AS referenciaId, u.asignaturaId AS asignaturaId " +
            "FROM caso c JOIN unidad u ON u.id = c.unidadId"
    )
    fun observarItems(): Flow<List<ItemEvaluable>>

    /** Preguntas y casos con su unidad (estadísticas por unidad). */
    @Query(
        "SELECT 'trivia' AS tipo, p.id AS referenciaId, u.id AS unidadId, u.nombre AS unidad, " +
            "u.asignaturaId AS asignaturaId FROM pregunta p JOIN unidad u ON u.id = p.unidadId " +
            "UNION ALL " +
            "SELECT 'caso' AS tipo, c.id AS referenciaId, u.id AS unidadId, u.nombre AS unidad, " +
            "u.asignaturaId AS asignaturaId FROM caso c JOIN unidad u ON u.id = c.unidadId"
    )
    fun observarItemsUnidad(): Flow<List<ItemUnidad>>
}

@Dao
interface AnotacionDao {
    @Query("SELECT * FROM anotacion WHERE contenidoId = :contenidoId")
    suspend fun obtener(contenidoId: Int): AnotacionEntity?

    @Query("SELECT * FROM anotacion")
    fun observarTodas(): Flow<List<AnotacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(anotacion: AnotacionEntity)

    @Query("DELETE FROM anotacion WHERE contenidoId = :contenidoId")
    suspend fun borrar(contenidoId: Int)

    @Query("SELECT * FROM anotacion ORDER BY contenidoId")
    suspend fun listar(): List<AnotacionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(anotaciones: List<AnotacionEntity>)

    @Query("DELETE FROM anotacion")
    suspend fun borrarTodas()

    /** Favoritos y contenidos con nota, del más reciente al más antiguo. */
    @Query(
        "SELECT a.contenidoId AS contenidoId, c.titulo AS titulo, c.texto AS texto, " +
            "u.id AS unidadId, u.nombre AS unidad, s.nombre AS asignatura, " +
            "a.favorito AS favorito, a.nota AS nota FROM anotacion a " +
            "JOIN contenido c ON c.id = a.contenidoId JOIN unidad u ON u.id = c.unidadId " +
            "JOIN asignatura s ON s.id = u.asignaturaId " +
            "WHERE a.favorito = 1 OR a.nota <> '' ORDER BY a.fecha DESC"
    )
    fun observarConContenido(): Flow<List<AnotacionConContenido>>
}

@Dao
interface SimulacroDao {
    @Insert
    suspend fun insertar(simulacro: SimulacroEntity): Long

    @Insert
    suspend fun insertarTodos(simulacros: List<SimulacroEntity>)

    @Query("SELECT * FROM simulacro ORDER BY id")
    suspend fun listar(): List<SimulacroEntity>

    @Query("DELETE FROM simulacro")
    suspend fun borrarTodos()

    @Query("SELECT * FROM simulacro ORDER BY fecha DESC")
    fun observarTodos(): Flow<List<SimulacroEntity>>
}

@Dao
interface BusquedaDao {
    /** Todo el texto estudiable; el filtrado (sin tildes ni mayúsculas) se hace en Kotlin. */
    @Query(
        "SELECT 'contenido' AS tipo, c.titulo AS titulo, c.texto AS texto, u.id AS unidadId, " +
            "u.nombre AS unidad, a.nombre AS asignatura FROM contenido c " +
            "JOIN unidad u ON u.id = c.unidadId JOIN asignatura a ON a.id = u.asignaturaId " +
            "UNION ALL " +
            "SELECT 'pregunta' AS tipo, p.enunciado AS titulo, p.enunciado AS texto, u.id AS unidadId, " +
            "u.nombre AS unidad, a.nombre AS asignatura FROM pregunta p " +
            "JOIN unidad u ON u.id = p.unidadId JOIN asignatura a ON a.id = u.asignaturaId " +
            "UNION ALL " +
            "SELECT 'caso' AS tipo, k.titulo AS titulo, k.situacion AS texto, u.id AS unidadId, " +
            "u.nombre AS unidad, a.nombre AS asignatura FROM caso k " +
            "JOIN unidad u ON u.id = k.unidadId JOIN asignatura a ON a.id = u.asignaturaId"
    )
    suspend fun todoElTexto(): List<ItemBuscable>
}

@Dao
interface ReporteDao {
    @Insert
    suspend fun insertar(reporte: ReporteEntity)

    @Query("SELECT * FROM reporte ORDER BY fecha DESC")
    suspend fun listar(): List<ReporteEntity>

    @Query("SELECT COUNT(*) FROM reporte")
    fun observarCantidad(): Flow<Int>

    @Query("DELETE FROM reporte")
    suspend fun borrarTodos()
}
