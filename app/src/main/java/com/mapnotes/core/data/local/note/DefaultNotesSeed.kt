package com.mapnotes.core.data.local.note

/**
 * Provides initial notes inserted when the database is created for the first time.
 */
object DefaultNotesSeed {

  /**
   * Creates default note entities.
   */
  fun create(): List<NoteEntity> {
    val now = System.currentTimeMillis()

    return listOf(
      NoteEntity(
        title = "Tower Bridge",
        content = "A classic London landmark and a good place for a walk along the Thames.",
        lastUpdatedAtMillis = now - 3L * DayMillis,
        latitude = 51.5055,
        longitude = -0.0754
      ),
      NoteEntity(
        title = "British Museum",
        content = "One of the most famous museums in London. Great for history and culture notes.",
        lastUpdatedAtMillis = now - 2L * DayMillis,
        latitude = 51.5194,
        longitude = -0.1270
      ),
      NoteEntity(
        title = "Hyde Park",
        content = "Large green area in central London. Good for walking, cycling, and relaxing.",
        lastUpdatedAtMillis = now - DayMillis,
        latitude = 51.5073,
        longitude = -0.1657
      ),
      NoteEntity(
        title = "London Eye",
        content = "Observation wheel near the Thames with a wide view over central London.",
        lastUpdatedAtMillis = now,
        latitude = 51.5033,
        longitude = -0.1196
      )
    )
  }

  private const val DayMillis = 24L * 60L * 60L * 1000L
}