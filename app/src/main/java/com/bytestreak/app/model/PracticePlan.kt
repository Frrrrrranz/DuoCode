package com.bytestreak.app.model

import android.content.Context

class PracticePlan private constructor(val name: String, val url: String) {
    // 题单仅决定提醒的跳转目标，不覆盖同步得到的每日一题和真实通过记录。
    fun applyTo(status: DailyChallengeStatus): DailyChallengeStatus =
        if (url.isEmpty()) status else status.copy(
            title = name, challengeUrl = url, difficulty = "", questionId = "", titleSlug = "",
        )

    fun save(context: Context) {
        context.getSharedPreferences("duocode_plan", Context.MODE_PRIVATE)
            .edit().putString("url", url).putString("name", name).apply()
    }

    companion object {
        val hot = PracticePlan("Hot 100", "https://leetcode.cn/studyplan/top-100-liked/")
        val daily = PracticePlan("每日一题", "")
        val options = listOf(hot, PracticePlan("面试经典 150", "https://leetcode.cn/studyplan/top-interview-150/"), daily)
        private val link = Regex("https://leetcode[.]cn/(studyplan|problem-list|list)/[a-zA-Z0-9_-]{1,120}/?")

        fun custom(name: String, input: String): PracticePlan? {
            val url = input.trim().substringBefore('?').substringBefore('#')
            if (!link.matches(url)) return null
            return PracticePlan(name.trim().take(20).ifBlank { "自选题单" }, url)
        }

        fun restore(name: String?, url: String?): PracticePlan =
            options.find { it.url == url } ?: custom(name.orEmpty(), url.orEmpty()) ?: hot

        fun read(context: Context): PracticePlan {
            val prefs = context.getSharedPreferences("duocode_plan", Context.MODE_PRIVATE)
            return restore(prefs.getString("name", null), prefs.getString("url", null))
        }
    }
}
