package com.mapnotes.core.domain.model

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
  val latitude: Double,
  val longitude: Double
)