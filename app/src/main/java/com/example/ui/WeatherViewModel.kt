package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.PreferencesStore
import com.example.data.location.LocationHelper
import com.example.data.model.CityLocation
import com.example.data.model.PopularCities
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherData
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ForecastUiState {
  data object Loading : ForecastUiState

  data class Success(val data: WeatherData) : ForecastUiState

  data class Error(val message: String, val lastData: WeatherData? = null) : ForecastUiState
}

data class WeatherScreenState(
  val forecastState: ForecastUiState = ForecastUiState.Loading,
  val activeCity: CityLocation = PopularCities.DEFAULT_CITY,
  val savedCities: List<CityLocation> = listOf(PopularCities.DEFAULT_CITY),
  val unit: TemperatureUnit = TemperatureUnit.FAHRENHEIT,
  val isRefreshing: Boolean = false,
  val isLocating: Boolean = false,
  val isSearchSheetOpen: Boolean = false,
  val searchQuery: String = "",
  val isSearching: Boolean = false,
  val searchResults: List<CityLocation> = emptyList(),
)

@OptIn(FlowPreview::class)
class WeatherViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = WeatherRepository()
  private val preferencesStore = PreferencesStore(application)
  private val locationHelper = LocationHelper(application)

  private val _uiState = MutableStateFlow(WeatherScreenState())
  val uiState: StateFlow<WeatherScreenState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  private var searchJob: Job? = null

  init {
    viewModelScope.launch {
      preferencesStore.temperatureUnit.collect { unit ->
        _uiState.update { it.copy(unit = unit) }
      }
    }
    viewModelScope.launch {
      preferencesStore.savedCities.collect { cities ->
        _uiState.update { it.copy(savedCities = cities) }
      }
    }
    viewModelScope.launch {
      val initialCity = preferencesStore.lastCity.first()
      _uiState.update { it.copy(activeCity = initialCity) }
      loadWeather(initialCity, isRefresh = false)
    }
  }

  fun hasLocationPermission(): Boolean = locationHelper.hasLocationPermission()

  fun loadWeather(city: CityLocation = _uiState.value.activeCity, isRefresh: Boolean = false) {
    viewModelScope.launch {
      val previousData =
        when (val current = _uiState.value.forecastState) {
          is ForecastUiState.Success -> current.data
          is ForecastUiState.Error -> current.lastData
          ForecastUiState.Loading -> null
        }

      _uiState.update {
        it.copy(
          activeCity = city,
          isRefreshing = isRefresh,
          forecastState = if (isRefresh && previousData != null) it.forecastState else ForecastUiState.Loading,
        )
      }

      val result = repository.fetchWeather(city)
      result.fold(
        onSuccess = { weatherData ->
          preferencesStore.setLastCity(city)
          _uiState.update {
            it.copy(
              forecastState = ForecastUiState.Success(weatherData),
              isRefreshing = false,
            )
          }
        },
        onFailure = {
          val msg = getApplication<Application>().getString(R.string.error_load_weather)
          _uiState.update {
            it.copy(
              forecastState = ForecastUiState.Error(message = msg, lastData = previousData),
              isRefreshing = false,
            )
          }
          if (previousData != null) {
            _events.emit(msg)
          }
        },
      )
    }
  }

  fun refresh() {
    loadWeather(_uiState.value.activeCity, isRefresh = true)
  }

  fun selectCity(city: CityLocation) {
    _uiState.update { it.copy(searchQuery = "", searchResults = emptyList()) }
    loadWeather(city, isRefresh = false)
  }

  fun toggleUnit() {
    val next =
      if (_uiState.value.unit == TemperatureUnit.FAHRENHEIT) TemperatureUnit.CELSIUS
      else TemperatureUnit.FAHRENHEIT
    viewModelScope.launch { preferencesStore.setTemperatureUnit(next) }
  }

  fun toggleSaveCity(city: CityLocation) {
    viewModelScope.launch { preferencesStore.toggleSavedCity(city) }
  }

  fun removeSavedCity(city: CityLocation) {
    viewModelScope.launch { preferencesStore.removeSavedCity(city) }
  }

  fun setSearchSheetOpen(open: Boolean) {
    _uiState.update {
      if (open) it.copy(isSearchSheetOpen = true)
      else it.copy(isSearchSheetOpen = false, searchQuery = "", searchResults = emptyList())
    }
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
    searchJob?.cancel()
    if (query.trim().length < 2) {
      _uiState.update { it.copy(isSearching = false, searchResults = emptyList()) }
      return
    }
    searchJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isSearching = true) }
        delay(320)
        val result = repository.searchCities(query)
        result.fold(
          onSuccess = { cities ->
            _uiState.update { it.copy(isSearching = false, searchResults = cities) }
          },
          onFailure = {
            _uiState.update { it.copy(isSearching = false, searchResults = emptyList()) }
          },
        )
      }
  }

  fun fetchGpsLocation() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLocating = true) }
      val city = locationHelper.fetchCurrentCity()
      _uiState.update { it.copy(isLocating = false) }
      if (city != null) {
        loadWeather(city, isRefresh = false)
      } else {
        _events.emit(getApplication<Application>().getString(R.string.error_location_unavailable))
      }
    }
  }

  fun onLocationPermissionDenied() {
    viewModelScope.launch {
      _events.emit(getApplication<Application>().getString(R.string.error_location_denied))
    }
  }
}
