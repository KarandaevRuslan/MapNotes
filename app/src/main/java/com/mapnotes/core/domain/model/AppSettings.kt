package com.mapnotes.core.domain.model

data class AppSettings(
  val languageCode: String = DEFAULT_LANGUAGE_CODE,
  val themeMode: ThemeMode = ThemeMode.LIGHT
) {
  companion object {
    const val DEFAULT_LANGUAGE_CODE = "en"
  }
}