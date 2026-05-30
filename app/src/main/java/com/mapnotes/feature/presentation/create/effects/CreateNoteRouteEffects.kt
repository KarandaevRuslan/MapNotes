package com.mapnotes.feature.presentation.create.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.feature.presentation.create.state.CreateNoteFormViewModel

/**
 * Applies route-level effects for create/edit note flow.
 *
 * Effects handled here:
 * - loading edited note data into the form;
 * - requesting initial map focus after current location becomes available.
 *
 * @param editedNote Existing note when edit mode is active.
 * @param isEditMode Whether the screen is opened in edit mode.
 * @param initialSelectedPoint Point selected before opening the screen.
 * @param currentLocationPoint Current device location converted into a map point.
 * @param formState Mutable form state owned by the route.
 */
@Composable
internal fun CreateNoteRouteEffects(
  editedNote: Note?,
  isEditMode: Boolean,
  initialSelectedPoint: MapPoint?,
  currentLocationPoint: MapPoint?,
  formState: CreateNoteFormViewModel
) {
  ApplyEditedNoteEffect(
    editedNote = editedNote,
    formState = formState
  )

  RequestInitialCurrentLocationFocusEffect(
    isEditMode = isEditMode,
    initialSelectedPoint = initialSelectedPoint,
    currentLocationPoint = currentLocationPoint,
    formState = formState
  )
}

/**
 * Applies edited note data to the form once.
 */
@Composable
private fun ApplyEditedNoteEffect(
  editedNote: Note?,
  formState: CreateNoteFormViewModel
) {
  LaunchedEffect(editedNote) {
    formState.applyLoadedNoteIfNeeded(editedNote)
  }
}

/**
 * Requests map focus once current location becomes available in create mode.
 */
@Composable
private fun RequestInitialCurrentLocationFocusEffect(
  isEditMode: Boolean,
  initialSelectedPoint: MapPoint?,
  currentLocationPoint: MapPoint?,
  formState: CreateNoteFormViewModel
) {
  LaunchedEffect(currentLocationPoint) {
    if (
      shouldFocusCurrentLocation(
        isEditMode = isEditMode,
        initialSelectedPoint = initialSelectedPoint,
        selectedPoint = formState.selectedPoint,
        currentLocationPoint = currentLocationPoint
      )
    ) {
      formState.requestMapFocus()
    }
  }
}

/**
 * Determines whether current location should be focused automatically.
 */
private fun shouldFocusCurrentLocation(
  isEditMode: Boolean,
  initialSelectedPoint: MapPoint?,
  selectedPoint: MapPoint?,
  currentLocationPoint: MapPoint?
): Boolean {
  return !isEditMode &&
    initialSelectedPoint == null &&
    selectedPoint == null &&
    currentLocationPoint != null
}