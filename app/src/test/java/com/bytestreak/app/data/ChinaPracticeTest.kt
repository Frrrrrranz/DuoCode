package com.bytestreak.app.data

import org.junit.Assert.*
import org.junit.Test

class ChinaPracticeTest {
    private val today = ChinaPractice.midnight("2026-01-01")
    private val day = 86_400_000L

    @Test fun shanghaiMidnightAndAnyAcceptedProblem() {
        assertEquals(1767196800000L, today)
        val history = ChinaPractice.summarize(today, listOf(today - 1, today, today + 1000, today + day))
        assertEquals(today + 1000, history.latestToday)
        assertEquals(2, history.streak)
    }

    @Test fun countDistinctAcceptedProblemsWithinBeijingDay() {
        val attempts = listOf(today - 1 to "old", today to "a", today + 1 to "a",
            today + 1000 to "b", today + day to "tomorrow")
        assertEquals(setOf("a", "b"), ChinaPractice.solvedToday(today, attempts))
        assertEquals(emptySet<String>(), ChinaPractice.solvedToday(today + 2 * day, attempts))
    }

    @Test fun recentDaysAreOldestFirstWithTodayOnRight() {
        val summary = ChinaPractice.summarize(today, listOf(today - 5 * day, today - 4 * day, today - 1, today))
        assertEquals("10011", summary.recentDays)
        assertEquals("00000", ChinaPractice.summarize(today, emptyList()).recentDays)
    }

    @Test fun onlyReportMissedDayWithHistory() {
        assertFalse(ChinaPractice.summarize(today, emptyList()).missedYesterday)
        assertTrue(ChinaPractice.summarize(today, emptyList(), today - day).missedYesterday)
        assertFalse(ChinaPractice.summarize(today, listOf(today - 1), today - day).missedYesterday)
        assertTrue(ChinaPractice.summarize(today, listOf(today - 2 * day)).missedYesterday)
    }

    @Test fun pendingRetainsYesterdayButNotOlderStreak() {
        val pending = ChinaPractice.summarize(today, listOf(today - day, today - 2 * day))
        assertNull(pending.latestToday)
        assertEquals(2, pending.streak)
        assertEquals(0, ChinaPractice.summarize(today, listOf(today - 2 * day)).streak)
        assertEquals(0, ChinaPractice.summarize(today, emptyList()).streak)
    }
}
