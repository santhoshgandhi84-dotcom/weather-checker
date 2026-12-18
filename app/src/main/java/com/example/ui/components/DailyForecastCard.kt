package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DailyForecast
import com.example.data.model.TemperatureUnit
import com.example.data.repository.WeatherTimeFormatter
import com.example.ui.theme.CoolCyan
import com.example.ui.theme.GlassWhiteMuted
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.GlassWhiteSubtle
import com.example.ui.theme.TempCold
import com.example.ui.theme.TempCool
import com.example.ui.theme.TempHot
import com.example.ui.theme.TempMild
import com.example.ui.theme.TempWarm

@Composable
fun DailyForecastCard(
  daily: List<DailyForecast>,
  currentTempC: Double,
  unit: TemperatureUnit,
  modifier: Modifier = Modifier,
) {
  if (daily.isEmpty()) return

  val globalMin = remember(daily) { daily.minOfOrNull { it.lowC } ?: 0.0 }
  val globalMax = remember(daily) { daily.maxOfOrNull { it.highC } ?: 10.0 }
  var expandedDate by remember { mutableStateOf<String?>(null) }

  GlassCard(modifier = modifier.testTag("daily_forecast_card"), contentPadding = 16.dp) {
    GlassSectionHeader(
      icon = Icons.Outlined.CalendarMonth,
      title = stringResource(R.string.daily_forecast_title),
      modifier = Modifier.padding(horizontal = 2.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))

    daily.forEachIndexed { idx, day ->
      val isExpanded = expandedDate == day.dateIso
      DailyForecastRow(
        day = day,
        globalMinC = globalMin,
        globalMaxC = globalMax,
        currentTempC = if (day.isToday) currentTempC else null,
        unit = unit,
        isExpanded = isExpanded,
        onClick = { expandedDate = if (isExpanded) null else day.dateIso },
        modifier = Modifier.testTag("daily_row_$idx"),
      )
      if (idx < daily.lastIndex) {
        HorizontalDivider(
          color = Color(0x22FFFFFF),
          thickness = 1.dp,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun DailyForecastRow(
  day: DailyForecast,
  globalMinC: Double,
  globalMaxC: Double,
  currentTempC: Double?,
  unit: TemperatureUnit,
  isExpanded: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 4.dp, horizontal = 4.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = day.dayLabel,
        style =
          MaterialTheme.typography.titleSmall.copy(
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium
          ),
        color = GlassWhiteStrong,
        modifier = Modifier.width(56.dp),
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.width(66.dp),
      ) {
        WeatherConditionIcon(
          condition = day.condition,
          isDay = true,
          size = 24.dp,
        )
        Spacer(modifier = Modifier.width(4.dp))
        if (day.precipitationProbability >= 15) {
          Text(
            text = "${day.precipitationProbability}%",
            style = MaterialTheme.typography.labelSmall,
            color = CoolCyan,
          )
        }
      }

      Text(
        text = unit.formatTemp(day.lowC),
        style = MaterialTheme.typography.labelLarge,
        color = GlassWhiteMuted,
        textAlign = TextAlign.End,
        modifier = Modifier.width(38.dp),
      )

      TemperatureRangeBar(
        lowC = day.lowC,
        highC = day.highC,
        globalMinC = globalMinC,
        globalMaxC = globalMaxC,
        currentTempC = currentTempC,
        modifier = Modifier.weight(1f).padding(horizontal = 10.dp).height(10.dp),
      )

      Text(
        text = unit.formatTemp(day.highC),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = GlassWhiteStrong,
        textAlign = TextAlign.End,
        modifier = Modifier.width(38.dp),
      )

      Spacer(modifier = Modifier.width(2.dp))

      Icon(
        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
        contentDescription =
          stringResource(if (isExpanded) R.string.cd_collapse_day else R.string.cd_expand_day),
        tint = GlassWhiteSubtle,
        modifier = Modifier.size(18.dp),
      )
    }

    AnimatedVisibility(
      visible = isExpanded,
      enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
      exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut(),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp)) {
        Text(
          text = "${day.fullDateLabel} · ${day.condition.label}",
          style = MaterialTheme.typography.bodyMedium,
          color = GlassWhiteMuted,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          DayDetailPill(
            icon = Icons.Rounded.WaterDrop,
            label = "Rain",
            value = "${day.precipitationProbability}%",
          )
          DayDetailPill(
            icon = Icons.Rounded.Air,
            label = "Wind",
            value = unit.formatWind(day.windSpeedMaxKmh),
          )
          DayDetailPill(
            icon = Icons.Rounded.WbSunny,
            label = "UV Max",
            value = "${day.uvIndexMax.toInt()} · ${WeatherTimeFormatter.uvCategory(day.uvIndexMax)}",
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          DayDetailPill(
            icon = Icons.Rounded.WbTwilight,
            label = stringResource(R.string.sunrise),
            value = day.sunriseLabel,
          )
          DayDetailPill(
            icon = Icons.Rounded.WbTwilight,
            label = stringResource(R.string.sunset),
            value = day.sunsetLabel,
          )
        }
      }
    }
  }
}

@Composable
private fun DayDetailPill(icon: ImageVector, label: String, value: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = GlassWhiteMuted,
      modifier = Modifier.size(14.dp),
    )
    Spacer(modifier = Modifier.width(4.dp))
    Column {
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = GlassWhiteSubtle)
      Text(text = value, style = MaterialTheme.typography.labelSmall, color = GlassWhiteStrong)
    }
  }
}

@Composable
private fun TemperatureRangeBar(
  lowC: Double,
  highC: Double,
  globalMinC: Double,
  globalMaxC: Double,
  currentTempC: Double?,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val totalRange = (globalMaxC - globalMinC).coerceAtLeast(1.0)
    val barHeight = 6.dp.toPx()
    val top = (size.height - barHeight) / 2f
    val corner = CornerRadius(barHeight / 2f, barHeight / 2f)

    // Track
    drawRoundRect(
      color = Color(0x330B1628),
      topLeft = Offset(0f, top),
      size = Size(size.width, barHeight),
      cornerRadius = corner,
    )

    val startFrac = ((lowC - globalMinC) / totalRange).toFloat().coerceIn(0f, 1f)
    val endFrac = ((highC - globalMinC) / totalRange).toFloat().coerceIn(startFrac + 0.08f, 1f)
    val startX = startFrac * size.width
    val segWidth = ((endFrac - startFrac) * size.width).coerceAtLeast(barHeight)

    val startColor = tempColor(lowC)
    val endColor = tempColor(highC)

    drawRoundRect(
      brush =
        Brush.horizontalGradient(
          colors = listOf(startColor, endColor),
          startX = startX,
          endX = startX + segWidth,
        ),
      topLeft = Offset(startX, top),
      size = Size(segWidth, barHeight),
      cornerRadius = corner,
    )

    if (currentTempC != null) {
      val dotFrac = ((currentTempC - globalMinC) / totalRange).toFloat().coerceIn(0.03f, 0.97f)
      val dotX = dotFrac * size.width
      val dotCenter = Offset(dotX, size.height / 2f)
      drawCircle(color = Color(0xFF0A1A33).copy(alpha = 0.45f), radius = 5.5.dp.toPx(), center = dotCenter)
      drawCircle(color = Color.White, radius = 3.8.dp.toPx(), center = dotCenter)
    }
  }
}

private fun tempColor(celsius: Double): Color =
  when {
    celsius < 4 -> TempCold
    celsius < 13 -> TempCool
    celsius < 21 -> TempMild
    celsius < 29 -> TempWarm
    else -> TempHot
  }
