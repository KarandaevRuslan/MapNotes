package com.mapnotes.feature.presentation.create.contents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.feature.presentation.create.components.CreateNoteContentField
import com.mapnotes.feature.presentation.create.components.CreateNoteLocationSection
import com.mapnotes.feature.presentation.create.components.CreateNoteSaveButton
import com.mapnotes.feature.presentation.create.components.CreateNoteTitleField

@Composable
internal fun CreateNoteSinglePaneContent(
  title: String,
  content: String,
  selectedPoint: MapPoint?,
  locationState: LocationUiState,
  mapFocusRequest: Int,
  canSave: Boolean,
  onTitleChange: (String) -> Unit,
  onContentChange: (String) -> Unit,
  onMapFocusClick: () -> Unit,
  onUseCurrentLocationClick: () -> Unit,
  onSelectedPointChange: (MapPoint) -> Unit,
  onLatitudeChange: (Double, Double) -> Unit,
  onLongitudeChange: (Double, Double) -> Unit,
  onSaveClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp)
  ) {
    CreateNoteTitleField(
      value = title,
      onValueChange = onTitleChange
    )

    CreateNoteContentField(
      value = content,
      onValueChange = onContentChange
    )

    CreateNoteLocationSection(
      selectedPoint = selectedPoint,
      locationState = locationState,
      focusRequest = mapFocusRequest,
      onMapFocusClick = onMapFocusClick,
      onUseCurrentLocationClick = onUseCurrentLocationClick,
      onSelectedPointChange = onSelectedPointChange,
      onLatitudeChange = onLatitudeChange,
      onLongitudeChange = onLongitudeChange
    )

    CreateNoteSaveButton(
      enabled = canSave,
      onClick = onSaveClick
    )
  }
}