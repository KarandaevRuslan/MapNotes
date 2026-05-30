package com.mapnotes.feature.presentation.settings.components

import androidx.compose.runtime.Composable

@Composable
internal fun SettingsAboutSection(
  appVersionName: String
) {
  SettingsSection(title = "About") {
    SettingsAboutContent(
      appVersionName = appVersionName
    )
  }
}