package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.example.data.model.WeatherCondition
import com.example.ui.theme.AtmospherePalette
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarSeed(val x: Float, val y: Float, val radius: Float, val phase: Float)

private data class PrecipSeed(val x: Float, val y: Float, val speed: Float, val length: Float)

@Composable
fun AtmosphericBackground(
  palette: AtmospherePalette,
  condition: WeatherCondition,
  isDay: Boolean,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val topColor by animateColorAsState(palette.gradientTop, tween(650), label = "skyTop")
  val midColor by animateColorAsState(palette.gradientMid, tween(650), label = "skyMid")
  val bottomColor by animateColorAsState(palette.gradientBottom, tween(650), label = "skyBottom")

  val infiniteTransition = rememberInfiniteTransition(label = "atmosphereAnim")
  val tick by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
      label = "atmosphereTick",
    )
  val pulse by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
      label = "atmospherePulse",
    )

  val stars = remember {
    val rng = Random(42)
    List(48) {
      StarSeed(
        x = rng.nextFloat(),
        y = rng.nextFloat() * 0.52f,
        radius = rng.nextFloat() * 2.1f + 0.7f,
        phase = rng.nextFloat() * 6.28f,
      )
    }
  }

  val drops = remember {
    val rng = Random(99)
    List(36) {
      PrecipSeed(
        x = rng.nextFloat(),
        y = rng.nextFloat(),
        speed = rng.nextFloat() * 0.8f + 0.7f,
        length = rng.nextFloat() * 26f + 16f,
      )
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush =
          Brush.verticalGradient(
            colorStops =
              arrayOf(
                0f to topColor,
                0.52f to midColor,
                1f to bottomColor,
              )
          )
      )

      val w = size.width
      val h = size.height

      // Clear / Partly Cloudy daytime solar glow halo
      if (
        isDay &&
          (condition == WeatherCondition.CLEAR ||
            condition == WeatherCondition.MAINLY_CLEAR ||
            condition == WeatherCondition.PARTLY_CLOUDY)
      ) {
        val sunCenter = Offset(w * 0.84f, h * 0.12f)
        val haloRadius = w * (0.48f + pulse * 0.05f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                listOf(
                  Color(0x66FFE08A),
                  Color(0x22FFD166),
                  Color.Transparent,
                ),
              center = sunCenter,
              radius = haloRadius,
            ),
          center = sunCenter,
          radius = haloRadius,
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0xAAFFF4C2), Color.Transparent),
              center = sunCenter,
              radius = w * 0.16f,
            ),
          center = sunCenter,
          radius = w * 0.16f,
        )
      }

      // Soft ambient cloud veils for cloudy / foggy / overcast skies
      if (
        condition == WeatherCondition.PARTLY_CLOUDY ||
          condition == WeatherCondition.OVERCAST ||
          condition == WeatherCondition.FOG
      ) {
        val drift = sin(tick * 6.28318f) * w * 0.06f
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0x26FFFFFF), Color.Transparent),
              center = Offset(w * 0.25f + drift, h * 0.16f),
              radius = w * 0.45f,
            ),
          center = Offset(w * 0.25f + drift, h * 0.16f),
          radius = w * 0.45f,
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0x1EFFFFFF), Color.Transparent),
              center = Offset(w * 0.78f - drift, h * 0.24f),
              radius = w * 0.42f,
            ),
          center = Offset(w * 0.78f - drift, h * 0.24f),
          radius = w * 0.42f,
        )
      }

      // Nighttime twinkling starfield
      if (
        !isDay &&
          condition != WeatherCondition.OVERCAST &&
          condition != WeatherCondition.FOG &&
          condition != WeatherCondition.HEAVY_RAIN &&
          condition != WeatherCondition.THUNDERSTORM
      ) {
        stars.forEach { star ->
          val alpha = 0.22f + 0.52f * ((sin(pulse * 6.28318f + star.phase) + 1f) * 0.5f)
          drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = star.radius * density * 0.65f,
            center = Offset(star.x * w, star.y * h),
          )
        }
        // Subtle moon glow
        val moonCenter = Offset(w * 0.82f, h * 0.13f)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0x40E2ECFF), Color(0x14C6DAFF), Color.Transparent),
              center = moonCenter,
              radius = w * 0.34f,
            ),
          center = moonCenter,
          radius = w * 0.34f,
        )
      }

      // Gentle falling rain streaks
      if (
        condition == WeatherCondition.DRIZZLE ||
          condition == WeatherCondition.RAIN ||
          condition == WeatherCondition.HEAVY_RAIN ||
          condition == WeatherCondition.RAIN_SHOWERS ||
          condition == WeatherCondition.FREEZING_RAIN ||
          condition == WeatherCondition.THUNDERSTORM
      ) {
        val alphaBase =
          if (condition == WeatherCondition.DRIZZLE) 0.14f
          else if (condition == WeatherCondition.HEAVY_RAIN) 0.32f else 0.22f
        val speedMultiplier = if (condition == WeatherCondition.DRIZZLE) 3f else 6f
        drops.forEach { drop ->
          val progress = (drop.y + tick * speedMultiplier * drop.speed) % 1f
          val startX = drop.x * w - progress * w * 0.08f
          val startY = progress * h
          val endX = startX - drop.length * 0.22f
          val endY = startY + drop.length
          drawLine(
            color = Color(0xFFD6EEFF).copy(alpha = alphaBase),
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 1.6f * density * 0.55f,
            cap = StrokeCap.Round,
          )
        }
      }

      // Soft drifting snow dots
      if (condition == WeatherCondition.SNOW || condition == WeatherCondition.SNOW_SHOWERS) {
        drops.forEachIndexed { idx, flake ->
          val progress = (flake.y + tick * 1.4f * flake.speed) % 1f
          val sway = cos(tick * 6.28318f + idx) * w * 0.025f
          val cx = (flake.x * w + sway + w) % w
          val cy = progress * h
          drawCircle(
            color = Color.White.copy(alpha = 0.42f),
            radius = (flake.length * 0.11f) * density * 0.65f,
            center = Offset(cx, cy),
          )
        }
      }
    }
    content()
  }
}
