package com.mapnotes.feature.presentation.create.save

import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.presentation.notes.NotesViewModel

/**
 * Saves form data as a new note or updates an existing note.
 *
 * @param notesViewModel ViewModel used to persist note changes.
 * @param editedNote Existing note when edit mode is active.
 * @param title Raw title input value.
 * @param content Raw content input value.
 * @param point Selected or current map point.
 */
internal fun saveNote(
  notesViewModel: NotesViewModel,
  editedNote: Note?,
  title: String,
  content: String,
  point: MapPoint
) {
  val trimmedTitle = title.trim()
  val trimmedContent = content.trim()

  if (editedNote != null) {
    notesViewModel.updateNote(
      editedNote.copy(
        title = trimmedTitle,
        content = trimmedContent,
        latitude = point.latitude,
        longitude = point.longitude
      )
    )
  } else {
    notesViewModel.addNote(
      title = trimmedTitle,
      content = trimmedContent,
      latitude = point.latitude,
      longitude = point.longitude
    )
  }
}