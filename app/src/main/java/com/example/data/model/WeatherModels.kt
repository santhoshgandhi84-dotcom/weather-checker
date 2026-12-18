package com.example.data.model

import com.squareup.moshi.JsonClass
import kotlin.math.roundToInt

enum class TemperatureUnit(val symbol: String, val speedUnit: String) {
  CELSIUS("°C", "km/h"),
  FAHRENHEIT("°F", "mph");

  fun formatTemp(celsius: Double, includeUnit: Boolean = false): String {
    val value = if (this == CELSIUS) celsius else (celsius * 9.0 / 5.0) + 32.0
    val rounded = value.roundToInt()
    return if (includeUnit) "$rounded$symbol" else "$rounded°"
  }

  fun convertTempValue(celsius: Double): Double =
    if (this == CELSIUS) celsius else (celsius * 9.0 / 5.0) + 32.0

  fun formatWind(kmh: Double): String {
    val value = if (this == CELSIUS) kmh else kmh * 0.621371
    return "${value.roundToInt()} $speedUnit"
  }
}

enum class WeatherCondition(val label: String) {
  CLEAR("Clear"),
  MAINLY_CLEAR("Mostly Clear"),
  PARTLY_CLOUDY("Partly Cloudy"),
  OVERCAST("Overcast"),
  FOG("Foggy"),
  DRIZZLE("Drizzle"),
  RAIN("Rain"),
  HEAVY_RAIN("Heavy Rain"),
  FREEZING_RAIN("Freezing Rain"),
  SNOW("Snow"),
  RAIN_SHOWERS("Showers"),
  SNOW_SHOWERS("Snow Showers"),
  THUNDERSTORM("Thunderstorm");

  companion object {
    fun fromWmoCode(code: Int): WeatherCondition =
      when (code) {
        0 -> CLEAR
        1 -> MAINLY_CLEAR
        2 -> PARTLY_CLOUDY
        3 -> OVERCAST
        45, 48 -> FOG
        51, 53, 55, 56, 57 -> DRIZZLE
        61, 63 -> RAIN
        65 -> HEAVY_RAIN
        66, 67 -> FREEZING_RAIN
        71, 73, 75, 77 -> SNOW
        80, 81, 82 -> RAIN_SHOWERS
        85, 86 -> SNOW_SHOWERS
        95, 96, 99 -> THUNDERSTORM
        else -> PARTLY_CLOUDY
      }
  }
}

@JsonClass(generateAdapter = true)
data class CityLocation(
  val id: String,
  val name: String,
  val region: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
  val isCurrentLocation: Boolean = false,
) {
  val subtitle: String
    get() = listOf(region, country).filter { it.isNotBlank() }.joinToString(", ")

  val displayKey: String
    get() = "${(latitude * 100).roundToInt()}_${(longitude * 100).roundToInt()}"
}

data class CurrentWeather(
  val temperatureC: Double,
  val apparentTemperatureC: Double,
  val humidityPercent: Int,
  val windSpeedKmh: Double,
  val windDirectionDeg: Int,
  val pressureHpa: Double,
  val uvIndex: Double,
  val cloudCoverPercent: Int,
  val precipitationMm: Double,
  val condition: WeatherCondition,
  val isDay: Boolean,
  val todayHighC: Double,
  val todayLowC: Double,
  val todayRainChance: Int,
  val sunriseIso: String,
  val sunsetIso: String,
  val currentTimeIso: String,
)

data class HourlyForecast(
  val timeIso: String,
  val displayHour: String,
  val temperatureC: Double,
  val condition: WeatherCondition,
  val precipitationProbability: Int,
  val isDay: Boolean,
  val isNow: Boolean = false,
)

data class DailyForecast(
  val dateIso: String,
  val dayLabel: String,
  val fullDateLabel: String,
  val condition: WeatherCondition,
  val highC: Double,
  val lowC: Double,
  val precipitationProbability: Int,
  val uvIndexMax: Double,
  val windSpeedMaxKmh: Double,
  val sunriseLabel: String,
  val sunsetLabel: String,
  val isToday: Boolean = false,
)

data class WeatherData(
  val city: CityLocation,
  val current: CurrentWeather,
  val hourly: List<HourlyForecast>,
  val daily: List<DailyForecast>,
  val timezone: String,
  val lastUpdatedMillis: Long,
)

object PopularCities {
  val DEFAULT_CITY =
    CityLocation(
      id = "san-francisco",
      name = "San Francisco",
      region = "California",
      country = "United States",
      latitude = 37.7749,
      longitude = -122.4194,
    )

  val LIST =
    listOf(
      DEFAULT_CITY,
      CityLocation("new-york", "New York", "New York", "United States", 40.7128, -74.0060),
      CityLocation("london", "London", "England", "United Kingdom", 51.5072, -0.1276),
      CityLocation("tokyo", "Tokyo", "Tokyo", "Japan", 35.6762, 139.6503),
      CityLocation("paris", "Paris", "Île-de-France", "France", 48.8566, 2.3522),
      CityLocation("sydney", "Sydney", "New South Wales", "Australia", -33.8688, 151.2093),
    )
}
