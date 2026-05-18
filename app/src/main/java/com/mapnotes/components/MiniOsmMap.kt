package com.mapnotes.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.MotionEvent
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mapnotes.data.StaticData
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

private const val MINI_ZOOM = 14.0
private const val MINI_MIN_ZOOM = 3.0
private const val MINI_MAX_ZOOM = 19.0
private const val MINI_HEIGHT_DP = 180
private const val COORD_EPSILON = 1e-6

/**
 * Mini OSM map for the note creation/view screens.
 * The marker is always located at the point (lat, lon).
 *
 * If [onTap] is provided, tapping the map moves the marker to a new point.
 * If [onTap] = null, the map works in view-only mode.
 */
@Composable
fun MiniOsmMap(
  latitude: Double?,
  longitude: Double?,
  currentLatitude: Double? = null,
  currentLongitude: Double? = null,
  @SuppressLint("ModifierParameter")
  modifier: Modifier = Modifier,
  initialZoom: Double = MINI_ZOOM,
  minZoom: Double = MINI_MIN_ZOOM,
  maxZoom: Double = MINI_MAX_ZOOM,
  focusRequest: Int = 0,
  focusZoom: Double = MINI_ZOOM,
  showZoomControls: Boolean = true,
  onTap: ((Double, Double) -> Unit)? = null
) {
  val context = LocalContext.current
  val currentOnTap = rememberUpdatedState(onTap)

  val selectedMarkerColor = MaterialTheme.colorScheme.error.toArgb()
  val currentMarkerColor = MaterialTheme.colorScheme.primary.toArgb()
  val markerStrokeColor = MaterialTheme.colorScheme.surface.toArgb()

  val mapView = remember {
    MapView(context).apply {
      setTileSource(TileSourceFactory.MAPNIK)
      setMultiTouchControls(true)

      setOnTouchListener { view, event ->
        val shouldDisallowParentScroll = when (event.actionMasked) {
          MotionEvent.ACTION_DOWN,
          MotionEvent.ACTION_MOVE,
          MotionEvent.ACTION_POINTER_DOWN -> true

          MotionEvent.ACTION_UP,
          MotionEvent.ACTION_CANCEL,
          MotionEvent.ACTION_POINTER_UP -> false

          else -> false
        }

        view.parent?.requestDisallowInterceptTouchEvent(shouldDisallowParentScroll)

        false
      }

      minZoomLevel = minZoom
      maxZoomLevel = maxZoom

      @Suppress("DEPRECATION")
      setBuiltInZoomControls(false)

      controller.setZoom(initialZoom.coerceIn(minZoom, maxZoom))
      val initialPoint = geoPointOrNull(latitude, longitude)
        ?: geoPointOrNull(currentLatitude, currentLongitude)
        ?: GeoPoint(StaticData.DEFAULT_LATITUDE, StaticData.DEFAULT_LONGITUDE)

      controller.setCenter(initialPoint)

      val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
          val handler = currentOnTap.value ?: return false
          val point = p ?: return false

          handler(point.latitude, point.longitude)
          return true
        }

        override fun longPressHelper(p: GeoPoint?): Boolean = false
      })

      overlays.add(eventsOverlay)
    }
  }

  val lastDrawn = remember {
    mutableStateOf<MiniMapMarkersKey?>(null)
  }

  val lastHandledFocusRequest = remember {
    mutableIntStateOf(focusRequest)
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(MINI_HEIGHT_DP.dp)
      .clip(RoundedCornerShape(12.dp))
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
        shape = RoundedCornerShape(12.dp)
      )
  ) {
    AndroidView(
      factory = { mapView },
      modifier = Modifier.fillMaxSize(),
      update = { view ->
        val selectedPoint = geoPointOrNull(latitude, longitude)
        val currentPoint = geoPointOrNull(currentLatitude, currentLongitude)

        val newKey = MiniMapMarkersKey(
          selectedLatitude = latitude,
          selectedLongitude = longitude,
          currentLatitude = currentLatitude,
          currentLongitude = currentLongitude
        )

        val markersChanged = lastDrawn.value != newKey
        val focusRequested = lastHandledFocusRequest.intValue != focusRequest

        if (markersChanged || focusRequested) {
          if (focusRequested) {
            val focusPoint = selectedPoint
              ?: currentPoint
              ?: GeoPoint(StaticData.DEFAULT_LATITUDE, StaticData.DEFAULT_LONGITUDE)

            view.controller.setZoom(focusZoom.coerceIn(minZoom, maxZoom))
            view.controller.animateTo(focusPoint)
            lastHandledFocusRequest.intValue = focusRequest
          } else {
            selectedPoint?.let { point ->
              view.controller.setCenter(point)
            }
          }

          view.overlays
            .filterIsInstance<Marker>()
            .forEach { marker -> marker.closeInfoWindow() }

          view.overlays.removeAll { overlay -> overlay is Marker }

          currentPoint?.let { point ->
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

          selectedPoint?.let { point ->
            view.overlays.add(
              Marker(view).apply {
                position = point
                icon = circleMarkerDrawable(
                  context = view.context,
                  fillColor = selectedMarkerColor,
                  strokeColor = markerStrokeColor,
                  sizeDp = 22
                )
                title = "Selected location"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
              }
            )
          }

          lastDrawn.value = newKey
          view.invalidate()
        }
      }
    )

    if (showZoomControls) {
      Column(
        modifier = Modifier
          .align(Alignment.CenterEnd)
          .padding(end = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        MapZoomButton(
          text = "+",
          onClick = {
            val nextZoom = (mapView.zoomLevelDouble + 1.0).coerceAtMost(maxZoom)
            mapView.controller.setZoom(nextZoom)
          }
        )

        MapZoomButton(
          text = "−",
          onClick = {
            val nextZoom = (mapView.zoomLevelDouble - 1.0).coerceAtLeast(minZoom)
            mapView.controller.setZoom(nextZoom)
          }
        )
      }
    }

    val hasFocusTarget =
      geoPointOrNull(latitude, longitude) != null ||
        geoPointOrNull(currentLatitude, currentLongitude) != null

    if (hasFocusTarget) {
      MapFocusButton(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(start = 8.dp, bottom = 8.dp),
        onClick = {
          val focusPoint = geoPointOrNull(latitude, longitude)
            ?: geoPointOrNull(currentLatitude, currentLongitude)
            ?: return@MapFocusButton

          mapView.controller.setZoom(focusZoom.coerceIn(minZoom, maxZoom))
          mapView.controller.animateTo(focusPoint)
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
private fun MapZoomButton(
  text: String,
  onClick: () -> Unit
) {
  Surface(
    modifier = Modifier
      .padding(vertical = 4.dp)
      .size(40.dp)
      .pointerInput(Unit) {
        detectTapGestures(
          onTap = { onClick() }
        )
      },
    shape = RoundedCornerShape(20.dp),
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


private data class MiniMapMarkersKey(
  val selectedLatitude: Double?,
  val selectedLongitude: Double?,
  val currentLatitude: Double?,
  val currentLongitude: Double?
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

@Composable
private fun MapFocusButton(
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  val currentOnClick = rememberUpdatedState(onClick)

  Surface(
    modifier = modifier
      .size(40.dp)
      .pointerInput(Unit) {
        detectTapGestures(
          onTap = { currentOnClick.value() }
        )
      },
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.primary,
    tonalElevation = 4.dp,
    shadowElevation = 4.dp
  ) {
    Box(
      contentAlignment = Center
    ) {
      Text(
        text = "⌖",
        style = MaterialTheme.typography.titleLarge
      )
    }
  }
}