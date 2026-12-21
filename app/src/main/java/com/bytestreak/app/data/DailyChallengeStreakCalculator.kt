package com.bytestreak.app.data

data class DailyChallengeRecord(
    val titleSlug: String,
    val resetAtMillis: Long,
)

object DailyChallengeStreakCalculator {
    private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

    /** Counts consecutive completed Daily Challenges without expiring today's open challenge. */
    fun calculate(
        challenges: List<DailyChallengeRecord>,
        submissions: List<AcceptedSubmission>,
        currentResetAtMillis: Long,
    ): Int {
        val completedDays = completedDays(challenges, submissions)

        var cursor = if (currentResetAtMillis in completedDays) {
            currentResetAtMillis
        } else {
            currentResetAtMillis - DAY_MILLIS
        }
        var streak = 0
        while (cursor in completedDays) {
            streak += 1
            cursor -= DAY_MILLIS
        }
        return streak
    }

    /** True only on the UTC day immediately after a previously active streak was missed. */
    fun wasBrokenYesterday(
        challenges: List<DailyChallengeRecord>,
        submissions: List<AcceptedSubmission>,
        currentResetAtMillis: Long,
    ): Boolean {
        val knownDays = challenges.mapTo(mutableSetOf()) { it.resetAtMillis }
        val completedDays = completedDays(challenges, submissions)
        val yesterday = currentResetAtMillis - DAY_MILLIS
        val dayBeforeYesterday = yesterday - DAY_MILLIS
        return yesterday in knownDays &&
            yesterday !in completedDays &&
            dayBeforeYesterday in completedDays
    }

    private fun completedDays(
        challenges: List<DailyChallengeRecord>,
        submissions: List<AcceptedSubmission>,
    ): Set<Long> = challenges
        .filter { challenge ->
            DailyChallengeMatcher.findAcceptedSubmission(
                submissions = submissions,
                dailySlug = challenge.titleSlug,
                resetAtMillis = challenge.resetAtMillis,
            ) != null
        }
        .mapTo(mutableSetOf()) { it.resetAtMillis }
}
