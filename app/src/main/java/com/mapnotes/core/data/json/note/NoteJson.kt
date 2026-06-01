package com.mapnotes.core.data.json.note

import com.squareup.moshi.JsonClass

/**
 * JSON model representing a user note.
 *
 * This model is used only for serialization and deserialization.
 * It should not be used directly by the domain or UI layers.
 */
@JsonClass(generateAdapter = true)
data class NoteJson(
  val id: Long = 0,
  val title: String,
  val content: String,
  val lastUpdatedAtMillis: Long,
  val point: MapPointJson
)