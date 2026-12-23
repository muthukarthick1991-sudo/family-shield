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
import com.familyshield.app.data.SharingConsent

/**
 * Explicit, itemised opt-in. Nothing is pre-checked. The user ticks each
 * data type individually and must press "I agree to share the above".
 */
@Composable
fun ConsentScreen(vm: MainViewModel, nav: NavController) {
    var location by remember { mutableStateOf(false) }
    var appUsage by remember { mutableStateOf(false) }
    var screenTime by remember { mutableStateOf(false) }
    var geofence by remember { mutableStateOf(false) }
    var controls by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(scroll)) {
        Text("What will you share?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "You decide. Each item is off until you turn it on. While any item is " +
                "shared, a notification stays on your screen, and you can pause or turn " +
                "items off whenever you want.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(20.dp))

        ConsentRow(
            title = "My location",
            desc = "Share your approximate location with the family group, about once a minute.",
            checked = location, onCheckedChange = { location = it }
        )
        ConsentRow(
            title = "App usage summary",
            desc = "Share which apps you use and for how long (requires Usage Access, which you grant in Settings).",
            checked = appUsage, onCheckedChange = { appUsage = it }
        )
        ConsentRow(
            title = "Daily screen time",
            desc = "Share your total daily screen-time total.",
            checked = screenTime, onCheckedChange = { screenTime = it }
        )
        ConsentRow(
            title = "Place alerts (geofence)",
            desc = "Let the group be notified when you arrive at or leave places you both agree on.",
            checked = geofence, onCheckedChange = { geofence = it }
        )
        ConsentRow(
            title = "App limits & bedtime",
            desc = "Let a parent set daily time limits and a bedtime. When a limit is reached, a full-screen reminder appears. You'll always see the current rules in the app.",
            checked = controls, onCheckedChange = { controls = it }
        )

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        Text(
            "Family Shield never reads your messages, call logs, keystrokes, photos, " +
                "or microphone, and never records your screen. It cannot be hidden.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(20.dp))

        val anySelected = location || appUsage || screenTime || geofence || controls
        Button(
            enabled = anySelected,
            onClick = {
                vm.saveConsent(
                    SharingConsent(
                        location = location,
                        appUsage = appUsage,
                        screenTime = screenTime,
                        geofenceAlerts = geofence,
                        parentalControls = controls
                    )
                )
                nav.navigate(Routes.CHILD_HOME)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("I agree to share the above") }

        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = {
                vm.saveConsent(SharingConsent())
                nav.navigate(Routes.CHILD_HOME)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Skip for now (share nothing)") }
    }
}

@Composable
private fun ConsentRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(desc, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
