package com.duoc.esfocar.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Modelo de datos local (Room) — 8 entidades, offline-first.
 *
 * Fase 1: las entidades y el esquema quedan definidos; la base de datos se
 * instancia y se puebla en la Fase 2.
 */

@Entity(tableName = "asignatura")
data class AsignaturaEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val descripcion: String
)

@Entity(
    tableName = "unidad",
    foreignKeys = [
        ForeignKey(
            entity = AsignaturaEntity::class,
            parentColumns = ["id"],
            childColumns = ["asignaturaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("asignaturaId")]
)
data class UnidadEntity(
    @PrimaryKey val id: Int,
    val asignaturaId: Int,
    val nombre: String,
    val orden: Int
)

@Entity(
    tableName = "contenido",
    foreignKeys = [
        ForeignKey(
            entity = UnidadEntity::class,
            parentColumns = ["id"],
            childColumns = ["unidadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("unidadId")]
)
data class ContenidoEntity(
    @PrimaryKey val id: Int,
    val unidadId: Int,
    val titulo: String,
    val texto: String,
    /** De dónde sale el contenido (artículo, manual…). Vacío si aún no se informa. */
    @ColumnInfo(defaultValue = "")
    val fuente: String = ""
)

@Entity(
    tableName = "pregunta",
    foreignKeys = [
        ForeignKey(
            entity = UnidadEntity::class,
            parentColumns = ["id"],
            childColumns = ["unidadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("unidadId")]
)
data class PreguntaEntity(
    @PrimaryKey val id: Int,
    val unidadId: Int,
    val enunciado: String,
    val dificultad: String
)

@Entity(
    tableName = "alternativa",
    foreignKeys = [
        ForeignKey(
            entity = PreguntaEntity::class,
            parentColumns = ["id"],
            childColumns = ["preguntaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("preguntaId")]
)
data class AlternativaEntity(
    @PrimaryKey val id: Int,
    val preguntaId: Int,
    val texto: String,
    val esCorrecta: Boolean,
    val retroalimentacion: String
)

@Entity(
    tableName = "caso",
    foreignKeys = [
        ForeignKey(
            entity = UnidadEntity::class,
            parentColumns = ["id"],
            childColumns = ["unidadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("unidadId")]
)
data class CasoEntity(
    @PrimaryKey val id: Int,
    val unidadId: Int,
    val titulo: String,
    val situacion: String
)

@Entity(
    tableName = "alternativa_caso",
    foreignKeys = [
        ForeignKey(
            entity = CasoEntity::class,
            parentColumns = ["id"],
            childColumns = ["casoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("casoId")]
)
data class AlternativaCasoEntity(
    @PrimaryKey val id: Int,
    val casoId: Int,
    val texto: String,
    val esRecomendada: Boolean,
    val retroalimentacion: String
)

/**
 * Registro de una respuesta del alumno.
 *
 * [referenciaId] apunta al id de una Pregunta o de un Caso según [tipo]
 * ("trivia" o "caso"). El progreso por asignatura se calcula agregando
 * resultados por Unidad -> Asignatura, no se guarda como campo aparte.
 */
@Entity(
    tableName = "resultado",
    indices = [Index("tipo"), Index("referenciaId")]
)
data class ResultadoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val referenciaId: Int,
    val tipo: String,
    val esCorrecta: Boolean,
    val fecha: Long
)

/**
 * Favorito y nota propia del alumno sobre un contenido. Sin clave foránea a propósito:
 * al sincronizar, el contenido se reemplaza y una cascada borraría las notas del alumno.
 */
@Entity(tableName = "anotacion")
data class AnotacionEntity(
    @PrimaryKey val contenidoId: Int,
    val favorito: Boolean,
    val nota: String,
    val fecha: Long
)

/** Intento de simulacro cronometrado (resultado global; el detalle por pregunta va en Resultado). */
@Entity(tableName = "simulacro")
data class SimulacroEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: Long,
    val correctas: Int,
    val total: Int,
    val segundos: Int
)

/** Reporte de un posible error en una pregunta. Se guarda solo en el dispositivo y no apunta por clave foránea (la sincronización reemplaza preguntas). */
@Entity(tableName = "reporte")
data class ReporteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val preguntaId: Int,
    val enunciado: String,
    val motivo: String,
    val comentario: String,
    val fecha: Long
)
