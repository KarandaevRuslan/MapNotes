package com.mapnotes.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapnotes.components.LocationLoadingPlaceholder
import com.mapnotes.components.MiniOsmMap
import com.mapnotes.components.WeatherWidget
import com.mapnotes.location.LocationProvider
import com.mapnotes.ui.rememberMapApp
import com.mapnotes.viewmodel.NoteViewModel
import com.mapnotes.viewmodel.WeatherUiState
import com.mapnotes.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Note details screen: note content, mini map, and current weather for the note location.
 */
@Composable
fun ViewNoteScreen(
  noteId: Long,
  viewModel: NoteViewModel,
  onBackClick: () -> Unit,
  onEditClick: (Long) -> Unit,
  onDeleteClick: (Long) -> Unit
) {
  val context = LocalContext.current.applicationContext
  val app = rememberMapApp()

  val weatherViewModel: WeatherViewModel = viewModel(
    key = "weather-$noteId",
    factory = WeatherViewModel.Factory(app.weatherService)
  )

  val noteFlow = remember(noteId) { viewModel.getNoteById(noteId) }
  val note by noteFlow.collectAsStateWithLifecycle(initialValue = null)
  val weatherState by weatherViewModel.state.collectAsStateWithLifecycle()

  var currentLatitude by remember {
    mutableStateOf<Double?>(null)
  }

  var currentLongitude by remember {
    mutableStateOf<Double?>(null)
  }

  var isResolvingLocation by remember {
    mutableStateOf(false)
  }

  LaunchedEffect(Unit) {
    isResolvingLocation = true

    try {
      runCatching {
        LocationProvider.getBestAvailableLocation(context)
      }.getOrNull()?.let { location ->
        currentLatitude = location.latitude
        currentLongitude = location.longitude
      }
    } finally {
      isResolvingLocation = false
    }
  }

  LaunchedEffect(note?.latitude, note?.longitude) {
    val currentNote = note ?: return@LaunchedEffect
    weatherViewModel.load(currentNote.latitude, currentNote.longitude)
  }

  val currentNote = note ?: run {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center
    ) {
      CircularProgressIndicator()
    }
    return
  }

  val lastUpdatedText = remember(currentNote.lastUpdatedAtMillis) {
    formatLastUpdatedAt(currentNote.lastUpdatedAtMillis)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(
        imageVector = Icons.Default.AccessTime,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.outline
      )

      Text(
        text = "Updated: $lastUpdatedText",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.outline
      )
    }

    Text(
      text = currentNote.content,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(top = 16.dp)
    )

    Text(
      text = "Location",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )

    if (isResolvingLocation) {
      LocationLoadingPlaceholder()
    } else {
      MiniOsmMap(
        latitude = currentNote.latitude,
        longitude = currentNote.longitude,
        currentLatitude = currentLatitude,
        currentLongitude = currentLongitude,
        showZoomControls = true
      )
    }

    Text(
      text = "Weather at this location",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
    )

    val displayedWeather = when (val state = weatherState) {
      is WeatherUiState.Loading -> WeatherProps(
        location = "Note location",
        isLoading = true
      )

      is WeatherUiState.Success -> WeatherProps(
        location = state.data.cityName.ifBlank { "Note location" },
        temperature = formatTemperature(state.data.temperature),
        description = state.data.description,
        iconUrl = state.data.iconUrl
      )

      is WeatherUiState.Error -> WeatherProps(
        location = "Note location",
        errorMessage = state.message
      )
    }

    WeatherWidget(
      location = displayedWeather.location,
      temperature = displayedWeather.temperature,
      description = displayedWeather.description,
      iconUrl = displayedWeather.iconUrl,
      isLoading = displayedWeather.isLoading,
      errorMessage = displayedWeather.errorMessage,
      onRetry = {
        weatherViewModel.load(currentNote.latitude, currentNote.longitude)
      }
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 24.dp, bottom = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      OutlinedButton(
        onClick = { onEditClick(currentNote.id) },
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(28.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Edit,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )

        Text(
          text = "Edit",
          modifier = Modifier.padding(start = 8.dp)
        )
      }

      OutlinedButton(
        onClick = {
          val idToDelete = currentNote.id
          onBackClick()
          onDeleteClick(idToDelete)
        },
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = MaterialTheme.colorScheme.error
        )
      ) {
        Icon(
          imageVector = Icons.Default.Delete,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )

        Text(
          text = "Delete",
          modifier = Modifier.padding(start = 8.dp)
        )
      }
    }
  }
}

/**
 * Aggregated data passed to WeatherWidget.
 */
private data class WeatherProps(
  val location: String,
  val temperature: String = "",
  val description: String = "",
  val iconUrl: String? = null,
  val isLoading: Boolean = false,
  val errorMessage: String? = null
)

/**
 * Formats timestamp as a human-readable date.
 */
private fun formatLastUpdatedAt(timestampMillis: Long): String {
  val formatter = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
  return formatter.format(Date(timestampMillis))
}

/**
 * Formats temperature as +12°C / −3°C / 0°C.
 */
internal fun formatTemperature(temperature: Double): String {
  val rounded = temperature.roundToInt()

  return when {
    rounded > 0 -> "+${rounded}°C"
    rounded < 0 -> "−${-rounded}°C"
    else -> "0°C"
  }
}