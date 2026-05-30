package com.mapnotes.feature.presentation.create.contents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.feature.presentation.create.components.CreateNoteContentField
import com.mapnotes.feature.presentation.create.components.CreateNoteHeader
import com.mapnotes.feature.presentation.create.components.CreateNoteLocationSection
import com.mapnotes.feature.presentation.create.components.CreateNoteSaveButton
import com.mapnotes.feature.presentation.create.components.CreateNoteTitleField

@Composable
internal fun CreateNoteTwoPaneContent(
  title: String,
  content: String,
  selectedPoint: MapPoint?,
  locationState: LocationUiState,
  mapFocusRequest: Int,
  canSave: Boolean,
  isEditMode: Boolean,
  onTitleChange: (String) -> Unit,
  onContentChange: (String) -> Unit,
  onMapFocusClick: () -> Unit,
  onUseCurrentLocationClick: () -> Unit,
  onSelectedPointChange: (MapPoint) -> Unit,
  onLatitudeChange: (Double, Double) -> Unit,
  onLongitudeChange: (Double, Double) -> Unit,
  onSaveClick: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.padding(horizontal = 16.dp, vertical = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
      CreateNoteHeader(
        title = if (isEditMode) "Edit note" else "New note",
        onBackClick = onBackClick
      )

      CreateNoteTitleField(
        value = title,
        onValueChange = onTitleChange
      )

      CreateNoteContentField(
        value = content,
        onValueChange = onContentChange
      )

      CreateNoteSaveButton(
        enabled = canSave,
        onClick = onSaveClick
      )
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .verticalScroll(rememberScrollState())
    ) {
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
    }
  }
}