package com.bytestreak.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.data.LeetCodeUsernameStore
import com.bytestreak.app.data.LeetCodeClient
import com.bytestreak.app.widget.refreshWidgets
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RefreshDailyChallengeWorker(
    appContext: Context,
    workerParameters: WorkerParameters,
) : CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val store = ByteStatusStore(applicationContext)
        val username = LeetCodeUsernameStore(applicationContext).read()
        if (username.isBlank()) return@withContext Result.success()
        try {
            val status = LeetCodeClient(applicationContext).fetchDailyStatus(username)
            if (LeetCodeUsernameStore(applicationContext).read() != username) return@withContext Result.success()
            store.save(status)
            refreshWidgets(applicationContext)
            Result.success()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (LeetCodeUsernameStore(applicationContext).read() != username) return@withContext Result.success()
            store.markOffline("同步失败，请检查网络或国服用户 ID 后刷新")
            refreshWidgets(applicationContext)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
