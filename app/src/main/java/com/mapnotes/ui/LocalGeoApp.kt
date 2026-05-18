package com.mapnotes.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import com.mapnotes.MapNotesApplication

/**
 * Удобный доступ к [MapNotesApplication] из Composable — снимает дублирование
 * `LocalContext.current.applicationContext as GeoNotesApplication` по экранам.
 */
@Composable
@ReadOnlyComposable
fun rememberMapApp(): MapNotesApplication =
  LocalContext.current.applicationContext as MapNotesApplication
