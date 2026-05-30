package com.mapnotes.feature.presentation.settings

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapnotes.app.adaptive_layout.AdaptiveLayoutType
import com.mapnotes.app.adaptive_layout.rememberAdaptiveLayoutType
import com.mapnotes.core.domain.model.ThemeMode
import com.mapnotes.feature.presentation.settings.contents.SettingsSinglePaneContent
import com.mapnotes.feature.presentation.settings.contents.SettingsTwoPaneContent

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun SettingsScreen(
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
  BoxWithConstraints(
    modifier = modifier.fillMaxSize()
  ) {
    val layoutType = rememberAdaptiveLayoutType(
      maxWidth = maxWidth,
      maxHeight = maxHeight
    )

    when (layoutType) {
      AdaptiveLayoutType.SinglePane -> {
        SettingsSinglePaneContent(
          themeMode = themeMode,
          appVersionName = appVersionName,
          isExporting = isExporting,
          isImporting = isImporting,
          isResetting = isResetting,
          onThemeModeSelect = onThemeModeSelect,
          onExportClick = onExportClick,
          onImportClick = onImportClick,
          onResetClick = onResetClick,
          modifier = Modifier.fillMaxSize()
        )
      }

      AdaptiveLayoutType.TwoPane -> {
        SettingsTwoPaneContent(
          themeMode = themeMode,
          appVersionName = appVersionName,
          isExporting = isExporting,
          isImporting = isImporting,
          isResetting = isResetting,
          onThemeModeSelect = onThemeModeSelect,
          onExportClick = onExportClick,
          onImportClick = onImportClick,
          onResetClick = onResetClick,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}