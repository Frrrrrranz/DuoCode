package com.bytestreak.app.reminder

import java.util.Calendar
import java.util.TimeZone

object ReminderSchedule {
    val hours = listOf(9, 14, 20)

    fun nextDelayMillis(
        nowMillis: Long,
        hour: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val now = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val target = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - nowMillis
    }
}
