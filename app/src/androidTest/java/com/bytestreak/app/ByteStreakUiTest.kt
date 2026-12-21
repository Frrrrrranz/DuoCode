package com.bytestreak.app

import android.content.ComponentName
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkManager
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.data.LeetCodeUsernameStore
import com.bytestreak.app.model.ByteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

@RunWith(AndroidJUnit4::class)
class ByteStreakUiTest {
    @get:Rule(order = 0)
    val notificationPermissionRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                val instrumentation = InstrumentationRegistry.getInstrumentation()
                instrumentation.uiAutomation.grantRuntimePermission(
                    instrumentation.targetContext.packageName,
                    android.Manifest.permission.POST_NOTIFICATIONS,
                )
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dashboardShowsPlanPickerWithoutManualMoodControls() {
        ensureConfigured()
        stopBackgroundRefreshes()
        composeRule.onNodeWithText("DuoCode").assertIsDisplayed()
        composeRule.onNodeWithText("桌面组件预览").assertDoesNotExist()
        composeRule.onNodeWithText("练习题单", substring = true).performClick()
        composeRule.onNodeWithText("面试经典 150", substring = true).assertIsDisplayed()
    }

    @Test
    fun debugPreviewPathPersistsEveryMascotState() {
        ensureConfigured()
        stopBackgroundRefreshes()
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        ByteState.entries.forEach { state ->
            context.sendBroadcast(
                Intent("com.bytestreak.app.PREVIEW_STATE")
                    .setComponent(
                        ComponentName(
                            context,
                            "com.bytestreak.app.debug.PreviewStateReceiver",
                        ),
                    )
                    .putExtra("state", state.name),
            )

            composeRule.waitUntil(timeoutMillis = 5_000) {
                ByteStatusStore(context).read().let { saved ->
                    saved.mascotState == state && saved.isMock
                }
            }
        }
    }

    private fun ensureConfigured() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        if (LeetCodeUsernameStore(context).read().isNotBlank()) return

        composeRule.onNodeWithText("国服用户 ID").performTextInput("endlesscheng")
        composeRule.onNodeWithText("继续").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            LeetCodeUsernameStore(context).read() == "endlesscheng"
        }
    }

    private fun stopBackgroundRefreshes() {
        composeRule.waitForIdle()
        Thread.sleep(2_000)
        val workManager = WorkManager.getInstance(
            InstrumentationRegistry.getInstrumentation().targetContext,
        )
        workManager.cancelUniqueWork("byte-daily-periodic-refresh").result.get()
        workManager.cancelUniqueWork("byte-daily-manual-refresh").result.get()
        Thread.sleep(1_000)
    }

}
