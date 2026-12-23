package com.familyshield.app.parent

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.R
import com.familyshield.app.data.SafetyEvent
import com.familyshield.app.sync.Sync
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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

        // Record + sync the event so the family feed shows it.
        val app = context.applicationContext as FamilyShieldApp
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val event = SafetyEvent(type = "GEOFENCE", detail = "$transition $ids")
                app.events.add(event)
                Sync.repo.pushEvent(app.prefs.groupCode.first(), app.prefs.memberId.first(), event)
            } finally {
                pending.finish()
            }
        }
    }
}
