package com.mapnotes.core.data.json.note

import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.location.MapPoint

/**
 * Converts a JSON note model to a domain note model.
 */
fun NoteJson.toDomain(): Note {
  return Note(
    id = id,
    title = title,
    content = content,
    lastUpdatedAtMillis = lastUpdatedAtMillis,
    point = point.toDomain()
  )
}

/**
 * Converts a domain note model to a JSON note model.
 */
fun Note.toJson(): NoteJson {
  return NoteJson(
    id = id,
    title = title,
    content = content,
    lastUpdatedAtMillis = lastUpdatedAtMillis,
    point = point.toJson()
  )
}

/**
 * Converts a JSON map point model to a domain map point model.
 */
fun MapPointJson.toDomain(): MapPoint {
  return MapPoint(
    latitude = latitude,
    longitude = longitude
  )
}

/**
 * Converts a domain map point model to a JSON map point model.
 */
fun MapPoint.toJson(): MapPointJson {
  return MapPointJson(
    latitude = latitude,
    longitude = longitude
  )
}