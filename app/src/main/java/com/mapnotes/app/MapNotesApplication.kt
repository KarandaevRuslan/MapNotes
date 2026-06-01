package com.mapnotes.app

import android.app.Application
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import com.mapnotes.core.data.local.AppDatabase
import com.mapnotes.core.data.repository.LocalNoteRepository
import com.mapnotes.core.data.repository.LocalPersistedAppStateRepository
import com.mapnotes.core.data.repository.LocalSettingsRepository
import com.mapnotes.core.domain.repository.NoteRepository
import com.mapnotes.core.domain.repository.PersistedAppStateRepository
import com.mapnotes.core.domain.repository.SettingsRepository
import com.mapnotes.core.json.MoshiFactory
import com.mapnotes.core.location.place.AndroidPlaceNameProvider
import com.mapnotes.core.location.place.PlaceNameProvider
import com.mapnotes.core.location.provider.AndroidLocationProvider
import com.mapnotes.core.location.provider.DeviceLocationProvider
import com.mapnotes.core.location.resolver.CachingLocationResolver
import com.mapnotes.core.location.resolver.DefaultLocationResolver
import com.mapnotes.core.location.resolver.LocationResolver
import com.mapnotes.core.weather.WeatherProvider
import com.mapnotes.core.weather.openmeteo.OpenMeteoWeatherProvider
import com.squareup.moshi.Moshi
import org.osmdroid.config.Configuration
import java.io.File

/**
 * Application class for initializing the database, app services, JSON serialization, and osmdroid.
 * Registered in AndroidManifest.xml using android:name.
 */
class MapNotesApplication : Application() {

  /** Lazy database initialization - created on first access. */
  val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

  /** Shared Moshi instance for JSON serialization. */
  val moshi: Moshi by lazy {
    MoshiFactory.create()
  }

  /** Repository for note operations. */
  val noteRepository: NoteRepository by lazy {
    LocalNoteRepository(database.noteDao())
  }

  /** Repository for user-configurable app settings. */
  val settingsRepository: SettingsRepository by lazy {
    LocalSettingsRepository(database.settingsDao())
  }

  /** Repository for app runtime state persisted between sessions. */
  val persistedAppStateRepository: PersistedAppStateRepository by lazy {
    LocalPersistedAppStateRepository(
      persistedAppStateDao = database.persistedAppStateDao(),
      moshi = moshi
    )
  }

  /** Provider for converting coordinates to human-readable place names. */
  val placeNameProvider: PlaceNameProvider by lazy {
    AndroidPlaceNameProvider(this)
  }

  /** Provider for obtaining the current device location. */
  val deviceLocationProvider: DeviceLocationProvider by lazy {
    AndroidLocationProvider(this)
  }

  /** Resolver that combines device location and place name providers. */
  val locationResolver: LocationResolver by lazy {
    CachingLocationResolver(
      delegate = DefaultLocationResolver(
        locationProvider = deviceLocationProvider,
        placeNameProvider = placeNameProvider
      ),
      persistedAppStateRepository = persistedAppStateRepository
    )
  }

  /** WeatherProvider for loading weather in a specific place. */
  val weatherProvider: WeatherProvider by lazy {
    OpenMeteoWeatherProvider()
  }

  override fun onCreate() {
    super.onCreate()
    initOsmdroid()
  }

  /**
   * osmdroid setup:
   *  - userAgentValue is required; otherwise OSM tile servers may block clients
   *    that use the default user agent;
   *  - the tile cache is stored in filesDir instead of cacheDir, because Android
   *    may clear cacheDir when storage is low, causing the app to repeatedly hit
   *    the OSM tile servers.
   */
  private fun initOsmdroid() {
    runCatching {
      val prefs = getSharedPreferences(OSMDROID_PREFS, MODE_PRIVATE)
      val config = Configuration.getInstance()
      config.load(this, prefs)
      config.userAgentValue = packageName
      config.osmdroidBasePath = File(filesDir, "osmdroid").apply { mkdirs() }
      config.osmdroidTileCache = File(config.osmdroidBasePath, "tiles").apply { mkdirs() }
    }.onFailure { error ->
      Log.e(LOG_TAG, "Can't initialize osmdroid: ${error.message}", error)
    }
  }

  private companion object {
    const val OSMDROID_PREFS = "osmdroid_prefs"
    const val LOG_TAG = "MapNotes"
  }
}

/**
 * Returns the current [MapNotesApplication] instance from the Compose context.
 */
@Composable
@ReadOnlyComposable
fun rememberMapNotesApp(): MapNotesApplication {
  return LocalContext.current.applicationContext as MapNotesApplication
}