package com.mapnotes.feature.presentation.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.app.components.AppBackButton
import com.mapnotes.core.domain.model.Note

@Composable
internal fun ViewNoteContentSection(
  note: Note,
  lastUpdatedText: String,
  modifier: Modifier = Modifier,
  showTitle: Boolean = false,
  showBackButton: Boolean = false,
  onBackClick: () -> Unit = {}
) {
  Column(
    modifier = modifier
  ) {
    if (showTitle) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        if (showBackButton) {
          AppBackButton(
            onClick = onBackClick
          )
        }

        Text(
          text = note.title,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f)
        )
      }
    }

    ViewNoteLastUpdatedRow(
      text = lastUpdatedText,
      modifier = Modifier.padding(
        top = if (showTitle) 8.dp else 0.dp
      )
    )

    Text(
      text = note.content,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(top = 16.dp)
    )
  }
}