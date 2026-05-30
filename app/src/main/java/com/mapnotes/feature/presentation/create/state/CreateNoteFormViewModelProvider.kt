package com.mapnotes.feature.presentation.create.state

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapnotes.core.domain.model.location.MapPoint
import com.mapnotes.core.presentation.savedStateViewModelFactory

/**
 * Creates create/edit note form state scoped to the current navigation destination.
 *
 * This avoids separate Compose saveable states for portrait and landscape layouts.
 */
@Composable
internal fun rememberCreateNoteFormViewModel(
  initialSelectedPoint: MapPoint?,
  viewModelKey: String
): CreateNoteFormViewModel {
  return viewModel(
    key = viewModelKey,
    factory = savedStateViewModelFactory { savedStateHandle ->
      CreateNoteFormViewModel(
        savedStateHandle = savedStateHandle,
        initialSelectedPoint = initialSelectedPoint
      )
    }
  )
}