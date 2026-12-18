package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenMeteoForecastResponse(
  val latitude: Double,
  val longitude: Double,
  val timezone: String = "auto",
  val current: CurrentDto,
  val hourly: HourlyDto,
  val daily: DailyDto,
)

@JsonClass(generateAdapter = true)
data class CurrentDto(
  val time: String,
  @Json(name = "temperature_2m") val temperature2m: Double,
  @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
  @Json(name = "apparent_temperature") val apparentTemperature: Double = temperature2m,
  @Json(name = "is_day") val isDay: Int = 1,
  val precipitation: Double = 0.0,
  @Json(name = "weather_code") val weatherCode: Int = 0,
  @Json(name = "cloud_cover") val cloudCover: Int = 0,
  @Json(name = "pressure_msl") val pressureMsl: Double = 1013.0,
  @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
  @Json(name = "wind_direction_10m") val windDirection10m: Int = 0,
  @Json(name = "uv_index") val uvIndex: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class HourlyDto(
  val time: List<String>,
  @Json(name = "temperature_2m") val temperature2m: List<Double>,
  @Json(name = "weather_code") val weatherCode: List<Int>,
  @Json(name = "precipitation_probability") val precipitationProbability: List<Int> = emptyList(),
  @Json(name = "is_day") val isDay: List<Int> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DailyDto(
  val time: List<String>,
  @Json(name = "weather_code") val weatherCode: List<Int>,
  @Json(name = "temperature_2m_max") val temperature2mMax: List<Double>,
  @Json(name = "temperature_2m_min") val temperature2mMin: List<Double>,
  val sunrise: List<String> = emptyList(),
  val sunset: List<String> = emptyList(),
  @Json(name = "precipitation_probability_max")
  val precipitationProbabilityMax: List<Int> = emptyList(),
  @Json(name = "uv_index_max") val uvIndexMax: List<Double> = emptyList(),
  @Json(name = "wind_speed_10m_max") val windSpeed10mMax: List<Double> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(val results: List<GeocodingResultDto>? = null)

@JsonClass(generateAdapter = true)
data class GeocodingResultDto(
  val id: Long,
  val name: String,
  val latitude: Double,
  val longitude: Double,
  val country: String? = null,
  val admin1: String? = null,
  val timezone: String? = null,
)
