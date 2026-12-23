package com.familyshield.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.familyshield.app.data.AppPrefs
import com.familyshield.app.data.EventsStore
import com.familyshield.app.data.FamilyRulesStore
import com.familyshield.app.sync.FirestoreSyncRepository
import com.familyshield.app.sync.Sync
import com.google.firebase.FirebaseApp

class FamilyShieldApp : Application() {

    lateinit var prefs: AppPrefs
        private set
    lateinit var rules: FamilyRulesStore
        private set
    lateinit var events: EventsStore
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = AppPrefs(this)
        rules = FamilyRulesStore(this)
        events = EventsStore(this)
        createChannel()
        enableCloudSyncIfConfigured()
    }

    /** If a valid google-services.json shipped with the build, Firebase will have
     *  auto-initialised; switch to live cloud sync. Otherwise stay local. */
    private fun enableCloudSyncIfConfigured() {
        runCatching {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                Sync.repo = FirestoreSyncRepository()
            }
        }
    }

    private fun createChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.channel_desc)
            setShowBadge(true)
        }
        nm.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "sharing_status"
        lateinit var instance: FamilyShieldApp
            private set
    }
}
