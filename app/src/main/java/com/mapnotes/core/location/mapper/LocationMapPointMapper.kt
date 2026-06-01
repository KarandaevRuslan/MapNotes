package com.mapnotes.core.location.mapper

import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.domain.model.location.mapPointOrNull
import com.mapnotes.core.location.AppLocation
import com.mapnotes.core.location.LocatedPlace

/**
 * Converts an [AppLocation] into a domain-level [com.mapnotes.core.domain.model.location.MapPoint].
 */
fun AppLocation.toMapPoint(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}

/**
 * Converts a [LocatedPlace] into a domain-level [MapPoint].
 */
fun LocatedPlace.toMapPoint(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}

/**
 * Creates a [MapPoint] from a nullable [AppLocation].
 */
fun mapPointOrNull(location: AppLocation?): MapPoint? {
  return location?.let {
    mapPointOrNull(
      latitude = it.latitude,
      longitude = it.longitude
    )
  }
}

/**
 * Creates a [MapPoint] from a nullable [LocatedPlace].
 */
fun mapPointOrNull(place: LocatedPlace?): MapPoint? {
  return place?.let {
    mapPointOrNull(
      latitude = it.latitude,
      longitude = it.longitude
    )
  }
}