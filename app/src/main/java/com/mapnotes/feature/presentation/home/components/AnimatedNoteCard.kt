package com.mapnotes.feature.presentation.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mapnotes.core.domain.model.Note
import com.mapnotes.feature.presentation.home.NOTE_DELETE_ANIMATION_DURATION_MILLIS
import com.mapnotes.feature.ui.components.cards.NoteCard
import kotlinx.coroutines.delay

/**
 * Note card wrapper with delayed delete animation.
 *
 * The card is not deleted immediately after the delete action. Instead, it first
 * plays the exit animation and then calls [onDeleteAnimationFinished].
 *
 * @param note Note displayed by the card.
 * @param isDeleting Whether this note is currently playing delete animation.
 * @param onClick Called when the note card is clicked.
 * @param onExport Called when the note export swipe action is triggered.
 * @param onDeleteRequest Called when the note delete swipe action is triggered.
 * @param onDeleteAnimationFinished Called after the delete animation finishes.
 * @param modifier Modifier applied to the visibility wrapper.
 */
@Composable
internal fun AnimatedNoteCard(
  note: Note,
  isDeleting: Boolean,
  onClick: () -> Unit,
  onExport: () -> Unit,
  onDeleteRequest: () -> Unit,
  onDeleteAnimationFinished: () -> Unit,
  modifier: Modifier = Modifier
) {
  LaunchedEffect(note.id, isDeleting) {
    if (isDeleting) {
      delay(NOTE_DELETE_ANIMATION_DURATION_MILLIS.toLong())
      onDeleteAnimationFinished()
    }
  }

  AnimatedVisibility(
    visible = !isDeleting,
    modifier = modifier,
    enter = fadeIn(
      animationSpec = tween(NOTE_DELETE_ANIMATION_DURATION_MILLIS)
    ) + expandVertically(
      animationSpec = tween(NOTE_DELETE_ANIMATION_DURATION_MILLIS)
    ),
    exit = fadeOut(
      animationSpec = tween(NOTE_DELETE_ANIMATION_DURATION_MILLIS)
    ) + shrinkVertically(
      animationSpec = tween(NOTE_DELETE_ANIMATION_DURATION_MILLIS)
    )
  ) {
    NoteCard(
      note = note,
      onClick = onClick,
      onExport = onExport,
      onDelete = onDeleteRequest
    )
  }
}