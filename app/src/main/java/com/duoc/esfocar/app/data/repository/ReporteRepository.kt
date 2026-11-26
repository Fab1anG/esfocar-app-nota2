package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.entity.ReporteEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Motivos que el alumno puede elegir al reportar una pregunta. */
val MOTIVOS_REPORTE = listOf(
    "La respuesta correcta está mal",
    "El enunciado es confuso",
    "Falta la explicación",
    "Otro"
)

/** Reportes de posibles errores en preguntas. Quedan solo en el dispositivo; el alumno decide si los comparte. */
class ReporteRepository(private val db: AppDatabase) {

    fun observarCantidad() = db.reporteDao().observarCantidad()

    suspend fun reportar(preguntaId: Int, enunciado: String, motivo: String, comentario: String) {
        db.reporteDao().insertar(
            ReporteEntity(
                preguntaId = preguntaId,
                enunciado = enunciado,
                motivo = motivo,
                comentario = comentario.trim().take(300),
                fecha = System.currentTimeMillis()
            )
        )
    }

    suspend fun exportarTexto(): String = Reportes.aTexto(db.reporteDao().listar())
}

object Reportes {
    /** Texto plano legible para entregar a quien mantiene el contenido. */
    fun aTexto(reportes: List<ReporteEntity>): String {
        if (reportes.isEmpty()) return "Sin reportes."
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return reportes.joinToString("\n\n") { r ->
            buildString {
                append("Pregunta #${r.preguntaId}: ${r.enunciado}\n")
                append("Motivo: ${r.motivo}\n")
                if (r.comentario.isNotBlank()) append("Comentario: ${r.comentario}\n")
                append("Fecha: ${formato.format(Date(r.fecha))}")
            }
        }
    }
}
