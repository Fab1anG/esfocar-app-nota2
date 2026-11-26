package com.duoc.esfocar.backend

/**
 * DTOs del contenido académico. Reflejan el modelo local de la app (Room):
 * Asignatura > Unidad > Contenido / Pregunta (Alternativa) / Caso (AlternativaCaso).
 * Solo datos ficticios; nunca se exponen resultados de los alumnos.
 */
data class DatasetDto(val version: Int, val asignaturas: List<AsignaturaDto>)

data class VersionDto(val version: Int)

data class AsignaturaDto(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val unidades: List<UnidadDto>
)

data class UnidadDto(
    val id: Int,
    val nombre: String,
    val orden: Int,
    val contenidos: List<ContenidoDto>,
    val preguntas: List<PreguntaDto>,
    val casos: List<CasoDto>
)

data class ContenidoDto(val id: Int, val titulo: String, val texto: String, val fuente: String = "")

data class PreguntaDto(
    val id: Int,
    val enunciado: String,
    val dificultad: String,
    val alternativas: List<AlternativaDto>
)

data class AlternativaDto(
    val id: Int,
    val texto: String,
    val correcta: Boolean,
    val retroalimentacion: String
)

data class CasoDto(
    val id: Int,
    val titulo: String,
    val situacion: String,
    val alternativas: List<AlternativaCasoDto>
)

data class AlternativaCasoDto(
    val id: Int,
    val texto: String,
    val recomendada: Boolean,
    val retroalimentacion: String
)
