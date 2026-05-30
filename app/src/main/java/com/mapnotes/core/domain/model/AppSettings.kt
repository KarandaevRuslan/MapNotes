package com.mapnotes.core.domain.model

/**
 * Domain model representing app-wide user settings.
 *
 * This model should not contain Room annotations because it belongs to the domain layer.
 *
 * @property lastLatitude Last known user latitude, or null when no location has been saved yet.
 * @property lastLongitude Last known user longitude, or null when no location has been saved yet.
 * @property lastPlaceName Last known human-readable place name, or null when no place name has been saved yet.
 * @property lastLocationUpdatedAt Timestamp in milliseconds when the last known location was updated,
 * or null when no location has been saved yet.
 */
data class AppSettings(
  val languageCode: String = DEFAULT_LANGUAGE_CODE,
  val themeMode: ThemeMode = ThemeMode.LIGHT,
  val lastLatitude: Double? = null,
  val lastLongitude: Double? = null,
  val lastPlaceName: String? = null,
  val lastLocationUpdatedAt: Long? = null
) {
  companion object {
    const val DEFAULT_LANGUAGE_CODE = "en"
  }
}