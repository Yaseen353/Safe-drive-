package com.example.ui.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.data.local.DriverEntity
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class UserCoords(
    val latitude: Double,
    val longitude: Double
)

object NearbyLocationHelper {
    private val pakistanPlaceCoords: Map<String, UserCoords> = mapOf(
        "qasimabad" to UserCoords(25.4126, 68.3372),
        "latifabad" to UserCoords(25.3676, 68.3524),
        "saddar" to UserCoords(25.3960, 68.3685),
        "auto bhan" to UserCoords(25.3820, 68.3324),
        "jamshoro road" to UserCoords(25.4290, 68.2950),
        "hyderabad" to UserCoords(25.3960, 68.3578),
        "kotri" to UserCoords(25.3656, 68.3083),
        "jamshoro" to UserCoords(25.4295, 68.2683),
        "karachi" to UserCoords(24.8607, 67.0011),
        "gulshan" to UserCoords(24.9204, 67.0928),
        "clifton" to UserCoords(24.8138, 67.0300),
        "thatta" to UserCoords(24.7475, 67.9243),
        "lahore" to UserCoords(31.5204, 74.3587),
        "islamabad" to UserCoords(33.6844, 73.0479),
        "rawalpindi" to UserCoords(33.5651, 73.0169),
        "multan" to UserCoords(30.1575, 71.5249),
        "faisalabad" to UserCoords(31.4504, 73.1350),
        "peshawar" to UserCoords(34.0151, 71.5249),
        "quetta" to UserCoords(30.1798, 66.9750),
        "sukkur" to UserCoords(27.7052, 68.8574),
        "larkana" to UserCoords(27.5590, 68.2120),
        "nawabshah" to UserCoords(26.2483, 68.4096),
        "mirpurkhas" to UserCoords(25.5276, 69.0159),
        "gujranwala" to UserCoords(32.1877, 74.1945),
        "sialkot" to UserCoords(32.4945, 74.5229),
        "bahawalpur" to UserCoords(29.3956, 71.6836),
        "abbottabad" to UserCoords(34.1688, 73.2215),
        "mardan" to UserCoords(34.1986, 72.0404),
        "gwadar" to UserCoords(25.1216, 62.3254),
        "murree" to UserCoords(33.9070, 73.3943)
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun getBestLastKnownLocation(context: Context): UserCoords? {
        if (!hasLocationPermission(context)) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || loc.accuracy < best.accuracy) {
                best = loc
            }
        }
        return best?.let { UserCoords(it.latitude, it.longitude) }
    }

    fun coordsForDriver(driver: DriverEntity): UserCoords? {
        val candidates = listOf(
            driver.primaryArea,
            driver.fromCity,
            driver.routeDescription
        ).map { it.lowercase() }

        for (candidate in candidates) {
            pakistanPlaceCoords.entries.firstOrNull { candidate.contains(it.key) }?.let {
                return it.value
            }
        }
        return null
    }

    fun distanceKm(from: UserCoords, to: UserCoords): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(to.latitude - from.latitude)
        val dLon = Math.toRadians(to.longitude - from.longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(from.latitude)) * cos(Math.toRadians(to.latitude)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun formatDistance(km: Double): String {
        return when {
            km < 1.0 -> "< 1 km away"
            km < 20.0 -> "${((km * 10).roundToInt() / 10.0)} km away"
            else -> "${km.roundToInt()} km away"
        }
    }
}
