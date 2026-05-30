package com.mapnotes.feature.presentation.create.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Title input field for the create/edit note form.
 *
 * @param value Current title value.
 * @param onValueChange Called when the title changes.
 * @param modifier Modifier applied to the field container.
 */
@Composable
internal fun CreateNoteTitleField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
  ) {
    Text(
      text = "Title",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(bottom = 6.dp)
    )

    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      placeholder = {
        Text("Enter place name…")
      },
      isError = value.isBlank(),
      supportingText = {
        if (value.isBlank()) {
          Text("Title is required")
        }
      },
      modifier = Modifier.fillMaxWidth(),
      singleLine = true
    )
  }
}

/**
 * Content input field for the create/edit note form.
 *
 * @param value Current note content value.
 * @param onValueChange Called when the content changes.
 * @param modifier Modifier applied to the field container.
 */
@Composable
internal fun CreateNoteContentField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
  ) {
    Text(
      text = "Note",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(bottom = 6.dp)
    )

    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      placeholder = {
        Text("Describe your impressions…")
      },
      modifier = Modifier
        .fillMaxWidth()
        .height(140.dp),
      maxLines = 6
    )
  }
}