package com.mapnotes.feature.presentation.view.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.util.mappers.toMapPoint
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.feature.ui.components.maps.MiniOsmMap

@Composable
internal fun ViewNoteLocationSection(
  note: Note,
  currentLocationState: LocationUiState,
  onMapFocusClick: () -> Unit
) {
  Text(
    text = "Location",
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
  )

  MiniOsmMap(
    selectedPoint = note.toMapPoint(),
    locationState = currentLocationState,
    showZoomControls = true,
    onFocusClick = onMapFocusClick
  )
}