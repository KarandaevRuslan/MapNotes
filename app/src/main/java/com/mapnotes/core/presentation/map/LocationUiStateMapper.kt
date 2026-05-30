package com.mapnotes.core.presentation.map

import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.presentation.location.LocationUiState

fun LocationUiState.toMapPointOrNull(): MapPoint? {
  return when (this) {
    LocationUiState.Loading -> null

    is LocationUiState.Success -> {
      MapPoint(
        latitude = data.latitude,
        longitude = data.longitude
      )
    }

    is LocationUiState.Unknown -> null
  }
}