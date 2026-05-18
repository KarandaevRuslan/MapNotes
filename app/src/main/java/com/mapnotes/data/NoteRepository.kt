package com.mapnotes.data

import com.mapnotes.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Repository for working with notes.
 * Abstracts the data source (Room DAO) from the ViewModel.
 */
class NoteRepository(private val noteDao: NoteDao) {

  /** Get all notes as a reactive flow. */
  fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

  /** Get a note by ID as a reactive flow. */
  fun getNoteById(id: Long): Flow<Note?> = noteDao.getNoteById(id)

  /** Create a new note. Returns the ID of the inserted record. */
  suspend fun insert(note: Note): Long = noteDao.insert(note)

  /** Update an existing note. */
  suspend fun update(note: Note) = noteDao.update(note)

  /** Delete a note by ID. */
  suspend fun deleteById(id: Long) = noteDao.deleteById(id)

  suspend fun resetToDefaults() {
    noteDao.replaceAll(DefaultNotes.create())
  }
}