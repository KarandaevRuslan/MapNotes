package com.mapnotes.core.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.repository.NoteRepository
import com.mapnotes.core.presentation.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val NotesSharingTimeoutMillis = 5_000L

/**
 * ViewModel for managing notes.
 *
 * Exposes a reactive list of notes and handles note creation, updates, deletion,
 * and resetting notes to seed defaults.
 */
class NotesViewModel(
  private val noteRepository: NoteRepository
) : ViewModel() {

  /**
   * Reactive list of all notes.
   */
  val notes: StateFlow<List<Note>> = noteRepository.observeNotes()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Companion.WhileSubscribed(NotesSharingTimeoutMillis),
      initialValue = emptyList()
    )

  /**
   * Returns a note by id.
   */
  fun getNoteById(
    id: Long,
    onResult: (Note?) -> Unit
  ) {
    viewModelScope.launch {
      onResult(noteRepository.getNoteById(id))
    }
  }

  /**
   * Creates a new note.
   */
  fun addNote(
    title: String,
    content: String,
    latitude: Double,
    longitude: Double
  ) {
    viewModelScope.launch {
      noteRepository.insert(
        Note(
          title = title,
          content = content,
          lastUpdatedAtMillis = System.currentTimeMillis(),
          latitude = latitude,
          longitude = longitude
        )
      )
    }
  }

  /**
   * Updates an existing note and refreshes its last-updated timestamp.
   */
  fun updateNote(note: Note) {
    viewModelScope.launch {
      noteRepository.update(
        note.copy(
          lastUpdatedAtMillis = System.currentTimeMillis()
        )
      )
    }
  }

  /**
   * Deletes a note by id.
   */
  fun deleteNote(id: Long) {
    viewModelScope.launch {
      noteRepository.deleteById(id)
    }
  }

  /**
   * Observes a note by id.
   */
  fun observeNoteById(id: Long) = noteRepository.observeNoteById(id)

  /**
   * Replaces all notes with default seed notes.
   */
  fun resetToDefaults() {
    viewModelScope.launch {
      noteRepository.resetToDefaults()
    }
  }

  companion object {

    /**
     * Creates a factory for [NotesViewModel].
     */
    fun factory(
      noteRepository: NoteRepository
    ): ViewModelProvider.Factory {
      return viewModelFactory {
        NotesViewModel(noteRepository)
      }
    }
  }
}