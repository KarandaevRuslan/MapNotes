package com.mapnotes.core.ui.components.dialog

import androidx.compose.runtime.Composable

/**
 * Shows a confirmation dialog only when it is requested.
 *
 * @param showDialog Whether the dialog should be visible.
 * @param title Dialog title.
 * @param message Dialog message.
 * @param confirmText Confirm button text.
 * @param dismissText Dismiss button text.
 * @param isConfirming Whether confirm action is currently running.
 * @param onDismiss Called when the dialog should be dismissed.
 * @param onConfirm Called when the user confirms the action.
 */
@Composable
fun ConfirmationDialogHost(
  showDialog: Boolean,
  title: String,
  message: String,
  confirmText: String,
  dismissText: String = "Cancel",
  isConfirming: Boolean = false,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit
) {
  if (!showDialog) return

  ConfirmationDialog(
    title = title,
    message = message,
    confirmText = confirmText,
    dismissText = dismissText,
    isConfirming = isConfirming,
    onDismiss = onDismiss,
    onConfirm = onConfirm
  )
}