package com.example.data.repository

import com.example.data.model.CityLocation
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecast
import com.example.data.model.HourlyForecast
import com.example.data.model.WeatherCondition
import com.example.data.model.WeatherData
import com.example.data.remote.GeocodingApiService
import com.example.data.remote.NetworkModule
import com.example.data.remote.OpenMeteoForecastResponse
import com.example.data.remote.WeatherApiService
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository(
  private val weatherApi: WeatherApiService = NetworkModule.weatherApi,
  private val geocodingApi: GeocodingApiService = NetworkModule.geocodingApi,
) {

  suspend fun fetchWeather(city: CityLocation): Result<WeatherData> =
    withContext(Dispatchers.IO) {
      runCatching {
        val response =
          weatherApi.getForecast(latitude = city.latitude, longitude = city.longitude)
        mapForecast(city, response)
      }
    }

  suspend fun searchCities(query: String): Result<List<CityLocation>> =
    withContext(Dispatchers.IO) {
      runCatching {
        if (query.trim().length < 2) return@runCatching emptyList()
        val response = geocodingApi.searchCities(query = query.trim())
        response.results.orEmpty().map { dto ->
          CityLocation(
            id = dto.id.toString(),
            name = dto.name,
            region = dto.admin1.orEmpty(),
            country = dto.country.orEmpty(),
            latitude = dto.latitude,
            longitude = dto.longitude,
          )
        }
      }
    }

  private fun mapForecast(city: CityLocation, res: OpenMeteoForecastResponse): WeatherData {
    val cur = res.current
    val daily = res.daily
    val hourly = res.hourly

    val todayHigh = daily.temperature2mMax.firstOrNull() ?: cur.temperature2m
    val todayLow = daily.temperature2mMin.firstOrNull() ?: cur.temperature2m
    val todayRainChance = daily.precipitationProbabilityMax.firstOrNull() ?: 0
    val sunriseIso = daily.sunrise.firstOrNull().orEmpty()
    val sunsetIso = daily.sunset.firstOrNull().orEmpty()

    val currentWeather =
      CurrentWeather(
        temperatureC = cur.temperature2m,
        apparentTemperatureC = cur.apparentTemperature,
        humidityPercent = cur.relativeHumidity2m,
        windSpeedKmh = cur.windSpeed10m,
        windDirectionDeg = cur.windDirection10m,
        pressureHpa = cur.pressureMsl,
        uvIndex = cur.uvIndex,
        cloudCoverPercent = cur.cloudCover,
        precipitationMm = cur.precipitation,
        condition = WeatherCondition.fromWmoCode(cur.weatherCode),
        isDay = cur.isDay == 1,
        todayHighC = todayHigh,
        todayLowC = todayLow,
        todayRainChance = todayRainChance,
        sunriseIso = sunriseIso,
        sunsetIso = sunsetIso,
        currentTimeIso = cur.time,
      )

    // Pick next 24 hours starting at the hour matching current.time
    val currentHourPrefix = cur.time.take(13) // "yyyy-MM-ddTHH"
    val startIndex =
      hourly.time.indexOfFirst { it.startsWith(currentHourPrefix) }.takeIf { it >= 0 } ?: 0

    val hourlyList =
      hourly.time
        .drop(startIndex)
        .take(24)
        .mapIndexed { offset, isoTime ->
          val idx = startIndex + offset
          HourlyForecast(
            timeIso = isoTime,
            displayHour = if (offset == 0) "Now" else WeatherTimeFormatter.formatHour(isoTime),
            temperatureC = hourly.temperature2m.getOrElse(idx) { cur.temperature2m },
            condition =
              WeatherCondition.fromWmoCode(hourly.weatherCode.getOrElse(idx) { cur.weatherCode }),
            precipitationProbability = hourly.precipitationProbability.getOrElse(idx) { 0 },
            isDay = hourly.isDay.getOrElse(idx) { cur.isDay } == 1,
            isNow = offset == 0,
          )
        }

    val dailyList =
      daily.time.mapIndexed { idx, dateIso ->
        DailyForecast(
          dateIso = dateIso,
          dayLabel = if (idx == 0) "Today" else WeatherTimeFormatter.formatDayOfWeek(dateIso),
          fullDateLabel = WeatherTimeFormatter.formatFullDate(dateIso),
          condition =
            WeatherCondition.fromWmoCode(daily.weatherCode.getOrElse(idx) { cur.weatherCode }),
          highC = daily.temperature2mMax.getOrElse(idx) { cur.temperature2m },
          lowC = daily.temperature2mMin.getOrElse(idx) { cur.temperature2m },
          precipitationProbability = daily.precipitationProbabilityMax.getOrElse(idx) { 0 },
          uvIndexMax = daily.uvIndexMax.getOrElse(idx) { 0.0 },
          windSpeedMaxKmh = daily.windSpeed10mMax.getOrElse(idx) { 0.0 },
          sunriseLabel =
            WeatherTimeFormatter.formatClockTime(daily.sunrise.getOrNull(idx).orEmpty()),
          sunsetLabel =
            WeatherTimeFormatter.formatClockTime(daily.sunset.getOrNull(idx).orEmpty()),
          isToday = idx == 0,
        )
      }

    return WeatherData(
      city = city,
      current = currentWeather,
      hourly = hourlyList,
      daily = dailyList,
      timezone = res.timezone,
      lastUpdatedMillis = System.currentTimeMillis(),
    )
  }
}

object WeatherTimeFormatter {
  private val dateParser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  private val dayOfWeekFormat = SimpleDateFormat("EEE", Locale.getDefault())
  private val fullDateFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())

  fun formatHour(isoDateTime: String): String {
    val hour24 = extractMinutesOfDay(isoDateTime)?.div(60) ?: return isoDateTime
    return when {
      hour24 == 0 -> "12 AM"
      hour24 < 12 -> "$hour24 AM"
      hour24 == 12 -> "12 PM"
      else -> "${hour24 - 12} PM"
    }
  }

  fun formatClockTime(isoDateTime: String): String {
    val totalMinutes = extractMinutesOfDay(isoDateTime) ?: return "--:--"
    val hour24 = totalMinutes / 60
    val minute = totalMinutes % 60
    val suffix = if (hour24 < 12) "AM" else "PM"
    val hour12 =
      when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
      }
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, suffix)
  }

  fun extractMinutesOfDay(isoDateTime: String): Int? {
    val tIndex = isoDateTime.indexOf('T')
    if (tIndex < 0 || isoDateTime.length < tIndex + 6) return null
    val timePart = isoDateTime.substring(tIndex + 1, tIndex + 6)
    val parts = timePart.split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    return hour * 60 + minute
  }

  fun computeSunProgress(currentIso: String, sunriseIso: String, sunsetIso: String): Float {
    val now = extractMinutesOfDay(currentIso) ?: return 0.5f
    val rise = extractMinutesOfDay(sunriseIso) ?: return 0.5f
    val set = extractMinutesOfDay(sunsetIso) ?: return 0.5f
    if (set <= rise) return 0.5f
    return ((now - rise).toFloat() / (set - rise).toFloat()).coerceIn(0f, 1f)
  }

  fun formatDayOfWeek(isoDate: String): String =
    try {
      val date = synchronized(dateParser) { dateParser.parse(isoDate) }
      if (date != null) {
        val cal = Calendar.getInstance().apply { time = date }
        synchronized(dayOfWeekFormat) { dayOfWeekFormat.format(cal.time) }
      } else {
        isoDate
      }
    } catch (_: Exception) {
      isoDate
    }

  fun formatFullDate(isoDate: String): String =
    try {
      val date = synchronized(dateParser) { dateParser.parse(isoDate) }
      if (date != null) {
        synchronized(fullDateFormat) { fullDateFormat.format(date) }
      } else {
        isoDate
      }
    } catch (_: Exception) {
      isoDate
    }

  fun compassDirection(degrees: Int): String {
    val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val index = (((degrees % 360) + 360) % 360 + 22) / 45 % 8
    return dirs[index]
  }

  fun uvCategory(uv: Double): String =
    when {
      uv < 3.0 -> "Low"
      uv < 6.0 -> "Moderate"
      uv < 8.0 -> "High"
      uv < 11.0 -> "Very High"
      else -> "Extreme"
    }

  fun humidityComfort(humidity: Int): String =
    when {
      humidity < 30 -> "Dry air"
      humidity <= 60 -> "Comfortable"
      humidity <= 75 -> "Slightly humid"
      else -> "Very humid"
    }

  fun feelsLikeNote(actualC: Double, feelsC: Double): String {
    val diff = feelsC - actualC
    return when {
      diff <= -2.5 -> "Wind makes it cooler"
      diff >= 2.5 -> "Humidity adds warmth"
      else -> "Similar to actual temp"
    }
  }
}
