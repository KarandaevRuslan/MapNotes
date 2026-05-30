package com.mapnotes.feature.presentation.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.feature.ui.components.maps.OsmMapView

/**
 * Map screen with an interactive OSM map and note markers.
 */
@Composable
fun MapScreen(
  notes: List<Note>,
  locationState: LocationUiState,
  focusRequest: Int,
  onFocusClick: () -> Unit,
  onMarkerClick: (Long) -> Unit,
  onLongPressCreateNote: (Double, Double) -> Unit
) {
  OsmMapView(
    notes = notes,
    locationState = locationState,
    modifier = Modifier.fillMaxSize(),
    focusRequest = focusRequest,
    onFocusClick = onFocusClick,
    onNoteMarkerClick = onMarkerClick,
    onLongPress = onLongPressCreateNote
  )
}