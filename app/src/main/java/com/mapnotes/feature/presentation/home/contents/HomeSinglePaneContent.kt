package com.mapnotes.feature.presentation.home.contents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState
import com.mapnotes.feature.presentation.home.components.HomeNotesHeader
import com.mapnotes.feature.presentation.home.components.homeNoteItems
import com.mapnotes.feature.ui.components.cards.WeatherCard

@Composable
internal fun HomeSinglePaneContent(
  notes: List<Note>,
  locationState: LocationUiState,
  weatherState: WeatherUiState,
  deletingNoteIds: Set<Long>,
  onNoteClick: (Long) -> Unit,
  onNoteExport: (Note) -> Unit,
  onNoteDeleteRequest: (Long) -> Unit,
  onNoteDeleteAnimationFinished: (Long) -> Unit,
  onWeatherCardRetry: () -> Unit,
  modifier: Modifier = Modifier
) {
  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(
      horizontal = 16.dp,
      vertical = 8.dp
    ),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      WeatherCard(
        locationState = locationState,
        weatherState = weatherState,
        onRetry = onWeatherCardRetry
      )
    }

    item {
      HomeNotesHeader()
    }

    homeNoteItems(
      notes = notes,
      deletingNoteIds = deletingNoteIds,
      onNoteClick = onNoteClick,
      onNoteExport = onNoteExport,
      onNoteDeleteRequest = onNoteDeleteRequest,
      onNoteDeleteAnimationFinished = onNoteDeleteAnimationFinished
    )
  }
}