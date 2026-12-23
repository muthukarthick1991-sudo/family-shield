package com.familyshield.app.child

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/**
 * Detects which app is currently in the foreground using UsageStatsManager
 * events. This reads only the package name of the foreground app — never any
 * content inside it. Requires Usage Access (granted by hand in Settings).
 */
object ForegroundAppMonitor {

    fun currentForegroundPackage(context: Context): String? {
        if (!UsageCollector.hasUsageAccess(context)) return null
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 10_000, now)
        val e = UsageEvents.Event()
        var last: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                last = e.packageName
            }
        }
        return last
    }
}
