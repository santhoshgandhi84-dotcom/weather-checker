package com.example.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.CityLocation
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherCondition
import com.example.data.model.WeatherData
import com.example.ui.components.AtmosphericBackground
import com.example.ui.components.CitySearchSheet
import com.example.ui.components.ConditionsGrid
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.HourlyForecastCard
import com.example.ui.components.WeatherConditionIcon
import com.example.ui.theme.AtmospherePalette
import com.example.ui.theme.GlassWhiteMuted
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.GlassWhiteSubtle
import com.example.ui.theme.SkyPulseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
  }

  val locationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
      grants ->
      val granted =
        grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        viewModel.fetchGpsLocation()
      } else {
        viewModel.onLocationPermissionDenied()
      }
    }

  val triggerGpsLookup = {
    if (viewModel.hasLocationPermission()) {
      viewModel.fetchGpsLocation()
    } else {
      locationPermissionLauncher.launch(
        arrayOf(
          Manifest.permission.ACCESS_COARSE_LOCATION,
          Manifest.permission.ACCESS_FINE_LOCATION,
        )
      )
    }
  }

  val activeWeather =
    when (val state = uiState.forecastState) {
      is ForecastUiState.Success -> state.data
      is ForecastUiState.Error -> state.lastData
      ForecastUiState.Loading -> null
    }

  val condition = activeWeather?.current?.condition ?: WeatherCondition.PARTLY_CLOUDY
  val isDay = activeWeather?.current?.isDay ?: true
  val atmosphere = AtmospherePalette.forCondition(condition, isDay)

  SkyPulseTheme(atmosphere = atmosphere) {
    AtmosphericBackground(palette = atmosphere, condition = condition, isDay = isDay) {
      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
          SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
          )
        },
      ) { innerPadding ->
        Column(
          modifier =
            Modifier.fillMaxSize()
              .padding(innerPadding)
              .windowInsetsPadding(WindowInsets.statusBars)
        ) {
          WeatherTopBar(
            city = uiState.activeCity,
            unit = uiState.unit,
            isLocating = uiState.isLocating,
            isCitySaved = uiState.savedCities.any { it.displayKey == uiState.activeCity.displayKey },
            onOpenCitySheet = { viewModel.setSearchSheetOpen(true) },
            onUseGps = triggerGpsLookup,
            onToggleUnit = { viewModel.toggleUnit() },
            onToggleSave = { viewModel.toggleSaveCity(uiState.activeCity) },
          )

          PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.fillMaxSize(),
          ) {
            when (val state = uiState.forecastState) {
              ForecastUiState.Loading -> LoadingStateView()
              is ForecastUiState.Error -> {
                if (state.lastData != null) {
                  WeatherContent(
                    weather = state.lastData,
                    unit = uiState.unit,
                    onRefreshClick = { viewModel.refresh() },
                  )
                } else {
                  ErrorStateView(message = state.message, onRetry = { viewModel.refresh() })
                }
              }
              is ForecastUiState.Success -> {
                WeatherContent(
                  weather = state.data,
                  unit = uiState.unit,
                  onRefreshClick = { viewModel.refresh() },
                )
              }
            }
          }
        }
      }

      if (uiState.isSearchSheetOpen) {
        CitySearchSheet(
          searchQuery = uiState.searchQuery,
          isSearching = uiState.isSearching,
          searchResults = uiState.searchResults,
          savedCities = uiState.savedCities,
          activeCity = uiState.activeCity,
          onQueryChange = { viewModel.onSearchQueryChange(it) },
          onSelectCity = { viewModel.selectCity(it) },
          onToggleSaveCity = { viewModel.toggleSaveCity(it) },
          onRemoveSavedCity = { viewModel.removeSavedCity(it) },
          onUseCurrentLocation = triggerGpsLookup,
          onDismiss = { viewModel.setSearchSheetOpen(false) },
        )
      }
    }
  }
}

@Composable
private fun WeatherTopBar(
  city: CityLocation,
  unit: TemperatureUnit,
  isLocating: Boolean,
  isCitySaved: Boolean,
  onOpenCitySheet: () -> Unit,
  onUseGps: () -> Unit,
  onToggleUnit: () -> Unit,
  onToggleSave: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // City Selector Pill
    Surface(
      onClick = onOpenCitySheet,
      shape = RoundedCornerShape(24.dp),
      color = Color(0x2BFFFFFF),
      border = BorderStroke(1.dp, Color(0x40FFFFFF)),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("city_selector_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = if (city.isCurrentLocation) Icons.Rounded.MyLocation else Icons.Rounded.LocationOn,
          contentDescription = null,
          tint = GlassWhiteStrong,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = city.name,
          style = MaterialTheme.typography.titleMedium,
          color = GlassWhiteStrong,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = stringResource(R.string.cd_search_city),
          tint = GlassWhiteMuted,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    // Bookmark current city
    IconButton(
      onClick = onToggleSave,
      modifier = Modifier.testTag("save_city_button"),
    ) {
      Icon(
        imageVector = if (isCitySaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
        contentDescription = stringResource(R.string.cd_save_city),
        tint = GlassWhiteStrong,
        modifier = Modifier.size(22.dp),
      )
    }

    // GPS Button
    IconButton(
      onClick = onUseGps,
      enabled = !isLocating,
      modifier = Modifier.testTag("gps_location_button"),
    ) {
      if (isLocating) {
        CircularProgressIndicator(
          modifier = Modifier.size(18.dp),
          strokeWidth = 2.dp,
          color = GlassWhiteStrong,
        )
      } else {
        Icon(
          imageVector = Icons.Rounded.MyLocation,
          contentDescription = stringResource(R.string.cd_use_gps),
          tint = GlassWhiteStrong,
          modifier = Modifier.size(22.dp),
        )
      }
    }

    // Temperature Unit Toggle Pill
    Surface(
      onClick = onToggleUnit,
      shape = RoundedCornerShape(20.dp),
      color = Color(0x2EFFFFFF),
      border = BorderStroke(1.dp, Color(0x45FFFFFF)),
      modifier = Modifier.heightIn(min = 48.dp).testTag("unit_toggle_button"),
    ) {
      Box(
        modifier = Modifier.padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = unit.symbol,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = GlassWhiteStrong,
        )
      }
    }
  }
}

@Composable
private fun WeatherContent(
  weather: WeatherData,
  unit: TemperatureUnit,
  onRefreshClick: () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 720.dp
    val scrollState = rememberScrollState()

    if (isExpanded) {
      Row(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(scrollState)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(0.95f)) {
          HeroWeatherHeader(weather = weather, unit = unit, onRefreshClick = onRefreshClick)
          Spacer(modifier = Modifier.height(20.dp))
          ConditionsGrid(current = weather.current, unit = unit)
          Spacer(modifier = Modifier.height(24.dp))
        }
        Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
          HourlyForecastCard(hourly = weather.hourly, unit = unit)
          DailyForecastCard(
            daily = weather.daily,
            currentTempC = weather.current.temperatureC,
            unit = unit,
          )
          AttributionFooter()
          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(scrollState)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          HeroWeatherHeader(weather = weather, unit = unit, onRefreshClick = onRefreshClick)
          HourlyForecastCard(hourly = weather.hourly, unit = unit)
          DailyForecastCard(
            daily = weather.daily,
            currentTempC = weather.current.temperatureC,
            unit = unit,
          )
          ConditionsGrid(current = weather.current, unit = unit)
          AttributionFooter()
          Spacer(modifier = Modifier.height(20.dp))
        }
      }
    }
  }
}

@Composable
private fun HeroWeatherHeader(
  weather: WeatherData,
  unit: TemperatureUnit,
  onRefreshClick: () -> Unit,
) {
  val current = weather.current
  Column(
    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (weather.city.subtitle.isNotBlank()) {
      Text(
        text = weather.city.subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = GlassWhiteMuted,
      )
      Spacer(modifier = Modifier.height(8.dp))
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      WeatherConditionIcon(
        condition = current.condition,
        isDay = current.isDay,
        size = 64.dp,
      )
      Spacer(modifier = Modifier.width(10.dp))
      AnimatedContent(
        targetState = unit.formatTemp(current.temperatureC),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "heroTempAnim",
      ) { tempText ->
        Text(
          text = tempText,
          style = MaterialTheme.typography.displayLarge,
          color = GlassWhiteStrong,
          modifier = Modifier.testTag("hero_temperature_text"),
        )
      }
    }

    Spacer(modifier = Modifier.height(4.dp))

    Text(
      text = current.condition.label,
      style = MaterialTheme.typography.headlineSmall,
      color = GlassWhiteStrong,
    )

    Spacer(modifier = Modifier.height(10.dp))

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color(0x28FFFFFF),
      border = BorderStroke(1.dp, Color(0x3DFFFFFF)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "H: ${unit.formatTemp(current.todayHighC)}",
          style = MaterialTheme.typography.labelLarge,
          color = GlassWhiteStrong,
        )
        Text(
          text = "·",
          style = MaterialTheme.typography.labelLarge,
          color = GlassWhiteSubtle,
        )
        Text(
          text = "L: ${unit.formatTemp(current.todayLowC)}",
          style = MaterialTheme.typography.labelLarge,
          color = GlassWhiteMuted,
        )
        Text(
          text = "·",
          style = MaterialTheme.typography.labelLarge,
          color = GlassWhiteSubtle,
        )
        Text(
          text = "Feels ${unit.formatTemp(current.apparentTemperatureC)}",
          style = MaterialTheme.typography.labelLarge,
          color = GlassWhiteMuted,
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    val minutesAgo = ((System.currentTimeMillis() - weather.lastUpdatedMillis) / 60_000L).toInt()
    val updatedText =
      if (minutesAgo <= 0) stringResource(R.string.updated_just_now)
      else stringResource(R.string.updated_minutes_ago, minutesAgo)

    Surface(
      onClick = onRefreshClick,
      shape = RoundedCornerShape(16.dp),
      color = Color.Transparent,
      modifier = Modifier.heightIn(min = 48.dp).testTag("refresh_timestamp_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = stringResource(R.string.cd_refresh_weather),
          tint = GlassWhiteSubtle,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = updatedText,
          style = MaterialTheme.typography.labelSmall,
          color = GlassWhiteSubtle,
        )
      }
    }
  }
}

@Composable
private fun AttributionFooter() {
  Text(
    text = "Live forecast data by Open-Meteo",
    style = MaterialTheme.typography.labelSmall,
    color = GlassWhiteSubtle,
    textAlign = TextAlign.Center,
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
  )
}

@Composable
private fun LoadingStateView() {
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      CircularProgressIndicator(color = GlassWhiteStrong, strokeWidth = 2.8.dp)
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.loading_weather),
        style = MaterialTheme.typography.bodyLarge,
        color = GlassWhiteMuted,
      )
    }
  }
}

@Composable
private fun ErrorStateView(message: String, onRetry: () -> Unit) {
  Box(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = Icons.Rounded.CloudOff,
        contentDescription = null,
        tint = GlassWhiteMuted,
        modifier = Modifier.size(56.dp),
      )
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyLarge,
        color = GlassWhiteStrong,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(20.dp))
      Button(
        onClick = onRetry,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = Color(0x3DFFFFFF),
            contentColor = GlassWhiteStrong,
          ),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
        modifier = Modifier.heightIn(min = 48.dp).testTag("retry_button"),
      ) {
        Text(text = stringResource(R.string.retry), style = MaterialTheme.typography.titleSmall)
      }
    }
  }
}
