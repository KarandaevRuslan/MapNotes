package com.mapnotes.core.data.local.settings

import com.mapnotes.core.domain.model.AppSettings
import com.mapnotes.core.domain.model.ThemeMode

/**
 * Converts a local settings entity to a domain settings model.
 */
fun AppSettingsEntity.toDomain(): AppSettings {
  return AppSettings(
    languageCode = languageCode,
    themeMode = ThemeMode.from(themeMode),
    lastLatitude = lastLatitude,
    lastLongitude = lastLongitude,
    lastPlaceName = lastPlaceName,
    lastLocationUpdatedAt = lastLocationUpdatedAt
  )
}

/**
 * Converts a domain settings model to a local settings entity.
 */
fun AppSettings.toEntity(): AppSettingsEntity {
  return AppSettingsEntity(
    languageCode = languageCode,
    themeMode = themeMode.name,
    lastLatitude = lastLatitude,
    lastLongitude = lastLongitude,
    lastPlaceName = lastPlaceName,
    lastLocationUpdatedAt = lastLocationUpdatedAt
  )
}