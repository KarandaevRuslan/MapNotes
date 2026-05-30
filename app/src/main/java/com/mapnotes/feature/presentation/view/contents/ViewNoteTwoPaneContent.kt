package com.mapnotes.feature.presentation.view.contents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
internal fun ViewNoteTwoPaneContent(
  note: Note,
  lastUpdatedText: String,
  noteLocationState: LocationUiState,
  currentLocationState: LocationUiState,
  noteWeatherState: WeatherUiState,
  onMapFocusClick: () -> Unit,
  onWeatherCardRetry: () -> Unit,
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.padding(horizontal = 16.dp, vertical = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      ViewNoteContentSection(
        note = note,
        lastUpdatedText = lastUpdatedText,
        showTitle = true,
        showBackButton = true,
        onBackClick = onBackClick
      )

      ViewNoteActions(
        onEditClick = onEditClick,
        onDeleteClick = onDeleteClick
      )
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxHeight()
        .verticalScroll(rememberScrollState())
    ) {
      ViewNoteSupportingSection(
        note = note,
        noteLocationState = noteLocationState,
        currentLocationState = currentLocationState,
        noteWeatherState = noteWeatherState,
        onMapFocusClick = onMapFocusClick,
        onWeatherCardRetry = onWeatherCardRetry
      )
    }
  }
}