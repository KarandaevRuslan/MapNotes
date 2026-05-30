package com.mapnotes.feature.presentation.settings.dialogs

import androidx.compose.runtime.Composable
import com.mapnotes.core.ui.components.dialog.ConfirmationDialogHost

/**
 * Shows the reset confirmation dialog only when it is requested.
 *
 * @param showResetDialog Whether the reset dialog should be visible.
 * @param isResetting Whether reset operation is currently running.
 * @param onDismiss Called when the dialog should be dismissed.
 * @param onConfirm Called when the user confirms database reset.
 */
@Composable
internal fun SettingsResetDialogHost(
  showResetDialog: Boolean,
  isResetting: Boolean,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit
) {
  ConfirmationDialogHost(
    showDialog = showResetDialog,
    title = "Reset database?",
    message = "All current notes will be deleted and the default notes will be restored. " +
      "This action cannot be undone.",
    confirmText = "Reset",
    isConfirming = isResetting,
    onDismiss = onDismiss,
    onConfirm = onConfirm
  )
}