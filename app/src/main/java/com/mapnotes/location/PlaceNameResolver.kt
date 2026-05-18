package com.mapnotes.location

import android.content.Context
import android.location.Geocoder
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

class PlaceNameResolver(
  private val context: Context
) {

  suspend fun getCityName(latitude: Double, longitude: Double): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      getCityNameAsync(latitude, longitude)
    } else {
      getCityNameBlocking(latitude, longitude)
    }
  }

  @Suppress("DEPRECATION")
  private suspend fun getCityNameBlocking(
    latitude: Double,
    longitude: Double
  ): String = withContext(Dispatchers.IO) {
    runCatching {
      val geocoder = Geocoder(context, Locale.getDefault())

      val address = geocoder.getFromLocation(latitude, longitude, 1)
        ?.firstOrNull()

      address.toCityName()
    }.getOrDefault("")
  }

  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  private suspend fun getCityNameAsync(
    latitude: Double,
    longitude: Double
  ): String = suspendCancellableCoroutine { continuation ->
    val geocoder = Geocoder(context, Locale.getDefault())

    geocoder.getFromLocation(
      latitude,
      longitude,
      1
    ) { addresses ->
      if (!continuation.isActive) return@getFromLocation

      val cityName = addresses
        .firstOrNull()
        .toCityName()

      continuation.resume(cityName)
    }
  }

  private fun android.location.Address?.toCityName(): String {
    return this?.locality
      ?: this?.subAdminArea
      ?: this?.adminArea
      ?: this?.countryName
      ?: ""
  }
}