package com.mapnotes.feature.presentation.settings.components

import androidx.compose.runtime.Composable
import com.mapnotes.core.domain.model.ThemeMode
import com.mapnotes.core.ui.components.toggle_group.ToggleGroup

@Composable
internal fun SettingsAppearanceSection(
  themeMode: ThemeMode,
  onThemeModeSelect: (ThemeMode) -> Unit
) {
  SettingsSection(title = "Appearance") {
    SettingsItem(
      label = "Theme",
      description = "Choose the app color mode"
    ) {
      ToggleGroup(
        options = THEME_MODE_OPTIONS,
        selectedOption = themeMode,
        onSelect = onThemeModeSelect
      )
    }
  }
}

private val THEME_MODE_OPTIONS = linkedMapOf(
  ThemeMode.LIGHT to "Light",
  ThemeMode.DARK to "Dark"
)