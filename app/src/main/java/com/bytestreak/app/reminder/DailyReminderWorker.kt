package com.bytestreak.app.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.data.LeetCodeClient
import com.bytestreak.app.data.LeetCodeUsernameStore
import com.bytestreak.app.widget.refreshWidgets
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DailyReminderWorker(
    appContext: Context,
    workerParameters: WorkerParameters,
) : CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val username = LeetCodeUsernameStore(applicationContext).read()
        if (username.isBlank()) return@withContext Result.success()
        try {
            val status = LeetCodeClient(applicationContext).fetchDailyStatus(username)
            if (LeetCodeUsernameStore(applicationContext).read() != username) return@withContext Result.success()
            ByteStatusStore(applicationContext).save(status)
            refreshWidgets(applicationContext)
            if (!status.completed) {
                ReminderNotifier.show(
                    applicationContext,
                    status,
                    inputData.getInt(KEY_HOUR, 0),
                )
            }
            Result.success()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KEY_HOUR = "reminder_hour"
    }
}
