package com.familyshield.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.familyshield.app.data.Role

@Composable
fun PairScreen(vm: MainViewModel, nav: NavController) {
    val role by vm.role.collectAsState()
    val existingCode by vm.groupCode.collectAsState()

    if (role == Role.PARENT) {
        val code = remember { existingCode.ifEmpty { vm.generateGroupCode() } }
        LaunchedEffect(Unit) { if (existingCode.isEmpty()) vm.setGroupCode(code) }

        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Your family group code", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            Text(code, fontSize = 48.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "Share this code with your family member. They enter it on their " +
                    "device to join. They choose what to share — you can't enable it for them.",
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(32.dp))
            Button(onClick = { nav.navigate(Routes.PARENT_HOME) }, Modifier.fillMaxWidth()) {
                Text("Go to dashboard")
            }
        }
    } else {
        var code by remember { mutableStateOf("") }
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Enter the group code", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text("Ask the parent/guardian for the 6-character code shown on their device.",
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { if (it.length <= 6) code = it.uppercase() },
                label = { Text("Group code") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
            Button(
                enabled = code.length == 6,
                onClick = {
                    vm.setGroupCode(code)
                    nav.navigate(Routes.CONSENT)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Join family group") }
        }
    }
}
