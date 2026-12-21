package com.bytestreak.app.data

import com.bytestreak.app.model.ByteState
import com.bytestreak.app.model.DailyChallengeStatus
import java.util.concurrent.TimeUnit
import kotlin.random.Random

// 北京时间零点和账号决定当天的选择，刷新、重启和新增通过记录不会重抽。
private fun dailyRandom(username: String, reset: Long, key: String) =
    Random(reset xor "${username.lowercase()}:$key".hashCode().toLong())

fun DailyChallengeStatus.practiceHeadline(): String {
    if (completed) return "今日 ${solvedToday} 题"
    val extra = when (mascotState) {
        ByteState.FRESH -> listOf("早呀，来一题？", "新的一天，开刷！")
        ByteState.WAITING -> listOf("等你来开题", "午饭前来一题？")
        ByteState.REMINDING -> listOf("下午来练练手", "抽空做道题吧")
        ByteState.CONCERNED -> listOf("今天还差一题", "还记得刷题吗？")
        ByteState.URGENT -> listOf("今晚别忘了我", "现在来一题吧")
        ByteState.PANIC -> listOf("今天快结束啦！", "抓紧最后的时间")
        ByteState.BROKEN_STREAK -> listOf("昨天漏了，今天加油", "今天重新开始吧")
        else -> return mascotState.widgetHeadline
    }
    return (extra + mascotState.widgetHeadline).random(dailyRandom(username, resetAtMillis, mascotState.name))
}

object ByteStateSelector {
    private val milestoneStreaks = setOf(7, 30)

    fun select(
        completed: Boolean,
        streak: Int,
        wasBrokenYesterday: Boolean,
        resetAtMillis: Long,
        nowMillis: Long,
        username: String = "",
    ): ByteState {
        if (completed) {
            return when {
                streak in milestoneStreaks -> ByteState.MILESTONE
                dailyRandom(username, resetAtMillis, "celebration").nextBoolean() -> ByteState.PROUD
                else -> ByteState.SUCCESS
            }
        }

        val elapsedHours = TimeUnit.MILLISECONDS.toHours(
            (nowMillis - resetAtMillis).coerceAtLeast(0L),
        )
        return when {
            wasBrokenYesterday && elapsedHours < 9 -> ByteState.BROKEN_STREAK
            elapsedHours < 10 -> ByteState.FRESH
            elapsedHours < 13 -> ByteState.WAITING
            elapsedHours < 16 -> ByteState.REMINDING
            elapsedHours < 19 -> ByteState.CONCERNED
            elapsedHours < 22 -> ByteState.URGENT
            else -> ByteState.PANIC
        }
    }
}
