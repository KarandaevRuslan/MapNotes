package com.mapnotes.feature.presentation.view.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState

@Composable
internal fun ViewNoteSupportingSection(
  note: Note,
  noteLocationState: LocationUiState,
  currentLocationState: LocationUiState,
  noteWeatherState: WeatherUiState,
  onMapFocusClick: () -> Unit,
  onWeatherCardRetry: () -> Unit,
  modifier: Modifier = Modifier
) {
  androidx.compose.foundation.layout.Column(
    modifier = modifier
  ) {
    ViewNoteLocationSection(
      note = note,
      currentLocationState = currentLocationState,
      onMapFocusClick = onMapFocusClick
    )

    ViewNoteWeatherSection(
      noteLocationState = noteLocationState,
      noteWeatherState = noteWeatherState,
      onRetry = onWeatherCardRetry
    )
  }
}