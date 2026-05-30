package com.mapnotes.feature.presentation.home.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import com.mapnotes.core.domain.model.Note

internal fun LazyListScope.homeNoteItems(
  notes: List<Note>,
  deletingNoteIds: Set<Long>,
  onNoteClick: (Long) -> Unit,
  onNoteExport: (Note) -> Unit,
  onNoteDeleteRequest: (Long) -> Unit,
  onNoteDeleteAnimationFinished: (Long) -> Unit
) {
  items(
    items = notes,
    key = { note -> note.id }
  ) { note ->
    AnimatedNoteCard(
      note = note,
      isDeleting = deletingNoteIds.contains(note.id),
      onClick = {
        onNoteClick(note.id)
      },
      onExport = {
        onNoteExport(note)
      },
      onDeleteRequest = {
        onNoteDeleteRequest(note.id)
      },
      onDeleteAnimationFinished = {
        onNoteDeleteAnimationFinished(note.id)
      }
    )
  }
}