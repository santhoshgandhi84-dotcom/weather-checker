package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.HourlyForecast
import com.example.data.model.TemperatureUnit
import com.example.ui.theme.CoolCyan
import com.example.ui.theme.GlassWhiteMuted
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.GlassWhiteSubtle
import com.example.ui.theme.LocalAtmospherePalette

@Composable
fun HourlyForecastCard(
  hourly: List<HourlyForecast>,
  unit: TemperatureUnit,
  modifier: Modifier = Modifier,
) {
  if (hourly.isEmpty()) return

  val palette = LocalAtmospherePalette.current
  var selectedIndex by remember(hourly) { mutableIntStateOf(0) }
  val selectedHour = hourly.getOrElse(selectedIndex) { hourly.first() }
  val scrollState = rememberScrollState()
  val slotWidth = 68.dp

  GlassCard(modifier = modifier.testTag("hourly_forecast_card"), contentPadding = 16.dp) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GlassSectionHeader(
        icon = Icons.Outlined.Schedule,
        title = stringResource(R.string.hourly_forecast_title),
      )
      Text(
        text =
          "${selectedHour.displayHour} · ${selectedHour.condition.label} · ${unit.formatTemp(selectedHour.temperatureC)}",
        style = MaterialTheme.typography.labelSmall,
        color = GlassWhiteStrong,
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Box(modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
      Column {
        // Temperature curve aligned to the exact center of each hourly slot
        val chartWidth = slotWidth * hourly.size
        Canvas(
          modifier = Modifier.width(chartWidth).height(56.dp).padding(vertical = 6.dp)
        ) {
          val temps = hourly.map { unit.convertTempValue(it.temperatureC) }
          val minTemp = temps.minOrNull() ?: 0.0
          val maxTemp = temps.maxOrNull() ?: 1.0
          val range = (maxTemp - minTemp).coerceAtLeast(2.0)

          val stepX = size.width / hourly.size
          val points =
            temps.mapIndexed { idx, temp ->
              val x = stepX * idx + stepX / 2f
              val normY = ((temp - minTemp) / range).toFloat()
              val y = size.height - 8.dp.toPx() - normY * (size.height - 16.dp.toPx())
              Offset(x, y)
            }

          if (points.size >= 2) {
            val linePath =
              Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.size - 1) {
                  val p0 = points[i]
                  val p1 = points[i + 1]
                  val ctrlX = (p0.x + p1.x) / 2f
                  cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                }
              }

            val fillPath =
              Path().apply {
                addPath(linePath)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
              }

            drawPath(
              path = fillPath,
              brush =
                Brush.verticalGradient(
                  colors = listOf(palette.accent.copy(alpha = 0.28f), Color.Transparent),
                  startY = 0f,
                  endY = size.height,
                ),
            )

            drawPath(
              path = linePath,
              color = palette.accent.copy(alpha = 0.92f),
              style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )
          }

          points.forEachIndexed { idx, pt ->
            val isSelected = idx == selectedIndex
            if (isSelected) {
              drawCircle(
                color = Color.White.copy(alpha = 0.28f),
                radius = 9.dp.toPx(),
                center = pt,
              )
              drawCircle(
                color = Color.White,
                radius = 4.5.dp.toPx(),
                center = pt,
              )
            } else {
              drawCircle(
                color = palette.accent,
                radius = 2.5.dp.toPx(),
                center = pt,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row {
          hourly.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val itemShape = RoundedCornerShape(16.dp)
            Column(
              modifier =
                Modifier.width(slotWidth)
                  .clip(itemShape)
                  .background(if (isSelected) Color(0x36FFFFFF) else Color.Transparent)
                  .border(
                    width = if (isSelected) 1.dp else 0.dp,
                    color = if (isSelected) Color(0x66FFFFFF) else Color.Transparent,
                    shape = itemShape,
                  )
                  .clickable { selectedIndex = index }
                  .padding(vertical = 10.dp, horizontal = 4.dp)
                  .testTag("hourly_slot_$index"),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = item.displayHour,
                style =
                  MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected || item.isNow) FontWeight.Bold else FontWeight.Medium
                  ),
                color = if (isSelected || item.isNow) GlassWhiteStrong else GlassWhiteMuted,
                maxLines = 1,
              )

              Spacer(modifier = Modifier.height(8.dp))

              WeatherConditionIcon(
                condition = item.condition,
                isDay = item.isDay,
                size = 28.dp,
              )

              Spacer(modifier = Modifier.height(6.dp))

              Text(
                text = unit.formatTemp(item.temperatureC),
                style =
                  MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                  ),
                color = GlassWhiteStrong,
              )

              Spacer(modifier = Modifier.height(4.dp))

              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(14.dp),
              ) {
                if (item.precipitationProbability >= 10) {
                  Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = CoolCyan,
                    modifier = Modifier.size(10.dp),
                  )
                  Spacer(modifier = Modifier.width(2.dp))
                  Text(
                    text = "${item.precipitationProbability}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolCyan,
                  )
                } else {
                  Text(
                    text = " ",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassWhiteSubtle,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
