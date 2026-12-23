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
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(scroll)) {
        Text("Family dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("$name • Group $group", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Share your group code", style = MaterialTheme.typography.titleMedium)
                Text("Family members join by entering: $group",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Family members", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        // Placeholder until Firebase is wired. Replace with a Firestore snapshot
        // listener on groups/{group}/members.
        MemberCard(
            name = "Waiting for a member to join…",
            shares = "They choose what to share. You'll only see items they consent to.",
            lastSeen = "—"
        )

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
