package com.mapnotes.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.presentation.notes.NotesViewModel
import com.mapnotes.core.presentation.settings.SettingsViewModel
import com.mapnotes.feature.presentation.create.CreateNoteRoute
import com.mapnotes.feature.presentation.home.HomeRoute
import com.mapnotes.feature.presentation.map.MapRoute
import com.mapnotes.feature.presentation.settings.SettingsRoute
import com.mapnotes.feature.presentation.view.ViewNoteRoute

/**
 * Main application NavHost.
 *
 * Owns screen route registration and connects navigation events from screens
 * to the root [NavHostController].
 */
@Composable
fun AppNavHost(
  navController: NavHostController,
  notesViewModel: NotesViewModel,
  settingsViewModel: SettingsViewModel,
  notes: List<Note>,
  modifier: Modifier = Modifier
) {
  Box(modifier = modifier) {
    NavHost(
      navController = navController,
      startDestination = Routes.HOME
    ) {
      homeRoute(
        notes = notes,
        notesViewModel = notesViewModel,
        onNoteClick = { noteId ->
          navController.navigate(Routes.viewNote(noteId))
        }
      )

      mapRoute(
        notes = notes,
        settingsViewModel = settingsViewModel,
        onMarkerClick = { noteId ->
          navController.navigate(Routes.viewNote(noteId))
        },
        onLongPressCreateNote = { latitude, longitude ->
          navController.navigate(Routes.create(latitude, longitude))
        }
      )

      settingsRoute(
        settingsViewModel = settingsViewModel,
        notes = notes
      )

      createNoteRoute(
        notesViewModel = notesViewModel,
        settingsViewModel = settingsViewModel,
        onBackClick = navController::popBackStack
      )

      editNoteRoute(
        notesViewModel = notesViewModel,
        settingsViewModel = settingsViewModel,
        onBackClick = navController::popBackStack
      )

      viewNoteRoute(
        notesViewModel = notesViewModel,
        settingsViewModel = settingsViewModel,
        onBackClick = navController::popBackStack,
        onEditClick = { noteId ->
          navController.navigate(Routes.editNote(noteId))
        }
      )
    }
  }
}

private fun NavGraphBuilder.homeRoute(
  notes: List<Note>,
  notesViewModel: NotesViewModel,
  onNoteClick: (Long) -> Unit
) {
  composable(Routes.HOME) {
    HomeRoute(
      notes = notes,
      onNoteClick = onNoteClick,
      onNoteDelete = { noteId ->
        notesViewModel.deleteNote(noteId)
      }
    )
  }
}

private fun NavGraphBuilder.mapRoute(
  notes: List<Note>,
  settingsViewModel: SettingsViewModel,
  onMarkerClick: (Long) -> Unit,
  onLongPressCreateNote: (Double, Double) -> Unit
) {
  composable(Routes.MAP) {
    MapRoute(
      notes = notes,
      settingsViewModel = settingsViewModel,
      onMarkerClick = onMarkerClick,
      onLongPressCreateNote = onLongPressCreateNote
    )
  }
}

private fun NavGraphBuilder.settingsRoute(
  settingsViewModel: SettingsViewModel,
  notes: List<Note>
) {
  composable(Routes.SETTINGS) {
    SettingsRoute(
      settingsViewModel = settingsViewModel,
      notes = notes
    )
  }
}

private fun NavGraphBuilder.createNoteRoute(
  notesViewModel: NotesViewModel,
  settingsViewModel: SettingsViewModel,
  onBackClick: () -> Unit
) {
  composable(
    route = Routes.CREATE_PATTERN,
    arguments = listOf(
      navArgument(Routes.ARG_LAT) {
        type = NavType.StringType
        nullable = true
        defaultValue = null
      },
      navArgument(Routes.ARG_LON) {
        type = NavType.StringType
        nullable = true
        defaultValue = null
      }
    )
  ) { backStackEntry ->
    CreateNoteRoute(
      notesViewModel = notesViewModel,
      settingsViewModel = settingsViewModel,
      prefilledLatitude = backStackEntry.getOptionalDoubleArgument(Routes.ARG_LAT),
      prefilledLongitude = backStackEntry.getOptionalDoubleArgument(Routes.ARG_LON),
      onBackClick = onBackClick
    )
  }
}

private fun NavGraphBuilder.editNoteRoute(
  notesViewModel: NotesViewModel,
  settingsViewModel: SettingsViewModel,
  onBackClick: () -> Unit
) {
  composable(
    route = Routes.EDIT_PATTERN,
    arguments = listOf(
      navArgument(Routes.ARG_NOTE_ID) {
        type = NavType.LongType
      }
    )
  ) { backStackEntry ->
    val noteId = backStackEntry.getOptionalNoteId() ?: run {
      onBackClick()
      return@composable
    }

    val editedNoteState = produceState<Note?>(initialValue = null, noteId) {
      notesViewModel.getNoteById(noteId) { note ->
        value = note
      }
    }

    val editedNote = editedNoteState.value ?: return@composable

    CreateNoteRoute(
      notesViewModel = notesViewModel,
      settingsViewModel = settingsViewModel,
      editedNote = editedNote,
      onBackClick = onBackClick
    )
  }
}

private fun NavGraphBuilder.viewNoteRoute(
  notesViewModel: NotesViewModel,
  settingsViewModel: SettingsViewModel,
  onBackClick: () -> Unit,
  onEditClick: (Long) -> Unit
) {
  composable(
    route = Routes.VIEW_PATTERN,
    arguments = listOf(
      navArgument(Routes.ARG_NOTE_ID) {
        type = NavType.LongType
      }
    )
  ) { backStackEntry ->
    val noteId = backStackEntry.getOptionalNoteId() ?: run {
      onBackClick()
      return@composable
    }

    val noteState = produceState<Note?>(initialValue = null, noteId) {
      notesViewModel.getNoteById(noteId) { note ->
        value = note
      }
    }

    ViewNoteRoute(
      note = noteState.value,
      settingsViewModel = settingsViewModel,
      onBackClick = onBackClick,
      onEditClick = onEditClick,
      onDeleteClick = { id ->
        notesViewModel.deleteNote(id)
      }
    )
  }
}