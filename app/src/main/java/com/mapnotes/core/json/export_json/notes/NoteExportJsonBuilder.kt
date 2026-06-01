package com.mapnotes.core.json.export_json.notes

import com.mapnotes.core.data.json.note.NoteJson
import com.mapnotes.core.data.json.note.toJson
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.json.JSON_SCHEMA_VERSION
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

/**
 * Builds a formatted JSON export payload for a single note using Moshi.
 *
 * @param note Note that should be exported.
 * @param moshi Moshi instance used for JSON serialization.
 * @return Pretty-printed JSON string ready to be written to storage.
 */
fun buildNoteExportJson(
  note: Note,
  moshi: Moshi
): String {
  val adapter = moshi.adapter(NoteExportJson::class.java).indent("  ")

  return adapter.toJson(
    NoteExportJson(
      schemaVersion = JSON_SCHEMA_VERSION,
      exportedAtMillis = System.currentTimeMillis(),
      note = note.toJson()
    )
  )
}

/**
 * Builds a formatted JSON export payload for multiple notes using Moshi.
 *
 * @param notes Notes that should be exported.
 * @param moshi Moshi instance used for JSON serialization.
 * @return Pretty-printed JSON string ready to be written to storage.
 */
fun buildNotesExportJson(
  notes: List<Note>,
  moshi: Moshi
): String {
  val adapter = moshi.adapter(NotesExportJson::class.java).indent("  ")

  return adapter.toJson(
    NotesExportJson(
      schemaVersion = JSON_SCHEMA_VERSION,
      exportedAtMillis = System.currentTimeMillis(),
      notes = notes.map { note ->
        note.toJson()
      }
    )
  )
}

/**
 * JSON model representing a single-note export document.
 */
@JsonClass(generateAdapter = true)
internal data class NoteExportJson(
  val schemaVersion: Int,
  val exportedAtMillis: Long,
  val note: NoteJson
)

/**
 * JSON model representing a multi-note export document.
 */
@JsonClass(generateAdapter = true)
internal data class NotesExportJson(
  val schemaVersion: Int,
  val exportedAtMillis: Long,
  val notes: List<NoteJson>
)