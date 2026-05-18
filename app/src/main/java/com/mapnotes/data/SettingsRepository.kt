package com.mapnotes.data

import com.mapnotes.model.AppSettings
import com.mapnotes.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
  private val dao: SettingsDao
) {

  fun observeSettings(): Flow<AppSettings> {
    return dao.observeSettings()
      .map { settings -> settings ?: AppSettings() }
  }

  suspend fun ensureDefaults() {
    if (dao.getSettings() == null) {
      dao.upsert(AppSettings())
    }
  }

  suspend fun setThemeMode(themeMode: ThemeMode) {
    val current = dao.getSettings() ?: AppSettings()

    dao.upsert(
      current.copy(
        themeMode = themeMode.name
      )
    )
  }

  suspend fun setLanguageCode(languageCode: String) {
    val current = dao.getSettings() ?: AppSettings()

    dao.upsert(
      current.copy(
        languageCode = languageCode
      )
    )
  }
}