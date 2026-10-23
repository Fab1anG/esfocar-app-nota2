package cl.esfocar.app.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import cl.esfocar.app.data.local.DocumentDao
import cl.esfocar.app.data.local.DocumentEntity
import cl.esfocar.app.util.DocKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class DocumentRepository(
    private val context: Context,
    private val dao: DocumentDao
) {

    private val documentsDir: File
        get() = File(context.filesDir, "documentos").apply { mkdirs() }

    fun observe(userId: Long): Flow<List<DocumentEntity>> = dao.observeByUser(userId)

    suspend fun find(id: Long, userId: Long): DocumentEntity? = dao.find(id, userId)

    fun fileOf(document: DocumentEntity): File = File(documentsDir, document.archivo)

    /** Copia el archivo elegido (pdf/word) al almacenamiento privado de la app y lo registra en la BD. */
    suspend fun importDocument(userId: Long, uri: Uri): Result<DocumentEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver

                var name = "documento"
                var size = -1L
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                    }
                }

                val kind = DocKind.resolve(resolver.getType(uri), name)
                    ?: throw IllegalArgumentException("Formato no soportado. Usa PDF o Word (.doc, .docx).")
                if (size > MAX_BYTES) throw IllegalArgumentException("El archivo supera los 20 MB.")

                val stored = "${UUID.randomUUID()}.${kind.extension}"
                val target = File(documentsDir, stored)
                val input = resolver.openInputStream(uri)
                    ?: throw IllegalStateException("No se pudo leer el archivo.")
                input.use { source -> target.outputStream().use { out -> source.copyTo(out) } }

                val realSize = target.length()
                if (realSize > MAX_BYTES) {
                    target.delete()
                    throw IllegalArgumentException("El archivo supera los 20 MB.")
                }

                val entity = DocumentEntity(
                    userId = userId,
                    nombre = name,
                    archivo = stored,
                    mimeType = kind.mime,
                    tamano = realSize,
                    creadoEn = System.currentTimeMillis()
                )
                entity.copy(id = dao.insert(entity))
            }
        }

    suspend fun delete(document: DocumentEntity) = withContext(Dispatchers.IO) {
        fileOf(document).delete()
        dao.delete(document)
    }

    private companion object {
        const val MAX_BYTES = 20L * 1024 * 1024
    }
}
