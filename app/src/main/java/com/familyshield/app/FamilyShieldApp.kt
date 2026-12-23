package com.familyshield.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.familyshield.app.data.AppPrefs

class FamilyShieldApp : Application() {

    lateinit var prefs: AppPrefs
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = AppPrefs(this)
        createChannel()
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
