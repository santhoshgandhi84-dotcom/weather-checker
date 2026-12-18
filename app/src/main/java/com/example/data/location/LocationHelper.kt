package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.model.CityLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class LocationHelper(private val context: Context) {

  private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

  fun hasLocationPermission(): Boolean {
    val fine =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  @SuppressLint("MissingPermission")
  suspend fun fetchCurrentCity(): CityLocation? {
    if (!hasLocationPermission()) return null

    val location = getCurrentLocationOrLastKnown() ?: return null
    return reverseGeocode(location)
  }

  @SuppressLint("MissingPermission")
  private suspend fun getCurrentLocationOrLastKnown(): Location? =
    suspendCancellableCoroutine { continuation ->
      val cancellationToken = CancellationTokenSource()
      continuation.invokeOnCancellation { cancellationToken.cancel() }

      fusedClient
        .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellationToken.token)
        .addOnSuccessListener { current ->
          if (current != null) {
            if (continuation.isActive) continuation.resume(current)
          } else {
            fusedClient.lastLocation
              .addOnSuccessListener { last ->
                if (continuation.isActive) continuation.resume(last)
              }
              .addOnFailureListener {
                if (continuation.isActive) continuation.resume(null)
              }
          }
        }
        .addOnFailureListener {
          fusedClient.lastLocation
            .addOnSuccessListener { last ->
              if (continuation.isActive) continuation.resume(last)
            }
            .addOnFailureListener {
              if (continuation.isActive) continuation.resume(null)
            }
        }
    }

  private suspend fun reverseGeocode(location: Location): CityLocation =
    withContext(Dispatchers.IO) {
      val fallback =
        CityLocation(
          id = "gps_${location.latitude}_${location.longitude}",
          name = "Current Location",
          region = "",
          country = "",
          latitude = location.latitude,
          longitude = location.longitude,
          isCurrentLocation = true,
        )

      if (!Geocoder.isPresent()) return@withContext fallback

      val geocoder = Geocoder(context, Locale.getDefault())
      val address =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          suspendCancellableCoroutine<Address?> { cont ->
            try {
              geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                if (cont.isActive) cont.resume(addresses.firstOrNull())
              }
            } catch (_: Exception) {
              if (cont.isActive) cont.resume(null)
            }
          }
        } else {
          try {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
          } catch (_: Exception) {
            null
          }
        }

      if (address == null) return@withContext fallback

      val cityName =
        address.locality
          ?: address.subAdminArea
          ?: address.adminArea
          ?: address.featureName
          ?: "Current Location"

      CityLocation(
        id = "gps_${location.latitude}_${location.longitude}",
        name = cityName,
        region = address.adminArea.orEmpty(),
        country = address.countryName.orEmpty(),
        latitude = location.latitude,
        longitude = location.longitude,
        isCurrentLocation = true,
      )
    }
}
