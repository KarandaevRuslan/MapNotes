package com.mapnotes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mapnotes.data.NoteRepository
import com.mapnotes.model.Note
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for managing notes.
 * Provides a reactive list of notes and CRUD methods.
 */
class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

  /** Reactive list of all notes from the database. */
  val notes: StateFlow<List<Note>> = repository.getAllNotes()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  /** Create a new note. */
  fun addNote(
    title: String,
    content: String,
    latitude: Double,
    longitude: Double
  ) {
    viewModelScope.launch {
      val note = Note(
        title = title,
        content = content,
        lastUpdatedAtMillis = System.currentTimeMillis(),
        latitude = latitude,
        longitude = longitude
      )

      repository.insert(note)
    }
  }

  /** Update an existing note. */
  fun updateNote(note: Note) {
    viewModelScope.launch {
      repository.update(
        note.copy(
          lastUpdatedAtMillis = System.currentTimeMillis()
        )
      )
    }
  }

  /** Delete a note by ID. */
  fun deleteNote(id: Long) {
    viewModelScope.launch {
      repository.deleteById(id)
    }
  }

  /** Get a note by ID as a reactive stream. */
  fun getNoteById(id: Long) = repository.getNoteById(id)

  /**
   * Factory for creating NoteViewModel with a NoteRepository dependency.
   */
  class Factory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
        @Suppress("UNCHECKED_CAST")
        return NoteViewModel(repository) as T
      }

      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}