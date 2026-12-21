package com.bytestreak.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ByteStatePresentationTest {
    @Test
    fun allTwelveStatesHaveDistinctCompleteWidgetPresentations() {
        assertEquals(12, ByteState.entries.size)
        assertEquals(12, ByteState.entries.map { it.backgroundColor }.toSet().size)

        ByteState.entries.forEach { state ->
            assertTrue("${state.name} needs a concise headline", state.widgetHeadline.isNotBlank())
            assertTrue("${state.name} headline is too long", state.widgetHeadline.length <= 24)
            assertEquals("${state.name} background must be opaque", 0xFF, alpha(state.backgroundColor))
            assertEquals("${state.name} foreground must be opaque", 0xFF, alpha(state.foregroundColor))
            assertEquals("${state.name} accent must be opaque", 0xFF, alpha(state.accentColor))
        }
    }

    @Test
    fun sampledReferencePaletteIsPreservedExactly() {
        val expected = mapOf(
            ByteState.FRESH to Triple(0xFFDAED00, 0xFF799F0D, 0xFF799F0D),
            ByteState.WAITING to Triple(0xFFCC81E3, 0xFFFAD2FF, 0xFFFAD2FF),
            ByteState.REMINDING to Triple(0xFF9F47AD, 0xFFFCA1FF, 0xFFFCA1FF),
            ByteState.CONCERNED to Triple(0xFF7752C5, 0xFFC5ACFF, 0xFFC5ACFF),
            ByteState.URGENT to Triple(0xFFAE4B00, 0xFFFFA047, 0xFFFFA047),
            ByteState.PANIC to Triple(0xFFC1185B, 0xFFFFB1D7, 0xFFFFB1D7),
            ByteState.SUCCESS to Triple(0xFFE5FFE0, 0xFF202F36, 0xFFFF9600),
            ByteState.PROUD to Triple(0xFFDAECFF, 0xFF202F36, 0xFFFF9600),
            ByteState.MILESTONE to Triple(0xFFFFF3FF, 0xFF202F36, 0xFFFF9600),
            ByteState.BROKEN_STREAK to Triple(0xFF3975AE, 0xFFBCD6FF, 0xFFBCD6FF),
            ByteState.CHECKING to Triple(0xFF005A39, 0xFF8CCEB7, 0xFF8CCEB7),
            ByteState.OFFLINE to Triple(0xFF402056, 0xFFC98DF5, 0xFFC98DF5),
        )

        ByteState.entries.forEach { state ->
            val (background, foreground, accent) = expected.getValue(state)
            assertEquals("${state.name} background drifted", background, state.backgroundColor)
            assertEquals("${state.name} foreground drifted", foreground, state.foregroundColor)
            assertEquals("${state.name} accent drifted", accent, state.accentColor)
        }
    }

    @Test
    fun referenceTintPairsRemainVisuallyDistinct() {
        ByteState.entries.forEach { state ->
            val ratio = contrastRatio(state.backgroundColor, state.foregroundColor)
            assertTrue("${state.name} contrast was only $ratio", ratio >= 2.0)
        }
    }

    @Test
    fun everyTileShowsAFlameStreakAndMessage() {
        assertTrue(ByteState.entries.all { it.showsWidgetPrompt })
    }

    private fun alpha(color: Long): Int = ((color ushr 24) and 0xFF).toInt()

    private fun contrastRatio(first: Long, second: Long): Double {
        val firstLuminance = luminance(first)
        val secondLuminance = luminance(second)
        return (max(firstLuminance, secondLuminance) + 0.05) /
            (min(firstLuminance, secondLuminance) + 0.05)
    }

    private fun luminance(color: Long): Double {
        val red = channel((color ushr 16) and 0xFF)
        val green = channel((color ushr 8) and 0xFF)
        val blue = channel(color and 0xFF)
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }

    private fun channel(value: Long): Double {
        val normalized = value / 255.0
        return if (normalized <= 0.04045) {
            normalized / 12.92
        } else {
            ((normalized + 0.055) / 1.055).pow(2.4)
        }
    }
}
