package com.mapnotes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mapnotes.data.WeatherService
import com.mapnotes.model.WeatherInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for loading weather by coordinates.
 * The UI observes state and reacts to Loading / Success / Error.
 */
class WeatherViewModel(private val weatherService: WeatherService) : ViewModel() {

  private val _state = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
  val state: StateFlow<WeatherUiState> = _state.asStateFlow()

  // Reference to the active loading coroutine. When load() is called again,
  // the previous job is cancelled to avoid Success/Error race conditions.
  private var loadJob: Job? = null

  /** Load weather for the specified location. */
  fun load(latitude: Double, longitude: Double) {
    loadJob?.cancel()
    _state.value = WeatherUiState.Loading

    loadJob = viewModelScope.launch {
      weatherService.getWeather(latitude, longitude).fold(
        onSuccess = { weatherInfo ->
          _state.value = WeatherUiState.Success(weatherInfo)
        },
        onFailure = { error ->
          _state.value = WeatherUiState.Error(
            error.message ?: "Unknown weather loading error"
          )
        }
      )
    }
  }

  /**
   * Factory for creating WeatherViewModel with a WeatherService dependency.
   */
  class Factory(private val weatherService: WeatherService) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
        @Suppress("UNCHECKED_CAST")
        return WeatherViewModel(weatherService) as T
      }

      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}

/** Weather screen states. */
sealed interface WeatherUiState {
  data object Loading : WeatherUiState
  data class Success(val data: WeatherInfo) : WeatherUiState
  data class Error(val message: String) : WeatherUiState
}