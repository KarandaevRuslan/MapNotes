package com.mapnotes

import android.app.Application
import android.content.Context
import android.util.Log
import com.mapnotes.data.AppDatabase
import com.mapnotes.data.NoteRepository
import com.mapnotes.data.SettingsRepository
import com.mapnotes.data.WeatherService
import com.mapnotes.location.PlaceNameResolver
import org.osmdroid.config.Configuration
import java.io.File

/**
 * Application class for initializing the database, app services, and osmdroid.
 * Registered in AndroidManifest.xml using android:name.
 */
class MapNotesApplication : Application() {

  /** Lazy database initialization - created on first access. */
  val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

  /** Notes repository backed by the local Room database. */
  val noteRepository: NoteRepository by lazy { NoteRepository(database.noteDao()) }

  val settingsRepository: SettingsRepository by lazy {
    SettingsRepository(database.settingsDao())
  }

  /** PlaceNameResolver for converting coordinates to city names. */
  val placeNameResolver: PlaceNameResolver by lazy { PlaceNameResolver(this) }

  /** Weather service backed by the Open-Meteo API. */
  val weatherService: WeatherService by lazy {
    WeatherService(
      api = com.mapnotes.network.RetrofitClient.weatherApi,
      placeNameResolver = placeNameResolver
    )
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
      val prefs = getSharedPreferences(OSMDROID_PREFS, Context.MODE_PRIVATE)
      val config = Configuration.getInstance()
      config.load(this, prefs)
      config.userAgentValue = packageName
      config.osmdroidBasePath = File(filesDir, "osmdroid").apply { mkdirs() }
      config.osmdroidTileCache = File(config.osmdroidBasePath, "tiles").apply { mkdirs() }
    }.onFailure { error ->
      // A failure should not crash the app - the map will still work without
      // the cache, just more slowly. Without logging, the failure would go unnoticed.
      Log.e(LOG_TAG, "Can't initialize osmdroid: ${error.message}", error)
    }
  }

  private companion object {
    const val OSMDROID_PREFS = "osmdroid_prefs"
    const val LOG_TAG = "MapNotesApplication"
  }
}