package com.bytestreak.app.data

import android.content.Context
import android.content.SharedPreferences
import com.bytestreak.app.model.ByteState
import com.bytestreak.app.model.DailyChallengeStatus

class ByteStatusStore(context: Context) {
    private val applicationContext = context.applicationContext
    val preferences: SharedPreferences = applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun read(): DailyChallengeStatus {
        val initial = DailyChallengeStatus.initial(LeetCodeUsernameStore(applicationContext).read())
        val state = runCatching {
            ByteState.valueOf(preferences.getString(KEY_STATE, null).orEmpty())
        }.getOrDefault(initial.mascotState)
        val acceptedAt = preferences.getLong(KEY_ACCEPTED_AT, -1L).takeIf { it >= 0L }

        return DailyChallengeStatus(
            username = preferences.getString(KEY_USERNAME, initial.username) ?: initial.username,
            mascotState = state,
            completed = preferences.getBoolean(KEY_COMPLETED, initial.completed),
            recentDays = preferences.getString(KEY_RECENT, "").orEmpty(),
            solvedToday = preferences.getInt(KEY_SOLVED, 0),
            streak = preferences.getInt(KEY_STREAK, initial.streak),
            challengeDate = preferences.getString(KEY_CHALLENGE_DATE, initial.challengeDate) ?: "",
            questionId = preferences.getString(KEY_QUESTION_ID, initial.questionId) ?: "",
            title = preferences.getString(KEY_TITLE, initial.title) ?: initial.title,
            titleSlug = preferences.getString(KEY_TITLE_SLUG, initial.titleSlug) ?: "",
            difficulty = preferences.getString(KEY_DIFFICULTY, initial.difficulty) ?: "",
            challengeUrl = preferences.getString(KEY_CHALLENGE_URL, initial.challengeUrl)
                ?: initial.challengeUrl,
            resetAtMillis = preferences.getLong(KEY_RESET_AT, initial.resetAtMillis),
            acceptedAtMillis = acceptedAt,
            checkedAtMillis = preferences.getLong(KEY_CHECKED_AT, initial.checkedAtMillis),
            errorMessage = preferences.getString(KEY_ERROR, null),
            isMock = preferences.getBoolean(KEY_IS_MOCK, false),
        )
    }

    fun save(status: DailyChallengeStatus) {
        preferences.edit()
            .putString(KEY_USERNAME, status.username)
            .putString(KEY_STATE, status.mascotState.name)
            .putBoolean(KEY_COMPLETED, status.completed)
            .putString(KEY_RECENT, status.recentDays)
            .putInt(KEY_SOLVED, status.solvedToday)
            .putInt(KEY_STREAK, status.streak)
            .putString(KEY_CHALLENGE_DATE, status.challengeDate)
            .putString(KEY_QUESTION_ID, status.questionId)
            .putString(KEY_TITLE, status.title)
            .putString(KEY_TITLE_SLUG, status.titleSlug)
            .putString(KEY_DIFFICULTY, status.difficulty)
            .putString(KEY_CHALLENGE_URL, status.challengeUrl)
            .putLong(KEY_RESET_AT, status.resetAtMillis)
            .putLong(KEY_ACCEPTED_AT, status.acceptedAtMillis ?: -1L)
            .putLong(KEY_CHECKED_AT, status.checkedAtMillis)
            .putString(KEY_ERROR, status.errorMessage)
            .putBoolean(KEY_IS_MOCK, status.isMock)
            .apply()
    }

    fun resetForUsername(username: String) {
        preferences.edit().clear().apply()
        save(DailyChallengeStatus.initial(username))
    }

    fun markChecking() {
        save(
            read().copy(
                mascotState = ByteState.CHECKING,
                errorMessage = null,
                isMock = false,
            ),
        )
    }

    fun markOffline(message: String) {
        save(
            read().copy(
                mascotState = ByteState.OFFLINE,
                checkedAtMillis = System.currentTimeMillis(),
                errorMessage = message,
                isMock = false,
            ),
        )
    }

    companion object {
        private const val PREFERENCES_NAME = "byte_status"
        private const val KEY_USERNAME = "username"
        private const val KEY_STATE = "state"
        private const val KEY_COMPLETED = "completed"
        private const val KEY_RECENT = "recent_days"
        private const val KEY_SOLVED = "solved_today"
        private const val KEY_STREAK = "streak"
        private const val KEY_CHALLENGE_DATE = "challenge_date"
        private const val KEY_QUESTION_ID = "question_id"
        private const val KEY_TITLE = "title"
        private const val KEY_TITLE_SLUG = "title_slug"
        private const val KEY_DIFFICULTY = "difficulty"
        private const val KEY_CHALLENGE_URL = "challenge_url"
        private const val KEY_RESET_AT = "reset_at"
        private const val KEY_ACCEPTED_AT = "accepted_at"
        private const val KEY_CHECKED_AT = "checked_at"
        private const val KEY_ERROR = "error"
        private const val KEY_IS_MOCK = "is_mock"
    }
}
