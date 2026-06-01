package com.mapnotes.core.data.repository

import com.mapnotes.core.data.local.persisted.LastKnownLocationJson
import com.mapnotes.core.data.local.persisted.PersistedAppStateDao
import com.mapnotes.core.data.local.persisted.PersistedAppStateEntity
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.domain.model.persisted.LastKnownLocation
import com.mapnotes.core.domain.repository.PersistedAppStateRepository
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Local Room-backed implementation of [PersistedAppStateRepository].
 *
 * Stores app runtime state that should survive app restarts but should not be treated as
 * user-configurable settings.
 *
 * Complex values are encoded as JSON strings using Moshi.
 */
class LocalPersistedAppStateRepository(
  private val persistedAppStateDao: PersistedAppStateDao,
  moshi: Moshi,
  private val currentTimeMillis: () -> Long = { System.currentTimeMillis() }
) : PersistedAppStateRepository {

  private val lastKnownLocationAdapter = moshi.adapter(LastKnownLocationJson::class.java)

  /**
   * Observes the last successfully resolved real device location.
   */
  override fun observeLastKnownLocation(): Flow<LastKnownLocation?> {
    return persistedAppStateDao.observeEntry(KEY_LAST_KNOWN_LOCATION)
      .map { entity ->
        entity?.value?.toLastKnownLocationOrNull()
      }
  }

  /**
   * Saves or clears the last successfully resolved real device location.
   */
  override suspend fun setLastKnownLocation(location: LastKnownLocation?) {
    if (location == null) {
      persistedAppStateDao.delete(KEY_LAST_KNOWN_LOCATION)
      return
    }

    persistedAppStateDao.upsert(
      PersistedAppStateEntity(
        key = KEY_LAST_KNOWN_LOCATION,
        value = location.toJsonValue(),
        updatedAt = currentTimeMillis()
      )
    )
  }

  /**
   * Converts a domain last known location into a JSON string for persistent storage.
   */
  private fun LastKnownLocation.toJsonValue(): String {
    return lastKnownLocationAdapter.toJson(
      LastKnownLocationJson(
        latitude = latitude,
        longitude = longitude,
        placeName = placeName,
        updatedAt = updatedAt
      )
    )
  }

  /**
   * Converts a persisted JSON string into a domain last known location.
   *
   * Returns null when the stored value is invalid or cannot be decoded.
   */
  private fun String.toLastKnownLocationOrNull(): LastKnownLocation? {
    return runCatching {
      val decoded = lastKnownLocationAdapter.fromJson(this)
        ?: return null

      LastKnownLocation(
        point = MapPoint(
          latitude = decoded.latitude,
          longitude = decoded.longitude
        ),
        placeName = decoded.placeName,
        updatedAt = decoded.updatedAt
      )
    }.getOrNull()
  }

  private companion object {
    const val KEY_LAST_KNOWN_LOCATION = "last_known_location"
  }
}