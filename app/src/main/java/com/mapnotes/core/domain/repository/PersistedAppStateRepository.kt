package com.mapnotes.core.domain.repository

import com.mapnotes.core.domain.model.persisted.LastKnownLocation
import kotlinx.coroutines.flow.Flow

/**
 * Repository for app runtime state persisted between sessions.
 *
 * This is intentionally separated from user settings.
 */
interface PersistedAppStateRepository {

  /**
   * Observes the last successfully resolved real device location.
   */
  fun observeLastKnownLocation(): Flow<LastKnownLocation?>

  /**
   * Saves or clears the last successfully resolved real device location.
   */
  suspend fun setLastKnownLocation(location: LastKnownLocation?)
}