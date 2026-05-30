package com.mapnotes.core.location.resolver

import com.mapnotes.core.domain.repository.SettingsRepository
import com.mapnotes.core.location.AppLocation
import com.mapnotes.core.location.LocatedPlace

/**
 * Location resolver decorator that stores the last successfully resolved real device location.
 *
 * This resolver delegates location resolving to [delegate]. When [delegate.getLocatedPlace]
 * returns a non-null [LocatedPlace], this resolver saves its coordinates, place name, and update
 * timestamp into [settingsRepository].
 *
 * Default fallback locations and explicitly resolved coordinates are intentionally not cached,
 * so app defaults or fixed-coordinate screens do not overwrite the user's last real known location.
 */
class CachingLocationResolver(
  private val delegate: LocationResolver,
  private val settingsRepository: SettingsRepository,
  private val currentTimeMillis: () -> Long = { System.currentTimeMillis() }
) : LocationResolver {

  /**
   * Returns the best available real located place and saves it when it is available.
   */
  override suspend fun getLocatedPlace(): LocatedPlace? {
    val locatedPlace = delegate.getLocatedPlace()

    if (locatedPlace != null) {
      cacheLocatedPlace(locatedPlace)
    }

    return locatedPlace
  }

  /**
   * Returns the best available located place or the app default.
   *
   * This result is not cached because it may contain the app default location.
   */
  override suspend fun getLocatedPlaceOrDefault(): LocatedPlace {
    return delegate.getLocatedPlaceOrDefault()
  }

  /**
   * Resolves the given coordinates into a located place without saving it as the last device
   * location.
   */
  override suspend fun resolvePlace(location: AppLocation): LocatedPlace {
    return delegate.resolvePlace(location)
  }

  private suspend fun cacheLocatedPlace(locatedPlace: LocatedPlace) {
    settingsRepository.setLastLocation(
      latitude = locatedPlace.location.latitude,
      longitude = locatedPlace.location.longitude,
      placeName = locatedPlace.placeName,
      updatedAt = currentTimeMillis()
    )
  }
}