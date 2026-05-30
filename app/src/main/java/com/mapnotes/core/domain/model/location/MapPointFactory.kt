package com.mapnotes.core.domain.model.location

import com.mapnotes.core.location.AppLocation
import com.mapnotes.core.location.LocatedPlace
import com.mapnotes.core.util.mappers.toMapPoint

/**
 * Creates a [MapPoint] only when both coordinate values are available.
 *
 * Use this when optional latitude and longitude values should represent
 * either a complete point or no point at all.
 */
fun mapPointOrNull(
  latitude: Double?,
  longitude: Double?
): MapPoint? {
  return if (latitude != null && longitude != null) {
    MapPoint(latitude, longitude)
  } else {
    null
  }
}

/**
 * Creates a [MapPoint] from a nullable [AppLocation].
 */
fun mapPointOrNull(location: AppLocation?): MapPoint? {
  return location?.toMapPoint()
}

/**
 * Creates a [MapPoint] from a nullable [LocatedPlace].
 */
fun mapPointOrNull(place: LocatedPlace?): MapPoint? {
  return place?.toMapPoint()
}