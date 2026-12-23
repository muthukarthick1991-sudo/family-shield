package com.familyshield.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

/**
 * Parent dashboard. In this starter it renders the data model and shows where
 * live data binds once you connect Firebase (see SyncRepository). The list
 * reflects only what each family member has consented to share.
 */
@Composable
fun ParentHomeScreen(vm: MainViewModel, nav: NavController) {
    val name by vm.displayName.collectAsState()
    val group by vm.groupCode.collectAsState()
    val events by vm.allEvents.collectAsState()
    val members by vm.members.collectAsState()
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(scroll)) {
        Text("Family dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("$name • Group $group", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        // Alerts feed (SOS, check-ins, battery, app installs, time requests)
        val sos = events.firstOrNull { it.type == "SOS" }
        if (sos != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("🆘 SOS received", style = MaterialTheme.typography.titleMedium)
                    Text(timeAgo(sos.timeMillis) + (sos.lat?.let { " • tap to map" } ?: ""),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Button(onClick = { nav.navigate(Routes.RULES) }, Modifier.fillMaxWidth()) {
            Text("Set family rules (limits, bedtime, blocks)")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { nav.navigate(Routes.SAFETY) }, Modifier.fillMaxWidth()) {
            Text("Online safety (risky apps & web)")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { nav.navigate(Routes.SCREENTIME) }, Modifier.fillMaxWidth()) {
            Text("View screen-time report")
        }
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Share your group code", style = MaterialTheme.typography.titleMedium)
                Text("Family members join by entering: $group",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Recent activity", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (events.isEmpty()) {
            Text("No alerts yet. SOS, check-ins, low-battery and app-install alerts appear here.",
                style = MaterialTheme.typography.bodySmall)
        }
        events.take(15).forEach { e ->
            ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(Modifier.padding(12.dp)) {
                    Text(iconFor(e.type), Modifier.width(32.dp))
                    Column(Modifier.weight(1f)) {
                        Text(labelFor(e.type), style = MaterialTheme.typography.bodyLarge)
                        Text(e.detail + " • " + timeAgo(e.timeMillis), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (events.isNotEmpty()) {
            TextButton(onClick = { vm.clearEvents() }) { Text("Clear activity") }
        }

        Spacer(Modifier.height(20.dp))
        Text("Family members", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        if (members.isEmpty()) {
            MemberCard(
                name = "No members yet",
                shares = "When a family member joins with your code and shares location, they appear here. (Live sync needs Firebase — see SETUP_FIREBASE.md.)",
                lastSeen = "—"
            )
        }
        members.forEach { m ->
            val loc = if (m.lat != null && m.lng != null)
                "📍 %.4f, %.4f".format(m.lat, m.lng) else "Location not shared"
            val batt = m.batteryPct?.let { " • 🔋 $it%" } ?: ""
            MemberCard(
                name = m.displayName,
                shares = loc + batt,
                lastSeen = if (m.lastSeenMillis > 0) timeAgo(m.lastSeenMillis) else "—"
            )
        }

        Spacer(Modifier.height(20.dp))
        Text("Geofences", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { /* open geofence editor */ }, Modifier.fillMaxWidth()) {
            Text("Add a place alert (e.g. School, Home)")
        }
        Text(
            "Place alerts only work for members who turned on \"Place alerts\" in their consent.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        Text(
            "This app only shows data a family member has agreed to share, and they " +
                "can pause or stop it at any time. There is no hidden or covert tracking.",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { vm.resetAll() }, Modifier.fillMaxWidth()) {
            Text("Reset this device")
        }
    }
}

private fun iconFor(type: String) = when (type) {
    "SOS" -> "🆘"; "CHECKIN" -> "✅"; "LOW_BATTERY" -> "🔋"
    "APP_INSTALLED" -> "➕"; "APP_REMOVED" -> "➖"; "TIME_REQUEST" -> "⏱️"
    "GEOFENCE" -> "📍"
    "RISKY_APP" -> "⚠️"
    else -> "•"
}

private fun labelFor(type: String) = when (type) {
    "SOS" -> "SOS alert"
    "CHECKIN" -> "Checked in safe"
    "LOW_BATTERY" -> "Low battery"
    "APP_INSTALLED" -> "App installed"
    "APP_REMOVED" -> "App removed"
    "TIME_REQUEST" -> "Asked for more time"
    "GEOFENCE" -> "Place alert"
    "RISKY_APP" -> "Risky app installed"
    else -> type
}

private fun timeAgo(millis: Long): String {
    val diff = System.currentTimeMillis() - millis
    val mins = diff / 60000
    return when {
        mins < 1 -> "just now"
        mins < 60 -> "$mins min ago"
        mins < 1440 -> "${mins / 60} h ago"
        else -> "${mins / 1440} d ago"
    }
}

@Composable
private fun MemberCard(name: String, shares: String, lastSeen: String) {
    ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text(shares, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Text("Last update: $lastSeen", style = MaterialTheme.typography.bodySmall)
        }
    }
}
