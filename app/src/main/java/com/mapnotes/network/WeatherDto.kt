package com.mapnotes.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * DTO models for the Open-Meteo /v1/forecast response.
 * Only the fields used by the app are declared here; Moshi ignores the rest.
 */
@JsonClass(generateAdapter = true)
data class WeatherResponse(
  @Json(name = "latitude") val latitude: Double?,
  @Json(name = "longitude") val longitude: Double?,
  @Json(name = "timezone") val timezone: String?,
  @Json(name = "current") val current: CurrentWeatherDto?,
  @Json(name = "hourly") val hourly: HourlyWeatherDto?
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
  @Json(name = "time") val time: String?,
  @Json(name = "temperature_2m") val temperature: Double?,
  @Json(name = "relative_humidity_2m") val relativeHumidity: Int?,
  @Json(name = "weather_code") val weatherCode: Int?,
  @Json(name = "wind_speed_10m") val windSpeed: Double?
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
  @Json(name = "time") val time: List<String>?,
  @Json(name = "temperature_2m") val temperature: List<Double>?,
  @Json(name = "precipitation_probability") val precipitationProbability: List<Int>?,
  @Json(name = "weather_code") val weatherCode: List<Int>?
)