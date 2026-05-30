package com.mapnotes.core.ui.components.dialog

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/**
 * Generic confirmation dialog.
 *
 * @param title Dialog title.
 * @param message Dialog message.
 * @param confirmText Confirm button text.
 * @param dismissText Dismiss button text.
 * @param isConfirming Whether confirm action is currently running.
 * @param onDismiss Called when the user dismisses the dialog.
 * @param onConfirm Called when the user confirms the action.
 */
@Composable
fun ConfirmationDialog(
  title: String,
  message: String,
  confirmText: String,
  dismissText: String = "Cancel",
  isConfirming: Boolean = false,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit
) {
  AlertDialog(
    onDismissRequest = {
      if (!isConfirming) {
        onDismiss()
      }
    },
    title = {
      Text(title)
    },
    text = {
      Text(message)
    },
    confirmButton = {
      TextButton(
        enabled = !isConfirming,
        onClick = onConfirm
      ) {
        Text(confirmText)
      }
    },
    dismissButton = {
      TextButton(
        enabled = !isConfirming,
        onClick = onDismiss
      ) {
        Text(dismissText)
      }
    }
  )
}