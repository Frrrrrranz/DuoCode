package com.bytestreak.app.reminder

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    fun schedule(context: Context, nowMillis: Long = System.currentTimeMillis()) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        ReminderSchedule.hours.forEach { hour ->
            val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(
                    ReminderSchedule.nextDelayMillis(nowMillis, hour),
                    TimeUnit.MILLISECONDS,
                )
                .setConstraints(constraints)
                .setInputData(Data.Builder().putInt(DailyReminderWorker.KEY_HOUR, hour).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "byte-daily-reminder-$hour",
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }
    }
}
