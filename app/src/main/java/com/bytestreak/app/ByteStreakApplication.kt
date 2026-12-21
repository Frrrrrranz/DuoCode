package com.bytestreak.app

import android.app.Application
import com.bytestreak.app.data.LeetCodeUsernameStore
import com.bytestreak.app.worker.RefreshScheduler

class ByteStreakApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (LeetCodeUsernameStore(this).read().isNotBlank()) {
            RefreshScheduler.schedulePeriodic(this)
        }
    }
}
