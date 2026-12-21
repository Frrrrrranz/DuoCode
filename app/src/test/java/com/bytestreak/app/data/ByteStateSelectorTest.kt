package com.bytestreak.app.data

import com.bytestreak.app.model.ByteState
import com.bytestreak.app.model.DailyChallengeStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class ByteStateSelectorTest {
    private val reset = 1_000_000L

    @Test
    fun normalCelebrationsVaryByDayButStayFixedAfterRefresh() {
        val states = (0L..59L).map { day ->
            val start = reset + day * ChinaPractice.DAY
            val morning = ByteStateSelector.select(true, 1, false, start, start, "user")
            assertEquals(morning, ByteStateSelector.select(true, 2, false, start, start + hours(23), "user"))
            morning
        }
        assertEquals(setOf(ByteState.SUCCESS, ByteState.PROUD), states.toSet())
    }

    @Test
    fun eachMoodHasStableDailyCopy() {
        for (state in ByteState.entries) {
            val lines = (0L..59L).map { day ->
                val start = reset + day * ChinaPractice.DAY
                val done = state in setOf(ByteState.SUCCESS, ByteState.PROUD, ByteState.MILESTONE)
                val status = DailyChallengeStatus.initial("user").copy(
                    mascotState = state, resetAtMillis = start, completed = done, solvedToday = 2,
                )
                val line = status.practiceHeadline()
                assertEquals(line, status.copy(checkedAtMillis = start + hours(2)).practiceHeadline())
                if (done) assertEquals("今日 2 题", line)
                line
            }
            val fixed = state in setOf(ByteState.CHECKING, ByteState.OFFLINE, ByteState.SUCCESS,
                ByteState.PROUD, ByteState.MILESTONE)
            assertEquals(if (fixed) 1 else 3, lines.toSet().size)
        }
    }

    @Test
    fun weeklyAndMonthlyAchievementsShowMilestone() {
        assertEquals(ByteState.MILESTONE, completedState(streak = 7))
        assertEquals(ByteState.MILESTONE, completedState(streak = 30))
    }

    @Test
    fun completionTakesPriorityOverBrokenStreakSignal() {
        assertEquals(
            completedState(1),
            ByteStateSelector.select(
                completed = true,
                streak = 1,
                wasBrokenYesterday = true,
                resetAtMillis = reset,
                nowMillis = reset + hours(23),
            ),
        )
    }

    @Test
    fun yesterdayMissedShowsAtStartOfNewDay() {
        assertEquals(
            ByteState.BROKEN_STREAK,
            ByteStateSelector.select(
                completed = false,
                streak = 0,
                wasBrokenYesterday = true,
                resetAtMillis = reset,
                nowMillis = reset + hours(7),
            ),
        )
        assertEquals(ByteState.PANIC, ByteStateSelector.select(false, 0, true, reset, reset + hours(23)))
    }

    @Test
    fun incompleteChallengeEscalatesAcrossTheBeijingDay() {
        assertEquals(ByteState.FRESH, stateAtHour(0))
        assertEquals(ByteState.FRESH, stateAtHour(8))
        assertEquals(ByteState.WAITING, stateAtHour(10))
        assertEquals(ByteState.REMINDING, stateAtHour(13))
        assertEquals(ByteState.CONCERNED, stateAtHour(16))
        assertEquals(ByteState.URGENT, stateAtHour(19))
        assertEquals(ByteState.PANIC, stateAtHour(22))
    }

    @Test
    fun clockSkewBeforeResetDoesNotEscalate() {
        assertEquals(ByteState.FRESH, stateAtHour(-2))
    }

    private fun completedState(streak: Int) = ByteStateSelector.select(
        completed = true,
        streak = streak,
        wasBrokenYesterday = false,
        resetAtMillis = reset,
        nowMillis = reset + hours(23),
    )

    private fun stateAtHour(hour: Long) = ByteStateSelector.select(
        completed = false,
        streak = 0,
        wasBrokenYesterday = false,
        resetAtMillis = reset,
        nowMillis = reset + hours(hour),
    )

    private fun hours(value: Long) = TimeUnit.HOURS.toMillis(value)
}
