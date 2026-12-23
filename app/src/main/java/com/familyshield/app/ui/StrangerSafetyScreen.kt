package com.familyshield.app.ui

import androidx.compose.animation.AnimatedVisibility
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
 * "Lock out strangers" — step-by-step official privacy settings for each app so
 * unknown people cannot contact the child in the first place. This is guidance
 * only; it never reads any messages. Steps reflect each app's own controls.
 */
@Composable
fun StrangerSafetyScreen(nav: NavController) {
    Column(Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())) {
        Text("Lock out strangers", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Use each app's own settings so unknown people can't message your child. " +
            "Stronger than reading messages — it stops contact before it starts.",
            style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        AppGuide(
            "Instagram",
            listOf(
                "Set her account as a Teen Account (automatic for under-18). Strangers then can't DM her — only people she follows can.",
                "Turn on Parental Supervision: Instagram → Profile → ☰ menu → Family Center → Supervision. Send/accept the invite.",
                "For under-16, you approve any change to the safety settings, and the account stays private.",
                "Supervision shows who she messaged in the past week (names, not message contents) and who she follows."
            )
        )
        AppGuide(
            "WhatsApp",
            listOf(
                "Settings → Privacy → Advanced → turn ON \"Block unknown account messages\".",
                "Settings → Privacy → Calls → turn ON \"Silence unknown callers\".",
                "Settings → Privacy → Groups → set to \"My contacts\" so strangers can't add her.",
                "Settings → Privacy → set Profile photo, About, Last seen to \"My contacts\".",
                "Optional one-tap: Settings → Privacy → Advanced → \"Strict account settings\"."
            )
        )
        AppGuide(
            "Messenger / Facebook",
            listOf(
                "Set up supervision in Meta Family Center (familycenter.meta.com) for her account.",
                "Control who can message her and who can add her to group chats.",
                "Set message delivery so people who aren't friends go to Message Requests, not her inbox.",
                "Turn off location sharing in any posts or stories."
            )
        )
        AppGuide(
            "Threads",
            listOf(
                "Threads uses the same Instagram account — fix Instagram first (above).",
                "Make the Threads profile private so strangers can't reply or mention freely.",
                "Through Meta supervision you can see who she follows and who follows her."
            )
        )
        AppGuide(
            "Telegram",
            listOf(
                "Telegram is rated 16+ and has no real parental controls — for a young child, it's safest not to use it.",
                "If used: Settings → Privacy and Security → Phone Number → \"Nobody\".",
                "Privacy and Security → Messages / who can message → restrict to contacts.",
                "Turn OFF \"People Nearby\" so strangers can't find her by location.",
                "Restrict who can add her to groups and channels."
            )
        )

        Spacer(Modifier.height(8.dp))
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("For a younger child", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("The simplest protection is to block or time-limit these apps entirely from " +
                    "Family Rules, and allow them back as she gets older. You'll be alerted if a new " +
                    "chat or dating app is installed.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("If you suspect grooming or exploitation (India): report at cybercrime.gov.in or call 1930. " +
            "For a child in immediate danger, call 112, or Childline 1098.",
            style = MaterialTheme.typography.bodySmall)

        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = { nav.popBackStack() }, Modifier.fillMaxWidth()) { Text("Back") }
    }
}

@Composable
private fun AppGuide(app: String, steps: List<String>) {
    var open by remember { mutableStateOf(false) }
    ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(app, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { open = !open }) { Text(if (open) "Hide" else "Show steps") }
            }
            AnimatedVisibility(visible = open) {
                Column {
                    Spacer(Modifier.height(4.dp))
                    steps.forEachIndexed { i, s ->
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Text("${i + 1}. ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(s, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
