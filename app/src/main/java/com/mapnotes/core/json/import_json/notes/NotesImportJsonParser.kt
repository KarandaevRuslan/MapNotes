package com.mapnotes.core.json.import_json.notes

import com.mapnotes.core.data.json.note.NoteJson
import com.mapnotes.core.data.json.note.toDomain
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.json.JSON_SCHEMA_VERSION
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

/**
 * Parses exported notes JSON using Moshi.
 *
 * @param json Raw JSON document content.
 * @param moshi Moshi instance used for JSON deserialization.
 * @param preserveIds Whether imported notes should keep exported ids.
 * Usually false is safer for importing into an existing database.
 * @return Parsed notes.
 */
fun parseNotesImportJson(
  json: String,
  moshi: Moshi,
  preserveIds: Boolean = false
): List<Note> {
  val adapter = moshi.adapter(NotesImportJson::class.java)
  val importJson = adapter.fromJson(json)
    ?: error("Invalid notes import JSON")

  validateSchemaVersion(importJson.schemaVersion)

  return when {
    importJson.notes != null -> {
      importJson.notes.map { noteJson ->
        noteJson.toDomain(
          preserveId = preserveIds
        )
      }
    }

    importJson.note != null -> {
      listOf(
        importJson.note.toDomain(
          preserveId = preserveIds
        )
      )
    }

    else -> {
      error("JSON does not contain notes")
    }
  }
}

/**
 * Validates notes import schema version.
 */
private fun validateSchemaVersion(schemaVersion: Int) {
  if (schemaVersion != JSON_SCHEMA_VERSION) {
    error("Unsupported notes schema version: $schemaVersion")
  }
}

/**
 * JSON model representing notes import document.
 *
 * Supports both single-note and multi-note import formats.
 */
@JsonClass(generateAdapter = true)
internal data class NotesImportJson(
  val schemaVersion: Int,
  val note: NoteJson? = null,
  val notes: List<NoteJson>? = null
)

/**
 * Converts a JSON note model to a domain note model.
 *
 * @param preserveId Whether the imported note should keep its exported id.
 */
private fun NoteJson.toDomain(
  preserveId: Boolean
): Note {
  return toDomain().copy(
    id = if (preserveId) id else 0L
  )
}