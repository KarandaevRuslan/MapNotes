package com.mapnotes.feature.presentation.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState
import com.mapnotes.core.util.formatLastUpdatedAt

/**
 * Note details screen: note content, mini map, and weather for the note location.
 *
 * This screen is UI-only. It does not create ViewModels and does not orchestrate
 * location/weather loading.
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ViewNoteScreen(
  note: Note,
  noteLocationState: LocationUiState,
  currentLocationState: LocationUiState,
  noteWeatherState: WeatherUiState,
  isPullRefreshing: Boolean,
  onPullRefresh: () -> Unit,
  onMapFocusClick: () -> Unit,
  onWeatherCardRetry: () -> Unit,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit
) {
  val pullRefreshState = rememberPullRefreshState(
    refreshing = isPullRefreshing,
    onRefresh = onPullRefresh
  )

  val lastUpdatedText = remember(note.lastUpdatedAtMillis) {
    formatLastUpdatedAt(note.lastUpdatedAtMillis)
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .pullRefresh(pullRefreshState)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
      LastUpdatedRow(
        text = lastUpdatedText
      )

      Text(
        text = note.content,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 16.dp)
      )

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

      ViewNoteActions(
        onEditClick = onEditClick,
        onDeleteClick = onDeleteClick
      )
    }

    PullRefreshIndicator(
      refreshing = isPullRefreshing,
      state = pullRefreshState,
      modifier = Modifier.align(Alignment.TopCenter)
    )
  }
}

@Composable
private fun LastUpdatedRow(
  text: String
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Icon(
      imageVector = Icons.Default.AccessTime,
      contentDescription = null,
      modifier = Modifier.size(16.dp),
      tint = MaterialTheme.colorScheme.outline
    )

    Text(
      text = "Updated: $text",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.outline
    )
  }
}