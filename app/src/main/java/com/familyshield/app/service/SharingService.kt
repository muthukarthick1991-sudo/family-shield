package com.familyshield.app.service

import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.MainActivity
import com.familyshield.app.R
import com.familyshield.app.child.AppEnforcer
import com.familyshield.app.child.ForegroundAppMonitor
import com.familyshield.app.child.LocationCollector
import com.familyshield.app.child.UsageCollector
import com.familyshield.app.data.SafetyEvent
import com.familyshield.app.sync.Sync
import com.familyshield.app.ui.BlockActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The always-visible service. It:
 *  - shows the permanent "sharing is ON" notification,
 *  - streams consented location,
 *  - enforces app time-limits / bedtime / blocked apps (child mode),
 *  - raises a low-battery alert.
 * Nothing here reads message, call or keystroke content.
 */
class SharingService : LifecycleService() {

    private lateinit var locationCollector: LocationCollector
    private var lastBlockAt = 0L
    private var lowBatteryNotified = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level < 0 || scale <= 0) return
            val pct = level * 100 / scale
            if (pct <= 15 && !lowBatteryNotified) {
                lowBatteryNotified = true
                raiseEvent(SafetyEvent(type = "LOW_BATTERY", detail = "$pct%"))
            } else if (pct > 25) {
                lowBatteryNotified = false
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        locationCollector = LocationCollector(this)
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        startInForeground()
        beginSharing()
        beginEnforcement()
        return START_STICKY
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(batteryReceiver) }
        super.onDestroy()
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
            val name = prefs.displayName.first()
            if (paused || !consent.anyEnabled) { stopSelf(); return@launch }

            runCatching { Sync.repo.registerMember(group, member, name, "CHILD") }

            if (consent.geofenceAlerts) {
                val fences = (application as FamilyShieldApp).rules.rules.first().geofences
                com.familyshield.app.parent.GeofenceManager.register(this@SharingService, fences)
            }

            if (consent.location && locationCollector.hasPermission()) {
                launch {
                    locationCollector.pings(intervalMs = 60_000L).collect { ping ->
                        Sync.repo.pushLocation(group, member, ping)
                    }
                }
            }
            if (consent.appUsage && UsageCollector.hasUsageAccess(this@SharingService)) {
                Sync.repo.pushUsage(group, member, UsageCollector.todayUsage(this@SharingService))
            }
        }
    }

    /** Polls the foreground app and shows the block screen when a rule applies. */
    private fun beginEnforcement() {
        val app = application as FamilyShieldApp
        lifecycleScope.launch {
            val consent = app.prefs.consent.first()
            if (!consent.parentalControls) return@launch
            while (isActive) {
                runCatching {
                    if (UsageCollector.hasUsageAccess(this@SharingService) && Settings.canDrawOverlays(this@SharingService)) {
                        val rules = app.rules.rules.first()
                        val fg = ForegroundAppMonitor.currentForegroundPackage(this@SharingService)
                        val decision = AppEnforcer.evaluate(this@SharingService, rules, fg)
                        if (decision.block && System.currentTimeMillis() - lastBlockAt > 2500) {
                            lastBlockAt = System.currentTimeMillis()
                            val i = Intent(this@SharingService, BlockActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                .putExtra(BlockActivity.EXTRA_REASON, decision.reason?.name)
                                .putExtra(BlockActivity.EXTRA_PKG, decision.packageName)
                            startActivity(i)
                        }
                    }
                }
                delay(3000)
            }
        }
    }

    private fun raiseEvent(event: SafetyEvent) {
        val app = application as FamilyShieldApp
        lifecycleScope.launch {
            val group = app.prefs.groupCode.first()
            val member = app.prefs.memberId.first()
            app.events.add(event)
            Sync.repo.pushEvent(group, member, event)
        }
    }

    companion object {
        private const val NOTIF_ID = 1001
        fun start(context: Context) {
            context.startForegroundService(Intent(context, SharingService::class.java))
        }
        fun stop(context: Context) {
            context.stopService(Intent(context, SharingService::class.java))
        }
    }
}
