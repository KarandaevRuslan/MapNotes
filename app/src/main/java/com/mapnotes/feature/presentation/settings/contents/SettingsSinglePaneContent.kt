package com.mapnotes.feature.presentation.settings.contents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.ThemeMode
import com.mapnotes.feature.presentation.settings.components.SettingsAboutSection
import com.mapnotes.feature.presentation.settings.components.SettingsAppearanceSection
import com.mapnotes.feature.presentation.settings.components.SettingsDataSection

@Composable
internal fun SettingsSinglePaneContent(
  themeMode: ThemeMode,
  appVersionName: String,
  isExporting: Boolean,
  isImporting: Boolean,
  isResetting: Boolean,
  onThemeModeSelect: (ThemeMode) -> Unit,
  onExportClick: () -> Unit,
  onImportClick: () -> Unit,
  onResetClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp)
  ) {
    SettingsAppearanceSection(
      themeMode = themeMode,
      onThemeModeSelect = onThemeModeSelect
    )

    SettingsDataSection(
      isExporting = isExporting,
      isImporting = isImporting,
      isResetting = isResetting,
      onExportClick = onExportClick,
      onImportClick = onImportClick,
      onResetClick = onResetClick
    )

    SettingsAboutSection(
      appVersionName = appVersionName
    )
  }
}