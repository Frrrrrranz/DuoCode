package com.bytestreak.app.model

data class DailyChallengeStatus(
    val username: String,
    val mascotState: ByteState,
    val completed: Boolean,
    val streak: Int,
    val challengeDate: String,
    val questionId: String,
    val title: String,
    val titleSlug: String,
    val difficulty: String,
    val challengeUrl: String,
    val resetAtMillis: Long,
    val acceptedAtMillis: Long?,
    val checkedAtMillis: Long,
    val errorMessage: String?,
    val isMock: Boolean = false,
    val solvedToday: Int = 0,
    val recentDays: String = "",
) {
    companion object {
        fun initial(username: String) = DailyChallengeStatus(
            username = username,
            mascotState = ByteState.FRESH,
            completed = false,
            streak = 0,
            challengeDate = "",
            questionId = "",
            title = "今日力扣等你来挑战",
            titleSlug = "",
            difficulty = "",
            challengeUrl = "https://leetcode.cn/problemset/",
            resetAtMillis = 0L,
            acceptedAtMillis = null,
            checkedAtMillis = 0L,
            errorMessage = null,
        )
    }
}
