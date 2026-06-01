package com.mapnotes.core.domain.model

import com.mapnotes.core.domain.model.location.MapPoint

/**
 * Domain model representing a user note linked to a geographic point.
 *
 * This model is independent from local database entities and can be safely used
 * by the UI, ViewModel, and domain layers.
 */
data class Note(
  val id: Long = 0,
  val title: String,
  val content: String,
  val lastUpdatedAtMillis: Long,
  val point: MapPoint
) {

  /**
   * Latitude of the note point.
   *
   * Kept for compatibility with code that has not migrated to [point] yet.
   */
  val latitude: Double
    get() = point.latitude

  /**
   * Longitude of the note point.
   *
   * Kept for compatibility with code that has not migrated to [point] yet.
   */
  val longitude: Double
    get() = point.longitude
}