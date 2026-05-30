package com.mapnotes.feature.presentation.weather_card.mapper

import com.mapnotes.core.location.LocatedPlace
import com.mapnotes.core.presentation.weather.WeatherUiState
import com.mapnotes.core.util.formatters.formatTemperature
import com.mapnotes.feature.presentation.weather_card.WeatherCardUiModel

fun WeatherUiState.Success.toWeatherCardUiModel(
  locatedPlace: LocatedPlace
): WeatherCardUiModel {
  val weatherCodeUi = data.weatherCode.toWeatherCodeUi()

  return WeatherCardUiModel(
    temperature = data.temperature.formatTemperature(),
    description = weatherCodeUi.description,
    locationText = locatedPlace.placeName.takeIf { it.isNotBlank() },
    icon = weatherCodeUi.icon
  )
}