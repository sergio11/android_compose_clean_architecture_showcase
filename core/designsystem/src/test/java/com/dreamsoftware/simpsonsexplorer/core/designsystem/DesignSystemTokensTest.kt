package com.dreamsoftware.simpsonsexplorer.core.designsystem

import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Guards the Springfield Cartoon Pop palette and the spacing scale.
 *
 * Colour values are asserted as ARGB integers so an accidental edit to the
 * brand palette fails the build instead of silently changing every screen.
 */
class DesignSystemTokensTest {

    @Test
    fun `brand palette exposes the springfield hues`() {
        assertEquals(0xFFFFD90F.toInt(), SimpsonsColors.yellow.toArgb())
        assertEquals(0xFF5AB0E8.toInt(), SimpsonsColors.sky.toArgb())
        assertEquals(0xFFF48FB1.toInt(), SimpsonsColors.donut.toArgb())
        assertEquals(0xFF5FBF7F.toInt(), SimpsonsColors.mint.toArgb())
        assertEquals(0xFFE4572E.toInt(), SimpsonsColors.tomato.toArgb())
        assertEquals(0xFF2B1B12.toInt(), SimpsonsColors.ink.toArgb())
        assertEquals(0xFFFFF8E1.toInt(), SimpsonsColors.cream.toArgb())
    }

    @Test
    fun `light scheme maps the primary role to simpsons yellow`() {
        assertEquals(SimpsonsColors.yellow.toArgb(), SimpsonsColors.primary.toArgb())
        assertEquals(SimpsonsColors.ink.toArgb(), SimpsonsColors.onPrimary.toArgb())
        assertEquals(SimpsonsColors.cream.toArgb(), SimpsonsColors.background.toArgb())
    }

    @Test
    fun `dark scheme keeps its own surfaces`() {
        assertEquals(0xFF14213D.toInt(), SimpsonsColors.backgroundDark.toArgb())
        assertEquals(0xFF1E2A44.toInt(), SimpsonsColors.surfaceDark.toArgb())
        assertEquals(0xFFFFB3C9.toInt(), SimpsonsColors.tertiaryDark.toArgb())
    }

    @Test
    fun `spacing scale follows the four dp grid`() {
        assertEquals(4f, Spacing.xs.value)
        assertEquals(8f, Spacing.sm.value)
        assertEquals(16f, Spacing.md.value)
        assertEquals(24f, Spacing.lg.value)
        assertEquals(32f, Spacing.xl.value)
    }

    @Test
    fun `radius scale keeps cartoon corners and the pill`() {
        assertEquals(20f, Radius.md.value)
        assertEquals(28f, Radius.lg.value)
        assertEquals(999f, Radius.pill.value)
    }

    @Test
    fun `motion durations are ordered`() {
        assert(Motion.SHORT < Motion.MEDIUM)
        assert(Motion.MEDIUM < Motion.LONG)
    }
}
