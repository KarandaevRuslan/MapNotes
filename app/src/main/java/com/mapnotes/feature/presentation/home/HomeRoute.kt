package com.mapnotes.feature.presentation.home

import androidx.compose.runtime.Composable
import com.mapnotes.app.rememberMapNotesApp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.json.JSON_MIME_TYPE
import com.mapnotes.core.json.export_json.notes.buildNoteExportJson
import com.mapnotes.core.json.export_json.notes.buildExportFileName
import com.mapnotes.core.json.export_json.rememberDocumentExporter
import com.mapnotes.core.presentation.locationweather.rememberLocationWeatherController

/**
 * Route-level container for the home feature.
 *
 * This composable owns home-level side effects:
 * - location and weather controller setup;
 * - single note export flow;
 * - note deletion callback delegation.
 *
 * [HomeScreen] remains stateless and UI-only.
 *
 * @param notes Notes displayed on the home screen.
 * @param onNoteClick Called when a note should be opened.
 * @param onNoteDelete Called when a note should be deleted.
 */
@Composable
fun HomeRoute(
  notes: List<Note>,
  onNoteClick: (Long) -> Unit,
  onNoteDelete: (Long) -> Unit
) {
  val app = rememberMapNotesApp()

  val exportNote = rememberDocumentExporter<Note>(
    mimeType = JSON_MIME_TYPE,
    buildFileName = { note ->
      note.buildExportFileName()
    },
    buildContent = { note ->
      buildNoteExportJson(
        note = note,
        moshi = app.moshi
      )
    },
    successMessage = "Note exported."
  )

  val locationWeatherController = rememberLocationWeatherController(
    locationViewModelKey = HOME_LOCATION_VIEW_MODEL_KEY,
    permissionViewModelKey = HOME_PERMISSION_VIEW_MODEL_KEY,
    weatherViewModelKey = HOME_WEATHER_VIEW_MODEL_KEY,
    locationResolver = app.locationResolver,
    weatherProvider = app.weatherProvider,
    requestPermissionOnStart = true
  )

  HomeScreen(
    notes = notes,
    locationState = locationWeatherController.locationState,
    weatherState = locationWeatherController.weatherState,
    isPullRefreshing = locationWeatherController.isPullRefreshing,
    onNoteClick = onNoteClick,
    onNoteExport = exportNote,
    onNoteDelete = onNoteDelete,
    onPullRefresh = locationWeatherController::refresh,
    onWeatherCardRetry = locationWeatherController::retryWeather
  )
}