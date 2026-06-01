package com.mapnotes.core.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mapnotes.core.domain.model.AppSettings
import com.mapnotes.core.domain.model.Note
import com.mapnotes.core.domain.model.ThemeMode
import com.mapnotes.core.domain.repository.NoteRepository
import com.mapnotes.core.domain.repository.SettingsRepository
import com.mapnotes.core.presentation.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SettingsSharingTimeoutMillis = 5_000L

/**
 * ViewModel for app settings.
 *
 * Exposes current settings and derived app preferences such as theme mode and language code.
 * Also handles settings updates, note imports, and resetting notes to default seed data.
 */
class SettingsViewModel(
  private val settingsRepository: SettingsRepository,
  private val noteRepository: NoteRepository
) : ViewModel() {

  /**
   * Current app settings.
   */
  val settings: StateFlow<AppSettings> = settingsRepository.observeSettings()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Companion.WhileSubscribed(SettingsSharingTimeoutMillis),
      initialValue = AppSettings()
    )

  /**
   * Currently selected theme mode.
   */
  val themeMode: StateFlow<ThemeMode> = settings
    .map { appSettings ->
      appSettings.themeMode
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Companion.WhileSubscribed(SettingsSharingTimeoutMillis),
      initialValue = AppSettings().themeMode
    )

  /**
   * Currently selected language code.
   */
  val languageCode: StateFlow<String> = settings
    .map { appSettings ->
      appSettings.languageCode
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Companion.WhileSubscribed(SettingsSharingTimeoutMillis),
      initialValue = AppSettings().languageCode
    )

  init {
    ensureDefaultSettings()
  }

  /**
   * Updates the selected theme mode.
   */
  fun setThemeMode(themeMode: ThemeMode) {
    viewModelScope.launch {
      settingsRepository.setThemeMode(themeMode)
    }
  }

  /**
   * Updates the selected language code.
   */
  fun setLanguageCode(languageCode: String) {
    viewModelScope.launch {
      settingsRepository.setLanguageCode(languageCode)
    }
  }

  /**
   * Imports notes by inserting them into the database.
   */
  fun importNotes(notes: List<Note>) {
    if (notes.isEmpty()) return

    viewModelScope.launch {
      noteRepository.insertAll(notes)
    }
  }

  /**
   * Resets notes to default seed data.
   */
  fun resetNotesToDefaults() {
    viewModelScope.launch {
      noteRepository.resetToDefaults()
    }
  }

  private fun ensureDefaultSettings() {
    viewModelScope.launch {
      settingsRepository.ensureDefaults()
    }
  }

  companion object {

    /**
     * Creates a factory for [SettingsViewModel].
     */
    fun factory(
      settingsRepository: SettingsRepository,
      noteRepository: NoteRepository
    ): ViewModelProvider.Factory {
      return viewModelFactory {
        SettingsViewModel(
          settingsRepository = settingsRepository,
          noteRepository = noteRepository
        )
      }
    }
  }
}