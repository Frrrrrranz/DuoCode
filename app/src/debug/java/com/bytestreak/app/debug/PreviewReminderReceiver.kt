package com.bytestreak.app.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.reminder.ReminderNotifier

/** Debug-only hook for verifying notification appearance and tap behavior. */
class PreviewReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = ByteStatusStore(context).read()
        if (!status.completed) ReminderNotifier.show(context, status, reminderHour = 20)
    }
}
