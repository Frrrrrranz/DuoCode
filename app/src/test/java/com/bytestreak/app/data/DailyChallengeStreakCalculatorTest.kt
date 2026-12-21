package com.bytestreak.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyChallengeStreakCalculatorTest {
    private val today = 1_800_000_000_000L
    private val day = 86_400_000L

    @Test
    fun keepsYesterdayStreakWhileTodayIsStillOpen() {
        assertEquals(1, calculate(setOf(today - day), listOf(today - day, today)))
    }

    @Test
    fun includesTodayAfterDailyChallengeIsAccepted() {
        assertEquals(
            3,
            calculate(
                setOf(today - 2 * day, today - day, today),
                listOf(today - 2 * day, today - day, today),
            ),
        )
    }

    @Test
    fun stopsAtFirstMissedDailyChallenge() {
        assertEquals(
            1,
            calculate(
                setOf(today - 3 * day, today - day),
                listOf(today - 3 * day, today - 2 * day, today - day, today),
            ),
        )
    }

    @Test
    fun ignoresMatchingSlugAcceptedOutsideItsUtcDay() {
        val challenge = DailyChallengeRecord("daily-0", today - day)
        val submission = AcceptedSubmission("late", challenge.titleSlug, today / 1000L)

        assertEquals(
            0,
            DailyChallengeStreakCalculator.calculate(
                challenges = listOf(challenge),
                submissions = listOf(submission),
                currentResetAtMillis = today,
            ),
        )
    }

    @Test
    fun detectsStreakBrokenYesterday() {
        val challenges = listOf(today - 2 * day, today - day, today)
        val records = records(challenges)
        val submissions = acceptedSubmissions(records, setOf(today - 2 * day))

        assertEquals(
            true,
            DailyChallengeStreakCalculator.wasBrokenYesterday(records, submissions, today),
        )
    }

    @Test
    fun doesNotKeepBrokenStateAfterMoreThanOneMissedDay() {
        val challenges = listOf(today - 3 * day, today - 2 * day, today - day, today)
        val records = records(challenges)
        val submissions = acceptedSubmissions(records, setOf(today - 3 * day))

        assertEquals(
            false,
            DailyChallengeStreakCalculator.wasBrokenYesterday(records, submissions, today),
        )
    }

    @Test
    fun completedYesterdayMeansStreakIsStillActive() {
        val challenges = listOf(today - 2 * day, today - day, today)
        val records = records(challenges)
        val submissions = acceptedSubmissions(records, setOf(today - 2 * day, today - day))

        assertEquals(
            false,
            DailyChallengeStreakCalculator.wasBrokenYesterday(records, submissions, today),
        )
    }

    private fun calculate(completed: Set<Long>, challenges: List<Long>): Int {
        val records = records(challenges)
        val submissions = acceptedSubmissions(records, completed)
        return DailyChallengeStreakCalculator.calculate(records, submissions, today)
    }

    private fun records(challenges: List<Long>) = challenges.mapIndexed { index, reset ->
        DailyChallengeRecord("daily-$index", reset)
    }

    private fun acceptedSubmissions(
        records: List<DailyChallengeRecord>,
        completed: Set<Long>,
    ) = records
        .filter { it.resetAtMillis in completed }
        .mapIndexed { index, challenge ->
            AcceptedSubmission(
                id = "accepted-$index",
                titleSlug = challenge.titleSlug,
                timestampSeconds = challenge.resetAtMillis / 1000L + 60,
            )
        }
}
