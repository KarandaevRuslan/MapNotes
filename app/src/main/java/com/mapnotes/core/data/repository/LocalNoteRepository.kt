package com.mapnotes.core.data.repository

import com.mapnotes.core.data.local.note.NoteDao
import com.mapnotes.core.data.local.note.toDomain
import com.mapnotes.core.data.local.note.toEntity
import com.mapnotes.core.data.local.note.DefaultNotesSeed
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Local Room-backed implementation of [NoteRepository].
 *
 * This class maps between Room entities and domain models so the rest of the app does not
 * depend on database-specific types.
 */
class LocalNoteRepository(
  private val noteDao: NoteDao
) : NoteRepository {

  /**
   * Observes all notes from the local database.
   */
  override fun observeNotes(): Flow<List<Note>> {
    return noteDao.observeNotes()
      .map { entities ->
        entities.map { entity -> entity.toDomain() }
      }
  }

  /**
   * Observes a single note from the local database.
   */
  override fun observeNoteById(id: Long): Flow<Note?> {
    return noteDao.observeNoteById(id)
      .map { entity -> entity?.toDomain() }
  }

  /**
   * Returns a note from the local database.
   */
  override suspend fun getNoteById(id: Long): Note? {
    return noteDao.getNoteById(id)?.toDomain()
  }

  /**
   * Inserts a note into the local database.
   */
  override suspend fun insert(note: Note): Long {
    return noteDao.insert(note.toEntity())
  }

  /**
   * Inserts multiple notes into the local database.
   */
  override suspend fun insertAll(notes: List<Note>): List<Long> {
    return noteDao.insertAll(
      notes.map { note -> note.toEntity() }
    )
  }

  /**
   * Updates a note in the local database.
   */
  override suspend fun update(note: Note) {
    noteDao.update(note.toEntity())
  }

  /**
   * Deletes a note by id from the local database.
   */
  override suspend fun deleteById(id: Long) {
    noteDao.deleteById(id)
  }

  /**
   * Replaces all notes with the default seed notes.
   */
  override suspend fun resetToDefaults() {
    noteDao.replaceAll(DefaultNotesSeed.create())
  }
}