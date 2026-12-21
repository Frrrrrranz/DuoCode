package com.bytestreak.app.data

import android.content.Context

class LeetCodeUsernameStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun read(): String = preferences.getString(KEY_USERNAME, "")?.trim().orEmpty()

    fun save(username: String) {
        val normalized = username.trim()
        require(isValid(normalized)) { "Invalid LeetCode username" }
        preferences.edit().putString(KEY_USERNAME, normalized).apply()
    }

    companion object {
        private const val PREFERENCES_NAME = "byte_settings"
        private const val KEY_USERNAME = "leetcode_username"
        private val USERNAME_PATTERN = Regex("^[A-Za-z0-9_-]{1,30}$")

        fun isValid(username: String): Boolean = USERNAME_PATTERN.matches(username.trim())
    }
}
