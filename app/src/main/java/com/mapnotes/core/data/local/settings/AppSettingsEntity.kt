package com.mapnotes.core.data.local.settings

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mapnotes.core.domain.model.ThemeMode

/**
 * Room entity for user-configurable app settings.
 */
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
  @PrimaryKey
  val id: Int = DEFAULT_ID,
  val languageCode: String = DEFAULT_LANGUAGE_CODE,
  val themeMode: String = ThemeMode.LIGHT.name
) {
  companion object {
    const val DEFAULT_ID = 1
    const val DEFAULT_LANGUAGE_CODE = "en"
  }
}