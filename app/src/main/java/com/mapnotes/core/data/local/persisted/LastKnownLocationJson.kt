package com.mapnotes.core.data.local.persisted

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
internal data class LastKnownLocationJson(
  val latitude: Double,
  val longitude: Double,
  val placeName: String,
  val updatedAt: Long
)