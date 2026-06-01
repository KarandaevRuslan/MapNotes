package com.mapnotes.core.data.local.note

import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint

/**
 * Converts a local note entity to a domain note model.
 */
fun NoteEntity.toDomain(): Note {
  return Note(
    id = id,
    title = title,
    content = content,
    lastUpdatedAtMillis = lastUpdatedAtMillis,
    point = MapPoint(
      latitude = latitude,
      longitude = longitude
    )
  )
}

/**
 * Converts a domain note model to a local note entity.
 */
fun Note.toEntity(): NoteEntity {
  return NoteEntity(
    id = id,
    title = title,
    content = content,
    lastUpdatedAtMillis = lastUpdatedAtMillis,
    latitude = latitude,
    longitude = longitude
  )
}