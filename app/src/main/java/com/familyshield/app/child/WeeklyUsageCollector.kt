package com.familyshield.app.child

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.Calendar

/** Total foreground minutes per day for the last 7 days (oldest first). */
data class DayUsage(val label: String, val minutes: Int)

object WeeklyUsageCollector {

    fun lastSevenDays(context: Context): List<DayUsage> {
        if (!UsageCollector.hasUsageAccess(context)) return emptyList()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val dayLabels = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val result = mutableListOf<DayUsage>()

        for (back in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -back)
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
            val start = cal.timeInMillis
            val end = start + 24L * 60 * 60 * 1000
            val label = dayLabels[cal.get(Calendar.DAY_OF_WEEK) - 1]

            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            val totalMs = stats?.sumOf { it.totalTimeInForeground } ?: 0L
            result.add(DayUsage(label, (totalMs / 60_000L).toInt()))
        }
        return result
    }
}
