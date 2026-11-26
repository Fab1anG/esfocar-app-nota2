package com.duoc.esfocar.app.exportar

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.duoc.esfocar.app.data.repository.Estudio
import com.duoc.esfocar.app.data.repository.ProgresoAsignatura
import com.duoc.esfocar.app.data.repository.formatearNota
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Lo que se muestra en el resumen exportado. */
data class DatosExporte(
    val nombre: String,
    val progreso: List<ProgresoAsignatura>,
    val estudio: Estudio,
    val fecha: LocalDate = LocalDate.now()
)

/** Exporta el progreso como imagen (PNG) o PDF para compartirlo; el archivo queda solo en la caché local. */
object ExportadorProgreso {

    // Hoja A4 en puntos; la imagen es la misma hoja a doble resolución.
    private const val ANCHO = 595
    private const val ALTO = 842
    private const val ESCALA_IMAGEN = 2

    private val VERDE = Color.parseColor("#0B4228")
    private val VERDE_CLARO = Color.parseColor("#BFE3CD")
    private val DORADO = Color.parseColor("#C9971F")
    private val DORADO_CLARO = Color.parseColor("#F2D89A")
    private val TEXTO = Color.parseColor("#07301D")
    private val GRIS = Color.parseColor("#5C6B62")
    private val ACIERTO = Color.parseColor("#1E7A46")
    private val ERROR = Color.parseColor("#B3261E")

    private fun pintura(color: Int, tamano: Float, negrita: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = tamano
        typeface = if (negrita) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    /** Dibuja el resumen en una hoja de [ANCHO] x [ALTO] puntos. */
    fun dibujar(canvas: Canvas, datos: DatosExporte) {
        canvas.drawColor(Color.WHITE)

        // Encabezado verde con filete dorado.
        canvas.drawRect(0f, 0f, ANCHO.toFloat(), 120f, Paint().apply { color = VERDE })
        canvas.drawRect(0f, 120f, ANCHO.toFloat(), 126f, Paint().apply { color = DORADO })
        canvas.drawText("ESFOCAR", 36f, 56f, pintura(Color.WHITE, 30f, true))
        canvas.drawText("Resumen de mi progreso", 36f, 84f, pintura(DORADO_CLARO, 16f))
        val quien = if (datos.nombre.isBlank()) "Estudiante" else datos.nombre
        canvas.drawText(
            "$quien · ${datos.fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
            36f, 106f, pintura(Color.WHITE, 13f)
        )

        // Constancia.
        val e = datos.estudio
        var y = 168f
        canvas.drawText("Constancia", 36f, y, pintura(VERDE, 18f, true))
        y += 26f
        canvas.drawText("Racha actual: ${e.rachaActual} día(s)   ·   Mejor racha: ${e.mejorRacha} día(s)", 36f, y, pintura(TEXTO, 14f))
        y += 22f
        canvas.drawText(
            "Logros: ${e.logros.count { it.desbloqueado }} de ${e.logros.size}   ·   Meta de hoy: ${e.respondidasHoy}/${e.metaDiaria}",
            36f, y, pintura(TEXTO, 14f)
        )

        // Asignaturas.
        y += 44f
        canvas.drawText("Avance por asignatura", 36f, y, pintura(VERDE, 18f, true))
        y += 14f
        datos.progreso.forEach { p ->
            y += 34f
            val nombre = recortar(p.asignatura.nombre, pintura(TEXTO, 14f, true), 330f)
            canvas.drawText(nombre, 36f, y, pintura(TEXTO, 14f, true))
            val nota = p.nota
            val textoNota = nota?.let { "Nota ${formatearNota(it)}" } ?: "Sin nota"
            val colorNota = when {
                nota == null -> GRIS
                nota >= 4.0 -> ACIERTO
                else -> ERROR
            }
            val paintNota = pintura(colorNota, 14f, true)
            canvas.drawText(textoNota, ANCHO - 36f - paintNota.measureText(textoNota), y, paintNota)

            // Barra de avance.
            val barraY = y + 10f
            val ancho = ANCHO - 72f
            canvas.drawRoundRect(36f, barraY, 36f + ancho, barraY + 10f, 5f, 5f, Paint().apply { color = VERDE_CLARO })
            if (p.progreso > 0f) {
                canvas.drawRoundRect(36f, barraY, 36f + ancho * p.progreso, barraY + 10f, 5f, 5f, Paint().apply { color = VERDE })
            }
            canvas.drawText(
                "${p.respondidos} de ${p.totalItems} ejercicios (${(p.progreso * 100).toInt()}%)",
                36f, barraY + 28f, pintura(GRIS, 12f)
            )
            y += 38f
        }

        // Pie.
        canvas.drawRect(0f, ALTO - 56f, ANCHO.toFloat(), ALTO - 52f, Paint().apply { color = DORADO })
        canvas.drawText(
            "Contenido ficticio con fines educativos. Notas con dos decimales, sin aproximar.",
            36f, ALTO - 30f, pintura(GRIS, 11f)
        )
    }

    private fun recortar(texto: String, paint: Paint, maximo: Float): String {
        if (paint.measureText(texto) <= maximo) return texto
        var corto = texto
        while (corto.isNotEmpty() && paint.measureText("$corto…") > maximo) corto = corto.dropLast(1)
        return "$corto…"
    }

    fun crearImagen(contexto: Context, datos: DatosExporte): File {
        val bitmap = Bitmap.createBitmap(ANCHO * ESCALA_IMAGEN, ALTO * ESCALA_IMAGEN, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(ESCALA_IMAGEN.toFloat(), ESCALA_IMAGEN.toFloat())
        dibujar(canvas, datos)
        val archivo = archivoDestino(contexto, "progreso_esfocar.png")
        archivo.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return archivo
    }

    fun crearPdf(contexto: Context, datos: DatosExporte): File {
        val documento = PdfDocument()
        val pagina = documento.startPage(PdfDocument.PageInfo.Builder(ANCHO, ALTO, 1).create())
        dibujar(pagina.canvas, datos)
        documento.finishPage(pagina)
        val archivo = archivoDestino(contexto, "progreso_esfocar.pdf")
        archivo.outputStream().use { documento.writeTo(it) }
        documento.close()
        return archivo
    }

    private fun archivoDestino(contexto: Context, nombre: String): File =
        File(contexto.cacheDir, "exportes").apply { mkdirs() }.resolve(nombre)

    /** Abre el selector de apps del sistema para compartir el archivo. */
    fun compartir(contexto: Context, archivo: File, tipoMime: String) {
        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.archivos", archivo)
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = tipoMime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Mi progreso en ESFOCAR")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        contexto.startActivity(Intent.createChooser(envio, "Compartir progreso").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
