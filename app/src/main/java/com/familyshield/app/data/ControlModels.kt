package com.familyshield.app.data

/** A per-app daily time limit, in minutes. */
data class AppLimit(
    val packageName: String,
    val label: String,
    val dailyLimitMinutes: Int
)

/** Bedtime / downtime window. Minutes are minutes-of-day (0..1439). */
data class Downtime(
    val enabled: Boolean = false,
    val startMinuteOfDay: Int = 21 * 60, // 21:00
    val endMinuteOfDay: Int = 6 * 60     // 06:00 (next day if end < start)
)

/** The full set of rules enforced on a child device. */
data class FamilyRules(
    val limits: List<AppLimit> = emptyList(),
    val blockedApps: List<String> = emptyList(),
    val downtime: Downtime = Downtime(),
    val bonusMinutesToday: Int = 0,
    val bonusDate: String = "",
    val contentFilterEnabled: Boolean = false,
    val geofences: List<Geofence> = emptyList(),
    val approvedContacts: List<ApprovedContact> = emptyList()
)

/** A person the parent marks as safe to contact; shown to the child for reference. */
data class ApprovedContact(
    val name: String,
    val phone: String
)

/** Why a block screen is showing. */
enum class BlockReason { TIME_LIMIT, BEDTIME, BLOCKED_APP }

/** A safety event raised by the child device. */
data class SafetyEvent(
    val type: String,          // "SOS", "CHECKIN", "TIME_REQUEST", "LOW_BATTERY", "APP_INSTALLED"
    val detail: String,
    val lat: Double? = null,
    val lng: Double? = null,
    val timeMillis: Long = System.currentTimeMillis()
)
