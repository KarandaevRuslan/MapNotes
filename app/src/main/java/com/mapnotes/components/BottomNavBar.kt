package com.mapnotes.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.mapnotes.navigation.Routes

/**
 * Bottom navigation item.
 */
data class BottomNavItem(
  val route: String,
  val label: String,
  val icon: ImageVector
)

// Bottom navigation tabs
val bottomNavItems = listOf(
  BottomNavItem(route = Routes.HOME, label = "Notes", icon = Icons.Default.Description),
  BottomNavItem(route = Routes.MAP, label = "Map", icon = Icons.Default.Map),
  BottomNavItem(route = Routes.SETTINGS, label = "Settings", icon = Icons.Default.Settings)
)

/**
 * Bottom navigation bar with 3 tabs.
 */
@Composable
fun BottomNavBar(
  currentRoute: String?,
  onNavigate: (String) -> Unit
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    bottomNavItems.forEach { item ->
      NavigationBarItem(
        icon = {
          Icon(
            imageVector = item.icon,
            contentDescription = item.label
          )
        },
        label = { Text(item.label) },
        selected = currentRoute == item.route,
        onClick = { onNavigate(item.route) },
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