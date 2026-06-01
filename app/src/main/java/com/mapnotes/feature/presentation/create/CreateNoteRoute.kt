package com.mapnotes.feature.presentation.create

import androidx.compose.runtime.Composable
import com.mapnotes.app.rememberMapNotesApp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.notes.NotesViewModel
import com.mapnotes.core.presentation.persisted.PersistedAppStateViewModel
import com.mapnotes.core.presentation.settings.SettingsViewModel
import com.mapnotes.feature.presentation.create.effects.CreateNoteRouteEffects
import com.mapnotes.feature.presentation.create.location.rememberCreateNoteMapLocationController
import com.mapnotes.feature.presentation.create.save.saveNote
import com.mapnotes.feature.presentation.create.state.canSaveCreateNote
import com.mapnotes.feature.presentation.create.state.createNoteFormViewModelKey
import com.mapnotes.feature.presentation.create.state.rememberCreateNoteFormViewModel
import com.mapnotes.feature.presentation.create.state.rememberInitialSelectedPoint
import com.mapnotes.feature.ui.components.maps.currentLocationPoint

/**
 * Route-level container for the create/edit note feature.
 *
 * This composable owns feature side effects:
 * - creating the map location controller;
 * - polling current location;
 * - applying edited note data to form state;
 * - focusing the map when location becomes available;
 * - saving notes through [NotesViewModel].
 *
 * [CreateNoteScreen] remains a stateless UI-only composable.
 *
 * @param notesViewModel ViewModel used to create or update notes.
 * @param persistedAppStateViewModel ViewModel used by map location controller for location fallback.
 * @param editedNote Existing note when the screen is opened in edit mode.
 * @param prefilledLatitude Latitude selected from the map long press flow.
 * @param prefilledLongitude Longitude selected from the map long press flow.
 * @param onBackClick Called after successful save or when the caller wants to leave the screen.
 */
@Composable
fun CreateNoteRoute(
  notesViewModel: NotesViewModel,
  persistedAppStateViewModel: PersistedAppStateViewModel,
  editedNote: Note? = null,
  prefilledLatitude: Double? = null,
  prefilledLongitude: Double? = null,
  onBackClick: () -> Unit
) {
  val app = rememberMapNotesApp()
  val isEditMode = editedNote != null

  val initialSelectedPoint = rememberInitialSelectedPoint(
    latitude = prefilledLatitude,
    longitude = prefilledLongitude
  )

  val formViewModelKey = createNoteFormViewModelKey(
    editedNote = editedNote,
    prefilledLatitude = prefilledLatitude,
    prefilledLongitude = prefilledLongitude
  )

  val formState = rememberCreateNoteFormViewModel(
    initialSelectedPoint = initialSelectedPoint,
    viewModelKey = formViewModelKey
  )

  val locationController = rememberCreateNoteMapLocationController(
    locationResolver = app.locationResolver,
    persistedAppStateViewModel = persistedAppStateViewModel,
    isEditMode = isEditMode,
    initialSelectedPoint = initialSelectedPoint
  )

  val currentLocationPoint = locationController.locationState.currentLocationPoint
  val effectivePoint = formState.effectivePoint(currentLocationPoint)

  CreateNoteRouteEffects(
    editedNote = editedNote,
    isEditMode = isEditMode,
    initialSelectedPoint = initialSelectedPoint,
    currentLocationPoint = currentLocationPoint,
    formState = formState
  )

  CreateNoteScreen(
    title = formState.title,
    content = formState.content,
    selectedPoint = formState.selectedPoint,
    locationState = locationController.locationState,
    mapFocusRequest = formState.mapFocusRequest,
    canSave = canSaveCreateNote(
      title = formState.title,
      effectivePoint = effectivePoint,
      isEditMode = isEditMode,
      editedNote = editedNote
    ),
    isEditMode = isEditMode,
    onTitleChange = formState::onTitleChange,
    onContentChange = formState::onContentChange,
    onMapFocusClick = {
      // Current location poll
      locationController.focusLocation()
    },
    onUseCurrentLocationClick = {
      formState.useCurrentLocation()
      // Current location poll
      locationController.focusLocation()
    },
    onSelectedPointChange = formState::onSelectedPointChange,
    onLatitudeChange = formState::onLatitudeChange,
    onLongitudeChange = formState::onLongitudeChange,
    onSaveClick = {
      val point = formState.effectivePoint(currentLocationPoint)
        ?: return@CreateNoteScreen

      saveNote(
        notesViewModel = notesViewModel,
        editedNote = editedNote,
        title = formState.title,
        content = formState.content,
        point = point
      )

      onBackClick()
    },
    onBackClick = onBackClick
  )
}