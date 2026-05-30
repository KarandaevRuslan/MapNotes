package com.mapnotes.feature.presentation.create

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

/**
 * Stateless create/edit note screen UI.
 *
 * This composable does not own side effects:
 * - it does not create location controllers;
 * - it does not poll location directly;
 * - it does not read or write notes through ViewModel;
 * - it does not decide whether the screen is in create or edit mode.
 *
 * @param title Current title input value.
 * @param content Current note content input value.
 * @param selectedPoint Manually selected point, if any.
 * @param locationState Current location UI state.
 * @param mapFocusRequest Counter used to request map focus.
 * @param canSave Whether save action is currently available.
 * @param onTitleChange Called when title input changes.
 * @param onContentChange Called when content input changes.
 * @param onMapFocusClick Called when the map focus button is clicked.
 * @param onUseCurrentLocationClick Called when current location should be used as note location.
 * @param onSelectedPointChange Called when user selects a point on the map.
 * @param onLatitudeChange Called when latitude picker value changes.
 * @param onLongitudeChange Called when longitude picker value changes.
 * @param onSaveClick Called when the save button is clicked.
 * @param modifier Modifier applied to the screen root.
 */
@Composable
fun CreateNoteScreen(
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