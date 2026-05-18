package com.mapnotes.data

import com.mapnotes.model.Note

object DefaultNotes {

  fun create(): List<Note> {
    val now = System.currentTimeMillis()

    return listOf(
      Note(
        title = "Tower Bridge",
        content = "A classic London landmark and a good place for a walk along the Thames.",
        lastUpdatedAtMillis = now - 3L * DAY_MS,
        latitude = 51.5055,
        longitude = -0.0754
      ),
      Note(
        title = "British Museum",
        content = "One of the most famous museums in London. Great for history and culture notes.",
        lastUpdatedAtMillis = now - 2L * DAY_MS,
        latitude = 51.5194,
        longitude = -0.1270
      ),
      Note(
        title = "Hyde Park",
        content = "Large green area in central London. Good for walking, cycling, and relaxing.",
        lastUpdatedAtMillis = now - DAY_MS,
        latitude = 51.5073,
        longitude = -0.1657
      ),
      Note(
        title = "London Eye",
        content = "Observation wheel near the Thames with a wide view over central London.",
        lastUpdatedAtMillis = now,
        latitude = 51.5033,
        longitude = -0.1196
      )
    )
  }

  private const val DAY_MS = 24L * 60L * 60L * 1000L
}