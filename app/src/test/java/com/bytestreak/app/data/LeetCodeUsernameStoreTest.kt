package com.bytestreak.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LeetCodeUsernameStoreTest {
    @Test
    fun acceptsLeetCodeUsernameCharacters() {
        assertTrue(LeetCodeUsernameStore.isValid("Arnaxx54"))
        assertTrue(LeetCodeUsernameStore.isValid("byte_coder-27"))
        assertTrue(LeetCodeUsernameStore.isValid("  trimmed-user  "))
    }

    @Test
    fun rejectsBlankUrlsAndUnsupportedCharacters() {
        assertFalse(LeetCodeUsernameStore.isValid(""))
        assertFalse(LeetCodeUsernameStore.isValid("https://leetcode.com/u/Arnaxx54"))
        assertFalse(LeetCodeUsernameStore.isValid("byte coder"))
        assertFalse(LeetCodeUsernameStore.isValid("a".repeat(31)))
    }
}
