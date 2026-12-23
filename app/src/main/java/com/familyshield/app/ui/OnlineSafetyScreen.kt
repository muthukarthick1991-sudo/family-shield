package com.familyshield.app.ui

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
import com.familyshield.app.child.RiskyAppCatalog

/**
 * Online-safety hub. Surfaces risky-category apps installed on this device (by
 * name only — never any content), lets a parent block them, links to web
 * filtering, and offers practical guidance. Nothing here reads messages.
 */
@Composable
fun OnlineSafetyScreen(vm: MainViewModel, nav: NavController) {
    val context = LocalContext.current
    val rules by vm.rules.collectAsState()
    val detected = remember { RiskyAppCatalog.installed(context) }

    Column(Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())) {
        Text("Online safety", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Protects against risky apps and sites — without reading any messages.",
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(16.dp))

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Apps worth a look", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Dating, stranger-chat and disappearing-message apps found on this device.",
                    style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                if (detected.isEmpty()) {
                    Text("None found. 👍", style = MaterialTheme.typography.bodyMedium)
                }
                detected.forEach { app ->
                    val blocked = rules.blockedApps.contains(app.pkg)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(app.label, style = MaterialTheme.typography.bodyLarge)
                            Text(app.category, style = MaterialTheme.typography.bodySmall)
                        }
                        if (blocked) {
                            AssistChip(onClick = { vm.toggleBlockedApp(app.pkg) }, label = { Text("Blocked ✓") })
                        } else {
                            Button(onClick = { vm.toggleBlockedApp(app.pkg) }) { Text("Block") }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Stop strangers messaging your child", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Step-by-step settings for WhatsApp, Instagram, Telegram, Messenger & Threads so unknown people can't contact her.",
                    style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { nav.navigate(Routes.STRANGER) }, Modifier.fillMaxWidth()) {
                    Text("Open the lock-out-strangers guide")
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Block adult & predatory sites", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Family-safe DNS filters harmful sites across every app and browser.",
                    style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { nav.navigate(Routes.WEBFILTER) }, Modifier.fillMaxWidth()) {
                    Text("Set up web filtering")
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("What keeps kids safest", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Guidance("Block the risky apps and sites above — prevention beats surveillance.")
                Guidance("Keep talking. Kids who trust a parent report grooming far sooner than those who feel spied on.")
                Guidance("Teach the red flags: strangers who ask to move to private chat, ask for secrets, photos, or to keep things hidden.")
                Guidance("Agree that new apps are installed together, so you both decide.")
                Guidance("Use the SOS and check-in buttons so your child can reach you fast.")
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "If you ever suspect grooming or exploitation, in India you can report to the " +
                "National Cyber Crime Portal (cybercrime.gov.in) or call 1930.",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = { nav.popBackStack() }, Modifier.fillMaxWidth()) { Text("Back") }
    }
}

@Composable
private fun Guidance(text: String) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Text("• ", style = MaterialTheme.typography.bodyMedium)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
