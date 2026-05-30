package com.mapnotes.core.json.export_json.notes

import com.mapnotes.core.domain.model.Note

const val NOTES_EXPORT_FILE_NAME = "mapnotes-export.json"

private val UnsafeFileNameCharsRegex = Regex("[^\\p{L}\\p{N}._-]+")

/**
 * Builds a safe default export file name for a single note.
 *
 * @return File name that can be used by Android document creation flow.
 */
fun Note.buildExportFileName(): String {
  val safeTitle = title
    .replace(UnsafeFileNameCharsRegex, "-")
    .trim('-')
    .lowercase()
    .ifBlank {
      "note-$id"
    }

  return "$safeTitle.json"
}