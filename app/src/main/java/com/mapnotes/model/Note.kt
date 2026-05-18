package com.mapnotes.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Note model linked to a geographic point.
 * It is a Room entity stored in the "notes" table.
 */
@Entity(tableName = "notes")
data class Note(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,

  val title: String,
  val content: String,

  /**
   * Last update time in milliseconds since Unix epoch.
   */
  val lastUpdatedAtMillis: Long,

  val latitude: Double,
  val longitude: Double
)