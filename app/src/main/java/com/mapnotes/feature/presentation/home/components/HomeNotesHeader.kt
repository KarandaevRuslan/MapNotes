package com.mapnotes.feature.presentation.home.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.feature.presentation.home.HOME_NOTES_SECTION_TITLE

/**
 * Header displayed above the user's notes list.
 *
 * @param modifier Modifier applied to the header text.
 */
@Composable
internal fun HomeNotesHeader(
  modifier: Modifier = Modifier
) {
  Text(
    text = HOME_NOTES_SECTION_TITLE,
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = modifier.padding(
      start = 4.dp,
      top = 4.dp
    )
  )
}