package com.mapnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mapnotes.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * DAO for CRUD operations with notes in the local database.
 */
@Dao
interface NoteDao {

  /** Get all notes, sorted by descending ID (newest first). */
  @Query("SELECT * FROM notes ORDER BY id DESC")
  fun getAllNotes(): Flow<List<Note>>

  /** Get a note by ID. */
  @Query("SELECT * FROM notes WHERE id = :id")
  fun getNoteById(id: Long): Flow<Note?>

  /** Create a new note. Returns the ID of the inserted record. */
  @Insert
  suspend fun insert(note: Note): Long

  /** Update an existing note. */
  @Update
  suspend fun update(note: Note)

  /** Delete a note by ID. */
  @Query("DELETE FROM notes WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM notes")
  suspend fun deleteAll()

  @Insert
  suspend fun insertAll(notes: List<Note>)

  @Transaction
  suspend fun replaceAll(notes: List<Note>) {
    deleteAll()
    insertAll(notes)
  }
}