package com.mapnotes.core.data.local.note

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing notes in the local database.
 */
@Dao
interface NoteDao {

  /**
   * Observes all notes ordered by last update time.
   */
  @Query("SELECT * FROM notes ORDER BY lastUpdatedAtMillis DESC")
  fun observeNotes(): Flow<List<NoteEntity>>

  /**
   * Observes a note by id.
   */
  @Query("SELECT * FROM notes WHERE id = :id")
  fun observeNoteById(id: Long): Flow<NoteEntity?>

  /**
   * Returns a note by id.
   */
  @Query("SELECT * FROM notes WHERE id = :id")
  suspend fun getNoteById(id: Long): NoteEntity?

  /**
   * Inserts a note.
   */
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(note: NoteEntity): Long

  /**
   * Inserts multiple notes.
   */
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(notes: List<NoteEntity>): List<Long>

  /**
   * Updates a note.
   */
  @Update
  suspend fun update(note: NoteEntity)

  /**
   * Deletes a note by id.
   */
  @Query("DELETE FROM notes WHERE id = :id")
  suspend fun deleteById(id: Long)

  /**
   * Deletes all notes.
   */
  @Query("DELETE FROM notes")
  suspend fun deleteAll()

  /**
   * Replaces all notes in one transaction.
   */
  @Transaction
  suspend fun replaceAll(notes: List<NoteEntity>) {
    deleteAll()
    insertAll(notes)
  }
}