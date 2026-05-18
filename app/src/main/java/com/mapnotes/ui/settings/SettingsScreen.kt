package com.mapnotes.ui.settings

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mapnotes.components.ToggleGroup
import com.mapnotes.model.Note
import com.mapnotes.model.ThemeMode
import com.mapnotes.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/**
 * Settings screen: theme, data export, database reset, and app information.
 */
@Composable
fun SettingsScreen(
  settingsViewModel: SettingsViewModel,
  notes: List<Note>
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

  var showResetDialog by remember { mutableStateOf(false) }
  var isExporting by remember { mutableStateOf(false) }
  var isResetting by remember { mutableStateOf(false) }

  val selectedThemeIndex = when (ThemeMode.from(settings.themeMode)) {
    ThemeMode.LIGHT -> 0
    ThemeMode.DARK -> 1
  }

  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult

    coroutineScope.launch {
      isExporting = true

      runCatching {
        val json = buildNotesExportJson(notes)

        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(json.toByteArray(Charsets.UTF_8))
        } ?: error("Cannot open export file")
      }.onSuccess {
        context.toast("Notes exported.")
      }.onFailure { error ->
        context.toast("Export failed: ${error.message ?: "unknown error"}")
      }

      isExporting = false
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = {
        if (!isResetting) {
          showResetDialog = false
        }
      },
      title = {
        Text("Reset database?")
      },
      text = {
        Text(
          "All current notes will be deleted and the default notes will be restored. " +
            "This action cannot be undone."
        )
      },
      confirmButton = {
        TextButton(
          enabled = !isResetting,
          onClick = {
            coroutineScope.launch {
              isResetting = true

              runCatching {
                settingsViewModel.resetDatabaseToDefaults()
              }.onSuccess {
                context.toast("Database reset to defaults.")
                showResetDialog = false
              }.onFailure { error ->
                context.toast("Reset failed: ${error.message ?: "unknown error"}")
              }

              isResetting = false
            }
          }
        ) {
          Text("Reset")
        }
      },
      dismissButton = {
        TextButton(
          enabled = !isResetting,
          onClick = {
            showResetDialog = false
          }
        ) {
          Text("Cancel")
        }
      }
    )
  }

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
          options = listOf("Light", "Dark"),
          selectedIndex = selectedThemeIndex,
          onSelect = { index ->
            val themeMode = if (index == 0) {
              ThemeMode.LIGHT
            } else {
              ThemeMode.DARK
            }

            settingsViewModel.setThemeMode(themeMode)
          }
        )
      }
    }

    SettingsSection(title = "Data") {
      SettingsItem(
        label = "Export notes",
        description = "Save all notes to a JSON file"
      ) {
        if (isExporting) {
          CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp
          )
        } else {
          IconButton(
            onClick = {
              exportLauncher.launch("mapnotes-export.json")
            }
          ) {
            Icon(
              imageVector = Icons.Default.Download,
              contentDescription = "Export notes",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp)
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      SettingsItem(
        label = "Reset database",
        description = "Restore the default notes"
      ) {
        if (isResetting) {
          CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp
          )
        } else {
          IconButton(
            onClick = {
              showResetDialog = true
            }
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset database",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp)
            )
          }
        }
      }
    }

    SettingsSection(title = "About") {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "MapNotes v1.0.0",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface
        )

        Text(
          text = "An app for creating notes linked to geographic points on the map. " +
            "Weather data is provided by Open-Meteo.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 4.dp)
        )

        Text(
          text = "Developed by Karandaev Ruslan.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 8.dp)
        )
      }
    }
  }
}

@Composable
private fun SettingsSection(
  title: String,
  content: @Composable () -> Unit
) {
  Column {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )

    Card(
      shape = RoundedCornerShape(12.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
      ),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
      content()
    }
  }
}

@Composable
private fun SettingsItem(
  label: String,
  description: String,
  action: @Composable () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
      )

      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 2.dp)
      )
    }

    action()
  }
}

private fun buildNotesExportJson(notes: List<Note>): String {
  val root = JSONObject()

  root.put("schemaVersion", 1)
  root.put("exportedAtMillis", System.currentTimeMillis())

  val notesArray = JSONArray()

  notes.forEach { note ->
    notesArray.put(
      JSONObject()
        .put("id", note.id)
        .put("title", note.title)
        .put("content", note.content)
        .put("lastUpdatedAtMillis", note.lastUpdatedAtMillis)
        .put("latitude", note.latitude)
        .put("longitude", note.longitude)
    )
  }

  root.put("notes", notesArray)

  return root.toString(2)
}

private fun Context.toast(message: String) {
  Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}