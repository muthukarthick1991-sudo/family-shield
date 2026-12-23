package com.familyshield.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModelProvider
import com.familyshield.app.data.Role
import com.familyshield.app.ui.AppNav
import com.familyshield.app.ui.MainViewModel
import com.familyshield.app.ui.MainViewModelFactory

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels {
        MainViewModelFactory((application as FamilyShieldApp).prefs)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface { AppNav(vm) }
            }
        }
    }
}
