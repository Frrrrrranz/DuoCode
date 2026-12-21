package com.bytestreak.app.widget

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.bytestreak.app.worker.RefreshScheduler

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        RefreshScheduler.refreshNow(context)
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "正在刷新力扣记录…", Toast.LENGTH_SHORT).show()
        }
    }
}
