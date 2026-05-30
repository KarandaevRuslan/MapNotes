package com.mapnotes.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavBackStackEntry
import com.mapnotes.core.domain.model.Note

/**
 * Describes app-level UI chrome for the current navigation destination.
 *
 * This model keeps route-specific scaffold decisions, such as top bar visibility,
 * bottom navigation visibility, title, and FAB visibility, outside of the root composable.
 */
data class AppDestination(
  val route: String?,
  val title: String,
  val showTopBar: Boolean,
  val showBackButton: Boolean,
  val showBottomBar: Boolean,
  val showCreateNoteFab: Boolean,
  val protectStatusBar: Boolean
)

/**
 * Creates an [AppDestination] from the current navigation back stack entry and app data.
 *
 * @param navBackStackEntry Current navigation back stack entry.
 * @param notes Notes used to resolve the title for note detail screens.
 */
@Composable
fun rememberAppDestination(
  navBackStackEntry: NavBackStackEntry?,
  notes: List<Note>
): AppDestination {
  val route = navBackStackEntry?.destination?.route
  val noteId = navBackStackEntry?.getOptionalNoteId()

  return remember(route, noteId, notes) {
    val isTopLevelRoute = route.isTopLevelDestination()
    val isMapRoute = route == Routes.MAP
    val isHomeRoute = route == Routes.HOME

    AppDestination(
      route = route,
      title = resolveDestinationTitle(
        route = route,
        noteId = noteId,
        notes = notes
      ),
      showTopBar = !isMapRoute,
      showBackButton = !isTopLevelRoute,
      showBottomBar = isTopLevelRoute,
      showCreateNoteFab = isHomeRoute,
      protectStatusBar = isMapRoute
    )
  }
}

private fun resolveDestinationTitle(
  route: String?,
  noteId: Long?,
  notes: List<Note>
): String {
  return when {
    route == Routes.HOME -> "Map Notes"
    route == Routes.MAP -> "Map"
    route == Routes.SETTINGS -> "Settings"
    route?.startsWith(Routes.CREATE) == true -> "New note"
    route?.startsWith("${Routes.EDIT}/") == true -> "Edit note"
    route?.startsWith("${Routes.VIEW}/") == true -> {
      notes.firstOrNull { note -> note.id == noteId }?.title ?: "Note"
    }

    else -> "Map Notes"
  }
}