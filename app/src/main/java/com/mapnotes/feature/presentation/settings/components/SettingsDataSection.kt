package com.mapnotes.feature.presentation.settings.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
internal fun SettingsDataSection(
  isExporting: Boolean,
  isImporting: Boolean,
  isResetting: Boolean,
  onExportClick: () -> Unit,
  onImportClick: () -> Unit,
  onResetClick: () -> Unit
) {
  SettingsSection(title = "Data") {
    SettingsActionItem(
      label = "Import notes",
      description = "Load notes from a JSON file",
      icon = Icons.Default.Download,
      contentDescription = "Import notes",
      isLoading = isImporting,
      onClick = onImportClick
    )

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    SettingsActionItem(
      label = "Export notes",
      description = "Save all notes to a JSON file",
      icon = Icons.Default.Upload,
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
}