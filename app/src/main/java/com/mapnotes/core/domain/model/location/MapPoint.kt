package com.mapnotes.core.domain.model.location

import androidx.compose.runtime.Immutable
import org.osmdroid.util.GeoPoint

/**
 * Represents a geographical coordinate used by the map layer.
 *
 * This model keeps map-related APIs independent from OSMDroid types.
 *
 * @property latitude Latitude in decimal degrees.
 * @property longitude Longitude in decimal degrees.
 */
@Immutable
data class MapPoint(
  val latitude: Double,
  val longitude: Double
) {
  /**
   * Converts this map-level point into an OSMDroid point.
   */
  fun toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)
}

/**
 * Converts an OSMDroid [GeoPoint] into a map-level [MapPoint].
 */
fun GeoPoint.toMapPoint(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}