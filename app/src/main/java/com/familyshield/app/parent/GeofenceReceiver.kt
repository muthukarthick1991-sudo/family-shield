package com.familyshield.app.parent

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.R
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

/**
 * Fires a visible notification when a consented geofence is entered/exited,
 * e.g. "Arrived at School". Both the parent who set it and the child who
 * consented can see these alerts.
 */
class GeofenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return

        val transition = when (event.geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> "arrived at"
            Geofence.GEOFENCE_TRANSITION_EXIT -> "left"
            else -> return
        }
        val ids = event.triggeringGeofences?.joinToString { it.requestId } ?: "a place"

        val n = NotificationCompat.Builder(context, FamilyShieldApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle("Geofence update")
            .setContentText("Family member $transition: $ids")
            .setAutoCancel(true)
            .build()
        context.getSystemService(NotificationManager::class.java)
            .notify(ids.hashCode(), n)
    }
}
