package com.mapnotes.model

/**
 * Weather domain model - the result of a request in WeatherRepository.
 * Separated from the network DTO so the UI does not depend on Retrofit.
 */
data class WeatherInfo(
  val temperature: Double,
  val description: String,
  val weatherCode: Int,
  val cityName: String
) {
  /**
   * Local icon name based on the Open-Meteo weather code.
   * Can be mapped to a drawable/vector icon in the UI.
   */
  val iconCode: String
    get() = when (weatherCode) {
      0 -> "clear"
      1, 2 -> "partly_cloudy"
      3 -> "cloudy"
      45, 48 -> "fog"
      51, 53, 55, 56, 57 -> "drizzle"
      61, 63, 65, 66, 67 -> "rain"
      71, 73, 75, 77 -> "snow"
      80, 81, 82 -> "rain_showers"
      85, 86 -> "snow_showers"
      95 -> "thunderstorm"
      96, 99 -> "thunderstorm_hail"
      else -> "unknown"
    }

  /**
   * Open-Meteo does not provide OpenWeatherMap-style icon URLs.
   * Kept for compatibility with existing UI code.
   */
  val iconUrl: String
    get() = ""
}