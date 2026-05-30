package com.mapnotes.feature.presentation.create.state

import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint

/**
 * Checks whether the current form can be saved.
 *
 * @param title Current title value.
 * @param effectivePoint Selected point or current location point.
 * @param isEditMode Whether the screen is opened in edit mode.
 * @param editedNote Existing note when edit mode is active.
 * @return True when save action should be enabled.
 */
internal fun canSaveCreateNote(
  title: String,
  effectivePoint: MapPoint?,
  isEditMode: Boolean,
  editedNote: Note?
): Boolean {
  return title.isNotBlank() &&
    effectivePoint != null &&
    (!isEditMode || editedNote != null)
}