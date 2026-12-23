package com.familyshield.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

/**
 * Web content filtering without any traffic interception: it guides the user to
 * set a family-safe DNS resolver (Cloudflare for Families) as the device's
 * Private DNS. This blocks adult/malware domains network-wide and is fully
 * transparent — the child can see it in Settings.
 */
@Composable
fun WebFilterScreen(nav: NavController) {
    val context = LocalContext.current
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(scroll)) {
        Text("Web content filtering", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "This uses a family-safe DNS to block adult and malware websites across the " +
                "whole device — in every browser and app — without reading any of your traffic.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(20.dp))

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Step 1 — Open Private DNS", style = MaterialTheme.typography.titleMedium)
                Text("Opens Settings where you set a secure DNS provider.",
                    style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Open network settings") }
            }
        }

        Spacer(Modifier.height(12.dp))
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Step 2 — Choose \"Private DNS\"", style = MaterialTheme.typography.titleMedium)
                Text("In Settings → Network & internet → Private DNS, select " +
                    "\"Private DNS provider hostname\" and enter one of these:",
                    style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                DnsOption("family.cloudflare-dns.com", "Blocks malware + adult content")
                Spacer(Modifier.height(8.dp))
                DnsOption("security.cloudflare-dns.com", "Blocks malware only")
                Spacer(Modifier.height(8.dp))
                DnsOption("dns.adguard-dns.com", "AdGuard family filter")
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "Tip: on a child's device, set this and then protect Settings with the device's " +
                "existing screen-lock so the DNS can't be changed back casually.",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = { nav.popBackStack() }, Modifier.fillMaxWidth()) { Text("Done") }
    }
}

@Composable
private fun DnsOption(host: String, desc: String) {
    Column {
        Text(host, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Text(desc, style = MaterialTheme.typography.bodySmall)
    }
}
