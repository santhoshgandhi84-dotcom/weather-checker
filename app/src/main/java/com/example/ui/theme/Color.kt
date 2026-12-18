package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.WeatherCondition

// Brand & Material 3 seed palette
val SkyBluePrimary = Color(0xFF2B7CE9)
val SkyBlueLight = Color(0xFF96CAF7)
val SunAmber = Color(0xFFFFC145)
val WarmCoral = Color(0xFFFF8A4C)
val CoolCyan = Color(0xFF64D2FF)
val MistSurfaceDark = Color(0xFF121C2D)
val MistSurfaceContainer = Color(0xFF1B2840)

// Atmospheric text & glass surfaces
val GlassWhiteStrong = Color(0xFFFFFFFF)
val GlassWhiteMuted = Color(0xCCFFFFFF)
val GlassWhiteSubtle = Color(0x99FFFFFF)
val GlassCardFill = Color(0x24FFFFFF)
val GlassCardFillElevated = Color(0x30FFFFFF)
val GlassCardStroke = Color(0x38FFFFFF)

// Forecast temperature range ramp
val TempCold = Color(0xFF64D2FF)
val TempCool = Color(0xFF7BE3B5)
val TempMild = Color(0xFFFFDC6A)
val TempWarm = Color(0xFFFFA149)
val TempHot = Color(0xFFFF6B57)

@Immutable
data class AtmospherePalette(
  val gradientTop: Color,
  val gradientMid: Color,
  val gradientBottom: Color,
  val accent: Color,
  val cardFill: Color,
  val cardStroke: Color,
  val sheetBackground: Color,
  val sheetSurface: Color,
) {
  companion object {
    fun forCondition(condition: WeatherCondition, isDay: Boolean): AtmospherePalette {
      if (!isDay) {
        return when (condition) {
          WeatherCondition.THUNDERSTORM ->
            AtmospherePalette(
              gradientTop = Color(0xFF0E1120),
              gradientMid = Color(0xFF1D2340),
              gradientBottom = Color(0xFF2C3357),
              accent = Color(0xFFB3C5FF),
              cardFill = Color(0x26FFFFFF),
              cardStroke = Color(0x30FFFFFF),
              sheetBackground = Color(0xFF12172B),
              sheetSurface = Color(0xFF1D2440),
            )
          WeatherCondition.RAIN,
          WeatherCondition.HEAVY_RAIN,
          WeatherCondition.RAIN_SHOWERS,
          WeatherCondition.DRIZZLE,
          WeatherCondition.FREEZING_RAIN ->
            AtmospherePalette(
              gradientTop = Color(0xFF0F1C29),
              gradientMid = Color(0xFF1C3047),
              gradientBottom = Color(0xFF2B4661),
              accent = Color(0xFF7AD0FF),
              cardFill = Color(0x24FFFFFF),
              cardStroke = Color(0x2EFFFFFF),
              sheetBackground = Color(0xFF111E2D),
              sheetSurface = Color(0xFF1C2F45),
            )
          WeatherCondition.SNOW,
          WeatherCondition.SNOW_SHOWERS ->
            AtmospherePalette(
              gradientTop = Color(0xFF162238),
              gradientMid = Color(0xFF2A3E5E),
              gradientBottom = Color(0xFF425B7D),
              accent = Color(0xFFCDE5FF),
              cardFill = Color(0x28FFFFFF),
              cardStroke = Color(0x36FFFFFF),
              sheetBackground = Color(0xFF162336),
              sheetSurface = Color(0xFF243552),
            )
          else ->
            AtmospherePalette(
              gradientTop = Color(0xFF0B132B),
              gradientMid = Color(0xFF17274D),
              gradientBottom = Color(0xFF283D6B),
              accent = Color(0xFFFFD875),
              cardFill = Color(0x22FFFFFF),
              cardStroke = Color(0x2EFFFFFF),
              sheetBackground = Color(0xFF101933),
              sheetSurface = Color(0xFF1B294F),
            )
        }
      }

      return when (condition) {
        WeatherCondition.CLEAR,
        WeatherCondition.MAINLY_CLEAR ->
          AtmospherePalette(
            gradientTop = Color(0xFF1558B0),
            gradientMid = Color(0xFF2E80D9),
            gradientBottom = Color(0xFF63AEF0),
            accent = SunAmber,
            cardFill = Color(0x26FFFFFF),
            cardStroke = Color(0x40FFFFFF),
            sheetBackground = Color(0xFF163D73),
            sheetSurface = Color(0xFF20508F),
          )
        WeatherCondition.PARTLY_CLOUDY ->
          AtmospherePalette(
            gradientTop = Color(0xFF1F5D9E),
            gradientMid = Color(0xFF3E7EC2),
            gradientBottom = Color(0xFF72A7D9),
            accent = Color(0xFFFFD46E),
            cardFill = Color(0x26FFFFFF),
            cardStroke = Color(0x3DFFFFFF),
            sheetBackground = Color(0xFF1C436E),
            sheetSurface = Color(0xFF275688),
          )
        WeatherCondition.OVERCAST ->
          AtmospherePalette(
            gradientTop = Color(0xFF344559),
            gradientMid = Color(0xFF4F647B),
            gradientBottom = Color(0xFF73899E),
            accent = Color(0xFFD6E6F5),
            cardFill = Color(0x26FFFFFF),
            cardStroke = Color(0x3AFFFFFF),
            sheetBackground = Color(0xFF2B3A4A),
            sheetSurface = Color(0xFF3A4D62),
          )
        WeatherCondition.FOG ->
          AtmospherePalette(
            gradientTop = Color(0xFF3F4F5E),
            gradientMid = Color(0xFF5A6B7A),
            gradientBottom = Color(0xFF7C8E9C),
            accent = Color(0xFFE0ECF5),
            cardFill = Color(0x26FFFFFF),
            cardStroke = Color(0x3BFFFFFF),
            sheetBackground = Color(0xFF33404C),
            sheetSurface = Color(0xFF445361),
          )
        WeatherCondition.DRIZZLE,
        WeatherCondition.RAIN,
        WeatherCondition.HEAVY_RAIN,
        WeatherCondition.RAIN_SHOWERS,
        WeatherCondition.FREEZING_RAIN ->
          AtmospherePalette(
            gradientTop = Color(0xFF1D3347),
            gradientMid = Color(0xFF2E4D69),
            gradientBottom = Color(0xFF4B6E8A),
            accent = Color(0xFF7BD3FF),
            cardFill = Color(0x24FFFFFF),
            cardStroke = Color(0x34FFFFFF),
            sheetBackground = Color(0xFF1A2D3E),
            sheetSurface = Color(0xFF253E54),
          )
        WeatherCondition.SNOW,
        WeatherCondition.SNOW_SHOWERS ->
          AtmospherePalette(
            gradientTop = Color(0xFF35506B),
            gradientMid = Color(0xFF537291),
            gradientBottom = Color(0xFF7B9AB5),
            accent = Color(0xFFE5F2FF),
            cardFill = Color(0x2BFFFFFF),
            cardStroke = Color(0x44FFFFFF),
            sheetBackground = Color(0xFF2A4057),
            sheetSurface = Color(0xFF38536F),
          )
        WeatherCondition.THUNDERSTORM ->
          AtmospherePalette(
            gradientTop = Color(0xFF1B2038),
            gradientMid = Color(0xFF2C3457),
            gradientBottom = Color(0xFF454E75),
            accent = Color(0xFFFFD166),
            cardFill = Color(0x24FFFFFF),
            cardStroke = Color(0x33FFFFFF),
            sheetBackground = Color(0xFF171C30),
            sheetSurface = Color(0xFF242B47),
          )
      }
    }
  }
}
