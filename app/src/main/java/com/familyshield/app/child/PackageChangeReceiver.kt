package com.familyshield.app.child

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.data.Role
import com.familyshield.app.data.SafetyEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Notifies the family group when an app is installed or removed on a child
 * device. Transparent: the child sees these alerts too.
 */
class PackageChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as FamilyShieldApp
        val pkg = intent.data?.schemeSpecificPart ?: return
        if (pkg == context.packageName) return
        val replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
        if (replacing) return

        val type = when (intent.action) {
            Intent.ACTION_PACKAGE_ADDED -> "APP_INSTALLED"
            Intent.ACTION_PACKAGE_REMOVED -> "APP_REMOVED"
            else -> return
        }

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val role = app.prefs.role.first()
                if (role != Role.CHILD) return@launch
                app.events.add(SafetyEvent(type = type, detail = pkg))
            } finally {
                pending.finish()
            }
        }
    }
}
