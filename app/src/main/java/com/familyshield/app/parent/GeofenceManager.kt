package com.familyshield.app.parent

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.familyshield.app.data.Geofence as AppGeofence
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices

/**
 * Registers the family's agreed places with the OS geofencing service on the
 * child device. Transitions arrive at GeofenceReceiver, which notifies the group.
 */
object GeofenceManager {

    private fun hasLocation(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, GeofenceReceiver::class.java)
        return PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun register(context: Context, fences: List<AppGeofence>) {
        if (!hasLocation(context) || fences.isEmpty()) return
        val client: GeofencingClient = LocationServices.getGeofencingClient(context)
        val osFences = fences.map { f ->
            Geofence.Builder()
                .setRequestId(f.label.ifBlank { f.id })
                .setCircularRegion(f.lat, f.lng, f.radiusM)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
                .build()
        }
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofences(osFences)
            .build()
        runCatching {
            client.removeGeofences(pendingIntent(context))
            client.addGeofences(request, pendingIntent(context))
        }
    }

    fun clear(context: Context) {
        runCatching {
            LocationServices.getGeofencingClient(context).removeGeofences(pendingIntent(context))
        }
    }
}
