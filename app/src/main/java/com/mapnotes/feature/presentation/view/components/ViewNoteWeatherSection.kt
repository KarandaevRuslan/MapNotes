package com.mapnotes.feature.presentation.view.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState
import com.mapnotes.feature.ui.components.cards.WeatherCard

@Composable
internal fun ViewNoteWeatherSection(
  noteLocationState: LocationUiState,
  noteWeatherState: WeatherUiState,
  onRetry: () -> Unit
) {
  Text(
    text = "Weather at this location",
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
  )

  WeatherCard(
    locationState = noteLocationState,
    weatherState = noteWeatherState,
    onRetry = onRetry,
    compact = true
  )
}