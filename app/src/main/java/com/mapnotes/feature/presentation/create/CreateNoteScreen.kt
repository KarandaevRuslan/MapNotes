package com.mapnotes.feature.presentation.create

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapnotes.app.adaptive_layout.AdaptiveLayoutType
import com.mapnotes.app.adaptive_layout.rememberAdaptiveLayoutType
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.feature.presentation.create.contents.CreateNoteSinglePaneContent
import com.mapnotes.feature.presentation.create.contents.CreateNoteTwoPaneContent

/**
 * Stateless create/edit note screen UI.
 *
 * This composable does not own side effects:
 * - it does not create location controllers;
 * - it does not poll location directly;
 * - it does not read or write notes through ViewModel;
 * - it does not decide whether the screen is in create or edit mode.
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun CreateNoteScreen(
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
  BoxWithConstraints(
    modifier = modifier.fillMaxSize()
  ) {
    val layoutType = rememberAdaptiveLayoutType(
      maxWidth = maxWidth,
      maxHeight = maxHeight
    )

    when (layoutType) {
      AdaptiveLayoutType.SinglePane -> {
        CreateNoteSinglePaneContent(
          title = title,
          content = content,
          selectedPoint = selectedPoint,
          locationState = locationState,
          mapFocusRequest = mapFocusRequest,
          canSave = canSave,
          onTitleChange = onTitleChange,
          onContentChange = onContentChange,
          onMapFocusClick = onMapFocusClick,
          onUseCurrentLocationClick = onUseCurrentLocationClick,
          onSelectedPointChange = onSelectedPointChange,
          onLatitudeChange = onLatitudeChange,
          onLongitudeChange = onLongitudeChange,
          onSaveClick = onSaveClick,
          modifier = Modifier.fillMaxSize()
        )
      }

      AdaptiveLayoutType.TwoPane -> {
        CreateNoteTwoPaneContent(
          title = title,
          content = content,
          selectedPoint = selectedPoint,
          locationState = locationState,
          mapFocusRequest = mapFocusRequest,
          canSave = canSave,
          isEditMode = isEditMode,
          onTitleChange = onTitleChange,
          onContentChange = onContentChange,
          onMapFocusClick = onMapFocusClick,
          onUseCurrentLocationClick = onUseCurrentLocationClick,
          onSelectedPointChange = onSelectedPointChange,
          onLatitudeChange = onLatitudeChange,
          onLongitudeChange = onLongitudeChange,
          onSaveClick = onSaveClick,
          onBackClick = onBackClick,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}