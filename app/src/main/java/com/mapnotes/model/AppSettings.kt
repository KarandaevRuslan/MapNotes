package com.mapnotes.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
  @PrimaryKey
  val id: Int = DEFAULT_ID,

  // Reserved for future localization support.
  val languageCode: String = "en",

  val themeMode: String = ThemeMode.LIGHT.name
) {
  companion object {
    const val DEFAULT_ID = 1
  }
}

enum class ThemeMode {
  LIGHT,
  DARK;

  companion object {
    fun from(value: String): ThemeMode {
      return entries.firstOrNull { it.name == value } ?: LIGHT
    }
  }
}