package cl.esfocar.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Metadatos de un documento cargado. El archivo real vive en
 * filesDir/documentos/<archivo>. En el futuro también servirá para rúbricas.
 */
@Entity(tableName = "documentos", indices = [Index("userId")])
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val nombre: String,
    val archivo: String,
    val mimeType: String,
    val tamano: Long,
    val creadoEn: Long
)
