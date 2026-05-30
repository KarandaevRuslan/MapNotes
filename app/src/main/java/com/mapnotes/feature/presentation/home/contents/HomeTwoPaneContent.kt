package com.mapnotes.feature.presentation.home.contents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
internal fun HomeTwoPaneContent(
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
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight(),
      contentPadding = PaddingValues(
        start = 16.dp,
        top = 16.dp,
        bottom = 16.dp
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        Text(
          text = "Map Notes",
          style = MaterialTheme.typography.headlineLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
      }

      item {
        WeatherCard(
          locationState = locationState,
          weatherState = weatherState,
          onRetry = onWeatherCardRetry
        )
      }
    }

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight(),
      contentPadding = PaddingValues(
        top = 16.dp,
        end = 16.dp,
        bottom = 16.dp
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
}