package com.mapnotes.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapnotes.components.NoteCard
import com.mapnotes.components.WeatherWidget
import com.mapnotes.data.StaticData
import com.mapnotes.location.LocationProvider
import com.mapnotes.model.Note
import com.mapnotes.ui.rememberMapApp
import com.mapnotes.ui.view.formatTemperature
import com.mapnotes.viewmodel.WeatherUiState
import com.mapnotes.viewmodel.WeatherViewModel
import kotlinx.coroutines.launch

/**
 * Home screen with the weather widget and notes list.
 *
 * Weather is requested for the best available device location.
 * If location is unavailable, the app falls back to the default coordinates.
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(
  notes: List<Note>,
  onNoteClick: (Long) -> Unit
) {
  val context = LocalContext.current.applicationContext
  val app = rememberMapApp()
  val coroutineScope = rememberCoroutineScope()

  val weatherViewModel: WeatherViewModel = viewModel(
    key = "weather-home",
    factory = WeatherViewModel.Factory(app.weatherService)
  )

  var homeLatitude by remember {
    mutableDoubleStateOf(StaticData.DEFAULT_LATITUDE)
  }

  var homeLongitude by remember {
    mutableDoubleStateOf(StaticData.DEFAULT_LONGITUDE)
  }

  var locationLabel by remember {
    mutableStateOf(StaticData.CITY_NAME)
  }

  var isResolvingLocation by remember {
    mutableStateOf(false)
  }

  var isPullRefreshing by remember {
    mutableStateOf(false)
  }

  var hasCompletedInitialRefresh by remember {
    mutableStateOf(false)
  }

  val weatherState by weatherViewModel.state.collectAsStateWithLifecycle()

  fun refreshLocationAndWeather(
    markInitialComplete: Boolean = false,
    showPullRefreshIndicator: Boolean = false
  ) {
    if (isResolvingLocation) return

    coroutineScope.launch {
      isResolvingLocation = true

      if (showPullRefreshIndicator) {
        isPullRefreshing = true
      }

      val location = runCatching {
        LocationProvider.getBestAvailableLocation(context)
      }.getOrNull()

      if (location != null) {
        homeLatitude = location.latitude
        homeLongitude = location.longitude
        locationLabel = "Current location"
      } else {
        homeLatitude = StaticData.DEFAULT_LATITUDE
        homeLongitude = StaticData.DEFAULT_LONGITUDE
        locationLabel = StaticData.CITY_NAME
      }

      weatherViewModel.load(homeLatitude, homeLongitude)

      isResolvingLocation = false
      isPullRefreshing = false

      if (markInitialComplete) {
        hasCompletedInitialRefresh = true
      }
    }
  }

  LaunchedEffect(Unit) {
    refreshLocationAndWeather(
      markInitialComplete = true,
      showPullRefreshIndicator = false
    )
  }

  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME && hasCompletedInitialRefresh) {
        refreshLocationAndWeather(
          showPullRefreshIndicator = false
        )
      }
    }

    lifecycleOwner.lifecycle.addObserver(observer)

    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val pullRefreshState = rememberPullRefreshState(
    refreshing = isPullRefreshing,
    onRefresh = {
      refreshLocationAndWeather(
        showPullRefreshIndicator = true
      )
    }
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .pullRefresh(pullRefreshState)
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        val props = weatherState.toHomeProps(
          fallbackLocation = locationLabel
        )

        WeatherWidget(
          location = props.location,
          temperature = props.temperature,
          description = props.description,
          iconUrl = props.iconUrl,
          isLoading = props.isLoading,
          errorMessage = props.errorMessage,
          onRetry = {
            refreshLocationAndWeather(
              showPullRefreshIndicator = false
            )
          }
        )
      }

      item {
        Text(
          text = "MY NOTES",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
      }

      items(
        items = notes,
        key = { note -> note.id }
      ) { note ->
        NoteCard(
          note = note,
          onClick = { onNoteClick(note.id) }
        )
      }
    }

    PullRefreshIndicator(
      refreshing = isPullRefreshing,
      state = pullRefreshState,
      modifier = Modifier.align(Alignment.TopCenter)
    )
  }
}

private data class HomeWeatherProps(
  val location: String,
  val temperature: String = "",
  val description: String = "",
  val iconUrl: String? = null,
  val isLoading: Boolean = false,
  val errorMessage: String? = null
)

private fun WeatherUiState.toHomeProps(
  fallbackLocation: String
): HomeWeatherProps = when (this) {
  is WeatherUiState.Loading -> HomeWeatherProps(
    location = fallbackLocation,
    isLoading = true
  )

  is WeatherUiState.Success -> HomeWeatherProps(
    location = data.cityName.ifBlank { fallbackLocation },
    temperature = formatTemperature(data.temperature),
    description = data.description,
    iconUrl = data.iconUrl
  )

  is WeatherUiState.Error -> HomeWeatherProps(
    location = fallbackLocation,
    errorMessage = message
  )
}