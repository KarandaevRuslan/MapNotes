package com.mapnotes.feature.ui.components.maps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.ui.components.map.AdaptiveOsmMap
import com.mapnotes.core.ui.components.map.controls.model.OsmMapControls
import com.mapnotes.core.ui.components.map.controls.model.OsmMapInteractions
import com.mapnotes.core.ui.components.map.viewport.OsmMapViewport
import org.osmdroid.views.MapView
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.mapnotes.core.util.toast

/**
 * Full-size interactive map for browsing notes.
 *
 * This legacy-compatible wrapper maps the existing note-map API onto [AdaptiveOsmMap].
 * Current location is provided through [LocationUiState], so this composable only renders
 * the state and does not resolve location by itself.
 *
 * Location updates and camera focus are intentionally separated: location polling may
 * update the current-location marker, while [focusRequest] controls when the camera
 * should move to the current location.
 */
@Composable
fun OsmMapView(
  notes: List<Note>,
  locationState: LocationUiState,
  modifier: Modifier = Modifier,
  focusRequest: Int = 0,
  showCurrentLocationButton: Boolean = true,
  showZoomControls: Boolean = true,
  onFocusClick: (() -> Unit)? = null,
  onNoteMarkerClick: (Long) -> Unit = {},
  onLongPress: (Double, Double) -> Unit = { _, _ -> },
  mapRef: (MapView) -> Unit = {}
) {
  val currentLocationPoint = locationState.currentLocationPoint

//  val context = LocalContext.current
//
//  LaunchedEffect(focusRequest) {
//    if (focusRequest > 0) {
//      context.toast(
//        "Focus request: $focusRequest, target: " +
//          if (currentLocationPoint != null) {
//            "${currentLocationPoint.latitude}, ${currentLocationPoint.longitude}"
//          } else {
//            "null"
//          }
//      )
//    }
//  }

  val markers = remember(
    notes,
    currentLocationPoint
  ) {
    buildBrowseMapMarkers(
      notes = notes,
      currentLocationPoint = currentLocationPoint
    )
  }



  AdaptiveOsmMap(
    markers = markers,
    modifier = modifier,
    viewport = OsmMapViewport.Fill,
    controls = OsmMapControls(
      showZoomControls = showZoomControls,
      showFocusButton = showCurrentLocationButton,
      focusButtonText = "⌖",
      onFocusClick = onFocusClick
    ),
    interactions = OsmMapInteractions(
      onLongPress = { point ->
        onLongPress(point.latitude, point.longitude)
      },
      onMarkerClick = { markerId ->
        markerId.toNoteIdOrNull()?.let(onNoteMarkerClick)
      }
    ),
    focusTarget = currentLocationPoint,
    focusRequest = focusRequest,
    isLoading = locationState.isInitialLocationLoading,
    mapRef = mapRef
  )
}