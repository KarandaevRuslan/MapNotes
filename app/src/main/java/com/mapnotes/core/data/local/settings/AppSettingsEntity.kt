package com.mapnotes.core.data.local.settings

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mapnotes.core.domain.model.ThemeMode

/**
 * Room entity for app settings stored in the local database.
 *
 * @property lastLatitude Last known user latitude, or null when no location has been saved yet.
 * @property lastLongitude Last known user longitude, or null when no location has been saved yet.
 * @property lastPlaceName Last known human-readable place name, or null when no place name has been saved yet.
 * @property lastLocationUpdatedAt Timestamp in milliseconds when the last known location was updated,
 * or null when no location has been saved yet.
 */
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
  @PrimaryKey
  val id: Int = DEFAULT_ID,
  val languageCode: String = DEFAULT_LANGUAGE_CODE,
  val themeMode: String = ThemeMode.LIGHT.name,
  val lastLatitude: Double? = null,
  val lastLongitude: Double? = null,
  val lastPlaceName: String? = null,
  val lastLocationUpdatedAt: Long? = null
) {
  companion object {
    const val DEFAULT_ID = 1
    const val DEFAULT_LANGUAGE_CODE = "en"
  }
}