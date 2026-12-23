package com.familyshield.app.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.familyshield.app.child.UsageCollector
import com.familyshield.app.service.SharingService
import com.familyshield.app.sync.UsageSyncWorker
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChildHomeScreen(vm: MainViewModel, nav: NavController) {
    val context = LocalContext.current
    val consent by vm.consent.collectAsState()
    val paused by vm.sharingPaused.collectAsState()
    val name by vm.displayName.collectAsState()
    val group by vm.groupCode.collectAsState()
    val rules by vm.rules.collectAsState()
    val scroll = rememberScrollState()

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* result handled by service at next start */ }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    // Start/stop the visible service to match consent + pause state.
    LaunchedEffect(consent, paused) {
        if (consent.anyEnabled && !paused) {
            SharingService.start(context)
            if (consent.appUsage) UsageSyncWorker.schedule(context)
        } else {
            SharingService.stop(context)
            UsageSyncWorker.cancel(context)
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(scroll)) {
        Text("Hi, $name", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Group: $group", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        // Live status banner
        val active = consent.anyEnabled && !paused
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (active) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    if (active) "Sharing is ON" else "Sharing is OFF",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    if (active) "A notification is showing while you share."
                    else "Nothing is being shared right now.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                if (consent.anyEnabled) {
                    Button(
                        onClick = { vm.setPaused(!paused) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (paused) "Resume sharing" else "Pause sharing") }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        // Safety actions — always available to the child
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Safety", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { vm.raiseSos(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("🆘  Send SOS to family") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { vm.checkIn(context) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("✓  I'm safe (check in)") }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("You're currently sharing", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        SharedItem("Location", consent.location)
        SharedItem("App usage summary", consent.appUsage)
        SharedItem("Daily screen time", consent.screenTime)
        SharedItem("Place alerts", consent.geofenceAlerts)
        SharedItem("App limits & bedtime", consent.parentalControls)

        if (consent.acceptedAtMillis > 0) {
            val fmt = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault())
            Spacer(Modifier.height(8.dp))
            Text(
                "Consent given by ${consent.acceptedByName} on " +
                    fmt.format(Date(consent.acceptedAtMillis)),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(20.dp))
        Text("Permissions needed", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        if (consent.location) {
            OutlinedButton(
                onClick = {
                    val perms = mutableListOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                        perms.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    locationLauncher.launch(perms.toTypedArray())
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Grant location permission") }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            OutlinedButton(
                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text("Allow the status notification") }
        }

        if (consent.appUsage || consent.screenTime || consent.parentalControls) {
            val hasUsage = UsageCollector.hasUsageAccess(context)
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text(if (hasUsage) "Usage access: granted ✓" else "Grant Usage Access in Settings") }
        }

        if (consent.parentalControls) {
            val canOverlay = Settings.canDrawOverlays(context)
            OutlinedButton(
                onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text(if (canOverlay) "Display over apps: granted ✓" else "Allow \"Display over other apps\"") }
        }

        if (rules.approvedContacts.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            Text("Approved contacts", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            rules.approvedContacts.forEach { c ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(c.name, Modifier.weight(1f))
                    Text(c.phone, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        OutlinedButton(
            onClick = { nav.navigate(Routes.SCREENTIME) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("My screen time") }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { nav.navigate(Routes.SAFETY) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Online safety tips") }

        Spacer(Modifier.height(24.dp))
        TextButton(
            onClick = { nav.navigate(Routes.CONSENT) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Change what I share") }

        TextButton(
            onClick = {
                SharingService.stop(context)
                UsageSyncWorker.cancel(context)
                vm.resetAll()
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Leave group & reset this device") }
    }
}

@Composable
private fun SharedItem(label: String, on: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (on) "✓" else "—", Modifier.width(24.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
