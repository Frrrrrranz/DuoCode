package com.bytestreak.app.model

import org.junit.Assert.*
import org.junit.Test

class PracticePlanTest {
    @Test fun defaultsToHot100WithoutChangingDailyRecord() {
        val daily = DailyChallengeStatus.initial("test").copy(title = "两数之和", completed = true)
        val plan = PracticePlan.restore(null, null)
        assertTrue(plan.applyTo(daily).completed)
        assertEquals("https://leetcode.cn/studyplan/top-100-liked/", plan.applyTo(daily).challengeUrl)
        assertEquals(daily, PracticePlan.daily.applyTo(daily))
    }

    @Test fun customListMustBeOnMainlandSite() {
        assertNotNull(PracticePlan.custom("我的题单", "https://leetcode.cn/problem-list/abc123/?x=2"))
        assertNull(PracticePlan.custom("错误", "https://leetcode.cn.other.com/studyplan/abc/"))
        assertNull(PracticePlan.custom("错误", "https://leetcode.com/studyplan/abc/"))
        assertNull(PracticePlan.custom("错误", "javascript:alert(1)"))
    }
}
