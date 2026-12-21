package com.bytestreak.app.data

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object ChinaPractice {
    const val DAY = 86_400_000L
    data class Summary(val latestToday: Long?, val streak: Int, val missedYesterday: Boolean, val recentDays: String)

    fun solvedToday(today: Long, attempts: List<Pair<Long, String>>): Set<String> =
        attempts.filter { (time, slug) -> time in today until today + DAY && slug.isNotBlank() }
            .mapTo(mutableSetOf()) { it.second }

    fun midnight(date: String): Long = requireNotNull(SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("Asia/Shanghai")
        isLenient = false
    }.parse(date)).time

    // 以国服当天零点为基准，昨天的连续记录保留到今天结束。
    fun summarize(today: Long, times: Collection<Long>, trackingSince: Long = today): Summary {
        val latest = times.filter { it in today until today + DAY }.maxOrNull()
        val days = times.filter { it < today + DAY }.mapTo(mutableSetOf()) {
            (today + DAY - 1 - it) / DAY
        }
        var cursor = if (latest == null) 1L else 0L
        var streak = 0
        while (cursor++ in days) streak++
        val hasHistory = trackingSince < today || days.any { it >= 2L }
        val recentDays = (4L downTo 0L).joinToString("") { if (it in days) "1" else "0" }
        return Summary(latest, streak, hasHistory && 1L !in days, recentDays)
    }
}
