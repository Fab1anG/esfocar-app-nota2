package com.duoc.esfocar.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.duoc.esfocar.app.data.local.entity.AlternativaCasoEntity
import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.CasoEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity

/** Pregunta junto con sus alternativas (consulta de lectura, no cambia el esquema). */
data class PreguntaConAlternativas(
    @Embedded val pregunta: PreguntaEntity,
    @Relation(parentColumn = "id", entityColumn = "preguntaId")
    val alternativas: List<AlternativaEntity>
)

/** Caso junto con sus alternativas de actuación. */
data class CasoConAlternativas(
    @Embedded val caso: CasoEntity,
    @Relation(parentColumn = "id", entityColumn = "casoId")
    val alternativas: List<AlternativaCasoEntity>
)

/** Unidad con el nombre de su asignatura (para títulos de pantalla). */
data class UnidadResumen(
    val id: Int,
    val nombre: String,
    val asignatura: String
)

/** Referencia a un ítem evaluable (pregunta o caso) y su asignatura. */
data class ItemEvaluable(
    val tipo: String,
    val referenciaId: Int,
    val asignaturaId: Int
)

/** Fila de conocimiento del asistente: un contenido con su unidad y asignatura. */
data class Conocimiento(
    val titulo: String,
    val texto: String,
    val unidadId: Int,
    val unidad: String,
    val asignatura: String
)

/** Ítem evaluable (pregunta o caso) con su unidad y asignatura, para estadísticas por unidad. */
data class ItemUnidad(
    val tipo: String,
    val referenciaId: Int,
    val unidadId: Int,
    val unidad: String,
    val asignaturaId: Int
)

/** Texto buscable del contenido (contenido, pregunta o caso) con su ubicación. */
data class ItemBuscable(
    val tipo: String,
    val titulo: String,
    val texto: String,
    val unidadId: Int,
    val unidad: String,
    val asignatura: String
)

/** Anotación del alumno junto con el contenido al que pertenece. */
data class AnotacionConContenido(
    val contenidoId: Int,
    val titulo: String,
    val texto: String,
    val unidadId: Int,
    val unidad: String,
    val asignatura: String,
    val favorito: Boolean,
    val nota: String
)

/**
 * Copia con las alternativas en orden aleatorio. El dataset trae la correcta siempre primero (letra A);
 * sin mezclar, el alumno acertaría eligiendo siempre A. Se mezcla UNA vez al armar la sesión (no en cada
 * recomposición) para que el orden no cambie mientras se responde.
 */
fun PreguntaConAlternativas.conAlternativasMezcladas(random: kotlin.random.Random = kotlin.random.Random.Default) =
    copy(alternativas = alternativas.shuffled(random))

/** Igual que [conAlternativasMezcladas], para las alternativas de actuación de un caso. */
fun CasoConAlternativas.conAlternativasMezcladas(random: kotlin.random.Random = kotlin.random.Random.Default) =
    copy(alternativas = alternativas.shuffled(random))
