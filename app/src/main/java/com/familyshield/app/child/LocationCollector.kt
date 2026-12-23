package com.familyshield.app.child

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.familyshield.app.data.LocationPing
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Streams coarse-to-fine location pings using FusedLocationProvider.
 * Only ever runs while the visible foreground service is active and the
 * user has consented to location sharing.
 */
class LocationCollector(private val context: Context) {

    private val client: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun lastKnown(callback: (LocationPing?) -> Unit) {
        if (!hasPermission()) { callback(null); return }
        client.lastLocation
            .addOnSuccessListener { loc ->
                callback(loc?.let {
                    LocationPing(it.latitude, it.longitude, it.accuracy, System.currentTimeMillis())
                })
            }
            .addOnFailureListener { callback(null) }
    }

    @SuppressLint("MissingPermission")
    fun pings(intervalMs: Long = 60_000L): Flow<LocationPing> = callbackFlow {
        if (!hasPermission()) { close(); return@callbackFlow }

        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, intervalMs)
            .setMinUpdateIntervalMillis(intervalMs / 2)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    trySend(
                        LocationPing(
                            lat = loc.latitude,
                            lng = loc.longitude,
                            accuracyM = loc.accuracy,
                            timeMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
        }

        client.requestLocationUpdates(request, callback, context.mainLooper)
        awaitClose { client.removeLocationUpdates(callback) }
    }
}
