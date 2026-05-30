package com.mapnotes.feature.presentation.view.contents

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState
import com.mapnotes.feature.presentation.view.components.ViewNoteActions
import com.mapnotes.feature.presentation.view.components.ViewNoteContentSection
import com.mapnotes.feature.presentation.view.components.ViewNoteSupportingSection

@Composable
internal fun ViewNoteSinglePaneContent(
  note: Note,
  lastUpdatedText: String,
  noteLocationState: LocationUiState,
  currentLocationState: LocationUiState,
  noteWeatherState: WeatherUiState,
  onMapFocusClick: () -> Unit,
  onWeatherCardRetry: () -> Unit,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp)
  ) {
    ViewNoteContentSection(
      note = note,
      lastUpdatedText = lastUpdatedText,
    )

    ViewNoteSupportingSection(
      note = note,
      noteLocationState = noteLocationState,
      currentLocationState = currentLocationState,
      noteWeatherState = noteWeatherState,
      onMapFocusClick = onMapFocusClick,
      onWeatherCardRetry = onWeatherCardRetry
    )

    ViewNoteActions(
      onEditClick = onEditClick,
      onDeleteClick = onDeleteClick
    )
  }
}