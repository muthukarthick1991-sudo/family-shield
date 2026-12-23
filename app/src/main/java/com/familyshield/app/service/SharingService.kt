package com.familyshield.app.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.MainActivity
import com.familyshield.app.R
import com.familyshield.app.child.LocationCollector
import com.familyshield.app.child.UsageCollector
import com.familyshield.app.sync.Sync
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The heart of the "transparent" design: a foreground service that ALWAYS
 * posts an ongoing, non-dismissible notification while any data is shared.
 * If sharing is paused or consent is withdrawn, the service stops and the
 * notification disappears. There is no mode in which data flows silently.
 */
class SharingService : LifecycleService() {

    private lateinit var locationCollector: LocationCollector

    override fun onCreate() {
        super.onCreate()
        locationCollector = LocationCollector(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        startInForeground()
        beginSharing()
        return START_STICKY
    }

    private fun startInForeground() {
        val tapIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, FamilyShieldApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(getString(R.string.sharing_active))
            .setContentText(getString(R.string.sharing_active_body))
            .setStyle(NotificationCompat.BigTextStyle().bigText(getString(R.string.sharing_active_body)))
            .setOngoing(true)
            .setContentIntent(tapIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun beginSharing() {
        val prefs = (application as FamilyShieldApp).prefs

        lifecycleScope.launch {
            val consent = prefs.consent.first()
            val paused = prefs.sharingPaused.first()
            val group = prefs.groupCode.first()
            val member = prefs.memberId.first()

            if (paused || !consent.anyEnabled) {
                stopSelf(); return@launch
            }

            // Location stream
            if (consent.location && locationCollector.hasPermission()) {
                launch {
                    locationCollector.pings(intervalMs = 60_000L).collect { ping ->
                        Sync.repo.pushLocation(group, member, ping)
                    }
                }
            }

            // App-usage snapshot (pushed once at start; WorkManager handles periodic refresh)
            if (consent.appUsage && UsageCollector.hasUsageAccess(this@SharingService)) {
                val usage = UsageCollector.todayUsage(this@SharingService)
                Sync.repo.pushUsage(group, member, usage)
            }
        }
    }

    companion object {
        private const val NOTIF_ID = 1001

        fun start(context: Context) {
            val i = Intent(context, SharingService::class.java)
            context.startForegroundService(i)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, SharingService::class.java))
        }
    }
}
