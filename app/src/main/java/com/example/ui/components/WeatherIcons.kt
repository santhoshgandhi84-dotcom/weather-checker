package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherCondition
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeatherConditionIcon(
  condition: WeatherCondition,
  isDay: Boolean,
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  Canvas(
    modifier = modifier.size(size).semantics { contentDescription = condition.label }
  ) {
    when (condition) {
      WeatherCondition.CLEAR,
      WeatherCondition.MAINLY_CLEAR -> {
        if (isDay) drawSun(center = Offset(this.size.width * 0.5f, this.size.height * 0.5f), radius = this.size.minDimension * 0.25f, rays = true)
        else drawMoon(center = Offset(this.size.width * 0.5f, this.size.height * 0.5f), radius = this.size.minDimension * 0.28f)
      }
      WeatherCondition.PARTLY_CLOUDY -> {
        if (isDay) {
          drawSun(
            center = Offset(this.size.width * 0.36f, this.size.height * 0.36f),
            radius = this.size.minDimension * 0.19f,
            rays = true,
          )
        } else {
          drawMoon(
            center = Offset(this.size.width * 0.36f, this.size.height * 0.34f),
            radius = this.size.minDimension * 0.19f,
          )
        }
        drawCloud(
          topLeft = Offset(this.size.width * 0.16f, this.size.height * 0.40f),
          cloudSize = Size(this.size.width * 0.72f, this.size.height * 0.42f),
          topColor = Color(0xFFFFFFFF),
          bottomColor = Color(0xFFD5E3F2),
        )
      }
      WeatherCondition.OVERCAST -> {
        drawCloud(
          topLeft = Offset(this.size.width * 0.22f, this.size.height * 0.25f),
          cloudSize = Size(this.size.width * 0.62f, this.size.height * 0.36f),
          topColor = Color(0xFFE0E8F2),
          bottomColor = Color(0xFFB3C3D4),
        )
        drawCloud(
          topLeft = Offset(this.size.width * 0.10f, this.size.height * 0.40f),
          cloudSize = Size(this.size.width * 0.76f, this.size.height * 0.42f),
          topColor = Color(0xFFF4F8FC),
          bottomColor = Color(0xFFCEDAE8),
        )
      }
      WeatherCondition.FOG -> {
        drawCloud(
          topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.20f),
          cloudSize = Size(this.size.width * 0.72f, this.size.height * 0.38f),
          topColor = Color(0xFFEEF4F9),
          bottomColor = Color(0xFFC4D3E0),
        )
        val stroke = this.size.minDimension * 0.08f
        drawLine(
          color = Color(0xFFE5EFF8),
          start = Offset(this.size.width * 0.18f, this.size.height * 0.70f),
          end = Offset(this.size.width * 0.82f, this.size.height * 0.70f),
          strokeWidth = stroke,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color(0xFFC5D8E8),
          start = Offset(this.size.width * 0.26f, this.size.height * 0.85f),
          end = Offset(this.size.width * 0.74f, this.size.height * 0.85f),
          strokeWidth = stroke,
          cap = StrokeCap.Round,
        )
      }
      WeatherCondition.DRIZZLE,
      WeatherCondition.RAIN,
      WeatherCondition.HEAVY_RAIN,
      WeatherCondition.RAIN_SHOWERS,
      WeatherCondition.FREEZING_RAIN -> {
        drawCloud(
          topLeft = Offset(this.size.width * 0.12f, this.size.height * 0.18f),
          cloudSize = Size(this.size.width * 0.76f, this.size.height * 0.42f),
          topColor = Color(0xFFEBF2F9),
          bottomColor = Color(0xFFB5C7DA),
        )
        val dropColor = if (condition == WeatherCondition.FREEZING_RAIN) Color(0xFFC6EEFF) else Color(0xFF66C7FF)
        val stroke = this.size.minDimension * 0.075f
        val xs = if (condition == WeatherCondition.DRIZZLE) listOf(0.36f, 0.62f) else listOf(0.28f, 0.50f, 0.72f)
        xs.forEachIndexed { idx, xFrac ->
          val yOffset = if (idx == 1) 0.05f else 0f
          drawLine(
            color = dropColor,
            start = Offset(this.size.width * xFrac, this.size.height * (0.68f + yOffset)),
            end = Offset(this.size.width * (xFrac - 0.06f), this.size.height * (0.85f + yOffset)),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
          )
        }
      }
      WeatherCondition.SNOW,
      WeatherCondition.SNOW_SHOWERS -> {
        drawCloud(
          topLeft = Offset(this.size.width * 0.12f, this.size.height * 0.18f),
          cloudSize = Size(this.size.width * 0.76f, this.size.height * 0.42f),
          topColor = Color(0xFFF5FAFF),
          bottomColor = Color(0xFFC4D7EB),
        )
        val r = this.size.minDimension * 0.065f
        drawCircle(Color(0xFFEAF5FF), radius = r, center = Offset(this.size.width * 0.30f, this.size.height * 0.76f))
        drawCircle(Color(0xFFFFFFFF), radius = r, center = Offset(this.size.width * 0.50f, this.size.height * 0.85f))
        drawCircle(Color(0xFFEAF5FF), radius = r, center = Offset(this.size.width * 0.70f, this.size.height * 0.76f))
      }
      WeatherCondition.THUNDERSTORM -> {
        drawCloud(
          topLeft = Offset(this.size.width * 0.12f, this.size.height * 0.16f),
          cloudSize = Size(this.size.width * 0.76f, this.size.height * 0.42f),
          topColor = Color(0xFFDCE4EE),
          bottomColor = Color(0xFF94A3B8),
        )
        val bolt =
          Path().apply {
            moveTo(this@Canvas.size.width * 0.56f, this@Canvas.size.height * 0.54f)
            lineTo(this@Canvas.size.width * 0.38f, this@Canvas.size.height * 0.74f)
            lineTo(this@Canvas.size.width * 0.52f, this@Canvas.size.height * 0.74f)
            lineTo(this@Canvas.size.width * 0.44f, this@Canvas.size.height * 0.94f)
            lineTo(this@Canvas.size.width * 0.65f, this@Canvas.size.height * 0.69f)
            lineTo(this@Canvas.size.width * 0.51f, this@Canvas.size.height * 0.69f)
            close()
          }
        drawPath(
          path = bolt,
          color = Color(0xFFFFD154),
        )
        drawPath(
          path = bolt,
          color = Color(0xFFFFEBA8),
          style = Stroke(width = 1.2f, join = StrokeJoin.Round),
        )
      }
    }
  }
}

private fun DrawScope.drawSun(center: Offset, radius: Float, rays: Boolean) {
  // Subtle glow
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(Color(0x66FFD154), Color.Transparent),
        center = center,
        radius = radius * 2.1f,
      ),
    center = center,
    radius = radius * 2.1f,
  )
  if (rays) {
    val rayStart = radius * 1.28f
    val rayEnd = radius * 1.62f
    for (i in 0 until 8) {
      val angle = Math.toRadians((i * 45).toDouble())
      val sx = center.x + (cos(angle) * rayStart).toFloat()
      val sy = center.y + (sin(angle) * rayStart).toFloat()
      val ex = center.x + (cos(angle) * rayEnd).toFloat()
      val ey = center.y + (sin(angle) * rayEnd).toFloat()
      drawLine(
        color = Color(0xFFFFD75E),
        start = Offset(sx, sy),
        end = Offset(ex, ey),
        strokeWidth = radius * 0.24f,
        cap = StrokeCap.Round,
      )
    }
  }
  drawCircle(
    brush =
      Brush.linearGradient(
        colors = listOf(Color(0xFFFFE57F), Color(0xFFFFB22E)),
        start = Offset(center.x - radius, center.y - radius),
        end = Offset(center.x + radius, center.y + radius),
      ),
    center = center,
    radius = radius,
  )
}

private fun DrawScope.drawMoon(center: Offset, radius: Float) {
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(Color(0x55DCEBFF), Color.Transparent),
        center = center,
        radius = radius * 1.9f,
      ),
    center = center,
    radius = radius * 1.9f,
  )
  drawCircle(
    brush =
      Brush.linearGradient(
        colors = listOf(Color(0xFFFFF3C4), Color(0xFFDCE7FA)),
        start = Offset(center.x - radius, center.y - radius),
        end = Offset(center.x + radius, center.y + radius),
      ),
    center = center,
    radius = radius,
  )
  // Cut-out crescent shadow tinted toward night sky
  drawCircle(
    color = Color(0xFF1A2D54).copy(alpha = 0.85f),
    center = Offset(center.x + radius * 0.36f, center.y - radius * 0.24f),
    radius = radius * 0.82f,
  )
}

private fun DrawScope.drawCloud(
  topLeft: Offset,
  cloudSize: Size,
  topColor: Color,
  bottomColor: Color,
) {
  val brush =
    Brush.verticalGradient(
      colors = listOf(topColor, bottomColor),
      startY = topLeft.y,
      endY = topLeft.y + cloudSize.height,
    )
  // Base rounded pill
  val baseHeight = cloudSize.height * 0.54f
  val baseTop = topLeft.y + cloudSize.height - baseHeight
  drawRoundRect(
    brush = brush,
    topLeft = Offset(topLeft.x, baseTop),
    size = Size(cloudSize.width, baseHeight),
    cornerRadius = CornerRadius(baseHeight / 2f, baseHeight / 2f),
  )
  // Left puff
  drawCircle(
    brush = brush,
    radius = cloudSize.height * 0.36f,
    center = Offset(topLeft.x + cloudSize.width * 0.32f, topLeft.y + cloudSize.height * 0.52f),
  )
  // Center-right tall puff
  drawCircle(
    brush = brush,
    radius = cloudSize.height * 0.45f,
    center = Offset(topLeft.x + cloudSize.width * 0.58f, topLeft.y + cloudSize.height * 0.44f),
  )
}
