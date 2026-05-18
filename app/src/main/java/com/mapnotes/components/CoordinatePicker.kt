package com.mapnotes.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun CoordinatePicker(
  label: String,
  value: Double,
  onValueChange: (Double) -> Unit,
  modifier: Modifier = Modifier,
  buttonStep: Double = 0.0001,
  min: Double = -180.0,
  max: Double = 180.0,
  enabled: Boolean = true
) {
  val focusManager = LocalFocusManager.current

  var draftValue by remember {
    mutableDoubleStateOf(value.coerceIn(min, max))
  }

  var text by remember {
    mutableStateOf(formatCoordinate(value.coerceIn(min, max)))
  }

  var isTextFieldFocused by remember {
    mutableStateOf(false)
  }

  LaunchedEffect(value, min, max) {
    if (!isTextFieldFocused) {
      val clamped = value.coerceIn(min, max)
      draftValue = clamped
      text = formatCoordinate(clamped)
    }
  }

  fun commitValue(newValue: Double) {
    val clamped = newValue.coerceIn(min, max)
    draftValue = clamped
    text = formatCoordinate(clamped)
    onValueChange(clamped)
  }

  fun commitTextInput() {
    val parsed = text
      .replace(',', '.')
      .toDoubleOrNull()

    if (parsed != null) {
      commitValue(parsed)
    } else {
      text = formatCoordinate(draftValue)
    }
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    OutlinedTextField(
      value = text,
      onValueChange = { input ->
        text = input.replace(',', '.')
      },
      enabled = enabled,
      label = { Text(label) },
      textStyle = MaterialTheme.typography.titleMedium,
      singleLine = true,
      keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Decimal,
        imeAction = ImeAction.Done
      ),
      keyboardActions = KeyboardActions(
        onDone = {
          commitTextInput()
          focusManager.clearFocus()
        }
      ),
      modifier = Modifier
        .fillMaxWidth()
        .onFocusChanged { focusState ->
          if (isTextFieldFocused && !focusState.isFocused) {
            commitTextInput()
          }

          isTextFieldFocused = focusState.isFocused
        }
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      RepeatStepButton(
        text = "−",
        enabled = enabled,
        onStep = {
          commitValue(draftValue - buttonStep)
        }
      )

      Slider(
        value = draftValue.toFloat(),
        onValueChange = { newValue ->
          val clamped = newValue.toDouble().coerceIn(min, max)
          draftValue = clamped
          text = formatCoordinate(clamped)
        },
        onValueChangeFinished = {
          commitValue(draftValue)
        },
        valueRange = min.toFloat()..max.toFloat(),
        steps = 0,
        enabled = enabled,
        modifier = Modifier.weight(1f)
      )

      RepeatStepButton(
        text = "+",
        enabled = enabled,
        onStep = {
          commitValue(draftValue + buttonStep)
        }
      )
    }
  }
}

@Composable
private fun RepeatStepButton(
  text: String,
  onStep: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true
) {
  val currentOnStep by rememberUpdatedState(onStep)

  Surface(
    modifier = modifier
      .size(44.dp)
      .then(
        if (enabled) {
          Modifier.pointerInput(Unit) {
            detectTapGestures(
              onPress = {
                currentOnStep()

                coroutineScope {
                  val repeatJob = launch {
                    delay(350L)

                    while (true) {
                      currentOnStep()
                      delay(60L)
                    }
                  }

                  try {
                    tryAwaitRelease()
                  } finally {
                    repeatJob.cancel()
                  }
                }
              }
            )
          }
        } else {
          Modifier
        }
      ),
    shape = RoundedCornerShape(22.dp),
    color = if (enabled) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceVariant
    },
    contentColor = if (enabled) {
      MaterialTheme.colorScheme.onPrimaryContainer
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    }
  ) {
    Box(
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.titleLarge
      )
    }
  }
}

private fun formatCoordinate(value: Double): String {
  return String.format(Locale.US, "%.5f", value)
}