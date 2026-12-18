package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CityLocation
import com.example.data.model.PopularCities
import com.example.data.model.TemperatureUnit
import com.example.data.remote.NetworkModule
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.weatherDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "skypulse_prefs")

class PreferencesStore(private val context: Context) {

  private val cityAdapter = NetworkModule.moshi.adapter(CityLocation::class.java)
  private val cityListType = Types.newParameterizedType(List::class.java, CityLocation::class.java)
  private val cityListAdapter = NetworkModule.moshi.adapter<List<CityLocation>>(cityListType)

  val temperatureUnit: Flow<TemperatureUnit> =
    context.weatherDataStore.data.map { prefs ->
      when (prefs[KEY_UNIT]) {
        TemperatureUnit.CELSIUS.name -> TemperatureUnit.CELSIUS
        else -> TemperatureUnit.FAHRENHEIT
      }
    }

  val lastCity: Flow<CityLocation> =
    context.weatherDataStore.data.map { prefs ->
      val json = prefs[KEY_LAST_CITY]
      if (json.isNullOrBlank()) {
        PopularCities.DEFAULT_CITY
      } else {
        runCatching { cityAdapter.fromJson(json) }.getOrNull() ?: PopularCities.DEFAULT_CITY
      }
    }

  val savedCities: Flow<List<CityLocation>> =
    context.weatherDataStore.data.map { prefs ->
      val json = prefs[KEY_SAVED_CITIES]
      if (json.isNullOrBlank()) {
        listOf(PopularCities.DEFAULT_CITY)
      } else {
        runCatching { cityListAdapter.fromJson(json) }.getOrNull()
          ?: listOf(PopularCities.DEFAULT_CITY)
      }
    }

  suspend fun setTemperatureUnit(unit: TemperatureUnit) {
    context.weatherDataStore.edit { prefs -> prefs[KEY_UNIT] = unit.name }
  }

  suspend fun setLastCity(city: CityLocation) {
    context.weatherDataStore.edit { prefs -> prefs[KEY_LAST_CITY] = cityAdapter.toJson(city) }
  }

  suspend fun toggleSavedCity(city: CityLocation) {
    context.weatherDataStore.edit { prefs ->
      val current =
        prefs[KEY_SAVED_CITIES]
          ?.let { runCatching { cityListAdapter.fromJson(it) }.getOrNull() }
          ?.toMutableList() ?: mutableListOf()
      val existingIndex = current.indexOfFirst { it.displayKey == city.displayKey }
      if (existingIndex >= 0) {
        current.removeAt(existingIndex)
      } else {
        current.add(0, city.copy(isCurrentLocation = false))
      }
      prefs[KEY_SAVED_CITIES] = cityListAdapter.toJson(current)
    }
  }

  suspend fun removeSavedCity(city: CityLocation) {
    context.weatherDataStore.edit { prefs ->
      val current =
        prefs[KEY_SAVED_CITIES]
          ?.let { runCatching { cityListAdapter.fromJson(it) }.getOrNull() }
          ?.filterNot { it.displayKey == city.displayKey } ?: emptyList()
      prefs[KEY_SAVED_CITIES] = cityListAdapter.toJson(current)
    }
  }

  companion object {
    private val KEY_UNIT = stringPreferencesKey("temperature_unit")
    private val KEY_LAST_CITY = stringPreferencesKey("last_city_json")
    private val KEY_SAVED_CITIES = stringPreferencesKey("saved_cities_json")
  }
}
