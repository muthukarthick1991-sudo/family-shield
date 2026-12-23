package com.familyshield.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.familyshield.app.data.Role

@Composable
fun RoleScreen(vm: MainViewModel, nav: NavController) {
    var name by remember { mutableStateOf("") }
    val scroll = rememberScrollState()

    Column(
        Modifier.fillMaxSize().padding(24.dp).verticalScroll(scroll),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Text("Family Shield", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "A transparent family-safety app. Everyone can see exactly what is " +
                "shared, and sharing is always shown by a permanent notification.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
        Text("Set up this device as:", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Parent / Guardian", style = MaterialTheme.typography.titleMedium)
                Text("See your family's shared location and screen-time, set geofences.",
                    style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        vm.chooseRole(Role.PARENT, name.trim())
                        nav.navigate(Routes.PAIR)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Continue as Parent") }
            }
        }
        Spacer(Modifier.height(12.dp))

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Child / Family member", style = MaterialTheme.typography.titleMedium)
                Text("Choose what you share. You'll always see a notification while it's on, " +
                    "and you can pause anytime.", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        vm.chooseRole(Role.CHILD, name.trim())
                        nav.navigate(Routes.PAIR)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Continue as Family member") }
            }
        }
    }
}
