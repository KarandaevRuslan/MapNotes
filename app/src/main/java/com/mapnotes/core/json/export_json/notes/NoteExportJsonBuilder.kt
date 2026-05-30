package com.mapnotes.core.json.export_json.notes

import com.mapnotes.core.domain.model.Note
import org.json.JSONArray
import org.json.JSONObject

private const val NOTES_EXPORT_SCHEMA_VERSION = 1

/**
 * Builds a formatted JSON export payload for a single note.
 *
 * @param note Note that should be exported.
 * @return Pretty-printed JSON string ready to be written to storage.
 */
fun buildNoteExportJson(
  note: Note
): String {
  val root = JSONObject()
    .put("schemaVersion", NOTES_EXPORT_SCHEMA_VERSION)
    .put("exportedAtMillis", System.currentTimeMillis())
    .put("note", note.toExportJsonObject())

  return root.toString(2)
}

/**
 * Builds a formatted JSON export payload for multiple notes.
 *
 * @param notes Notes that should be exported.
 * @return Pretty-printed JSON string ready to be written to storage.
 */
fun buildNotesExportJson(
  notes: List<Note>
): String {
  val root = JSONObject()
    .put("schemaVersion", NOTES_EXPORT_SCHEMA_VERSION)
    .put("exportedAtMillis", System.currentTimeMillis())
    .put("notes", notes.toExportJsonArray())

  return root.toString(2)
}

/**
 * Converts notes into a JSON array.
 *
 * @return JSON array containing serialized notes.
 */
private fun List<Note>.toExportJsonArray(): JSONArray {
  return JSONArray().apply {
    forEach { note ->
      put(note.toExportJsonObject())
    }
  }
}

/**
 * Converts a note into its JSON export representation.
 *
 * @return JSON object containing all exportable note fields.
 */
private fun Note.toExportJsonObject(): JSONObject {
  return JSONObject()
    .put("id", id)
    .put("title", title)
    .put("content", content)
    .put("lastUpdatedAtMillis", lastUpdatedAtMillis)
    .put("latitude", latitude)
    .put("longitude", longitude)
}