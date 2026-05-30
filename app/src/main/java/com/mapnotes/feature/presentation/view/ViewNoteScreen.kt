package com.mapnotes.feature.presentation.view

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mapnotes.app.adaptive_layout.AdaptiveLayoutType
import com.mapnotes.app.adaptive_layout.rememberAdaptiveLayoutType
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.location.LocationUiState
import com.mapnotes.core.presentation.weather.WeatherUiState
import com.mapnotes.core.util.formatters.formatLastUpdatedAt
import com.mapnotes.feature.presentation.view.contents.ViewNoteSinglePaneContent
import com.mapnotes.feature.presentation.view.contents.ViewNoteTwoPaneContent

/**
 * Note details screen: note content, mini map, and weather for the note location.
 *
 * This screen is UI-only. It does not create ViewModels and does not orchestrate
 * location/weather loading.
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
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
  onDeleteClick: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val pullRefreshState = rememberPullRefreshState(
    refreshing = isPullRefreshing,
    onRefresh = onPullRefresh
  )

  val lastUpdatedText = remember(note.lastUpdatedAtMillis) {
    formatLastUpdatedAt(note.lastUpdatedAtMillis)
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .pullRefresh(pullRefreshState)
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize()
    ) {
      val layoutType = rememberAdaptiveLayoutType(
        maxWidth = maxWidth,
        maxHeight = maxHeight
      )

      when (layoutType) {
        AdaptiveLayoutType.SinglePane -> {
          ViewNoteSinglePaneContent(
            note = note,
            lastUpdatedText = lastUpdatedText,
            noteLocationState = noteLocationState,
            currentLocationState = currentLocationState,
            noteWeatherState = noteWeatherState,
            onMapFocusClick = onMapFocusClick,
            onWeatherCardRetry = onWeatherCardRetry,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
            modifier = Modifier.fillMaxSize()
          )
        }

        AdaptiveLayoutType.TwoPane -> {
          ViewNoteTwoPaneContent(
            note = note,
            lastUpdatedText = lastUpdatedText,
            noteLocationState = noteLocationState,
            currentLocationState = currentLocationState,
            noteWeatherState = noteWeatherState,
            onMapFocusClick = onMapFocusClick,
            onWeatherCardRetry = onWeatherCardRetry,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
            onBackClick = onBackClick,
            modifier = Modifier.fillMaxSize()
          )
        }
      }
    }

    PullRefreshIndicator(
      refreshing = isPullRefreshing,
      state = pullRefreshState,
      modifier = Modifier.align(Alignment.TopCenter)
    )
  }
}