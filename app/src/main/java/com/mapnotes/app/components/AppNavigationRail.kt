package com.mapnotes.app.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapnotes.app.navigation.TopLevelDestination
import com.mapnotes.app.navigation.TopLevelDestinations

/**
 * Side navigation rail for wide and landscape layouts.
 *
 * The route list is scrollable so landscape phones can fit all navigation items.
 * The create-note action is anchored at the bottom and does not shift route items.
 */
@Composable
fun AppNavigationRail(
  currentRoute: String?,
  showCreateNoteButton: Boolean,
  onCreateNoteClick: () -> Unit,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
  destinations: List<TopLevelDestination> = TopLevelDestinations
) {
  NavigationRail(
    modifier = modifier
      .fillMaxHeight()
      .windowInsetsPadding(
        WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
      ),
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Box(
      modifier = Modifier.fillMaxHeight()
    ) {
      Column(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .verticalScroll(rememberScrollState())
          .padding(
            PaddingValues(
              top = 8.dp,
              bottom = if (showCreateNoteButton) 96.dp else 8.dp
            )
          ),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        destinations.forEach { destination ->
          NavigationRailItem(
            icon = {
              Icon(
                imageVector = destination.icon,
                contentDescription = destination.label
              )
            },
            label = {
              Text(destination.label)
            },
            selected = currentRoute == destination.route,
            onClick = {
              if (currentRoute != destination.route) {
                onNavigate(destination.route)
              }
            },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
      }

      if (showCreateNoteButton) {
        CreateNoteFab(
          onClick = onCreateNoteClick,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 16.dp)
        )
      }
    }
  }
}