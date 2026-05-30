package com.mapnotes.feature.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.export.JSON_MIME_TYPE
import com.mapnotes.core.export.notes.NOTES_EXPORT_FILE_NAME
import com.mapnotes.core.export.notes.buildNotesExportJson
import com.mapnotes.core.export.rememberDocumentExporter
import com.mapnotes.core.presentation.settings.SettingsViewModel
import com.mapnotes.feature.presentation.settings.dialogs.SettingsResetDialogHost
import com.mapnotes.feature.presentation.settings.reset.rememberResetNotesToDefaultsAction

/**
 * Route-level container for the settings feature.
 *
 * This composable owns feature side effects:
 * - collecting settings state from [SettingsViewModel];
 * - launching notes export flow;
 * - showing reset confirmation dialog;
 * - resetting notes to default values.
 *
 * [SettingsScreen] remains a stateless UI-only composable.
 *
 * @param settingsViewModel ViewModel that exposes settings state and actions.
 * @param notes Notes currently available for export.
 */
@Composable
fun SettingsRoute(
  settingsViewModel: SettingsViewModel,
  notes: List<Note>
) {
  val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

  var showResetDialog by remember { mutableStateOf(false) }
  var isExporting by remember { mutableStateOf(false) }
  var isResetting by remember { mutableStateOf(false) }

  val exportNotes = rememberDocumentExporter<List<Note>>(
    mimeType = JSON_MIME_TYPE,
    buildFileName = {
      NOTES_EXPORT_FILE_NAME
    },
    buildContent = { notesToExport ->
      buildNotesExportJson(notesToExport)
    },
    successMessage = "Notes exported.",
    onExportingChange = { exporting ->
      isExporting = exporting
    }
  )

  val resetNotesToDefaults = rememberResetNotesToDefaultsAction(
    resetNotesToDefaults = settingsViewModel::resetNotesToDefaults,
    onResettingChange = { resetting ->
      isResetting = resetting
    },
    onResetSuccess = {
      showResetDialog = false
    }
  )

  SettingsResetDialogHost(
    showResetDialog = showResetDialog,
    isResetting = isResetting,
    onDismiss = {
      showResetDialog = false
    },
    onConfirm = resetNotesToDefaults
  )

  SettingsScreen(
    themeMode = settings.themeMode,
    isExporting = isExporting,
    isResetting = isResetting,
    onThemeModeSelect = settingsViewModel::setThemeMode,
    onExportClick = {
      exportNotes(notes)
    },
    onResetClick = {
      showResetDialog = true
    }
  )
}