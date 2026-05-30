package com.mapnotes.app.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mapnotes.app.navigation.TopLevelDestination
import com.mapnotes.app.navigation.TopLevelDestinations

/**
 * Bottom navigation bar for top-level app destinations.
 *
 * @param currentRoute Current navigation route.
 * @param onNavigate Callback invoked when a destination is selected.
 * @param destinations Destinations displayed in the navigation bar.
 */
@Composable
fun BottomNavBar(
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  destinations: List<TopLevelDestination> = TopLevelDestinations
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    destinations.forEach { destination ->
      NavigationBarItem(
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
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
      )
    }
  }
}