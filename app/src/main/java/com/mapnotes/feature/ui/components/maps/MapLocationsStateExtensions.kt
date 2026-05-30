package com.mapnotes.feature.ui.components.maps

import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.domain.model.location.toMapPoint
import com.mapnotes.core.presentation.location.LocationResolveMode
import com.mapnotes.core.presentation.location.LocationUiState

internal val LocationUiState.currentLocationPoint: MapPoint?
  get() = when (this) {
    LocationUiState.Loading -> null
    is LocationUiState.Success -> data.toMapPoint()
    is LocationUiState.Unknown -> null
  }

internal val LocationUiState.isInitialLocationLoading: Boolean
  get() = when (this) {
    LocationUiState.Loading -> true

    is LocationUiState.Success -> {
      resolveMode == LocationResolveMode.FullLoading
    }

    is LocationUiState.Unknown -> false
  }