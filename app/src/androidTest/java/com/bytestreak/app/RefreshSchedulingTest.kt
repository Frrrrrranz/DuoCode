package com.bytestreak.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkManager
import com.bytestreak.app.data.LeetCodeUsernameStore
import com.bytestreak.app.widget.ByteWidgetReceiver
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class RefreshSchedulingTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val workManager by lazy { WorkManager.getInstance(context) }

    @Before
    fun setUp() {
        LeetCodeUsernameStore(context).save("Arnaxx54")
        cancelRefreshWork()
    }

    @After
    fun tearDown() {
        cancelRefreshWork()
    }

    @Test
    fun enablingWidgetSchedulesPeriodicAndImmediateRefreshes() {
        ByteWidgetReceiver().onEnabled(context)

        val periodic = workManager
            .getWorkInfosForUniqueWork(PERIODIC_WORK_NAME)
            .get(5, TimeUnit.SECONDS)
        val immediate = workManager
            .getWorkInfosForUniqueWork(MANUAL_WORK_NAME)
            .get(5, TimeUnit.SECONDS)

        assertTrue(periodic.isNotEmpty())
        assertTrue(immediate.isNotEmpty())
    }

    private fun cancelRefreshWork() {
        workManager.cancelUniqueWork(PERIODIC_WORK_NAME).result.get(5, TimeUnit.SECONDS)
        workManager.cancelUniqueWork(MANUAL_WORK_NAME).result.get(5, TimeUnit.SECONDS)
    }

    private companion object {
        const val PERIODIC_WORK_NAME = "byte-daily-periodic-refresh"
        const val MANUAL_WORK_NAME = "byte-daily-manual-refresh"
    }
}
