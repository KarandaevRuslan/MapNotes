package com.mapnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mapnotes.components.BottomNavBar
import com.mapnotes.model.ThemeMode
import com.mapnotes.navigation.AppNavigation
import com.mapnotes.navigation.Routes
import com.mapnotes.ui.rememberMapApp
import com.mapnotes.ui.theme.MapNotesTheme
import com.mapnotes.viewmodel.NoteViewModel
import com.mapnotes.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()

    setContent {
      val app = rememberMapApp()

      val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
          settingsRepository = app.settingsRepository,
          noteRepository = app.noteRepository
        )
      )

      val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

      MapNotesTheme(
        themeMode = ThemeMode.from(settings.themeMode)
      ) {
        MapNotesApp(
          settingsViewModel = settingsViewModel
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapNotesApp(settingsViewModel: SettingsViewModel) {
  val app = rememberMapApp()

  val noteViewModel: NoteViewModel = viewModel(
    factory = NoteViewModel.Factory(app.noteRepository)
  )

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val isMainScreen = currentRoute in listOf(
    Routes.HOME,
    Routes.MAP,
    Routes.SETTINGS
  )

  val isCreateScreen = currentRoute?.startsWith("create") == true
  val isViewScreen = currentRoute?.startsWith("view/") == true
  val isEditScreen = currentRoute?.startsWith("edit/") == true

  val notes by noteViewModel.notes.collectAsStateWithLifecycle()

  val topBarTitle by remember(currentRoute, navBackStackEntry, notes) {
    derivedStateOf {
      when {
        currentRoute == Routes.HOME -> "Map Notes"
        currentRoute == Routes.MAP -> "Map"
        currentRoute == Routes.SETTINGS -> "Settings"
        isCreateScreen -> "New note"
        isEditScreen -> "Edit note"
        isViewScreen -> {
          val noteId = navBackStackEntry?.arguments?.getLong(Routes.ARG_NOTE_ID)
          noteId
            ?.let { id -> notes.find { note -> note.id == id }?.title }
            ?: "Note"
        }

        else -> "Map Notes"
      }
    }
  }

  Scaffold(
    topBar = {
      // The map screen has its own overlay, so the app top bar is hidden there.
      if (currentRoute != Routes.MAP) {
        TopAppBar(
          title = { Text(topBarTitle) },
          navigationIcon = {
            if (!isMainScreen) {
              IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back"
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
          )
        )
      }
    },
    bottomBar = {
      if (isMainScreen) {
        BottomNavBar(
          currentRoute = currentRoute,
          onNavigate = { route ->
            navController.navigate(route) {
              // Avoid duplicating top-level destinations in the back stack.
              popUpTo(Routes.HOME) {
                saveState = true
              }

              launchSingleTop = true
              restoreState = true
            }
          }
        )
      }
    },
    floatingActionButton = {
      if (currentRoute == Routes.HOME) {
        FloatingActionButton(
          onClick = { navController.navigate(Routes.create()) },
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "New note"
          )
        }
      }
    }
  ) { innerPadding ->
    AppNavigation(
      navController = navController,
      viewModel = noteViewModel,
      settingsViewModel = settingsViewModel,
      notes = notes,
      modifier = Modifier.padding(innerPadding)
    )
  }
}