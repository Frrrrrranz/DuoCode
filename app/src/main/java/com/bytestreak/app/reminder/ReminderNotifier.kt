package com.bytestreak.app.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.bytestreak.app.R
import com.bytestreak.app.model.DailyChallengeStatus
import com.bytestreak.app.model.PracticePlan

object ReminderNotifier {
    private const val CHANNEL_ID = "byte_daily_reminders"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "每日刷题提醒",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "今天尚未通过题目时提醒"
            },
        )
    }

    fun show(context: Context, status: DailyChallengeStatus, reminderHour: Int) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createChannel(context)
        val target = PracticePlan.read(context).applyTo(status)
        val openChallenge = PendingIntent.getActivity(
            context,
            reminderHour,
            Intent(Intent.ACTION_VIEW, Uri.parse(target.challengeUrl)),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_streak_flame)
            .setContentTitle("DuoCode · 今天还没刷题哦")
            .setContentText("${target.title}，通过任意一题即可打卡。")
            .setContentIntent(openChallenge)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        context.getSystemService(NotificationManager::class.java)
            .notify(10_000 + reminderHour, notification)
    }
}
