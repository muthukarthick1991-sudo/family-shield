package com.familyshield.app.ui

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.familyshield.app.data.AppLimit
import com.familyshield.app.data.Downtime

/**
 * Parent-side control panel. Writes to the shared rules store; in a cloud build
 * these sync down to the child device, where the enforcement engine applies them.
 */
@Composable
fun FamilyRulesScreen(vm: MainViewModel, nav: NavController) {
    val context = LocalContext.current
    val rules by vm.rules.collectAsState()
    val scroll = rememberScrollState()
    val apps = remember { loadLaunchableApps(context) }
    var pickerFor by remember { mutableStateOf<String?>(null) } // "limit" | "block" | null

    // Geofence editor state
    var gfLabel by remember { mutableStateOf("") }
    var gfLat by remember { mutableStateOf<Double?>(null) }
    var gfLng by remember { mutableStateOf<Double?>(null) }
    var gfRadius by remember { mutableStateOf(150f) }
    // Contact editor state
    var cName by remember { mutableStateOf("") }
    var cPhone by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(20.dp).verticalScroll(scroll)) {
        Text("Family rules", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Set limits and bedtime. On a child device these are enforced with a visible reminder.",
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(16.dp))

        // Bedtime
        SectionCard("Bedtime") {
            var enabled by remember(rules.downtime) { mutableStateOf(rules.downtime.enabled) }
            var start by remember(rules.downtime) { mutableStateOf(rules.downtime.startMinuteOfDay) }
            var end by remember(rules.downtime) { mutableStateOf(rules.downtime.endMinuteOfDay) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enable bedtime lock", Modifier.weight(1f))
                Switch(checked = enabled, onCheckedChange = {
                    enabled = it; vm.setDowntime(Downtime(it, start, end))
                })
            }
            if (enabled) {
                Spacer(Modifier.height(8.dp))
                TimeStepper("Start", start) { start = it; vm.setDowntime(Downtime(true, start, end)) }
                TimeStepper("End", end) { end = it; vm.setDowntime(Downtime(true, start, end)) }
            }
        }

        Spacer(Modifier.height(12.dp))
        // Bonus time
        SectionCard("Reward / bonus time (today)") {
            Text("Currently granted: ${rules.bonusMinutesToday} min",
                style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedButton(onClick = { vm.grantBonus(15) }, modifier = Modifier.weight(1f)) { Text("+15 min") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { vm.grantBonus(30) }, modifier = Modifier.weight(1f)) { Text("+30 min") }
            }
        }

        Spacer(Modifier.height(12.dp))
        // App limits
        SectionCard("App time limits") {
            if (rules.limits.isEmpty()) {
                Text("No limits set yet.", style = MaterialTheme.typography.bodySmall)
            }
            rules.limits.forEach { lim ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(lim.label, style = MaterialTheme.typography.bodyLarge)
                        Text("${lim.dailyLimitMinutes} min/day", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButtonMinus { vm.upsertLimit(lim.copy(dailyLimitMinutes = (lim.dailyLimitMinutes - 15).coerceAtLeast(15))) }
                    IconButtonPlus { vm.upsertLimit(lim.copy(dailyLimitMinutes = lim.dailyLimitMinutes + 15)) }
                    TextButton(onClick = { vm.removeLimit(lim.packageName) }) { Text("Remove") }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { pickerFor = "limit" }, modifier = Modifier.fillMaxWidth()) {
                Text("Add app limit")
            }
        }

        Spacer(Modifier.height(12.dp))
        // Blocked apps
        SectionCard("Always-blocked apps") {
            if (rules.blockedApps.isEmpty()) {
                Text("No apps blocked.", style = MaterialTheme.typography.bodySmall)
            }
            rules.blockedApps.forEach { pkg ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(apps.firstOrNull { it.pkg == pkg }?.label ?: pkg, Modifier.weight(1f))
                    TextButton(onClick = { vm.toggleBlockedApp(pkg) }) { Text("Unblock") }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { pickerFor = "block" }, modifier = Modifier.fillMaxWidth()) {
                Text("Block an app")
            }
        }

        Spacer(Modifier.height(12.dp))
        // Geofences / places
        SectionCard("Places (geofence alerts)") {
            rules.geofences.forEach { g ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(g.label, style = MaterialTheme.typography.bodyLarge)
                        Text("%.4f, %.4f • %.0fm".format(g.lat, g.lng, g.radiusM),
                            style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { vm.removeGeofence(g.id) }) { Text("Remove") }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = gfLabel, onValueChange = { gfLabel = it },
                label = { Text("Place name (e.g. School)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = { vm.currentLocation(context) { la, ln -> gfLat = la; gfLng = ln } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (gfLat != null) "Location captured ✓ (%.4f, %.4f)".format(gfLat, gfLng)
                     else "Use current location")
            }
            Spacer(Modifier.height(4.dp))
            Text("Radius: ${gfRadius.toInt()} m", style = MaterialTheme.typography.bodySmall)
            Slider(value = gfRadius, onValueChange = { gfRadius = it }, valueRange = 50f..1000f)
            Button(
                enabled = gfLabel.isNotBlank() && gfLat != null && gfLng != null,
                onClick = {
                    vm.addGeofence(gfLabel.trim(), gfLat!!, gfLng!!, gfRadius)
                    gfLabel = ""; gfLat = null; gfLng = null; gfRadius = 150f
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add place") }
        }

        Spacer(Modifier.height(12.dp))
        // Approved contacts
        SectionCard("Approved contacts") {
            Text("People you've marked as safe to contact. Shown to the child for reference.",
                style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            rules.approvedContacts.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(c.name, style = MaterialTheme.typography.bodyLarge)
                        Text(c.phone, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { vm.removeContact(c.phone) }) { Text("Remove") }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = cName, onValueChange = { cName = it },
                label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(value = cPhone, onValueChange = { cPhone = it },
                label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            Button(
                enabled = cName.isNotBlank() && cPhone.isNotBlank(),
                onClick = { vm.addContact(cName.trim(), cPhone.trim()); cName = ""; cPhone = "" },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add contact") }
        }

        Spacer(Modifier.height(12.dp))
        SectionCard("Web filtering") {
            Text("Block adult & malware sites device-wide with a family-safe DNS.",
                style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { nav.navigate(Routes.WEBFILTER) }, modifier = Modifier.fillMaxWidth()) {
                Text("Set up web filtering")
            }
        }

        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = { nav.popBackStack() }, Modifier.fillMaxWidth()) { Text("Back") }
    }

    if (pickerFor != null) {
        AppPickerDialog(
            apps = apps,
            onPick = { app ->
                when (pickerFor) {
                    "limit" -> vm.upsertLimit(AppLimit(app.pkg, app.label, 60))
                    "block" -> vm.toggleBlockedApp(app.pkg)
                }
                pickerFor = null
            },
            onDismiss = { pickerFor = null }
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun TimeStepper(label: String, minuteOfDay: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Text("$label: ${fmt(minuteOfDay)}", Modifier.weight(1f))
        IconButtonMinus { onChange(((minuteOfDay - 30 + 1440) % 1440)) }
        IconButtonPlus { onChange(((minuteOfDay + 30) % 1440)) }
    }
}

@Composable private fun IconButtonMinus(onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("−") }
}
@Composable private fun IconButtonPlus(onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("+") }
}

private fun fmt(min: Int): String = "%02d:%02d".format(min / 60, min % 60)

data class LaunchApp(val pkg: String, val label: String)

private fun loadLaunchableApps(context: Context): List<LaunchApp> {
    val pm = context.packageManager
    return runCatching {
        pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || pm.getLaunchIntentForPackage(it.packageName) != null }
            .map { LaunchApp(it.packageName, pm.getApplicationLabel(it).toString()) }
            .filter { it.pkg != context.packageName }
            .sortedBy { it.label.lowercase() }
    }.getOrDefault(emptyList())
}

@Composable
private fun AppPickerDialog(
    apps: List<LaunchApp>,
    onPick: (LaunchApp) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Choose an app") },
        text = {
            Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                if (apps.isEmpty()) Text("No apps found.")
                apps.forEach { app ->
                    TextButton(onClick = { onPick(app) }, modifier = Modifier.fillMaxWidth()) {
                        Text(app.label, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    )
}
