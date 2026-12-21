package com.bytestreak.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DailyChallengeMatcherTest {
    private val resetAtMillis = 1_800_000_000_000L
    private val resetAtSeconds = resetAtMillis / 1000L

    @Test
    fun findsExactDailySlugAcceptedInsideChallengeDay() {
        val expected = AcceptedSubmission("accepted", "daily-problem", resetAtSeconds + 60)
        val result = DailyChallengeMatcher.findAcceptedSubmission(
            submissions = listOf(
                AcceptedSubmission("other", "different-problem", resetAtSeconds + 30),
                expected,
            ),
            dailySlug = "daily-problem",
            resetAtMillis = resetAtMillis,
        )

        assertEquals(expected, result)
    }

    @Test
    fun rejectsMatchingSlugFromPreviousUtcDay() {
        val result = DailyChallengeMatcher.findAcceptedSubmission(
            submissions = listOf(
                AcceptedSubmission("old", "daily-problem", resetAtSeconds - 1),
            ),
            dailySlug = "daily-problem",
            resetAtMillis = resetAtMillis,
        )

        assertNull(result)
    }

    @Test
    fun rejectsSubmissionAtNextResetBoundary() {
        val result = DailyChallengeMatcher.findAcceptedSubmission(
            submissions = listOf(
                AcceptedSubmission("next", "daily-problem", resetAtSeconds + 86_400),
            ),
            dailySlug = "daily-problem",
            resetAtMillis = resetAtMillis,
        )

        assertNull(result)
    }
}
