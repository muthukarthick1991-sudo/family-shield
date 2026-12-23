package com.familyshield.app.child

import android.content.Context
import com.familyshield.app.data.BlockReason
import com.familyshield.app.data.FamilyRules
import java.util.Calendar

/** Decision returned by the enforcer for the current foreground app. */
data class EnforceDecision(val block: Boolean, val reason: BlockReason?, val packageName: String?)

/**
 * Pure logic that decides whether the current foreground app should be blocked,
 * given the rules and today's usage. No side effects, so it is easy to reason
 * about and test.
 */
object AppEnforcer {

    // Apps that are never blocked, so the child can always call for help.
    private val alwaysAllow = setOf(
        "com.familyshield.app",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.android.emergency",
        "com.android.settings"
    )

    fun evaluate(context: Context, rules: FamilyRules, foreground: String?): EnforceDecision {
        if (foreground == null || foreground in alwaysAllow) {
            return EnforceDecision(false, null, foreground)
        }

        // 1) Bedtime / downtime blocks everything.
        if (rules.downtime.enabled && isWithinDowntime(rules.downtime.startMinuteOfDay, rules.downtime.endMinuteOfDay)) {
            return EnforceDecision(true, BlockReason.BEDTIME, foreground)
        }

        // 2) Explicitly blocked apps.
        if (foreground in rules.blockedApps) {
            return EnforceDecision(true, BlockReason.BLOCKED_APP, foreground)
        }

        // 3) Daily time limit reached (plus any bonus minutes granted today).
        val limit = rules.limits.firstOrNull { it.packageName == foreground }
        if (limit != null) {
            val usedMin = usedMinutesToday(context, foreground)
            val allowed = limit.dailyLimitMinutes + rules.bonusMinutesToday
            if (usedMin >= allowed) {
                return EnforceDecision(true, BlockReason.TIME_LIMIT, foreground)
            }
        }
        return EnforceDecision(false, null, foreground)
    }

    private fun usedMinutesToday(context: Context, pkg: String): Int {
        val ms = UsageCollector.todayUsage(context)
            .firstOrNull { it.packageName == pkg }?.foregroundMillis ?: 0L
        return (ms / 60_000L).toInt()
    }

    /** Handles windows that cross midnight (e.g. 21:00 -> 06:00). */
    fun isWithinDowntime(startMin: Int, endMin: Int, nowMin: Int = nowMinuteOfDay()): Boolean {
        return if (startMin <= endMin) {
            nowMin in startMin until endMin
        } else {
            nowMin >= startMin || nowMin < endMin
        }
    }

    private fun nowMinuteOfDay(): Int {
        val c = Calendar.getInstance()
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    }
}
