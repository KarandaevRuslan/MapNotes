package com.mapnotes.feature.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.ThemeMode
import com.mapnotes.core.ui.components.toggle_group.ToggleGroup
import com.mapnotes.feature.presentation.settings.components.SettingsAboutContent
import com.mapnotes.feature.presentation.settings.components.SettingsActionItem
import com.mapnotes.feature.presentation.settings.components.SettingsItem
import com.mapnotes.feature.presentation.settings.components.SettingsSection

/**
 * Stateless settings screen UI.
 *
 * This composable does not own side effects:
 * - it does not collect ViewModel state;
 * - it does not launch Android document pickers;
 * - it does not write files;
 * - it does not show toast messages;
 * - it does not reset data directly.
 *
 * @param themeMode Currently selected theme mode.
 * @param isExporting Whether notes export is currently running.
 * @param isResetting Whether database reset is currently running.
 * @param onThemeModeSelect Called when the user selects a theme mode.
 * @param onExportClick Called when the user requests notes export.
 * @param onResetClick Called when the user requests database reset.
 */
@Composable
fun SettingsScreen(
  themeMode: ThemeMode,
  isExporting: Boolean,
  isResetting: Boolean,
  onThemeModeSelect: (ThemeMode) -> Unit,
  onExportClick: () -> Unit,
  onResetClick: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp)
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

    SettingsSection(title = "Data") {
      SettingsActionItem(
        label = "Export notes",
        description = "Save all notes to a JSON file",
        icon = Icons.Default.Download,
        contentDescription = "Export notes",
        isLoading = isExporting,
        onClick = onExportClick
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      SettingsActionItem(
        label = "Reset database",
        description = "Restore the default notes",
        icon = Icons.Default.Refresh,
        contentDescription = "Reset database",
        isLoading = isResetting,
        onClick = onResetClick
      )
    }

    SettingsSection(title = "About") {
      SettingsAboutContent()
    }
  }
}

private val THEME_MODE_OPTIONS = linkedMapOf(
  ThemeMode.LIGHT to "Light",
  ThemeMode.DARK to "Dark"
)