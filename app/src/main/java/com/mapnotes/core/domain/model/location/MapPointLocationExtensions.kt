package com.mapnotes.core.domain.model.location

import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.location.AppLocation
import com.mapnotes.core.location.LocatedPlace
import com.mapnotes.core.presentation.location.LocationUiState

/**
 * Converts an app-level [AppLocation] into a map-level [MapPoint].
 */
fun AppLocation.toMapPoint(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}

/**
 * Converts a [LocatedPlace] into a map-level [MapPoint].
 */
fun LocatedPlace.toMapPoint(): MapPoint {
  return location.toMapPoint()
}

/**
 * Converts a map-level [MapPoint] into an app-level [AppLocation].
 *
 * Since [MapPoint] only stores coordinates, metadata can be provided optionally.
 */
fun MapPoint.toAppLocation(
  accuracyMeters: Float? = null,
  timestampMillis: Long? = null,
  provider: String? = null,
  isDefault: Boolean = false
): AppLocation {
  return AppLocation(
    latitude = latitude,
    longitude = longitude,
    accuracyMeters = accuracyMeters,
    timestampMillis = timestampMillis,
    provider = provider,
    isDefault = isDefault
  )
}

/**
 * Converts a map-level [MapPoint] into a [LocatedPlace] with the given display name.
 */
fun MapPoint.toLocatedPlace(
  placeName: String,
  accuracyMeters: Float? = null,
  timestampMillis: Long? = null,
  provider: String? = null,
  isDefault: Boolean = false
): LocatedPlace {
  return LocatedPlace(
    location = toAppLocation(
      accuracyMeters = accuracyMeters,
      timestampMillis = timestampMillis,
      provider = provider,
      isDefault = isDefault
    ),
    placeName = placeName
  )
}

fun Note.toMapPoint(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}

fun Note.toLocatedPlace(): LocatedPlace {
  return toMapPoint().toLocatedPlace(
    placeName = title.ifBlank { "Note location" }
  )
}