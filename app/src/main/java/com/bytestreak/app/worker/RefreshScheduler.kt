package com.bytestreak.app.worker

import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OutOfQuotaPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.data.LeetCodeUsernameStore
import java.util.concurrent.TimeUnit

object RefreshScheduler {
    private const val PERIODIC_WORK_NAME = "byte-daily-periodic-refresh"
    private const val MANUAL_WORK_NAME = "byte-daily-manual-refresh"

    fun schedulePeriodic(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<RefreshDailyChallengeWorker>(
            30,
            TimeUnit.MINUTES,
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun refreshNow(context: Context) {
        if (LeetCodeUsernameStore(context).read().isBlank()) return
        val store = ByteStatusStore(context)
        if (store.read().checkedAtMillis == 0L) store.markChecking()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<RefreshDailyChallengeWorker>()
            .apply {
                // 旧系统上加急任务依赖前台服务，保留兼容的普通一次性任务。
                if (Build.VERSION.SDK_INT >= 31) {
                    setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                }
            }
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            MANUAL_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request,
        )
    }
}
