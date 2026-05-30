package com.mapnotes.feature.presentation.settings.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/**
 * Confirmation dialog for resetting the notes database.
 *
 * @param isResetting Whether reset operation is currently running.
 * @param onDismiss Called when the user dismisses the dialog.
 * @param onConfirm Called when the user confirms database reset.
 */
@Composable
internal fun SettingsResetDialog(
  isResetting: Boolean,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit
) {
  AlertDialog(
    onDismissRequest = {
      if (!isResetting) {
        onDismiss()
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
        onClick = onConfirm
      ) {
        Text("Reset")
      }
    },
    dismissButton = {
      TextButton(
        enabled = !isResetting,
        onClick = onDismiss
      ) {
        Text("Cancel")
      }
    }
  )
}