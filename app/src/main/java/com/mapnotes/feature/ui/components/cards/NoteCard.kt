package com.mapnotes.feature.ui.components.cards

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.ui.components.card.AppCard
import com.mapnotes.core.ui.components.card.AppCardContent
import com.mapnotes.core.ui.components.card.AppCardDefaults
import com.mapnotes.core.ui.components.card.AppCardIconBox
import com.mapnotes.core.ui.components.card.AppCardSwipeAction
import com.mapnotes.core.ui.components.card.AppSwipeActionCard
import com.mapnotes.core.util.formatters.formatLastUpdatedAt

/**
 * Note card with feature-specific swipe actions.
 *
 * Swipe behavior:
 * - start-to-end swipe exports the note;
 * - end-to-start swipe deletes the note.
 *
 * The base [AppCard] remains generic. Note-specific behavior is composed here.
 *
 * @param note Note displayed by the card.
 * @param onClick Called when the card is clicked.
 * @param onExport Called when the note export swipe action is triggered.
 * @param onDelete Called when the note delete swipe action is triggered.
 * @param modifier Modifier applied to the swipeable card.
 */
@Composable
fun NoteCard(
  note: Note,
  onClick: () -> Unit,
  onExport: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  val uiModel = remember(note) {
    NoteCardUiModel(
      title = note.title,
      subtitle = note.content.asSingleLinePreview(),
      supportingText = formatLastUpdatedAt(note.lastUpdatedAtMillis)
    )
  }

  val cardShape = AppCardDefaults.shape

  val exportAction = AppCardSwipeAction(
    label = "Export",
    icon = Icons.Default.FileDownload,
    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
  )

  val deleteAction = AppCardSwipeAction(
    label = "Delete",
    icon = Icons.Default.Delete,
    backgroundColor = MaterialTheme.colorScheme.errorContainer,
    contentColor = MaterialTheme.colorScheme.onErrorContainer
  )

  AppSwipeActionCard(
    modifier = modifier.fillMaxWidth(),
    shape = cardShape,
    startToEndAction = exportAction,
    endToStartAction = deleteAction,
    onStartToEnd = onExport,
    onEndToStart = onDelete
  ) {
    AppCard(
      modifier = Modifier.fillMaxWidth(),
      shape = cardShape,
      onClick = onClick
    ) {
      AppCardContent(
        title = uiModel.title,
        subtitle = uiModel.subtitle,
        supportingText = uiModel.supportingText,
        leadingContent = {
          AppCardIconBox {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              modifier = Modifier
                .size(40.dp)
                .padding(10.dp)
            )
          }
        }
      )
    }
  }
}

private data class NoteCardUiModel(
  val title: String,
  val subtitle: String,
  val supportingText: String
)

/**
 * Converts multiline note content into a compact single-line preview.
 *
 * @return Content with line breaks replaced by spaces.
 */
private fun String.asSingleLinePreview(): String {
  return replace("\n", " ")
}