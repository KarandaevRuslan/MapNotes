package com.mapnotes.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mapnotes.app.components.AppTopBar
import com.mapnotes.app.components.BottomNavBar
import com.mapnotes.app.navigation.AppDestination
import com.mapnotes.app.navigation.Routes

/**
 * Application scaffold that owns common chrome such as the top app bar, bottom navigation,
 * and floating action button.
 */
@Composable
fun MapNotesScaffold(
  destination: AppDestination,
  navController: NavHostController,
  content: @Composable (Modifier) -> Unit
) {
  Scaffold(
    contentWindowInsets = WindowInsets(
      left = 0.dp,
      top = 0.dp,
      right = 0.dp,
      bottom = 0.dp
    ),
    topBar = {
      if (destination.showTopBar) {
        AppTopBar(
          title = destination.title,
          showBackButton = destination.showBackButton,
          onBackClick = navController::popBackStack
        )
      }
    },
    bottomBar = {
      if (destination.showBottomBar) {
        BottomNavBar(
          currentRoute = destination.route,
          onNavigate = { route ->
            navController.navigateToTopLevelDestination(route)
          }
        )
      }
    },
    floatingActionButton = {
      if (destination.showCreateNoteFab) {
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
    Box(
      modifier = Modifier.fillMaxSize()
    ) {
      val contentModifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .then(
          if (!destination.showBottomBar) {
            Modifier.windowInsetsPadding(
              WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
            )
          } else {
            Modifier
          }
        )

      content(contentModifier)

      if (destination.protectStatusBar) {
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(MaterialTheme.colorScheme.surface)
        )
      }
    }
  }
}

/**
 * Navigates to a top-level destination while preserving and restoring destination state.
 */
private fun NavHostController.navigateToTopLevelDestination(route: String) {
  navigate(route) {
    popUpTo(Routes.HOME) {
      saveState = true
    }

    launchSingleTop = true
    restoreState = true
  }
}