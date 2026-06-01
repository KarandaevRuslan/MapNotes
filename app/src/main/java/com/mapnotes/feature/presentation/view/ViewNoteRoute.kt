package com.mapnotes.feature.presentation.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mapnotes.app.rememberMapNotesApp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.locationweather.rememberLocationWeatherController
import com.mapnotes.core.presentation.map.rememberMapLocationController
import com.mapnotes.core.presentation.persisted.PersistedAppStateViewModel
import com.mapnotes.core.presentation.settings.SettingsViewModel
import com.mapnotes.feature.presentation.view.dialogs.ViewNoteDeleteDialogHost

/**
 * Route-level container for the note details screen.
 *
 * This composable wires together:
 *
 * - note coordinate location/weather controller;
 * - current device map-location controller for the current-location marker;
 * - screen callbacks;
 * - delete confirmation dialog.
 *
 * The viewed note location is used for weather and map focus.
 * Current device location is used only as an additional marker on the map.
 */
@Composable
fun ViewNoteRoute(
  note: Note?,
  persistedAppStateViewModel: PersistedAppStateViewModel,
  onBackClick: () -> Unit,
  onEditClick: (Long) -> Unit,
  onDeleteClick: (Long) -> Unit
) {
  val currentNote = note

  if (currentNote == null) {
    ViewNoteLoadingContent()
    return
  }

  var showDeleteDialog by remember(currentNote.id) {
    mutableStateOf(false)
  }

  val app = rememberMapNotesApp()

  val noteLocationWeatherController = rememberLocationWeatherController(
    locationViewModelKey = "location-note-${currentNote.id}",
    weatherViewModelKey = "weather-note-${currentNote.id}",
    latitude = currentNote.latitude,
    longitude = currentNote.longitude,
    placeNameProvider = app.placeNameProvider,
    weatherProvider = app.weatherProvider
  )

  val currentMapLocationController = rememberMapLocationController(
    locationViewModelKey = "current-location-note-${currentNote.id}",
    permissionViewModelKey = "current-location-permission-note-${currentNote.id}",
    locationResolver = app.locationResolver,
    persistedAppStateViewModel = persistedAppStateViewModel,
    requestPermissionOnStart = false,
    enablePolling = true
  )

  ViewNoteScreen(
    note = currentNote,
    noteLocationState = noteLocationWeatherController.locationState,
    currentLocationState = currentMapLocationController.locationState,
    noteWeatherState = noteLocationWeatherController.weatherState,
    isPullRefreshing = noteLocationWeatherController.isPullRefreshing,
    onPullRefresh = noteLocationWeatherController::refresh,
    onMapFocusClick = currentMapLocationController::focusLocation,
    onWeatherCardRetry = noteLocationWeatherController::retryWeather,
    onEditClick = {
      onEditClick(currentNote.id)
    },
    onDeleteClick = {
      showDeleteDialog = true
    },
    onBackClick = onBackClick
  )

  ViewNoteDeleteDialogHost(
    showDeleteDialog = showDeleteDialog,
    noteTitle = currentNote.title,
    onDismiss = {
      showDeleteDialog = false
    },
    onConfirm = {
      val idToDelete = currentNote.id

      showDeleteDialog = false
      onBackClick()
      onDeleteClick(idToDelete)
    }
  )
}

@Composable
private fun ViewNoteLoadingContent() {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
  ) {
    CircularProgressIndicator()
  }
}