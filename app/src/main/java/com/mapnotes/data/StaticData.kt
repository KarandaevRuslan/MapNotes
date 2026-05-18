package com.mapnotes.data

/**
 * Static application constants.
 * Notes are stored in Room, weather data comes from OpenWeatherMap.
 * Default coordinates are now the center of London.
 */
object StaticData {

  const val CITY_NAME = "London"

  // Default coordinates - center of London.
  const val DEFAULT_LATITUDE = 51.5074
  const val DEFAULT_LONGITUDE = -0.1278
}