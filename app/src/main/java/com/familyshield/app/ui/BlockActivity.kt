package com.familyshield.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.data.BlockReason
import com.familyshield.app.data.SafetyEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Full-screen block shown over a limited/blocked/bedtime app. It is informative,
 * not punitive: it explains why and lets the child ask a parent for more time.
 */
class BlockActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val reasonName = intent.getStringExtra(EXTRA_REASON) ?: BlockReason.TIME_LIMIT.name
        val pkg = intent.getStringExtra(EXTRA_PKG) ?: ""
        val reason = runCatching { BlockReason.valueOf(reasonName) }.getOrDefault(BlockReason.TIME_LIMIT)

        setContent {
            MaterialTheme {
                var requested by remember { mutableStateOf(false) }
                Surface(color = MaterialTheme.colorScheme.primary) {
                    Column(
                        Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("⏾", fontSize = 64.sp, color = Color.White)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            title(reason),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            body(reason),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.height(32.dp))

                        if (reason != BlockReason.BEDTIME) {
                            Button(
                                enabled = !requested,
                                onClick = {
                                    requested = true
                                    val app = application as FamilyShieldApp
                                    CoroutineScope(Dispatchers.IO).launch {
                                        app.events.add(
                                            SafetyEvent(type = "TIME_REQUEST", detail = pkg)
                                        )
                                    }
                                }
                            ) { Text(if (requested) "Request sent to parent" else "Ask for more time") }
                            Spacer(Modifier.height(8.dp))
                        }

                        OutlinedButton(onClick = { goHome() }) { Text("OK") }
                    }
                }
            }
        }
    }

    private fun goHome() {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(home)
        finish()
    }

    private fun title(r: BlockReason) = when (r) {
        BlockReason.TIME_LIMIT -> "Time's up for today"
        BlockReason.BEDTIME -> "It's bedtime"
        BlockReason.BLOCKED_APP -> "This app is off right now"
    }

    private fun body(r: BlockReason) = when (r) {
        BlockReason.TIME_LIMIT -> "You've used all your time for this app today. You can ask a parent for a few more minutes."
        BlockReason.BEDTIME -> "Apps are paused during bedtime so you can rest. They'll be back in the morning."
        BlockReason.BLOCKED_APP -> "A parent has turned this app off. You can ask them about it."
    }

    companion object {
        const val EXTRA_REASON = "reason"
        const val EXTRA_PKG = "pkg"
    }
}
