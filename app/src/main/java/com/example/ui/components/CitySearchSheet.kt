package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CityLocation
import com.example.data.model.PopularCities
import com.example.ui.theme.GlassWhiteMuted
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.GlassWhiteSubtle
import com.example.ui.theme.LocalAtmospherePalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchSheet(
  searchQuery: String,
  isSearching: Boolean,
  searchResults: List<CityLocation>,
  savedCities: List<CityLocation>,
  activeCity: CityLocation,
  onQueryChange: (String) -> Unit,
  onSelectCity: (CityLocation) -> Unit,
  onToggleSaveCity: (CityLocation) -> Unit,
  onRemoveSavedCity: (CityLocation) -> Unit,
  onUseCurrentLocation: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAtmospherePalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.sheetBackground,
    contentColor = GlassWhiteStrong,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 20.dp)
          .padding(bottom = 16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.locations_title),
          style = MaterialTheme.typography.headlineSmall,
          color = GlassWhiteStrong,
        )
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_search_sheet")) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = GlassWhiteMuted,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = searchQuery,
        onValueChange = onQueryChange,
        placeholder = {
          Text(
            text = stringResource(R.string.search_city_hint),
            color = GlassWhiteSubtle,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = GlassWhiteMuted,
          )
        },
        trailingIcon = {
          if (isSearching) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = palette.accent,
            )
          } else if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = GlassWhiteMuted,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = Color(0x40FFFFFF),
            focusedContainerColor = palette.sheetSurface,
            unfocusedContainerColor = palette.sheetSurface,
            focusedTextColor = GlassWhiteStrong,
            unfocusedTextColor = GlassWhiteStrong,
            cursorColor = palette.accent,
          ),
        modifier = Modifier.fillMaxWidth().testTag("city_search_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Use Current Location Action
      Surface(
        onClick = {
          onUseCurrentLocation()
          onDismiss()
        },
        shape = RoundedCornerShape(16.dp),
        color = palette.sheetSurface,
        border = BorderStroke(1.dp, Color(0x36FFFFFF)),
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("use_gps_row"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.MyLocation,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = stringResource(R.string.use_current_location),
            style = MaterialTheme.typography.titleSmall,
            color = GlassWhiteStrong,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (searchQuery.trim().length >= 2) {
          item {
            Text(
              text = stringResource(R.string.search_results_title).uppercase(),
              style = MaterialTheme.typography.labelMedium,
              color = GlassWhiteSubtle,
              modifier = Modifier.padding(vertical = 4.dp),
            )
          }
          if (!isSearching && searchResults.isEmpty()) {
            item {
              Text(
                text = stringResource(R.string.no_cities_found),
                style = MaterialTheme.typography.bodyMedium,
                color = GlassWhiteMuted,
                modifier = Modifier.padding(vertical = 12.dp),
              )
            }
          } else {
            items(searchResults, key = { "res_${it.id}" }) { city ->
              val isSaved = savedCities.any { it.displayKey == city.displayKey }
              CityRowItem(
                city = city,
                isActive = activeCity.displayKey == city.displayKey,
                isSaved = isSaved,
                surfaceColor = palette.sheetSurface,
                accentColor = palette.accent,
                showDelete = false,
                onSelect = {
                  onSelectCity(city)
                  onDismiss()
                },
                onToggleSave = { onToggleSaveCity(city) },
                onRemove = {},
              )
            }
          }
        } else {
          if (savedCities.isNotEmpty()) {
            item {
              Text(
                text = stringResource(R.string.saved_cities_title).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = GlassWhiteSubtle,
                modifier = Modifier.padding(vertical = 4.dp),
              )
            }
            items(savedCities, key = { "saved_${it.displayKey}" }) { city ->
              CityRowItem(
                city = city,
                isActive = activeCity.displayKey == city.displayKey,
                isSaved = true,
                surfaceColor = palette.sheetSurface,
                accentColor = palette.accent,
                showDelete = savedCities.size > 1,
                onSelect = {
                  onSelectCity(city)
                  onDismiss()
                },
                onToggleSave = {},
                onRemove = { onRemoveSavedCity(city) },
              )
            }
          }

          val suggestions =
            PopularCities.LIST.filter { pop ->
              savedCities.none { it.displayKey == pop.displayKey }
            }
          if (suggestions.isNotEmpty()) {
            item {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.popular_cities_title).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = GlassWhiteSubtle,
                modifier = Modifier.padding(vertical = 4.dp),
              )
            }
            items(suggestions, key = { "pop_${it.id}" }) { city ->
              CityRowItem(
                city = city,
                isActive = activeCity.displayKey == city.displayKey,
                isSaved = false,
                surfaceColor = palette.sheetSurface,
                accentColor = palette.accent,
                showDelete = false,
                onSelect = {
                  onSelectCity(city)
                  onDismiss()
                },
                onToggleSave = { onToggleSaveCity(city) },
                onRemove = {},
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CityRowItem(
  city: CityLocation,
  isActive: Boolean,
  isSaved: Boolean,
  surfaceColor: Color,
  accentColor: Color,
  showDelete: Boolean,
  onSelect: () -> Unit,
  onToggleSave: () -> Unit,
  onRemove: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isActive) Color(0x36FFFFFF) else surfaceColor,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (isActive) accentColor.copy(alpha = 0.7f) else Color(0x1FFFFFFF),
      ),
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onSelect),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 14.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.LocationOn,
        contentDescription = null,
        tint = if (isActive) accentColor else GlassWhiteMuted,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
        Text(
          text = city.name,
          style = MaterialTheme.typography.titleSmall,
          color = GlassWhiteStrong,
        )
        if (city.subtitle.isNotBlank()) {
          Text(
            text = city.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = GlassWhiteMuted,
            maxLines = 1,
          )
        }
      }

      if (showDelete) {
        IconButton(onClick = onRemove) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(R.string.cd_remove_city),
            tint = GlassWhiteMuted,
            modifier = Modifier.size(20.dp),
          )
        }
      } else {
        IconButton(onClick = onToggleSave) {
          Icon(
            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = stringResource(R.string.cd_save_city),
            tint = if (isSaved) accentColor else GlassWhiteMuted,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
