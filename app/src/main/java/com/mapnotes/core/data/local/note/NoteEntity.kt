package com.mapnotes.core.data.local.note

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for notes stored in the local database.
 */
@Entity(tableName = "notes")
data class NoteEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val title: String,
  val content: String,
  val lastUpdatedAtMillis: Long,
  val latitude: Double,
  val longitude: Double
)