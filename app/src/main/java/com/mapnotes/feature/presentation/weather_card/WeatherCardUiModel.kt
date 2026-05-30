package com.mapnotes.feature.presentation.weather_card

import com.mapnotes.core.ui.components.card.AppCardMedia

data class WeatherCardUiModel(
  val temperature: String,
  val description: String,
  val locationText: String?,
  val icon: AppCardMedia
)