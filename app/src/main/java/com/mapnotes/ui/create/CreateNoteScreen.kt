package com.mapnotes.ui.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mapnotes.components.CoordinatePicker
import com.mapnotes.components.LocationLoadingPlaceholder
import com.mapnotes.components.MiniOsmMap
import com.mapnotes.location.LocationProvider
import com.mapnotes.model.Note
import com.mapnotes.viewmodel.NoteViewModel
import kotlinx.coroutines.launch

/**
 * Screen for creating and editing notes.
 * - editNoteId != null: edit mode.
 * - prefilledLatitude/prefilledLongitude: coordinates from map long press.
 * - Otherwise uses the device location (getBestAvailableLocation) or fallback to default.
 */
@Composable
fun CreateNoteScreen(
  viewModel: NoteViewModel,
  editNoteId: Long? = null,
  prefilledLatitude: Double? = null,
  prefilledLongitude: Double? = null,
  onBackClick: () -> Unit
) {
  val context = LocalContext.current
  val isEditMode = editNoteId != null

  val coroutineScope = rememberCoroutineScope()
  var isResolvingLocation by remember { mutableStateOf(false) }

  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }
  var existingNote by remember { mutableStateOf<Note?>(null) }

  var selectedLatitude by remember {
    mutableStateOf(prefilledLatitude)
  }

  var selectedLongitude by remember {
    mutableStateOf(prefilledLongitude)
  }

  var currentLatitude by remember {
    mutableStateOf<Double?>(null)
  }

  var currentLongitude by remember {
    mutableStateOf<Double?>(null)
  }

  var mapFocusRequest by remember { mutableIntStateOf(0) }

  // Load current device location only if not editing and coordinates not prefilled.
  LaunchedEffect(isEditMode, prefilledLatitude, prefilledLongitude) {
    isResolvingLocation = true

    runCatching {
      LocationProvider.getBestAvailableLocation(context)
    }.getOrNull()?.let { location ->
      currentLatitude = location.latitude
      currentLongitude = location.longitude
      mapFocusRequest += 1
    }

    isResolvingLocation = false
  }

  // Load note data in edit mode.
  editNoteId?.let { noteId ->
    val noteFlow = remember(noteId) { viewModel.getNoteById(noteId) }
    val note by noteFlow.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(note) {
      note?.let { loadedNote ->
        if (existingNote == null) {
          title = loadedNote.title
          content = loadedNote.content
          selectedLatitude = loadedNote.latitude
          selectedLongitude = loadedNote.longitude
          existingNote = loadedNote
        }
      }
    }
  }

  val effectiveLatitude = selectedLatitude ?: currentLatitude
  val effectiveLongitude = selectedLongitude ?: currentLongitude
  val hasEffectiveLocation = effectiveLatitude != null && effectiveLongitude != null

  val canSave = title.isNotBlank() &&
    hasEffectiveLocation &&
    !isResolvingLocation &&
    (!isEditMode || existingNote != null)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp)
  ) {
    // Title field
    Column {
      Text(
        text = "Title",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 6.dp)
      )
      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        placeholder = { Text("Enter place name…") },
        isError = title.isBlank(),
        supportingText = {
          if (title.isBlank()) Text("Title is required")
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
      )
    }

    // Content field
    Column {
      Text(
        text = "Note",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 6.dp)
      )
      OutlinedTextField(
        value = content,
        onValueChange = { content = it },
        placeholder = { Text("Describe your impressions…") },
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp),
        maxLines = 6
      )
    }

    // Location picker
    Column(
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = "Location",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = "Tap the map to select a point",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.outline
      )

      if (isResolvingLocation) {
        LocationLoadingPlaceholder()
      } else {
        MiniOsmMap(
          latitude = selectedLatitude,
          longitude = selectedLongitude,
          currentLatitude = currentLatitude,
          currentLongitude = currentLongitude,
          focusRequest = mapFocusRequest,
          onTap = { lat, lon ->
            selectedLatitude = lat
            selectedLongitude = lon
          }
        )
      }

      OutlinedButton(
        enabled = !isResolvingLocation,
        onClick = {
          coroutineScope.launch {
            isResolvingLocation = true

            runCatching {
              LocationProvider.getBestAvailableLocation(context)
            }.getOrNull()?.let { location ->
              currentLatitude = location.latitude
              currentLongitude = location.longitude

              selectedLatitude = null
              selectedLongitude = null

              mapFocusRequest += 1
            }

            isResolvingLocation = false
          }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
      ) {
        Text(
          text = if (isResolvingLocation) {
            "Getting current location…"
          } else {
            "Use current location"
          }
        )
      }

      Column(
        modifier = Modifier.padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        val lat = selectedLatitude ?: currentLatitude
        val lon = selectedLongitude ?: currentLongitude

        if (lat != null && lon != null) {
          CoordinatePicker(
            label = "Latitude",
            value = lat,
            onValueChange = { newLatitude ->
              selectedLatitude = newLatitude
              selectedLongitude = selectedLongitude ?: lon
            },
            min = -90.0,
            max = 90.0,
            enabled = !isResolvingLocation,
            modifier = Modifier.fillMaxWidth()
          )

          CoordinatePicker(
            label = "Longitude",
            value = lon,
            onValueChange = { newLongitude ->
              selectedLatitude = selectedLatitude ?: lat
              selectedLongitude = newLongitude
            },
            min = -180.0,
            max = 180.0,
            enabled = !isResolvingLocation,
            modifier = Modifier.fillMaxWidth()
          )
        } else {
          Text(
            text = "Location is not available yet...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    // Save button
    Button(
      enabled = canSave,
      onClick = {
        val latitude = selectedLatitude ?: currentLatitude ?: return@Button
        val longitude = selectedLongitude ?: currentLongitude ?: return@Button

        if (isEditMode) {
          existingNote?.let { note ->
            viewModel.updateNote(
              note.copy(
                title = title.trim(),
                content = content.trim(),
                latitude = latitude,
                longitude = longitude
              )
            )
          }
        } else {
          viewModel.addNote(
            title = title.trim(),
            content = content.trim(),
            latitude = latitude,
            longitude = longitude
          )
        }
        onBackClick()
      },
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp),
      shape = RoundedCornerShape(28.dp),
      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
      Text("Save", style = MaterialTheme.typography.labelLarge)
    }
  }
}