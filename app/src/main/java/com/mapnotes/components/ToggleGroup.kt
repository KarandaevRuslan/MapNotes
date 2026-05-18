package com.mapnotes.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/**
 * Multi-option toggle group - used in settings.
 */
@Composable
fun ToggleGroup(
  options: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(20.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant)
  ) {
    options.forEachIndexed { index, option ->
      val isSelected = index == selectedIndex
      Text(
        text = option,
        style = MaterialTheme.typography.labelLarge,
        color = if (isSelected) {
          MaterialTheme.colorScheme.onPrimary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier
          .clip(RoundedCornerShape(20.dp))
          .then(
            if (isSelected) {
              Modifier.background(MaterialTheme.colorScheme.primary)
            } else {
              Modifier
            }
          )
          .clickable { onSelect(index) }
          .padding(horizontal = 14.dp, vertical = 8.dp)
      )
    }
  }
}