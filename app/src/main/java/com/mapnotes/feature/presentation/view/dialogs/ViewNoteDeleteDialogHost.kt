package com.mapnotes.feature.presentation.view.dialogs

import androidx.compose.runtime.Composable
import com.mapnotes.core.ui.components.dialog.ConfirmationDialogHost

/**
 * Shows the delete confirmation dialog only when it is requested.
 *
 * @param showDeleteDialog Whether the delete dialog should be visible.
 * @param noteTitle Title of the note being deleted.
 * @param onDismiss Called when the dialog should be dismissed.
 * @param onConfirm Called when the user confirms note deletion.
 */
@Composable
internal fun ViewNoteDeleteDialogHost(
  showDeleteDialog: Boolean,
  noteTitle: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit
) {
  ConfirmationDialogHost(
    showDialog = showDeleteDialog,
    title = "Delete note?",
    message = "\"${noteTitle.ifBlank { "Untitled note" }}\" will be permanently deleted. " +
      "This action cannot be undone.",
    confirmText = "Delete",
    onDismiss = onDismiss,
    onConfirm = onConfirm
  )
}