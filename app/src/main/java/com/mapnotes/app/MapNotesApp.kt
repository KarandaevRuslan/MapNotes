package com.mapnotes.app

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mapnotes.app.adaptive_layout.rememberAdaptiveLayoutType
import com.mapnotes.app.navigation.AppNavHost
import com.mapnotes.app.navigation.rememberAppDestination
import com.mapnotes.app.scaffold.MapNotesScaffold
import com.mapnotes.core.presentation.notes.NotesViewModel
import com.mapnotes.core.presentation.persisted.PersistedAppStateViewModel
import com.mapnotes.core.presentation.settings.SettingsViewModel

/**
 * Root composable of the MapNotes application.
 *
 * This function wires navigation, screen-level ViewModels, adaptive layout,
 * and the application scaffold together.
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun MapNotesApp(
  app: MapNotesApplication,
  settingsViewModel: SettingsViewModel,
  persistedAppStateViewModel: PersistedAppStateViewModel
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

  BoxWithConstraints {
    val layoutType = rememberAdaptiveLayoutType(
      maxWidth = maxWidth,
      maxHeight = maxHeight
    )

    MapNotesScaffold(
      destination = destination,
      layoutType = layoutType,
      navController = navController
    ) { contentModifier ->
      AppNavHost(
        navController = navController,
        notesViewModel = notesViewModel,
        settingsViewModel = settingsViewModel,
        persistedAppStateViewModel = persistedAppStateViewModel,
        notes = notes,
        modifier = contentModifier
      )
    }
  }
}