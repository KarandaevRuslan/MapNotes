package com.mapnotes.navigation

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mapnotes.model.Note
import com.mapnotes.ui.create.CreateNoteScreen
import com.mapnotes.ui.home.HomeScreen
import com.mapnotes.ui.map.MapScreen
import com.mapnotes.ui.settings.SettingsScreen
import com.mapnotes.ui.view.ViewNoteScreen
import com.mapnotes.viewmodel.NoteViewModel
import com.mapnotes.viewmodel.SettingsViewModel

private const val NAV_TAG = "AppNavigation"

/**
 * Application navigation routes.
 *
 * Coordinates for the CREATE route are passed as strings (NavType.StringType)
 * to avoid precision loss during Double ↔ Float conversion in NavType.FloatType
 * (Nav 2.7.7 does not have a separate DoubleType).
 */
object Routes {
  const val HOME = "home"
  const val MAP = "map"
  const val SETTINGS = "settings"

  const val CREATE = "create?lat={lat}&lon={lon}"
  const val ARG_LAT = "lat"
  const val ARG_LON = "lon"
  const val ARG_NOTE_ID = "noteId"

  const val VIEW = "view/{noteId}"
  const val EDIT = "edit/{noteId}"

  /**
   * Builds the URL for navigating to the note creation screen with optional coordinates.
   * If coordinates are not provided, returns a short URL without a query so the backstack
   * is not cluttered with empty parameters.
   */
  fun create(latitude: Double? = null, longitude: Double? = null): String {
    if (latitude == null || longitude == null) return "create"
    return "create?lat=$latitude&lon=$longitude"
  }

  fun viewNote(noteId: Long): String = "view/$noteId"
  fun editNote(noteId: Long): String = "edit/$noteId"
}

/**
 * Main NavHost with routes for all screens.
 */
@Composable
fun AppNavigation(
  navController: NavHostController,
  viewModel: NoteViewModel,
  settingsViewModel: SettingsViewModel,
  notes: List<Note>,
  modifier: Modifier = Modifier
) {
  Box(modifier = modifier) {
    NavHost(
      navController = navController,
      startDestination = Routes.HOME
    ) {
      composable(Routes.HOME) {
        HomeScreen(
          notes = notes,
          onNoteClick = { noteId ->
            navController.navigate(Routes.viewNote(noteId))
          }
        )
      }

      composable(Routes.MAP) {
        MapScreen(
          notes = notes,
          onMarkerClick = { noteId ->
            navController.navigate(Routes.viewNote(noteId))
          },
          onLongPressCreateNote = { lat, lon ->
            navController.navigate(Routes.create(lat, lon))
          }
        )
      }

      composable(Routes.SETTINGS) {
        SettingsScreen(
          settingsViewModel = settingsViewModel,
          notes = notes
        )
      }

      composable(
        route = Routes.CREATE,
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
        val lat = backStackEntry.arguments
          ?.getString(Routes.ARG_LAT)
          ?.takeIf { it.isNotBlank() }
          ?.toDoubleOrNull()
        val lon = backStackEntry.arguments
          ?.getString(Routes.ARG_LON)
          ?.takeIf { it.isNotBlank() }
          ?.toDoubleOrNull()
        CreateNoteScreen(
          viewModel = viewModel,
          prefilledLatitude = lat,
          prefilledLongitude = lon,
          onBackClick = { navController.popBackStack() }
        )
      }

      composable(
        route = Routes.EDIT,
        arguments = listOf(navArgument(Routes.ARG_NOTE_ID) { type = NavType.LongType })
      ) { backStackEntry ->
        val noteId = backStackEntry.arguments?.getLong(Routes.ARG_NOTE_ID)
        if (noteId == null) {
          Log.w(NAV_TAG, "noteId is missing on the EDIT route - navigating back")
          navController.popBackStack()
          return@composable
        }
        CreateNoteScreen(
          viewModel = viewModel,
          editNoteId = noteId,
          onBackClick = { navController.popBackStack() }
        )
      }

      composable(
        route = Routes.VIEW,
        arguments = listOf(navArgument(Routes.ARG_NOTE_ID) { type = NavType.LongType })
      ) { backStackEntry ->
        val noteId = backStackEntry.arguments?.getLong(Routes.ARG_NOTE_ID)
        if (noteId == null) {
          Log.w(NAV_TAG, "noteId is missing on the VIEW route - navigating back")
          navController.popBackStack()
          return@composable
        }
        ViewNoteScreen(
          noteId = noteId,
          viewModel = viewModel,
          onBackClick = { navController.popBackStack() },
          onEditClick = { id ->
            navController.navigate(Routes.editNote(id))
          },
          onDeleteClick = { id ->
            viewModel.deleteNote(id)
          }
        )
      }
    }
  }
}