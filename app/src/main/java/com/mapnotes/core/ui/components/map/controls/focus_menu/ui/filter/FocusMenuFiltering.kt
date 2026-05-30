package com.mapnotes.core.ui.components.map.controls.focus_menu.ui.filter

import com.mapnotes.core.ui.components.map.controls.focus_menu.model.OsmFocusMenuItem

/**
 * Returns items whose title contains the search query.
 */
internal fun List<OsmFocusMenuItem>.filterByTitle(
  query: String
): List<OsmFocusMenuItem> {
  val normalizedQuery = query.trim()

  if (normalizedQuery.isEmpty()) {
    return this
  }

  return filter { item ->
    item.title.contains(
      other = normalizedQuery,
      ignoreCase = true
    )
  }
}