package com.mapnotes.data

import com.mapnotes.location.PlaceNameResolver
import com.mapnotes.model.WeatherInfo
import com.mapnotes.network.RetrofitClient
import com.mapnotes.network.WeatherApi
import com.mapnotes.network.WeatherResponse
import com.squareup.moshi.JsonDataException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

/**
 * Service for getting current weather from Open-Meteo.
 * Results are cached in memory to avoid unnecessary network and geocoder calls.
 */
class WeatherService(
  private val api: WeatherApi = RetrofitClient.weatherApi,
  private val placeNameResolver: PlaceNameResolver? = null,
  private val cacheTtlMillis: Long = DEFAULT_CACHE_TTL_MS
) {

  private val cacheMutex = Mutex()
  private val weatherCache = mutableMapOf<LocationCacheKey, CachedWeather>()

  /**
   * Get weather by coordinates.
   * Returns cached data when available and not expired.
   */
  suspend fun getWeather(latitude: Double, longitude: Double): Result<WeatherInfo> {
    return runCatching {
      val cacheKey = LocationCacheKey.from(latitude, longitude)
      val now = System.currentTimeMillis()

      getCachedWeather(cacheKey, now)?.let { cached ->
        return@runCatching cached
      }

      val response = api.getWeather(latitude, longitude)
      val cityName = placeNameResolver
        ?.getCityName(latitude, longitude)
        .orEmpty()

      val weatherInfo = response.toWeatherInfo(cityName)

      putCachedWeather(
        key = cacheKey,
        weatherInfo = weatherInfo,
        nowMillis = now
      )

      weatherInfo
    }.recoverCatching { error ->
      throw mapError(error)
    }
  }

  private suspend fun getCachedWeather(
    key: LocationCacheKey,
    nowMillis: Long
  ): WeatherInfo? {
    return cacheMutex.withLock {
      val cached = weatherCache[key] ?: return@withLock null

      if (nowMillis - cached.createdAtMillis <= cacheTtlMillis) {
        cached.weatherInfo
      } else {
        weatherCache.remove(key)
        null
      }
    }
  }

  private suspend fun putCachedWeather(
    key: LocationCacheKey,
    weatherInfo: WeatherInfo,
    nowMillis: Long
  ) {
    cacheMutex.withLock {
      weatherCache[key] = CachedWeather(
        weatherInfo = weatherInfo,
        createdAtMillis = nowMillis
      )

      trimCacheIfNeeded()
    }
  }

  private fun trimCacheIfNeeded() {
    if (weatherCache.size <= MAX_CACHE_SIZE) return

    val oldestKeys = weatherCache.entries
      .sortedBy { entry -> entry.value.createdAtMillis }
      .take(weatherCache.size - MAX_CACHE_SIZE)
      .map { entry -> entry.key }

    oldestKeys.forEach { key ->
      weatherCache.remove(key)
    }
  }

  private fun mapError(error: Throwable): Throwable = when (error) {
    is HttpException -> IllegalStateException(
      "Weather server error: ${error.code()}",
      error
    )

    is IOException -> IllegalStateException(
      "No connection to the weather service",
      error
    )

    is JsonDataException, is WeatherParseException -> IllegalStateException(
      "Invalid response from the weather service",
      error
    )

    else -> IllegalStateException(
      "Weather loading error: ${error.message ?: error::class.simpleName}",
      error
    )
  }

  private fun WeatherResponse.toWeatherInfo(cityName: String): WeatherInfo {
    val currentData = current
      ?: throw WeatherParseException("Open-Meteo response: current field is missing")

    val temperature = currentData.temperature
      ?: throw WeatherParseException("Open-Meteo response: temperature is missing")

    val weatherCode = currentData.weatherCode
      ?: throw WeatherParseException("Open-Meteo response: weather_code is missing")

    return WeatherInfo(
      temperature = temperature,
      description = weatherCodeToDescription(weatherCode),
      weatherCode = weatherCode,
      cityName = cityName.ifBlank {
        formatCoordinates(latitude, longitude)
      }
    )
  }

  private fun weatherCodeToDescription(code: Int): String = when (code) {
    0 -> "Clear sky"
    1 -> "Mainly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"

    45 -> "Fog"
    48 -> "Depositing rime fog"

    51 -> "Light drizzle"
    53 -> "Moderate drizzle"
    55 -> "Dense drizzle"

    56 -> "Light freezing drizzle"
    57 -> "Dense freezing drizzle"

    61 -> "Slight rain"
    63 -> "Moderate rain"
    65 -> "Heavy rain"

    66 -> "Light freezing rain"
    67 -> "Heavy freezing rain"

    71 -> "Slight snow"
    73 -> "Moderate snow"
    75 -> "Heavy snow"
    77 -> "Snow grains"

    80 -> "Slight rain showers"
    81 -> "Moderate rain showers"
    82 -> "Violent rain showers"

    85 -> "Slight snow showers"
    86 -> "Heavy snow showers"

    95 -> "Thunderstorm"
    96 -> "Thunderstorm with slight hail"
    99 -> "Thunderstorm with heavy hail"

    else -> "Weather"
  }

  private fun formatCoordinates(latitude: Double?, longitude: Double?): String {
    return if (latitude != null && longitude != null) {
      String.format(Locale.US, "%.4f, %.4f", latitude, longitude)
    } else {
      ""
    }
  }

  private data class CachedWeather(
    val weatherInfo: WeatherInfo,
    val createdAtMillis: Long
  )

  private data class LocationCacheKey(
    val latitude: Double,
    val longitude: Double
  ) {
    companion object {
      fun from(latitude: Double, longitude: Double): LocationCacheKey {
        return LocationCacheKey(
          latitude = latitude.roundForCache(),
          longitude = longitude.roundForCache()
        )
      }
    }
  }

  /** Sentinel exception for Open-Meteo response parsing errors. */
  private class WeatherParseException(message: String) : RuntimeException(message)

  private companion object {
    const val DEFAULT_CACHE_TTL_MS = 20L * 60L * 1000L
    const val MAX_CACHE_SIZE = 50
    const val CACHE_COORDINATE_PRECISION = 10_000.0

    fun Double.roundForCache(): Double {
      return kotlin.math.round(this * CACHE_COORDINATE_PRECISION) / CACHE_COORDINATE_PRECISION
    }
  }
}