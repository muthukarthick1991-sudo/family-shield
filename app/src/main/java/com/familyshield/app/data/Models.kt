package com.familyshield.app.data

/** Which side of the family link this device is running as. */
enum class Role { UNSET, PARENT, CHILD }

/** The exact set of things a child device can opt into sharing.
 *  Nothing is shared unless the switch is explicitly ON and consent was given. */
data class SharingConsent(
    val location: Boolean = false,
    val appUsage: Boolean = false,
    val screenTime: Boolean = false,
    val geofenceAlerts: Boolean = false,
    val parentalControls: Boolean = false,
    val acceptedAtMillis: Long = 0L,
    val acceptedByName: String = ""
) {
    val anyEnabled: Boolean
        get() = location || appUsage || screenTime || geofenceAlerts || parentalControls
}

/** A single location ping shared with the group. */
data class LocationPing(
    val lat: Double,
    val lng: Double,
    val accuracyM: Float,
    val timeMillis: Long
)

/** Per-app usage for the screen-time report. */
data class AppUsage(
    val packageName: String,
    val label: String,
    val foregroundMillis: Long
)

/** A geofence the parent defines and the child consents to. */
data class Geofence(
    val id: String,
    val label: String,
    val lat: Double,
    val lng: Double,
    val radiusM: Float
)

/** A member of the family group. */
data class FamilyMember(
    val id: String,
    val displayName: String,
    val role: Role
)

/** Live state of a member, as shown on the parent dashboard. */
data class MemberState(
    val memberId: String,
    val displayName: String,
    val lat: Double? = null,
    val lng: Double? = null,
    val lastSeenMillis: Long = 0L,
    val batteryPct: Int? = null
)
