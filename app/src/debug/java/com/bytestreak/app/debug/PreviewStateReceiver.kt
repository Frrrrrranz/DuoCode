package com.bytestreak.app.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.model.ByteState
import com.bytestreak.app.widget.ByteWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Debug-only hook used to verify every widget state on an emulator. */
class PreviewStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val state = intent.getStringExtra(EXTRA_STATE)
            ?.let { value -> runCatching { ByteState.valueOf(value) }.getOrNull() }
            ?: return
        val store = ByteStatusStore(context)
        store.save(
            store.read().copy(
                mascotState = state,
                isMock = true,
                errorMessage = null,
            ),
        )

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                ByteWidget().updateAll(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val EXTRA_STATE = "state"
    }
}
