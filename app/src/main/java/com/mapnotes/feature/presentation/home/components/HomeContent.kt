package com.mapnotes.feature.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState
import com.mapnotes.feature.ui.components.cards.WeatherCard

/**
 * Main scrollable home content.
 *
 * Owns only list-local UI state, such as notes currently playing delete animation.
 *
 * @param notes Notes displayed in the list.
 * @param locationState Current location UI state.
 * @param weatherState Current weather UI state.
 * @param onNoteClick Called when a note card is clicked.
 * @param onNoteExport Called when a note export swipe action is triggered.
 * @param onNoteDelete Called after a note delete animation finishes.
 * @param onWeatherCardRetry Called when the user retries weather loading.
 * @param modifier Modifier applied to the lazy list.
 */
@Composable
internal fun HomeContent(
  notes: List<Note>,
  locationState: LocationUiState,
  weatherState: WeatherUiState,
  onNoteClick: (Long) -> Unit,
  onNoteExport: (Note) -> Unit,
  onNoteDelete: (Long) -> Unit,
  onWeatherCardRetry: () -> Unit,
  modifier: Modifier = Modifier
) {
  var deletingNoteIds by remember {
    mutableStateOf<Set<Long>>(emptySet())
  }

  fun requestNoteDelete(noteId: Long) {
    if (!deletingNoteIds.contains(noteId)) {
      deletingNoteIds = deletingNoteIds + noteId
    }
  }

  fun finishNoteDelete(noteId: Long) {
    onNoteDelete(noteId)
    deletingNoteIds = deletingNoteIds - noteId
  }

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

    items(
      items = notes,
      key = { note -> note.id }
    ) { note ->
      AnimatedNoteCard(
        note = note,
        isDeleting = deletingNoteIds.contains(note.id),
        onClick = {
          onNoteClick(note.id)
        },
        onExport = {
          onNoteExport(note)
        },
        onDeleteRequest = {
          requestNoteDelete(note.id)
        },
        onDeleteAnimationFinished = {
          finishNoteDelete(note.id)
        }
      )
    }
  }
}