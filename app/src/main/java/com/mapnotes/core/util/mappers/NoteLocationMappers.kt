package com.mapnotes.core.util.mappers

import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.location.LocatedPlace

/**
 * Converts note coordinates to a map-level [com.mapnotes.core.domain.model.location.MapPoint].
 */
fun Note.toMapPoint(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}

/**
 * Converts note coordinates to a [LocatedPlace].
 */
fun Note.toLocatedPlace(): LocatedPlace {
  return toMapPoint().toLocatedPlace(
    placeName = title.ifBlank { "Note location" }
  )
}