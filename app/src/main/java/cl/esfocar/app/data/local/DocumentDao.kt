package cl.esfocar.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Query("SELECT * FROM documentos WHERE userId = :userId ORDER BY creadoEn DESC")
    fun observeByUser(userId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documentos WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun find(id: Long, userId: Long): DocumentEntity?

    @Insert
    suspend fun insert(document: DocumentEntity): Long

    @Delete
    suspend fun delete(document: DocumentEntity)
}
