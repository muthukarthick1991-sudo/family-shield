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

        val added = intent.action == Intent.ACTION_PACKAGE_ADDED
        if (!added && intent.action != Intent.ACTION_PACKAGE_REMOVED) return

        val label = runCatching {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        }.getOrDefault(pkg)

        val risky = if (added) RiskyAppCatalog.lookup(pkg) else null
        val type = when {
            risky != null -> "RISKY_APP"
            added -> "APP_INSTALLED"
            else -> "APP_REMOVED"
        }
        val detail = if (risky != null) "$label — ${risky.category}" else label

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val role = app.prefs.role.first()
                if (role != Role.CHILD) return@launch
                val e = SafetyEvent(type = type, detail = detail)
                app.events.add(e)
                com.familyshield.app.sync.Sync.repo.pushEvent(
                    app.prefs.groupCode.first(), app.prefs.memberId.first(), e
                )
            } finally {
                pending.finish()
            }
        }
    }
}
