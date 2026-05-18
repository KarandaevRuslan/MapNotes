package com.mapnotes.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.mapnotes.data.StaticData
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Provides device location through the system LocationManager.
 * Google Play Services are not required.
 */
object LocationProvider {

  /** Locations older than one day are considered stale. */
  const val DEFAULT_STALE_THRESHOLD_MS = 24L * 60L * 60L * 1000L

  private const val CURRENT_LOCATION_TIMEOUT_MS = 10_000L
  private const val BEST_LOCATION_CACHE_MAX_AGE_MS = 2L * 60L * 1000L
  private const val CURRENT_LOCATION_REFRESH_INTERVAL_MS = 2L * 60L * 1000L
  private const val CURRENT_LOCATION_REFRESH_EVERY_NTH_CALL = 3

  private const val DEFAULT_ACCURACY_METERS = 1_000.0
  private const val ACCURACY_WEIGHT = 1.0
  private const val AGE_WEIGHT = 5.0

  private val allLocationProviders = listOf(
    LocationManager.GPS_PROVIDER,
    LocationManager.NETWORK_PROVIDER,
    LocationManager.PASSIVE_PROVIDER
  )

  private val freshLocationProviders = listOf(
    LocationManager.GPS_PROVIDER,
    LocationManager.NETWORK_PROVIDER
  )

  private var cachedBestLocation: Location? = null
  private var lastFreshLocationRequestAtMillis: Long = 0L
  private var bestLocationRequestCount: Int = 0

  /** Default coordinates for UI fallback. */
  val defaultLatitude: Double get() = StaticData.DEFAULT_LATITUDE
  val defaultLongitude: Double get() = StaticData.DEFAULT_LONGITUDE

  /**
   * Returns the best available location.
   *
   * To avoid requesting a fresh location too often, this function:
   * - returns a recent in-memory location when available;
   * - requests a fresh current location only after a time interval or every Nth call;
   * - falls back to the last known system location if a fresh fix is unavailable.
   */
  suspend fun getBestAvailableLocation(
    context: Context,
    timeoutMillis: Long = CURRENT_LOCATION_TIMEOUT_MS,
    cacheMaxAgeMillis: Long = BEST_LOCATION_CACHE_MAX_AGE_MS,
    refreshIntervalMillis: Long = CURRENT_LOCATION_REFRESH_INTERVAL_MS,
    refreshEveryNthCall: Int = CURRENT_LOCATION_REFRESH_EVERY_NTH_CALL
  ): Location? {
    if (!hasLocationPermission(context)) return null

    val now = System.currentTimeMillis()

    getFreshCachedLocation(now, cacheMaxAgeMillis)?.let { cachedLocation ->
      return cachedLocation
    }

    val freshLocation =
      if (shouldRequestFreshLocation(now, refreshIntervalMillis, refreshEveryNthCall)) {
        getCurrentLocation(context, timeoutMillis)
      } else {
        null
      }

    if (freshLocation != null) {
      updateCache(freshLocation)
      return freshLocation
    }

    val lastKnownLocation = getLastKnownLocation(context)

    val bestLocation = chooseBestLocation(
      locations = listOfNotNull(cachedBestLocation, lastKnownLocation),
      nowMillis = now
    )

    if (bestLocation != null) {
      updateCache(bestLocation)
    }

    return bestLocation
  }

  /**
   * Returns the best cached system location, or null if it is unavailable.
   */
  fun getLastKnownLocation(
    context: Context,
    maxAgeMillis: Long = DEFAULT_STALE_THRESHOLD_MS
  ): Location? {
    if (!hasLocationPermission(context)) return null

    val manager = context.locationManagerOrNull() ?: return null
    val now = System.currentTimeMillis()

    val candidates = allLocationProviders
      .filter { provider -> manager.isProviderEnabledSafe(provider) }
      .mapNotNull { provider -> manager.getLastKnownLocationSafe(provider) }
      .filter { location -> location.isFreshEnough(now, maxAgeMillis) }

    return chooseBestLocation(candidates, now)
  }

  /**
   * Requests a fresh current location.
   *
   * GPS is tried first because it is usually more accurate.
   * Network is tried next as a fallback because it is often faster indoors.
   */
  suspend fun getCurrentLocation(
    context: Context,
    timeoutMillis: Long = CURRENT_LOCATION_TIMEOUT_MS
  ): Location? {
    if (!hasLocationPermission(context)) return null

    val manager = context.locationManagerOrNull() ?: return null

    val enabledProviders = freshLocationProviders
      .filter { provider -> manager.isProviderEnabledSafe(provider) }

    for (provider in enabledProviders) {
      val location = requestSingleLocation(
        manager = manager,
        provider = provider,
        timeoutMillis = timeoutMillis
      )

      if (location != null) {
        return location
      }
    }

    return null
  }

  /** true if the app has precise location permission. */
  fun hasFineLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
  }

  /** true if the app has at least one location permission. */
  fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_FINE_LOCATION
    )

    val coarse = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_COARSE_LOCATION
    )

    return fine == PackageManager.PERMISSION_GRANTED ||
      coarse == PackageManager.PERMISSION_GRANTED
  }

  @Synchronized
  private fun getFreshCachedLocation(
    nowMillis: Long,
    maxAgeMillis: Long
  ): Location? {
    return cachedBestLocation
      ?.takeIf { location -> location.isFreshEnough(nowMillis, maxAgeMillis) }
  }

  @Synchronized
  private fun shouldRequestFreshLocation(
    nowMillis: Long,
    refreshIntervalMillis: Long,
    refreshEveryNthCall: Int
  ): Boolean {
    bestLocationRequestCount += 1

    val isRefreshIntervalElapsed =
      nowMillis - lastFreshLocationRequestAtMillis >= refreshIntervalMillis

    val isNthCall =
      refreshEveryNthCall > 0 && bestLocationRequestCount % refreshEveryNthCall == 0

    val shouldRequest = isRefreshIntervalElapsed || isNthCall

    if (shouldRequest) {
      lastFreshLocationRequestAtMillis = nowMillis
      bestLocationRequestCount = 0
    }

    return shouldRequest
  }

  @Synchronized
  private fun updateCache(location: Location) {
    cachedBestLocation = location
  }

  private fun Context.locationManagerOrNull(): LocationManager? {
    return getSystemService(Context.LOCATION_SERVICE) as? LocationManager
  }

  private fun LocationManager.getLastKnownLocationSafe(provider: String): Location? {
    return runCatching {
      @Suppress("MissingPermission")
      getLastKnownLocation(provider)
    }.getOrNull()
  }

  private suspend fun requestSingleLocation(
    manager: LocationManager,
    provider: String,
    timeoutMillis: Long
  ): Location? {
    return withTimeoutOrNull(timeoutMillis) {
      suspendCancellableCoroutine { continuation ->
        val listener = object : LocationListener {
          override fun onLocationChanged(location: Location) {
            manager.removeUpdates(this)

            if (continuation.isActive) {
              continuation.resume(location)
            }
          }

          override fun onProviderDisabled(provider: String) {
            manager.removeUpdates(this)

            if (continuation.isActive) {
              continuation.resume(null)
            }
          }

          @Deprecated("Deprecated in Android API")
          override fun onStatusChanged(
            provider: String?,
            status: Int,
            extras: Bundle?
          ) = Unit
        }

        continuation.invokeOnCancellation {
          manager.removeUpdates(listener)
        }

        runCatching {
          @Suppress("MissingPermission")
          manager.requestLocationUpdates(
            provider,
            0L,
            0f,
            listener,
            Looper.getMainLooper()
          )
        }.onFailure {
          manager.removeUpdates(listener)

          if (continuation.isActive) {
            continuation.resume(null)
          }
        }
      }
    }
  }

  private fun chooseBestLocation(
    locations: List<Location>,
    nowMillis: Long
  ): Location? {
    return locations.maxByOrNull { location ->
      location.qualityScore(nowMillis)
    }
  }

  private fun Location.isFreshEnough(
    nowMillis: Long,
    maxAgeMillis: Long
  ): Boolean {
    return time > 0 && nowMillis - time <= maxAgeMillis
  }

  private fun Location.qualityScore(nowMillis: Long): Double {
    val ageMinutes = (nowMillis - time) / 60_000.0
    val accuracyMeters = if (hasAccuracy()) {
      accuracy.toDouble()
    } else {
      DEFAULT_ACCURACY_METERS
    }

    return -accuracyMeters * ACCURACY_WEIGHT -
      ageMinutes * AGE_WEIGHT +
      providerBonus(provider)
  }

  private fun providerBonus(provider: String?): Double {
    return when (provider) {
      LocationManager.GPS_PROVIDER -> 30.0
      LocationManager.NETWORK_PROVIDER -> 10.0
      LocationManager.PASSIVE_PROVIDER -> 0.0
      else -> 0.0
    }
  }

  private fun LocationManager.isProviderEnabledSafe(provider: String): Boolean {
    return runCatching {
      isProviderEnabled(provider)
    }.getOrDefault(false)
  }
}