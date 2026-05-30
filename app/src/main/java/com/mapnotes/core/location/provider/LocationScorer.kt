package com.mapnotes.core.location.provider

import android.location.Location
import android.location.LocationManager

private const val DEFAULT_ACCURACY_METERS = 1_000.0
private const val ACCURACY_WEIGHT = 1.0
private const val AGE_WEIGHT = 5.0

/**
 * Selects the best location from a list of candidates.
 *
 * Locations are scored by accuracy, age, and provider type.
 */
internal object LocationScorer {

  /**
   * Returns the best location candidate, or null if the list is empty.
   */
  fun chooseBestLocation(
    locations: List<Location>,
    nowMillis: Long
  ): Location? {
    return locations.maxByOrNull { location ->
      location.qualityScore(nowMillis)
    }
  }

  /**
   * Returns true if the location is recent enough.
   */
  fun Location.isFreshEnough(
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
}