package id.my.mowlandcodes.netscout.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import id.my.mowlandcodes.netscout.data.local.entity.AuditNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditNoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertNote(note: AuditNoteEntity): Long

    @Update
    fun updateNote(note: AuditNoteEntity)

    @Delete
    fun deleteNote(note: AuditNoteEntity)

    @Query("SELECT * FROM audit_notes WHERE sessionId = :sessionId ORDER BY updatedAt DESC")
    fun getNotesForSession(sessionId: Long): Flow<List<AuditNoteEntity>>

    @Query("DELETE FROM audit_notes WHERE id = :noteId")
    fun deleteNoteById(noteId: Long)
}
