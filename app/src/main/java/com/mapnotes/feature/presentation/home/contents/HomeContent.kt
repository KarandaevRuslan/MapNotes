package com.mapnotes.feature.presentation.home.contents

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mapnotes.app.adaptive_layout.AdaptiveLayoutType
import com.mapnotes.app.adaptive_layout.rememberAdaptiveLayoutType
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState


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

@SuppressLint("UnusedBoxWithConstraintsScope")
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

  BoxWithConstraints(
    modifier = modifier.fillMaxSize()
  ) {
    val layoutType = rememberAdaptiveLayoutType(
      maxWidth = maxWidth,
      maxHeight = maxHeight
    )

    when (layoutType) {
      AdaptiveLayoutType.SinglePane -> {
        HomeSinglePaneContent(
          notes = notes,
          locationState = locationState,
          weatherState = weatherState,
          deletingNoteIds = deletingNoteIds,
          onNoteClick = onNoteClick,
          onNoteExport = onNoteExport,
          onNoteDeleteRequest = ::requestNoteDelete,
          onNoteDeleteAnimationFinished = ::finishNoteDelete,
          onWeatherCardRetry = onWeatherCardRetry,
          modifier = Modifier.fillMaxSize()
        )
      }

      AdaptiveLayoutType.TwoPane -> {
        HomeTwoPaneContent(
          notes = notes,
          locationState = locationState,
          weatherState = weatherState,
          deletingNoteIds = deletingNoteIds,
          onNoteClick = onNoteClick,
          onNoteExport = onNoteExport,
          onNoteDeleteRequest = ::requestNoteDelete,
          onNoteDeleteAnimationFinished = ::finishNoteDelete,
          onWeatherCardRetry = onWeatherCardRetry,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}