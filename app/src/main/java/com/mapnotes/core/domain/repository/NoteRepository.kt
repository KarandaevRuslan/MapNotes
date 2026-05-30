package com.mapnotes.core.domain.repository

import com.mapnotes.core.domain.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Repository abstraction for working with notes.
 *
 * The domain and presentation layers depend on this interface instead of a concrete
 * local database implementation.
 */
interface NoteRepository {

  /**
   * Observes all notes.
   */
  fun observeNotes(): Flow<List<Note>>

  /**
   * Observes a note by id.
   *
   * Emits null when the note does not exist.
   */
  fun observeNoteById(id: Long): Flow<Note?>

  /**
   * Returns a note by id.
   *
   * Returns null when the note does not exist.
   */
  suspend fun getNoteById(id: Long): Note?

  /**
   * Creates a new note.
   *
   * @return Id of the inserted note.
   */
  suspend fun insert(note: Note): Long

  /**
   * Creates multiple new notes.
   *
   * @return Ids of inserted notes.
   */
  suspend fun insertAll(notes: List<Note>): List<Long>

  /**
   * Updates an existing note.
   */
  suspend fun update(note: Note)

  /**
   * Deletes a note by id.
   */
  suspend fun deleteById(id: Long)

  /**
   * Replaces all user notes with default seed notes.
   */
  suspend fun resetToDefaults()
}