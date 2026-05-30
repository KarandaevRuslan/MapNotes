package com.mapnotes.core.json.import_json.notes

import com.mapnotes.core.domain.model.Note
import org.json.JSONArray
import org.json.JSONObject

private const val NOTES_IMPORT_SCHEMA_VERSION = 1

/**
 * Parses exported notes JSON.
 *
 * Supports both single-note exports:
 * {
 *   "schemaVersion": 1,
 *   "note": { ... }
 * }
 *
 * and multi-note exports:
 * {
 *   "schemaVersion": 1,
 *   "notes": [ ... ]
 * }
 *
 * @param json Raw JSON document content.
 * @param preserveIds Whether imported notes should keep exported ids.
 * Usually false is safer for importing into an existing database.
 * @return Parsed notes.
 */
fun parseNotesImportJson(
  json: String,
  preserveIds: Boolean = false
): List<Note> {
  val root = JSONObject(json)

  validateSchemaVersion(root)

  return when {
    root.has("notes") -> {
      root
        .getJSONArray("notes")
        .toNotesList(preserveIds = preserveIds)
    }

    root.has("note") -> {
      listOf(
        root
          .getJSONObject("note")
          .toNote(preserveId = preserveIds)
      )
    }

    else -> {
      error("JSON does not contain notes")
    }
  }
}

private fun validateSchemaVersion(
  root: JSONObject
) {
  val schemaVersion = root.optInt("schemaVersion", -1)

  if (schemaVersion != NOTES_IMPORT_SCHEMA_VERSION) {
    error("Unsupported notes schema version: $schemaVersion")
  }
}

private fun JSONArray.toNotesList(
  preserveIds: Boolean
): List<Note> {
  return buildList {
    for (index in 0 until length()) {
      add(
        getJSONObject(index).toNote(
          preserveId = preserveIds
        )
      )
    }
  }
}

private fun JSONObject.toNote(
  preserveId: Boolean
): Note {
  return Note(
    id = if (preserveId) getLong("id") else 0L,
    title = getString("title"),
    content = getString("content"),
    lastUpdatedAtMillis = getLong("lastUpdatedAtMillis"),
    latitude = getDouble("latitude"),
    longitude = getDouble("longitude")
  )
}