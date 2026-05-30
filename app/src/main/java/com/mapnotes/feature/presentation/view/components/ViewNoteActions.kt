package com.mapnotes.feature.presentation.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun ViewNoteActions(
  onEditClick: () -> Unit,
  onDeleteClick: () -> Unit
) {

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 24.dp, bottom = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    OutlinedButton(
      onClick = onEditClick,
      modifier = Modifier.weight(1f),
      shape = RoundedCornerShape(28.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Edit,
        contentDescription = null,
        modifier = Modifier.size(18.dp)
      )

      Text(
        text = "Edit",
        modifier = Modifier.padding(start = 8.dp)
      )
    }

    OutlinedButton(
      onClick = onDeleteClick,
      modifier = Modifier.weight(1f),
      shape = RoundedCornerShape(28.dp),
      colors = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.error
      )
    ) {
      Icon(
        imageVector = Icons.Default.Delete,
        contentDescription = null,
        modifier = Modifier.size(18.dp)
      )

      Text(
        text = "Delete",
        modifier = Modifier.padding(start = 8.dp)
      )
    }
  }
}