package cl.esfocar.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Tipos de documento soportados (pdf y Word). */
enum class DocKind(val extension: String, val mime: String) {
    PDF("pdf", "application/pdf"),
    DOC("doc", "application/msword"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

    val isPdf: Boolean get() = this == PDF

    companion object {
        val ACCEPTED_MIME_TYPES: Array<String> = entries.map { it.mime }.toTypedArray()

        fun fromMime(mime: String): DocKind? = entries.firstOrNull { it.mime == mime }

        /** Resuelve el tipo por mime y, si el proveedor no lo informa bien, por extensión. */
        fun resolve(mime: String?, fileName: String): DocKind? {
            val ext = fileName.substringAfterLast('.', "").lowercase()
            return entries.firstOrNull { it.mime == mime } ?: entries.firstOrNull { it.extension == ext }
        }
    }
}

fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "%.1f KB".format(Locale.US, bytes / 1024.0)
    else -> "%.1f MB".format(Locale.US, bytes / (1024.0 * 1024.0))
}

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(Date(millis))

/** Abre un documento guardado con otra app del teléfono (Word, visor PDF...). */
fun openWithExternalApp(context: Context, file: File, mime: String): Boolean {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, mime)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
