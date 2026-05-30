package com.mapnotes.feature.presentation.create.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.util.mappers.toMapPoint
import com.mapnotes.core.util.other.withLatitude
import com.mapnotes.core.util.other.withLongitude

/**
 * ViewModel-backed mutable UI state for the create/edit note form.
 *
 * The state is backed by [androidx.lifecycle.SavedStateHandle], so it survives configuration changes
 * and keeps one shared form state between portrait and landscape layouts.
 */
class CreateNoteFormViewModel internal constructor(
  private val savedStateHandle: SavedStateHandle,
  initialSelectedPoint: MapPoint?
) : ViewModel() {

  init {
    initializeIfNeeded(initialSelectedPoint)
  }

  var title by mutableStateOf(
    savedStateHandle[CreateNoteFormSavedStateKeys.TITLE] ?: ""
  )
    private set

  var content by mutableStateOf(
    savedStateHandle[CreateNoteFormSavedStateKeys.CONTENT] ?: ""
  )
    private set

  var selectedPoint by mutableStateOf(
    restoreSelectedPoint()
  )
    private set

  var mapFocusRequest by mutableIntStateOf(
    savedStateHandle[CreateNoteFormSavedStateKeys.MAP_FOCUS_REQUEST] ?: 0
  )
    private set

  private var loadedNoteWasApplied: Boolean
    get() = savedStateHandle[CreateNoteFormSavedStateKeys.LOADED_NOTE_WAS_APPLIED] ?: false
    set(value) {
      savedStateHandle[CreateNoteFormSavedStateKeys.LOADED_NOTE_WAS_APPLIED] = value
    }

  fun onTitleChange(value: String) {
    title = value
    savedStateHandle[CreateNoteFormSavedStateKeys.TITLE] = value
  }

  fun onContentChange(value: String) {
    content = value
    savedStateHandle[CreateNoteFormSavedStateKeys.CONTENT] = value
  }

  fun onSelectedPointChange(point: MapPoint) {
    selectedPoint = point
    saveSelectedPoint(point)
  }

  fun onLatitudeChange(
    latitude: Double,
    fallbackLongitude: Double
  ) {
    val updatedPoint = selectedPoint.withLatitude(
      latitude = latitude,
      fallbackLongitude = fallbackLongitude
    )

    selectedPoint = updatedPoint
    saveSelectedPoint(updatedPoint)
  }

  fun onLongitudeChange(
    longitude: Double,
    fallbackLatitude: Double
  ) {
    val updatedPoint = selectedPoint.withLongitude(
      longitude = longitude,
      fallbackLatitude = fallbackLatitude
    )

    selectedPoint = updatedPoint
    saveSelectedPoint(updatedPoint)
  }

  fun useCurrentLocation() {
    clearSelectedPoint()
    requestMapFocus()
  }

  fun requestMapFocus() {
    mapFocusRequest = nextMapFocusRequest()
    savedStateHandle[CreateNoteFormSavedStateKeys.MAP_FOCUS_REQUEST] = mapFocusRequest
  }

  fun applyLoadedNoteIfNeeded(note: Note?) {
    if (!canApplyLoadedNote(note)) return

    applyLoadedNote(note!!)
    markLoadedNoteApplied()
    requestMapFocus()
  }

  fun effectivePoint(
    currentLocationPoint: MapPoint?
  ): MapPoint? {
    return selectedPoint ?: currentLocationPoint
  }

  private fun initializeIfNeeded(initialSelectedPoint: MapPoint?) {
    val wasInitialized = savedStateHandle[CreateNoteFormSavedStateKeys.INITIALIZED] ?: false
    if (wasInitialized) return

    saveSelectedPoint(initialSelectedPoint)
    savedStateHandle[CreateNoteFormSavedStateKeys.INITIALIZED] = true
  }

  private fun clearSelectedPoint() {
    selectedPoint = null
    saveSelectedPoint(null)
  }

  private fun nextMapFocusRequest(): Int {
    return mapFocusRequest + 1
  }

  private fun canApplyLoadedNote(note: Note?): Boolean {
    return note != null && !loadedNoteWasApplied
  }

  private fun applyLoadedNote(note: Note) {
    title = note.title
    content = note.content
    selectedPoint = note.toMapPoint()

    savedStateHandle[CreateNoteFormSavedStateKeys.TITLE] = title
    savedStateHandle[CreateNoteFormSavedStateKeys.CONTENT] = content
    saveSelectedPoint(selectedPoint)
  }

  private fun markLoadedNoteApplied() {
    loadedNoteWasApplied = true
  }

  private fun saveSelectedPoint(point: MapPoint?) {
    savedStateHandle[CreateNoteFormSavedStateKeys.HAS_SELECTED_POINT] = point != null

    if (point == null) {
      savedStateHandle.remove<Double>(CreateNoteFormSavedStateKeys.SELECTED_POINT_LATITUDE)
      savedStateHandle.remove<Double>(CreateNoteFormSavedStateKeys.SELECTED_POINT_LONGITUDE)
      return
    }

    savedStateHandle[CreateNoteFormSavedStateKeys.SELECTED_POINT_LATITUDE] = point.latitude
    savedStateHandle[CreateNoteFormSavedStateKeys.SELECTED_POINT_LONGITUDE] = point.longitude
  }

  private fun restoreSelectedPoint(): MapPoint? {
    val hasSelectedPoint =
      savedStateHandle[CreateNoteFormSavedStateKeys.HAS_SELECTED_POINT] ?: false
    if (!hasSelectedPoint) return null

    val latitude =
      savedStateHandle.get<Double>(CreateNoteFormSavedStateKeys.SELECTED_POINT_LATITUDE)
        ?: return null

    val longitude =
      savedStateHandle.get<Double>(CreateNoteFormSavedStateKeys.SELECTED_POINT_LONGITUDE)
        ?: return null

    return MapPoint(
      latitude = latitude,
      longitude = longitude
    )
  }
}