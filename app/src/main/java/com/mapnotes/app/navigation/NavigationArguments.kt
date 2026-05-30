package com.mapnotes.app.navigation

import androidx.navigation.NavBackStackEntry

/**
 * Returns an optional double navigation argument.
 *
 * Missing, blank, and invalid values are treated as null.
 */
fun NavBackStackEntry.getOptionalDoubleArgument(name: String): Double? {
  return arguments
    ?.getString(name)
    ?.takeIf { value -> value.isNotBlank() }
    ?.toDoubleOrNull()
}

/**
 * Returns an optional note id.
 *
 * Use this when the current route may not contain a note id.
 */
fun NavBackStackEntry.getOptionalNoteId(): Long? {
  return arguments?.getLong(Routes.ARG_NOTE_ID)
}