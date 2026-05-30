package com.mapnotes.core.location.source

import com.mapnotes.core.location.LocatedPlace
import com.mapnotes.core.location.resolver.LocationResolver

/**
 * Location source backed by current device location resolving.
 */
class CurrentLocationSource(
  private val locationResolver: LocationResolver
) : LocationSource {

  override suspend fun resolve(): LocatedPlace? {
    return locationResolver.getLocatedPlace()
  }
}