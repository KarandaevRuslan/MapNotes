package com.mapnotes.core.location.source

import com.mapnotes.core.location.AppLocation
import com.mapnotes.core.location.LocatedPlace
import com.mapnotes.core.location.place.PlaceNameProvider

/**
 * Location source backed by explicitly provided coordinates.
 *
 * Place name is optional: when it cannot be resolved, [LocatedPlace.placeName]
 * is allowed to be blank.
 */
class CoordinatesLocationSource(
  private val latitude: Double,
  private val longitude: Double,
  private val placeNameProvider: PlaceNameProvider
) : LocationSource {

  override suspend fun resolve(): LocatedPlace {
    val location = AppLocation(
      latitude = latitude,
      longitude = longitude
    )

    return LocatedPlace(
      location = location,
      placeName = placeNameProvider.getPlaceName(
        latitude = latitude,
        longitude = longitude
      )
    )
  }
}