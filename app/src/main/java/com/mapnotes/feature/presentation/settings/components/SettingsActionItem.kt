package com.mapnotes.feature.presentation.settings.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Settings row with a trailing action button or loading indicator.
 *
 * @param label Main row title.
 * @param description Secondary row description.
 * @param icon Icon displayed inside the action button.
 * @param contentDescription Accessibility description for the action icon.
 * @param isLoading Whether the loading indicator should be shown instead of the button.
 * @param onClick Called when the user clicks the action button.
 */
@Composable
internal fun SettingsActionItem(
  label: String,
  description: String,
  icon: ImageVector,
  contentDescription: String,
  isLoading: Boolean,
  onClick: () -> Unit
) {
  SettingsItem(
    label = label,
    description = description
  ) {
    if (isLoading) {
      CircularProgressIndicator(
        modifier = Modifier.size(24.dp),
        strokeWidth = 2.dp
      )
    } else {
      IconButton(
        onClick = onClick
      ) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(24.dp)
        )
      }
    }
  }
}