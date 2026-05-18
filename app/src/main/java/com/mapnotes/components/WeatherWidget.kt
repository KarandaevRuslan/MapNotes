package com.mapnotes.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.mapnotes.ui.theme.WeatherGradientEnd
import com.mapnotes.ui.theme.WeatherGradientStart

/**
 * Weather widget - large version for the main screen.
 * Accepts already prepared strings/URL and three boolean states.
 * Contains no business logic - all WeatherUiState → props mapping is done by the caller.
 */
@Composable
fun WeatherWidget(
  location: String,
  temperature: String,
  description: String,
  iconUrl: String?,
  isLoading: Boolean,
  errorMessage: String?,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier
) {
  WeatherContainer(modifier = modifier, verticalPadding = 16.dp) {
    when {
      isLoading -> WeatherLoading()
      errorMessage != null -> WeatherError(message = errorMessage, onRetry = onRetry)
      else -> WeatherContent(
        temperature = temperature,
        description = description,
        location = location,
        iconUrl = iconUrl,
        iconSize = 56.dp,
        temperatureStyle = MaterialTheme.typography.headlineMedium,
        descriptionStyle = MaterialTheme.typography.bodyMedium
      )
    }
  }
}

/**
 * Weather widget - compact version for the note view screen.
 */
@Composable
fun WeatherWidgetSmall(
  temperature: String,
  description: String,
  iconUrl: String?,
  isLoading: Boolean,
  errorMessage: String?,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier
) {
  WeatherContainer(modifier = modifier, verticalPadding = 12.dp) {
    when {
      isLoading -> WeatherLoading()
      errorMessage != null -> WeatherError(message = errorMessage, onRetry = onRetry)
      else -> WeatherContent(
        temperature = temperature,
        description = description,
        location = null,
        iconUrl = iconUrl,
        iconSize = 40.dp,
        temperatureStyle = MaterialTheme.typography.titleMedium,
        descriptionStyle = MaterialTheme.typography.bodySmall
      )
    }
  }
}

@Composable
private fun WeatherContainer(
  modifier: Modifier,
  verticalPadding: Dp,
  content: @Composable () -> Unit
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(
        brush = Brush.linearGradient(
          colors = listOf(WeatherGradientStart, WeatherGradientEnd)
        ),
        shape = RoundedCornerShape(12.dp)
      )
      .padding(horizontal = 20.dp, vertical = verticalPadding)
  ) {
    content()
  }
}

@Composable
private fun WeatherContent(
  temperature: String,
  description: String,
  location: String?,
  iconUrl: String?,
  iconSize: Dp,
  temperatureStyle: TextStyle,
  descriptionStyle: TextStyle
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    if (iconUrl.isNullOrBlank()) {
      Icon(
        imageVector = Icons.Default.Cloud,
        contentDescription = "Weather",
        modifier = Modifier.size(iconSize),
        tint = Color.White
      )
    } else {
      // SubcomposeAsyncImage allows us to show a fallback icon if the PNG fails to load.
      SubcomposeAsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
          .data(iconUrl)
          .crossfade(true)
          .build(),
        contentDescription = "Weather",
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(iconSize)
      ) {
        val state = painter.state
        if (state is AsyncImagePainter.State.Error || state is AsyncImagePainter.State.Empty) {
          Icon(
            imageVector = Icons.Default.Cloud,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = Color.White
          )
        } else {
          SubcomposeAsyncImageContent()
        }
      }
    }
    Column {
      Text(
        text = temperature,
        color = Color.White,
        style = temperatureStyle
      )
      Text(
        text = description,
        color = Color.White.copy(alpha = 0.9f),
        style = descriptionStyle
      )
      if (!location.isNullOrBlank()) {
        Text(
          text = location,
          color = Color.White.copy(alpha = 0.7f),
          style = MaterialTheme.typography.bodySmall
        )
      }
    }
  }
}

@Composable
private fun WeatherLoading() {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    CircularProgressIndicator(
      color = Color.White,
      strokeWidth = 2.dp,
      modifier = Modifier.size(24.dp)
    )
    Text(
      text = "Loading weather…",
      color = Color.White,
      style = MaterialTheme.typography.bodyMedium
    )
  }
}

@Composable
private fun WeatherError(message: String, onRetry: () -> Unit) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = "Failed to load weather",
        color = Color.White,
        style = MaterialTheme.typography.titleSmall
      )
      Text(
        text = message,
        color = Color.White.copy(alpha = 0.9f),
        style = MaterialTheme.typography.bodySmall
      )
    }
    IconButton(onClick = onRetry) {
      Icon(
        imageVector = Icons.Default.Refresh,
        contentDescription = "Retry",
        tint = Color.White
      )
    }
  }
}