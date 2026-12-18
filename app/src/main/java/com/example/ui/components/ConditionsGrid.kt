package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CurrentWeather
import com.example.data.model.TemperatureUnit
import com.example.data.repository.WeatherTimeFormatter
import com.example.ui.theme.CoolCyan
import com.example.ui.theme.GlassWhiteMuted
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.GlassWhiteSubtle
import com.example.ui.theme.SunAmber
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ConditionsGrid(
  current: CurrentWeather,
  unit: TemperatureUnit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Feels Like Card
      GlassCard(
        modifier = Modifier.weight(1f).height(142.dp).testTag("metric_feels_like"),
        contentPadding = 16.dp,
      ) {
        GlassSectionHeader(
          icon = Icons.Outlined.Thermostat,
          title = stringResource(R.string.feels_like),
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
          text = unit.formatTemp(current.apparentTemperatureC),
          style = MaterialTheme.typography.displayMedium,
          color = GlassWhiteStrong,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = WeatherTimeFormatter.feelsLikeNote(current.temperatureC, current.apparentTemperatureC),
          style = MaterialTheme.typography.bodyMedium,
          color = GlassWhiteMuted,
          maxLines = 2,
        )
      }

      // Humidity Card
      GlassCard(
        modifier = Modifier.weight(1f).height(142.dp).testTag("metric_humidity"),
        contentPadding = 16.dp,
      ) {
        GlassSectionHeader(
          icon = Icons.Outlined.WaterDrop,
          title = stringResource(R.string.humidity),
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "${current.humidityPercent}%",
              style = MaterialTheme.typography.displayMedium,
              color = GlassWhiteStrong,
            )
            Text(
              text = WeatherTimeFormatter.humidityComfort(current.humidityPercent),
              style = MaterialTheme.typography.bodyMedium,
              color = GlassWhiteMuted,
            )
          }
          HumidityRing(
            percent = current.humidityPercent,
            modifier = Modifier.size(40.dp),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Wind Card
      GlassCard(
        modifier = Modifier.weight(1f).height(142.dp).testTag("metric_wind"),
        contentPadding = 16.dp,
      ) {
        GlassSectionHeader(
          icon = Icons.Outlined.Air,
          title = stringResource(R.string.wind),
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            val speedValue =
              if (unit == TemperatureUnit.CELSIUS) current.windSpeedKmh.toInt()
              else (current.windSpeedKmh * 0.621371).toInt()
            Text(
              text = "$speedValue",
              style = MaterialTheme.typography.displayMedium,
              color = GlassWhiteStrong,
            )
            Text(
              text = "${unit.speedUnit} · ${WeatherTimeFormatter.compassDirection(current.windDirectionDeg)}",
              style = MaterialTheme.typography.bodyMedium,
              color = GlassWhiteMuted,
            )
          }
          WindCompass(
            degrees = current.windDirectionDeg,
            modifier = Modifier.size(44.dp),
          )
        }
      }

      // UV Index Card
      GlassCard(
        modifier = Modifier.weight(1f).height(142.dp).testTag("metric_uv"),
        contentPadding = 16.dp,
      ) {
        GlassSectionHeader(
          icon = Icons.Outlined.WbSunny,
          title = stringResource(R.string.uv_index),
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
          text = "${current.uvIndex.toInt()}",
          style = MaterialTheme.typography.displayMedium,
          color = GlassWhiteStrong,
        )
        Text(
          text = WeatherTimeFormatter.uvCategory(current.uvIndex),
          style = MaterialTheme.typography.bodyMedium,
          color = GlassWhiteMuted,
        )
        Spacer(modifier = Modifier.height(6.dp))
        UvSpectrumBar(uvIndex = current.uvIndex, modifier = Modifier.fillMaxWidth().height(8.dp))
      }
    }

    // Sunrise / Sunset Arc Card
    GlassCard(
      modifier = Modifier.fillMaxWidth().testTag("metric_sun_cycle"),
      contentPadding = 16.dp,
    ) {
      val progress =
        WeatherTimeFormatter.computeSunProgress(
          current.currentTimeIso,
          current.sunriseIso,
          current.sunsetIso,
        )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GlassSectionHeader(
          icon = Icons.Outlined.WbTwilight,
          title = stringResource(R.string.sun_cycle),
        )
        Text(
          text = "${stringResource(R.string.pressure)}: ${current.pressureHpa.toInt()} hPa",
          style = MaterialTheme.typography.labelSmall,
          color = GlassWhiteMuted,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      SunriseSunsetArc(
        progress = progress,
        isDay = current.isDay,
        modifier = Modifier.fillMaxWidth().height(64.dp),
      )
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = stringResource(R.string.sunrise),
            style = MaterialTheme.typography.labelSmall,
            color = GlassWhiteSubtle,
          )
          Text(
            text = WeatherTimeFormatter.formatClockTime(current.sunriseIso),
            style = MaterialTheme.typography.titleSmall,
            color = GlassWhiteStrong,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = stringResource(R.string.cloud_cover),
            style = MaterialTheme.typography.labelSmall,
            color = GlassWhiteSubtle,
          )
          Text(
            text = "${current.cloudCoverPercent}%",
            style = MaterialTheme.typography.titleSmall,
            color = GlassWhiteStrong,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = stringResource(R.string.sunset),
            style = MaterialTheme.typography.labelSmall,
            color = GlassWhiteSubtle,
          )
          Text(
            text = WeatherTimeFormatter.formatClockTime(current.sunsetIso),
            style = MaterialTheme.typography.titleSmall,
            color = GlassWhiteStrong,
          )
        }
      }
    }

    // Secondary Pressure / Precipitation Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GlassCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
        GlassSectionHeader(icon = Icons.Outlined.Speed, title = stringResource(R.string.pressure))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "${current.pressureHpa.toInt()} hPa",
          style = MaterialTheme.typography.titleMedium,
          color = GlassWhiteStrong,
        )
      }
      GlassCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
        GlassSectionHeader(
          icon = Icons.Outlined.WaterDrop,
          title = stringResource(R.string.precipitation),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "${current.todayRainChance}% · ${String.format("%.1f", current.precipitationMm)} mm",
          style = MaterialTheme.typography.titleMedium,
          color = GlassWhiteStrong,
        )
      }
    }
  }
}

@Composable
private fun HumidityRing(percent: Int, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val stroke = 4.5.dp.toPx()
    val inset = stroke / 2f
    val arcSize = Size(size.width - stroke, size.height - stroke)
    drawArc(
      color = Color(0x30FFFFFF),
      startAngle = 0f,
      sweepAngle = 360f,
      useCenter = false,
      topLeft = Offset(inset, inset),
      size = arcSize,
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    drawArc(
      color = CoolCyan,
      startAngle = -90f,
      sweepAngle = (percent.coerceIn(0, 100) / 100f) * 360f,
      useCenter = false,
      topLeft = Offset(inset, inset),
      size = arcSize,
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
  }
}

@Composable
private fun WindCompass(degrees: Int, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2f - 2.dp.toPx()
    drawCircle(
      color = Color(0x33FFFFFF),
      radius = radius,
      center = center,
      style = Stroke(width = 1.5.dp.toPx()),
    )
    val rad = Math.toRadians((degrees - 90).toDouble())
    val tip =
      Offset(
        x = center.x + (cos(rad) * radius * 0.78f).toFloat(),
        y = center.y + (sin(rad) * radius * 0.78f).toFloat(),
      )
    val tail =
      Offset(
        x = center.x - (cos(rad) * radius * 0.45f).toFloat(),
        y = center.y - (sin(rad) * radius * 0.45f).toFloat(),
      )
    drawLine(
      color = Color.White,
      start = tail,
      end = tip,
      strokeWidth = 2.4.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawCircle(color = SunAmber, radius = 3.2.dp.toPx(), center = tip)
    drawCircle(color = Color.White, radius = 2.dp.toPx(), center = center)
  }
}

@Composable
private fun UvSpectrumBar(uvIndex: Double, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val barHeight = 5.dp.toPx()
    val top = (size.height - barHeight) / 2f
    drawRoundRect(
      brush =
        Brush.horizontalGradient(
          colors =
            listOf(
              Color(0xFF4ADE80),
              Color(0xFFFACC15),
              Color(0xFFFB923C),
              Color(0xFFF87171),
              Color(0xFFC084FC),
            )
        ),
      topLeft = Offset(0f, top),
      size = Size(size.width, barHeight),
      cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f),
    )
    val frac = (uvIndex / 11.0).toFloat().coerceIn(0.03f, 0.97f)
    val cx = frac * size.width
    drawCircle(color = Color(0x66000000), radius = 4.6.dp.toPx(), center = Offset(cx, size.height / 2f))
    drawCircle(color = Color.White, radius = 3.4.dp.toPx(), center = Offset(cx, size.height / 2f))
  }
}

@Composable
private fun SunriseSunsetArc(
  progress: Float,
  isDay: Boolean,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val horizonY = size.height - 8.dp.toPx()
    val padX = 16.dp.toPx()
    val span = size.width - padX * 2
    val arcHeight = size.height - 18.dp.toPx()

    // Horizon line
    drawLine(
      color = Color(0x44FFFFFF),
      start = Offset(0f, horizonY),
      end = Offset(size.width, horizonY),
      strokeWidth = 1.dp.toPx(),
    )

    // Dashed full trajectory
    drawArc(
      color = Color(0x44FFFFFF),
      startAngle = 180f,
      sweepAngle = 180f,
      useCenter = false,
      topLeft = Offset(padX, horizonY - arcHeight),
      size = Size(span, arcHeight * 2f),
      style =
        Stroke(
          width = 2.dp.toPx(),
          cap = StrokeCap.Round,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
        ),
    )

    // Elapsed daylight arc
    val sweep = (progress.coerceIn(0f, 1f)) * 180f
    drawArc(
      color = if (isDay) SunAmber else Color(0x88DCE7FA),
      startAngle = 180f,
      sweepAngle = sweep,
      useCenter = false,
      topLeft = Offset(padX, horizonY - arcHeight),
      size = Size(span, arcHeight * 2f),
      style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
    )

    // Sun position dot
    val angleRad = Math.toRadians((180f + sweep).toDouble())
    val sunX = (padX + span / 2f) + (cos(angleRad) * (span / 2f)).toFloat()
    val sunY = horizonY + (sin(angleRad) * arcHeight).toFloat()
    drawCircle(
      color = (if (isDay) SunAmber else Color(0xFFDCE7FA)).copy(alpha = 0.35f),
      radius = 10.dp.toPx(),
      center = Offset(sunX, sunY),
    )
    drawCircle(
      color = if (isDay) Color(0xFFFFE57F) else Color(0xFFEAF2FF),
      radius = 5.dp.toPx(),
      center = Offset(sunX, sunY),
    )
  }
}
