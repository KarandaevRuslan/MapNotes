package com.mapnotes.network

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for Open-Meteo.
 * All requests are suspend functions, so they do not block the main thread.
 */
interface WeatherApi {

  /**
   * Current weather and hourly forecast by coordinates.
   *
   * @param latitude latitude
   * @param longitude longitude
   * @param current current weather fields returned by Open-Meteo
   * @param hourly hourly forecast fields returned by Open-Meteo
   * @param forecastDays number of forecast days
   * @param timezone "auto" makes Open-Meteo use the local timezone for the coordinates
   */
  @GET("v1/forecast")
  suspend fun getWeather(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
    @Query("hourly") hourly: String = "temperature_2m,precipitation_probability,weather_code",
    @Query("forecast_days") forecastDays: Int = 1,
    @Query("timezone") timezone: String = "auto"
  ): WeatherResponse
}