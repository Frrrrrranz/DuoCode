package com.bytestreak.app.data

import com.bytestreak.app.model.DailyChallengeStatus
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import android.content.Context

class LeetCodeClient(context: Context) {
    private val cache = context.getSharedPreferences("duocode_ac", Context.MODE_PRIVATE)

    fun fetchDailyStatus(username: String): DailyChallengeStatus {
        require(LeetCodeUsernameStore.isValid(username))
        val variables = JSONObject().put("slug", username)
        val data = query("https://leetcode.cn/graphql/", DAILY_QUERY, variables)
        val slug = data.optJSONObject("userProfilePublicProfile")?.optJSONObject("profile")
            ?.optString("userSlug")
        require(!slug.isNullOrBlank() && slug.equals(username, true)) { "请检查力扣个人主页中的用户 ID" }
        val daily = data.getJSONArray("todayRecord").getJSONObject(0)
        val question = daily.getJSONObject("question")
        val date = daily.getString("date")
        val today = ChinaPractice.midnight(date)
        val titleSlug = question.getString("titleSlug")
        require(titleSlug.matches(Regex("[a-zA-Z0-9_-]+")))
        val recent = query("https://leetcode.cn/graphql/noj-go/", RECENT_QUERY, variables)
            .getJSONArray("recentACSubmissions")
        val now = System.currentTimeMillis()
        check(now in today until today + ChinaPractice.DAY) { "日期已变化，请刷新" }

        // 接口仅返回近期通过记录。每个账号每天保留最后一次通过时间，防止多刷题挤掉历史。
        val attempts = List(recent.length()) { index ->
            val ac = recent.getJSONObject(index)
            ac.getLong("submitTime") * 1000L to ac.getJSONObject("question").getString("titleSlug")
        }.filter { it.first in 1..now }
        // 近期记录有条数上限，合并今天之前同步到的题目，跨日后清空。
        val previous = if (cache.getString("date:$slug", null) == date) {
            cache.getStringSet("solved:$slug", emptySet()).orEmpty()
        } else emptySet()
        val solved = previous + ChinaPractice.solvedToday(today, attempts)
        cache.edit().putString("date:$slug", date).putStringSet("solved:$slug", solved).apply()
        val times = cache.getStringSet(slug, emptySet()).orEmpty().mapNotNull { it.toLongOrNull() } +
            attempts.map { it.first }
        val history = times.filter { it in 1..now }.sortedDescending()
            .distinctBy { (today + ChinaPractice.DAY - 1 - it) / ChinaPractice.DAY }
        cache.edit().putStringSet(slug, history.mapTo(mutableSetOf()) { it.toString() }).apply()
        val firstDayKey = "since:$slug"
        val trackingSince = cache.getLong(firstDayKey, today)
        if (!cache.contains(firstDayKey)) cache.edit().putLong(firstDayKey, today).apply()
        val summary = ChinaPractice.summarize(today, history, trackingSince)
        val completed = summary.latestToday != null
        return DailyChallengeStatus(
            username = username,
            mascotState = ByteStateSelector.select(completed, summary.streak, summary.missedYesterday, today, now, username),
            completed = completed,
            streak = summary.streak,
            solvedToday = solved.size,
            recentDays = summary.recentDays,
            challengeDate = date,
            questionId = question.getString("questionFrontendId"),
            title = question.getString("translatedTitle").ifBlank { titleSlug },
            titleSlug = titleSlug,
            difficulty = when (question.getString("difficulty").lowercase()) {
                "easy" -> "简单"
                "medium" -> "中等"
                "hard" -> "困难"
                else -> ""
            },
            challengeUrl = "https://leetcode.cn/problems/$titleSlug/",
            resetAtMillis = today,
            acceptedAtMillis = summary.latestToday,
            checkedAtMillis = now,
            errorMessage = null,
        )
    }

    private fun query(endpoint: String, query: String, variables: JSONObject): JSONObject {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Referer", "https://leetcode.cn/")
            connection.setRequestProperty("User-Agent", "DuoCode-Android/1.0")

            val body = JSONObject().put("query", query).put("variables", variables).toString()
            connection.outputStream.bufferedWriter().use { writer -> writer.write(body) }

            val responseCode = connection.responseCode

            if (responseCode !in 200..299) {
                error("力扣请求失败 HTTP $responseCode")
            }

            val payload = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val errors = payload.optJSONArray("errors")
            if (errors != null && errors.length() > 0) {
                error("无法读取力扣数据，请检查用户 ID 或稍后刷新")
            }
            payload.getJSONObject("data")
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private val DAILY_QUERY = """
            query DuoDaily(${"$"}slug: String!) {
              userProfilePublicProfile(userSlug: ${"$"}slug) { profile { userSlug } }
              todayRecord { date question { titleSlug translatedTitle questionFrontendId difficulty } }
            }
        """.trimIndent()
        private val RECENT_QUERY = """
            query DuoAccepted(${"$"}slug: String!) {
              recentACSubmissions(userSlug: ${"$"}slug) { submitTime question { titleSlug } }
            }
        """.trimIndent()
    }
}
