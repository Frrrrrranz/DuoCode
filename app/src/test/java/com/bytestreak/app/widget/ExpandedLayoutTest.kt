package com.bytestreak.app.widget

import com.bytestreak.app.model.ByteState
import org.junit.Assert.*
import org.junit.Test

class ExpandedLayoutTest {
    @Test fun checkedDatesStayWhiteUntilTodayIsComplete() {
        for (state in ByteState.values()) {
            val pending = checkedDayColors(false, state)
            assertEquals(0xFFFFFFFF, pending.fill)
            assertNotEquals(pending.fill, pending.tick)
            assertEquals(CheckedDayColors(0xFF258257, 0xFFFFFFFF), checkedDayColors(true, state))
        }
        assertEquals(ByteState.CONCERNED.backgroundColor, checkedDayColors(false, ByteState.CONCERNED).tick)
        assertNotEquals(ByteState.FRESH.backgroundColor, checkedDayColors(false, ByteState.FRESH).tick)
    }

    @Test fun rewardRequiresAllFiveDaysIncludingToday() {
        assertTrue(hasFiveDayStreak("11111"))
        for (index in 0..4) assertFalse(hasFiveDayStreak("11111".replaceRange(index, index + 1, "0")))
        assertFalse(hasFiveDayStreak(""))
        assertFalse(hasFiveDayStreak("1111"))
    }

    @Test fun smallAndLandscapeKeepTheirExistingLayout() {
        assertNull(expandedLayout(325f, 162f))
        assertNull(expandedLayout(160f, 160f))
        assertNull(expandedLayout(325f, 260f))
    }

    @Test fun enlargedTileReservesSpaceAboveMascot() {
        for ((width, height) in listOf(325f to 340f, 325f to 270f, 240f to 240f, 360f to 420f)) {
            val layout = requireNotNull(expandedLayout(width, height))
            assertTrue(layout.picture <= width)
            assertTrue(layout.header + layout.calendar + layout.picture * 0.8f <= height + 1f)
            assertTrue(layout.calendar >= 52f)
        }
    }

    @Test fun pendingPromptHasItsOwnRowWithoutMovingTheHeader() {
        for ((width, height) in listOf(230f to 230f, 325f to 340f, 325f to 270f, 360f to 420f)) {
            val done = requireNotNull(expandedLayout(width, height))
            val pending = requireNotNull(expandedLayout(width, height, showPrompt = true))
            assertEquals(0f, done.prompt, 0f)
            assertEquals(done.header, pending.header, 0f)
            assertTrue(pending.prompt >= 24f)
            assertTrue(pending.picture <= done.picture)
            assertTrue(pending.header + pending.prompt + pending.calendar + pending.picture * 0.8f <= height + 1f)
        }
    }
}
