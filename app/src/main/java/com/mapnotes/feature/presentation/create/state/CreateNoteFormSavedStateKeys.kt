package com.mapnotes.feature.presentation.create.state

internal object CreateNoteFormSavedStateKeys {
  const val INITIALIZED = "initialized"
  const val TITLE = "title"
  const val CONTENT = "content"
  const val HAS_SELECTED_POINT = "has_selected_point"
  const val SELECTED_POINT_LATITUDE = "selected_point_latitude"
  const val SELECTED_POINT_LONGITUDE = "selected_point_longitude"
  const val MAP_FOCUS_REQUEST = "map_focus_request"
  const val LOADED_NOTE_WAS_APPLIED = "loaded_note_was_applied"
}