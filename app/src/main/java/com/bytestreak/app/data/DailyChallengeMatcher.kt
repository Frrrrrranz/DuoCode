package com.bytestreak.app.data

data class AcceptedSubmission(
    val id: String,
    val titleSlug: String,
    val timestampSeconds: Long,
)

object DailyChallengeMatcher {
    fun findAcceptedSubmission(
        submissions: List<AcceptedSubmission>,
        dailySlug: String,
        resetAtMillis: Long,
    ): AcceptedSubmission? {
        val endAtMillis = resetAtMillis + 24 * 60 * 60 * 1000L
        return submissions.firstOrNull { submission ->
            val submittedAtMillis = submission.timestampSeconds * 1000L
            submission.titleSlug == dailySlug &&
                submittedAtMillis >= resetAtMillis &&
                submittedAtMillis < endAtMillis
        }
    }
}
