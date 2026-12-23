package com.familyshield.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.data.Role
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * After reboot, re-start the VISIBLE sharing service only if the user is a
 * child device that already consented and hasn't paused. The ongoing
 * notification reappears, so nothing restarts behind the user's back.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = (context.applicationContext as FamilyShieldApp).prefs
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val role = prefs.role.first()
                val consent = prefs.consent.first()
                val paused = prefs.sharingPaused.first()
                if (role == Role.CHILD && consent.anyEnabled && !paused) {
                    SharingService.start(context)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
