package com.mapnotes.feature.ui.components.maps

import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.ui.components.map.marker.model.OsmMarkerKind
import com.mapnotes.core.ui.components.map.marker.model.OsmMarkerSpec
import com.mapnotes.core.ui.components.map.marker.utils.noteSnippet

internal fun buildBrowseMapMarkers(
  notes: List<Note>,
  currentLocationPoint: MapPoint?
): List<OsmMarkerSpec> {
  return buildList {
    addNoteMarkers(notes = notes)

    currentLocationPoint?.let { point ->
      addCurrentLocationMarker(point = point)
    }
  }
}

internal fun buildMiniMapMarkers(
  selectedPoint: MapPoint?,
  currentLocationPoint: MapPoint?
): List<OsmMarkerSpec> {
  return buildList {
    currentLocationPoint?.let { point ->
      addCurrentLocationMarker(point = point)
    }

    selectedPoint?.let { point ->
      addSelectedLocationMarker(point = point)
    }
  }
}

private fun MutableList<OsmMarkerSpec>.addNoteMarkers(
  notes: List<Note>
) {
  notes.forEach { note ->
    add(
      OsmMarkerSpec(
        id = noteMarkerId(note.id),
        point = MapPoint(
          latitude = note.latitude,
          longitude = note.longitude
        ),
        kind = OsmMarkerKind.Note,
        title = note.title,
        snippet = noteSnippet(note.content),
        clickable = true
      )
    )
  }
}

private fun MutableList<OsmMarkerSpec>.addCurrentLocationMarker(
  point: MapPoint
) {
  add(
    OsmMarkerSpec(
      id = CURRENT_LOCATION_MARKER_ID,
      point = point,
      kind = OsmMarkerKind.Current,
      title = "Current location"
    )
  )
}

private fun MutableList<OsmMarkerSpec>.addSelectedLocationMarker(
  point: MapPoint
) {
  add(
    OsmMarkerSpec(
      id = SELECTED_LOCATION_MARKER_ID,
      point = point,
      kind = OsmMarkerKind.Selected,
      title = "Selected location"
    )
  )
}