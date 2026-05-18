package com.mapnotes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mapnotes.data.NoteRepository
import com.mapnotes.data.SettingsRepository
import com.mapnotes.model.AppSettings
import com.mapnotes.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
  private val settingsRepository: SettingsRepository,
  private val noteRepository: NoteRepository
) : ViewModel() {

  val settings: StateFlow<AppSettings> = settingsRepository.observeSettings()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = AppSettings()
    )

  init {
    viewModelScope.launch {
      settingsRepository.ensureDefaults()
    }
  }

  fun setThemeMode(themeMode: ThemeMode) {
    viewModelScope.launch {
      settingsRepository.setThemeMode(themeMode)
    }
  }

  suspend fun resetDatabaseToDefaults() {
    noteRepository.resetToDefaults()
  }

  class Factory(
    private val settingsRepository: SettingsRepository,
    private val noteRepository: NoteRepository
  ) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
        @Suppress("UNCHECKED_CAST")
        return SettingsViewModel(
          settingsRepository = settingsRepository,
          noteRepository = noteRepository
        ) as T
      }

      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}