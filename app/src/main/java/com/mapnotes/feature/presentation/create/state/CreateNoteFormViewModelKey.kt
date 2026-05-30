package com.mapnotes.feature.presentation.create.state

import com.mapnotes.core.domain.model.Note

internal fun createNoteFormViewModelKey(
  editedNote: Note?,
  prefilledLatitude: Double?,
  prefilledLongitude: Double?
): String {
  return if (editedNote != null) {
    "edit-note-form-${editedNote.id}"
  } else {
    "create-note-form-${prefilledLatitude.toKeyPart("no-lat")}-${prefilledLongitude.toKeyPart("no-lon")}"
  }
}

private fun Double?.toKeyPart(
  fallback: String
): String {
  return this?.toString() ?: fallback
}