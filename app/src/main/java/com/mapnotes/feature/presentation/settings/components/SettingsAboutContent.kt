package com.mapnotes.feature.presentation.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Displays static information about the application.
 */
@Composable
internal fun SettingsAboutContent() {
  Column(
    modifier = Modifier.padding(16.dp)
  ) {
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