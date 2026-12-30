package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.data.UgandaMockData
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.abs

sealed interface LocationLookupResult {
    data class Success(
        val areaName: String,
        val city: String,
        val district: String,
        val street: String?,
        val coordinatesLabel: String,
        val latitude: Double,
        val longitude: Double,
    ) : LocationLookupResult

    data object PermissionMissing : LocationLookupResult
    data object LocationServicesDisabled : LocationLookupResult
    data class Unavailable(val reason: String) : LocationLookupResult
}

object DeviceLocationHelper {

    val REQUIRED_PERMISSIONS = arrayOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION,
    )

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    fun hasFineLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isLocationEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return LocationManagerCompat.isLocationEnabled(manager)
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openLocationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    suspend fun fetchCurrentLocation(context: Context): LocationLookupResult {
        if (!hasLocationPermission(context)) {
            return LocationLookupResult.PermissionMissing
        }
        if (!isLocationEnabled(context)) {
            return LocationLookupResult.LocationServicesDisabled
        }

        val location = obtainBestLocation(context)
            ?: return LocationLookupResult.Unavailable(
                "GPS signal not found yet. Move near a window or pick your area below."
            )

        val coordsLabel = formatCoordinates(location.latitude, location.longitude)
        val address = reverseGeocode(context, location.latitude, location.longitude)

        val rawArea = listOfNotNull(
            address?.subLocality,
            address?.locality,
            address?.subAdminArea,
            address?.adminArea,
        ).firstOrNull { it.isNotBlank() }

        val knownAreaMatch = rawArea?.let { candidate ->
            UgandaMockData.locations.drop(1).firstOrNull { loc ->
                candidate.contains(loc.name, ignoreCase = true) ||
                    loc.name.contains(candidate, ignoreCase = true)
            }?.name
        }

        val resolvedCity = address?.locality
            ?: address?.subAdminArea
            ?: address?.adminArea
            ?: "Kampala"

        val resolvedArea = knownAreaMatch
            ?: rawArea
            ?: "GPS (${String.format(Locale.US, "%.2f", location.latitude)}, ${String.format(Locale.US, "%.2f", location.longitude)})"

        val resolvedDistrict = address?.subAdminArea
            ?: address?.adminArea
            ?: resolvedCity

        val street = address?.thoroughfare ?: address?.featureName

        return LocationLookupResult.Success(
            areaName = resolvedArea,
            city = resolvedCity,
            district = resolvedDistrict,
            street = street,
            coordinatesLabel = coordsLabel,
            latitude = location.latitude,
            longitude = location.longitude,
        )
    }

    fun formatCoordinates(lat: Double, lng: Double): String {
        val latDir = if (lat >= 0) "N" else "S"
        val lngDir = if (lng >= 0) "E" else "W"
        return String.format(Locale.US, "%.4f° %s, %.4f° %s", abs(lat), latDir, abs(lng), lngDir)
    }

    @SuppressLint("MissingPermission")
    private suspend fun obtainBestLocation(context: Context): Location? {
        // 1. Try FusedLocationProviderClient current location first
        val fused = withTimeoutOrNull(4_500L) {
            fetchFusedCurrentLocation(context)
        }
        if (fused != null) return fused

        // 2. Try FusedLocationProviderClient cached last location
        val fusedLast = withTimeoutOrNull(1_500L) {
            fetchFusedLastLocation(context)
        }
        if (fusedLast != null) return fusedLast

        // 3. Fallback to Android LocationManagerCompat (works without Google Play Services)
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = buildList {
            if (hasFineLocationPermission(context) && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }

        for (provider in providers) {
            val fresh = withTimeoutOrNull(3_500L) {
                fetchLocationManagerCurrent(context, manager, provider)
            }
            if (fresh != null) return fresh
        }

        // 4. Last-known location from any enabled provider
        val candidates = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        ).mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }
        return candidates.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFusedCurrentLocation(context: Context): Location? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val priority = if (hasFineLocationPermission(context)) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        val cts = CancellationTokenSource()
        return suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { cts.cancel() }
            runCatching {
                client.getCurrentLocation(priority, cts.token)
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFusedLastLocation(context: Context): Location? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        return suspendCancellableCoroutine { cont ->
            runCatching {
                client.lastLocation
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLocationManagerCurrent(
        context: Context,
        manager: LocationManager,
        provider: String,
    ): Location? = suspendCancellableCoroutine { cont ->
        val signal = CancellationSignal()
        cont.invokeOnCancellation { signal.cancel() }
        runCatching {
            LocationManagerCompat.getCurrentLocation(
                manager,
                provider,
                signal,
                ContextCompat.getMainExecutor(context),
            ) { location ->
                if (cont.isActive) cont.resume(location)
            }
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double,
    ): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3_000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }.getOrNull()
            }
        }
    }

    @Suppress("DEPRECATION")
    suspend fun searchPlaceByName(
        context: Context,
        query: String,
    ): LocationLookupResult.Success {
        val clean = query.trim().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val knownMatch = UgandaMockData.searchLocations(clean).firstOrNull()
        if (knownMatch != null && (
                knownMatch.name.equals(clean, ignoreCase = true) ||
                    knownMatch.city.equals(clean, ignoreCase = true)
                )
        ) {
            return LocationLookupResult.Success(
                areaName = knownMatch.name,
                city = knownMatch.city,
                district = knownMatch.city,
                street = knownMatch.subtitle,
                coordinatesLabel = formatCoordinates(knownMatch.latitude, knownMatch.longitude),
                latitude = knownMatch.latitude,
                longitude = knownMatch.longitude,
            )
        }

        val geocoded = if (Geocoder.isPresent()) {
            val geocoder = Geocoder(context, Locale.getDefault())
            val searchQuery = if (clean.contains("Uganda", ignoreCase = true)) clean else "$clean, Uganda"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(3_000L) {
                    suspendCancellableCoroutine { cont ->
                        runCatching {
                            geocoder.getFromLocationName(searchQuery, 1) { addresses ->
                                if (cont.isActive) cont.resume(addresses.firstOrNull())
                            }
                        }.onFailure {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        geocoder.getFromLocationName(searchQuery, 1)?.firstOrNull()
                    }.getOrNull()
                }
            }
        } else {
            null
        }

        if (geocoded != null) {
            val area = geocoded.subLocality ?: geocoded.locality ?: clean
            val city = geocoded.locality ?: geocoded.subAdminArea ?: geocoded.adminArea ?: clean
            return LocationLookupResult.Success(
                areaName = clean,
                city = city,
                district = geocoded.subAdminArea ?: city,
                street = geocoded.thoroughfare ?: area,
                coordinatesLabel = formatCoordinates(geocoded.latitude, geocoded.longitude),
                latitude = geocoded.latitude,
                longitude = geocoded.longitude,
            )
        }

        val (fallbackLat, fallbackLng) = UgandaMockData.coordinatesForArea(clean)
        return LocationLookupResult.Success(
            areaName = clean,
            city = knownMatch?.city ?: clean,
            district = knownMatch?.city ?: clean,
            street = null,
            coordinatesLabel = formatCoordinates(fallbackLat, fallbackLng),
            latitude = fallbackLat,
            longitude = fallbackLng,
        )
    }
}
