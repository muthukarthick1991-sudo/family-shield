package com.familyshield.app.sync

import android.content.Context
import androidx.work.*
import com.familyshield.app.FamilyShieldApp
import com.familyshield.app.child.UsageCollector
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/** Periodically refreshes the shared app-usage summary (child mode). */
class UsageSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as FamilyShieldApp
        val consent = app.prefs.consent.first()
        val paused = app.prefs.sharingPaused.first()
        if (paused || !consent.appUsage) return Result.success()
        if (!UsageCollector.hasUsageAccess(applicationContext)) return Result.success()

        val group = app.prefs.groupCode.first()
        val member = app.prefs.memberId.first()
        val usage = UsageCollector.todayUsage(applicationContext)
        Sync.repo.pushUsage(group, member, usage)
        return Result.success()
    }

    companion object {
        private const val NAME = "usage_sync"
        fun schedule(context: Context) {
            val req = PeriodicWorkRequestBuilder<UsageSyncWorker>(2, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                ).build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.UPDATE, req)
        }
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(NAME)
        }
    }
}
