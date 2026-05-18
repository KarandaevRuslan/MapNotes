package com.mapnotes.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapnotes.components.OsmMapView
import com.mapnotes.model.Note

/**
 * Map screen with an interactive OSM map and note markers.
 */
@Composable
fun MapScreen(
  notes: List<Note>,
  onMarkerClick: (Long) -> Unit,
  onLongPressCreateNote: (Double, Double) -> Unit
) {
  OsmMapView(
    notes = notes,
    modifier = Modifier.fillMaxSize(),
    onNoteMarkerClick = onMarkerClick,
    onLongPress = onLongPressCreateNote
  )
}