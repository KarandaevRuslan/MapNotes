package com.mapnotes.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mapnotes.app.navigation.AppNavHost
import com.mapnotes.app.navigation.rememberAppDestination
import com.mapnotes.core.presentation.notes.NotesViewModel
import com.mapnotes.core.presentation.settings.SettingsViewModel

/**
 * Root composable of the MapNotes application.
 *
 * This function wires navigation, screen-level ViewModels, and the application scaffold together.
 */
@Composable
fun MapNotesApp(
  app: MapNotesApplication,
  settingsViewModel: SettingsViewModel
) {
  val notesViewModel: NotesViewModel = viewModel(
    factory = NotesViewModel.factory(app.noteRepository)
  )

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val notes by notesViewModel.notes.collectAsStateWithLifecycle()

  val destination = rememberAppDestination(
    navBackStackEntry = navBackStackEntry,
    notes = notes
  )

  MapNotesScaffold(
    destination = destination,
    navController = navController
  ) { contentModifier ->
    AppNavHost(
      navController = navController,
      notesViewModel = notesViewModel,
      settingsViewModel = settingsViewModel,
      notes = notes,
      modifier = contentModifier
    )
  }
}