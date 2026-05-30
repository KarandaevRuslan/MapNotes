package com.mapnotes.feature.presentation.create.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint

/**
 * Mutable UI state for the create/edit note form.
 *
 * This state contains only form-related data and actions:
 * - text fields;
 * - selected map point;
 * - map focus requests;
 * - applying edited note data.
 *
 * Persistence, location polling, permission handling, and navigation are intentionally
 * handled outside this class.
 */
class CreateNoteFormState(
  initialSelectedPoint: MapPoint?
) {
  var title by mutableStateOf("")
    private set

  var content by mutableStateOf("")
    private set

  var selectedPoint by mutableStateOf(initialSelectedPoint)
    private set

  var mapFocusRequest by mutableIntStateOf(0)
    private set

  private var loadedNoteWasApplied = false

  /**
   * Updates the title input value.
   */
  fun onTitleChange(value: String) {
    title = value
  }

  /**
   * Updates the content input value.
   */
  fun onContentChange(value: String) {
    content = value
  }

  /**
   * Updates the selected map point.
   */
  fun onSelectedPointChange(point: MapPoint) {
    selectedPoint = point
  }

  /**
   * Updates latitude while preserving the current or fallback longitude.
   */
  fun onLatitudeChange(
    latitude: Double,
    fallbackLongitude: Double
  ) {
    selectedPoint = selectedPoint.withLatitude(
      latitude = latitude,
      fallbackLongitude = fallbackLongitude
    )
  }

  /**
   * Updates longitude while preserving the current or fallback latitude.
   */
  fun onLongitudeChange(
    longitude: Double,
    fallbackLatitude: Double
  ) {
    selectedPoint = selectedPoint.withLongitude(
      longitude = longitude,
      fallbackLatitude = fallbackLatitude
    )
  }

  /**
   * Uses current device location as the note location.
   *
   * Manual point selection is cleared, so the effective point becomes the current
   * location point provided by the route.
   */
  fun useCurrentLocation() {
    clearSelectedPoint()
    requestMapFocus()
  }

  /**
   * Requests map focus by incrementing focus request counter.
   */
  fun requestMapFocus() {
    mapFocusRequest = nextMapFocusRequest()
  }

  /**
   * Applies loaded note data once when edit mode is active.
   */
  fun applyLoadedNoteIfNeeded(note: Note?) {
    if (!canApplyLoadedNote(note)) return

    applyLoadedNote(note!!)
    markLoadedNoteApplied()
    requestMapFocus()
  }

  /**
   * Returns selected point or current location point as a fallback.
   */
  fun effectivePoint(
    currentLocationPoint: MapPoint?
  ): MapPoint? {
    return selectedPoint ?: currentLocationPoint
  }

  private fun clearSelectedPoint() {
    selectedPoint = null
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
  }

  private fun markLoadedNoteApplied() {
    loadedNoteWasApplied = true
  }
}

/**
 * Creates and remembers create/edit note form state.
 *
 * @param initialSelectedPoint Point selected before opening the screen.
 * @return Remembered form state.
 */
@Composable
fun rememberCreateNoteFormState(
  initialSelectedPoint: MapPoint?
): CreateNoteFormState {
  return remember(initialSelectedPoint) {
    CreateNoteFormState(
      initialSelectedPoint = initialSelectedPoint
    )
  }
}

/**
 * Converts note coordinates to a map point.
 *
 * @return Map point based on note coordinates.
 */
private fun Note.toMapPoint(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}

/**
 * Returns a point with updated latitude.
 *
 * If the current point is null, fallback longitude is used.
 */
private fun MapPoint?.withLatitude(
  latitude: Double,
  fallbackLongitude: Double
): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = this?.longitude ?: fallbackLongitude
  )
}

/**
 * Returns a point with updated longitude.
 *
 * If the current point is null, fallback latitude is used.
 */
private fun MapPoint?.withLongitude(
  longitude: Double,
  fallbackLatitude: Double
): MapPoint {
  return MapPoint(
    latitude = this?.latitude ?: fallbackLatitude,
    longitude = longitude
  )
}