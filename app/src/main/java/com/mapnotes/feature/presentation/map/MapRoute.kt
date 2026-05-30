package com.mapnotes.feature.presentation.map

import androidx.compose.runtime.Composable
import com.mapnotes.app.rememberMapNotesApp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.map.rememberMapLocationController
import com.mapnotes.core.presentation.settings.SettingsViewModel

@Composable
fun MapRoute(
  notes: List<Note>,
  settingsViewModel: SettingsViewModel,
  onMarkerClick: (Long) -> Unit,
  onLongPressCreateNote: (Double, Double) -> Unit
) {
  val app = rememberMapNotesApp()

  val mapLocationController = rememberMapLocationController(
    locationViewModelKey = "location-map",
    permissionViewModelKey = "location-permission-map",
    locationResolver = app.locationResolver,
    settingsViewModel = settingsViewModel,
    requestPermissionOnStart = false,
    enablePolling = true
  )

  MapScreen(
    notes = notes,
    locationState = mapLocationController.locationState,
    focusRequest = mapLocationController.focusRequest,
    onFocusClick = mapLocationController::focusLocation,
    onMarkerClick = onMarkerClick,
    onLongPressCreateNote = onLongPressCreateNote
  )
}