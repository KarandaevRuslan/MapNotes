package com.mapnotes.components

import android.Manifest
import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mapnotes.data.StaticData
import com.mapnotes.location.LocationProvider
import com.mapnotes.model.Note
import kotlinx.coroutines.launch
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

private const val INITIAL_ZOOM = 13.0
private const val MIN_ZOOM = 3.0
private const val MAX_ZOOM = 19.0
private const val FOCUS_ZOOM = 15.0
private const val MARKER_SNIPPET_LENGTH = 80

/**
 * Interactive OSM map:
 * - custom markers for notes;
 * - a separate custom marker for the current device location;
 * - long press on an empty map area creates a note at selected coordinates;
 * - the bottom-left button focuses the map on the current location;
 * - zoom buttons are shown on the right side;
 * - multi-touch zoom and pan are supported.
 */
@Composable
fun OsmMapView(
  notes: List<Note>,
  modifier: Modifier = Modifier,
  initialLatitude: Double = StaticData.DEFAULT_LATITUDE,
  initialLongitude: Double = StaticData.DEFAULT_LONGITUDE,
  focusOnCurrentLocationOnStart: Boolean = true,
  showCurrentLocationButton: Boolean = true,
  showZoomControls: Boolean = true,
  onNoteMarkerClick: (Long) -> Unit = {},
  onLongPress: (Double, Double) -> Unit = { _, _ -> },
  mapRef: (MapView) -> Unit = {}
) {
  val context = LocalContext.current
  val appContext = context.applicationContext
  val coroutineScope = rememberCoroutineScope()

  val currentOnMarkerClick = rememberUpdatedState(onNoteMarkerClick)
  val currentOnLongPress = rememberUpdatedState(onLongPress)
  val currentMapRef = rememberUpdatedState(mapRef)

  val noteMarkerColor = MaterialTheme.colorScheme.error.toArgb()
  val currentMarkerColor = MaterialTheme.colorScheme.primary.toArgb()
  val markerStrokeColor = MaterialTheme.colorScheme.surface.toArgb()

  var currentLatitude by remember {
    mutableStateOf<Double?>(null)
  }

  var currentLongitude by remember {
    mutableStateOf<Double?>(null)
  }

  var isResolvingLocation by remember {
    mutableStateOf(false)
  }

  var renderedMarkersKey by remember {
    mutableStateOf<MapMarkersKey?>(null)
  }

  val mapView = remember {
    MapView(context).apply {
      setTileSource(TileSourceFactory.MAPNIK)
      setMultiTouchControls(true)

      setOnTouchListener { view, event ->
        val shouldDisallowParentTouch = when (event.actionMasked) {
          MotionEvent.ACTION_DOWN,
          MotionEvent.ACTION_MOVE,
          MotionEvent.ACTION_POINTER_DOWN -> true

          MotionEvent.ACTION_UP,
          MotionEvent.ACTION_CANCEL,
          MotionEvent.ACTION_POINTER_UP -> false

          else -> false
        }

        view.parent?.requestDisallowInterceptTouchEvent(shouldDisallowParentTouch)

        false
      }

      minZoomLevel = MIN_ZOOM
      maxZoomLevel = MAX_ZOOM

      @Suppress("DEPRECATION")
      setBuiltInZoomControls(false)

      controller.setZoom(INITIAL_ZOOM)
      controller.setCenter(GeoPoint(initialLatitude, initialLongitude))

      overlays.add(
        MapEventsOverlay(
          object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false

            override fun longPressHelper(p: GeoPoint?): Boolean {
              val point = p ?: return false
              currentOnLongPress.value(point.latitude, point.longitude)
              return true
            }
          }
        )
      )
    }.also { map ->
      currentMapRef.value(map)
    }
  }

  fun focusMapOn(point: GeoPoint) {
    mapView.controller.animateTo(
      point,
      FOCUS_ZOOM,
      null
    )
  }

  fun focusOnCurrentLocation() {
    if (isResolvingLocation) return

    coroutineScope.launch {
      isResolvingLocation = true

      val location = runCatching {
        LocationProvider.getBestAvailableLocation(appContext)
      }.getOrNull()

      if (location != null) {
        currentLatitude = location.latitude
        currentLongitude = location.longitude

        focusMapOn(
          GeoPoint(
            location.latitude,
            location.longitude
          )
        )

        if (!LocationProvider.hasFineLocationPermission(appContext)) {
          context.toast("Only approximate location is available, so accuracy may be reduced.")
        }
      } else {
        context.toast("Location is unavailable. On an emulator, set it with adb emu geo fix.")
      }

      isResolvingLocation = false
    }
  }

  val locationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    val isGranted = permissions.values.any { granted -> granted }

    if (isGranted) {
      focusOnCurrentLocation()
    } else {
      context.toast("Location permission was denied.")
    }
  }

  fun requestPermissionOrFocusCurrentLocation() {
    if (isResolvingLocation) return

    if (LocationProvider.hasLocationPermission(appContext)) {
      focusOnCurrentLocation()
    } else {
      locationLauncher.launch(
        arrayOf(
          Manifest.permission.ACCESS_FINE_LOCATION,
          Manifest.permission.ACCESS_COARSE_LOCATION
        )
      )
    }
  }

  LaunchedEffect(focusOnCurrentLocationOnStart) {
    if (focusOnCurrentLocationOnStart) {
      requestPermissionOrFocusCurrentLocation()
    }
  }

  Box(
    modifier = modifier.fillMaxSize()
  ) {
    AndroidView(
      factory = { mapView },
      modifier = Modifier.fillMaxSize(),
      update = { view ->
        val newMarkersKey = MapMarkersKey(
          notes = notes.map { note ->
            NoteMarkerKey(
              id = note.id,
              title = note.title,
              content = note.content,
              latitude = note.latitude,
              longitude = note.longitude
            )
          },
          currentLatitude = currentLatitude,
          currentLongitude = currentLongitude
        )

        if (newMarkersKey != renderedMarkersKey) {
          view.overlays
            .filterIsInstance<Marker>()
            .forEach { marker -> marker.closeInfoWindow() }

          view.overlays.removeAll { overlay -> overlay is Marker }

          notes.forEach { note ->
            view.overlays.add(
              Marker(view).apply {
                position = GeoPoint(note.latitude, note.longitude)
                icon = circleMarkerDrawable(
                  context = view.context,
                  fillColor = noteMarkerColor,
                  strokeColor = markerStrokeColor,
                  sizeDp = 22
                )
                title = note.title
                subDescription = note.content
                  .replace("\n", " ")
                  .take(MARKER_SNIPPET_LENGTH)

                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)

                setOnMarkerClickListener { marker, _ ->
                  marker.closeInfoWindow()
                  currentOnMarkerClick.value(note.id)
                  true
                }
              }
            )
          }

          geoPointOrNull(
            latitude = currentLatitude,
            longitude = currentLongitude
          )?.let { point ->
            view.overlays.add(
              Marker(view).apply {
                position = point
                icon = circleMarkerDrawable(
                  context = view.context,
                  fillColor = currentMarkerColor,
                  strokeColor = markerStrokeColor,
                  sizeDp = 18
                )
                title = "Current location"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
              }
            )
          }

          renderedMarkersKey = newMarkersKey
          view.invalidate()
        }
      }
    )

    if (isResolvingLocation) {
      LocationLoadingPlaceholder(
        modifier = Modifier.padding(20.dp),
        fillMaxSize = true
      )
    }

    if (showZoomControls) {
      Column(
        modifier = Modifier
          .align(Alignment.CenterEnd)
          .padding(end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        MapOverlayButton(
          text = "+",
          modifier = Modifier.padding(vertical = 4.dp),
          onClick = {
            val nextZoom = (mapView.zoomLevelDouble + 1.0).coerceAtMost(MAX_ZOOM)
            mapView.controller.setZoom(nextZoom)
          }
        )

        MapOverlayButton(
          text = "−",
          modifier = Modifier.padding(vertical = 4.dp),
          onClick = {
            val nextZoom = (mapView.zoomLevelDouble - 1.0).coerceAtLeast(MIN_ZOOM)
            mapView.controller.setZoom(nextZoom)
          }
        )
      }
    }

    if (showCurrentLocationButton) {
      MapOverlayButton(
        text = "⌖",
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(start = 20.dp, bottom = 20.dp),
        size = 56.dp,
        onClick = {
          requestPermissionOrFocusCurrentLocation()
        }
      )
    }
  }

  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(mapView, lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> mapView.onResume()
        Lifecycle.Event.ON_PAUSE -> mapView.onPause()
        else -> Unit
      }
    }

    lifecycleOwner.lifecycle.addObserver(observer)

    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      mapView.onPause()
      mapView.onDetach()
    }
  }
}

@Composable
private fun MapOverlayButton(
  text: String,
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
  onClick: () -> Unit
) {
  val currentOnClick = rememberUpdatedState(onClick)

  Surface(
    modifier = modifier
      .size(size)
      .pointerInput(Unit) {
        detectTapGestures(
          onTap = { currentOnClick.value() }
        )
      },
    shape = RoundedCornerShape(size / 2),
    color = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.primary,
    tonalElevation = 4.dp,
    shadowElevation = 4.dp
  ) {
    Box(
      contentAlignment = Center
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.titleLarge
      )
    }
  }
}

private data class MapMarkersKey(
  val notes: List<NoteMarkerKey>,
  val currentLatitude: Double?,
  val currentLongitude: Double?
)

private data class NoteMarkerKey(
  val id: Long,
  val title: String,
  val content: String,
  val latitude: Double,
  val longitude: Double
)

private fun geoPointOrNull(
  latitude: Double?,
  longitude: Double?
): GeoPoint? {
  return if (latitude != null && longitude != null) {
    GeoPoint(latitude, longitude)
  } else {
    null
  }
}

private fun circleMarkerDrawable(
  context: Context,
  fillColor: Int,
  strokeColor: Int,
  sizeDp: Int
): Drawable {
  val density = context.resources.displayMetrics.density
  val sizePx = (sizeDp * density).toInt()
  val strokePx = (2 * density).toInt()

  return GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(fillColor)
    setStroke(strokePx, strokeColor)
    setSize(sizePx, sizePx)
  }
}

private fun Context.toast(message: String) {
  Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}