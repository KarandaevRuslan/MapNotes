package com.mapnotes.feature.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mapnotes.BuildConfig
import com.mapnotes.app.rememberMapNotesApp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.json.JSON_MIME_TYPE
import com.mapnotes.core.json.JSON_MIME_TYPES
import com.mapnotes.core.json.export_json.notes.NOTES_EXPORT_FILE_NAME
import com.mapnotes.core.json.export_json.notes.buildNotesExportJson
import com.mapnotes.core.json.export_json.rememberDocumentExporter
import com.mapnotes.core.json.import_json.notes.parseNotesImportJson
import com.mapnotes.core.json.import_json.rememberDocumentImporter
import com.mapnotes.core.presentation.settings.SettingsViewModel
import com.mapnotes.feature.presentation.settings.dialogs.SettingsResetDialogHost
import com.mapnotes.feature.presentation.settings.reset.rememberResetNotesToDefaultsAction

@Composable
fun SettingsRoute(
  settingsViewModel: SettingsViewModel,
  notes: List<Note>
) {
  val app = rememberMapNotesApp()

  val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

  var showResetDialog by remember { mutableStateOf(false) }
  var isExporting by remember { mutableStateOf(false) }
  var isImporting by remember { mutableStateOf(false) }
  var isResetting by remember { mutableStateOf(false) }

  val exportNotes = rememberDocumentExporter<List<Note>>(
    mimeType = JSON_MIME_TYPE,
    buildFileName = {
      NOTES_EXPORT_FILE_NAME
    },
    buildContent = { notesToExport ->
      buildNotesExportJson(
        notes = notesToExport,
        moshi = app.moshi
      )
    },
    successMessage = "Notes exported.",
    onExportingChange = { exporting ->
      isExporting = exporting
    }
  )

  val importNotes = rememberDocumentImporter<List<Note>>(
    mimeTypes = JSON_MIME_TYPES,
    parseContent = { json ->
      parseNotesImportJson(
        json = json,
        moshi = app.moshi,
        preserveIds = false
      )
    },
    onImport = { importedNotes ->
      settingsViewModel.importNotes(importedNotes)
    },
    successMessage = "Notes imported.",
    onImportingChange = { importing ->
      isImporting = importing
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
    appVersionName = BuildConfig.VERSION_NAME,
    isExporting = isExporting,
    isImporting = isImporting,
    isResetting = isResetting,
    onThemeModeSelect = settingsViewModel::setThemeMode,
    onExportClick = {
      exportNotes(notes)
    },
    onImportClick = importNotes,
    onResetClick = {
      showResetDialog = true
    }
  )
}