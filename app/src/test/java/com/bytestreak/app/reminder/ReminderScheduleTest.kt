package com.bytestreak.app.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderScheduleTest {
    private val singapore = TimeZone.getTimeZone("Asia/Singapore")

    @Test
    fun schedulesMorningReminderLaterTheSameDay() {
        assertEquals(minutes(30), delayFrom(hour = 8, minute = 30, reminderHour = 9))
    }

    @Test
    fun schedulesPassedReminderForTomorrow() {
        assertEquals(hours(23), delayFrom(hour = 10, minute = 0, reminderHour = 9))
    }

    @Test
    fun exactReminderBoundarySchedulesTomorrowWithoutDuplicating() {
        assertEquals(hours(24), delayFrom(hour = 14, minute = 0, reminderHour = 14))
    }

    @Test
    fun exposesMorningAfternoonAndEveningSlots() {
        assertEquals(listOf(9, 14, 20), ReminderSchedule.hours)
    }

    private fun delayFrom(hour: Int, minute: Int, reminderHour: Int): Long {
        val now = Calendar.getInstance(singapore).apply {
            set(2026, Calendar.AUGUST, 5, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return ReminderSchedule.nextDelayMillis(now.timeInMillis, reminderHour, singapore)
    }

    private fun minutes(value: Long) = value * 60 * 1000L
    private fun hours(value: Long) = minutes(value * 60)
}
