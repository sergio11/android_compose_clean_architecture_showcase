package com.dreamsoftware.simpsonsexplorer.core.designsystem

import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Test

class DesignSystemTokensTest {

    @Test
    fun `primary palette exposes the Simpsons yellow`() {
        assertEquals(0xFFFFD54F.toInt(), SimpsonsColors.Primary.toArgb())
        assertEquals(0xFF0077BE.toInt(), SimpsonsColors.Secondary.toArgb())
    }

    @Test
    fun `dark palette exposes its own tokens`() {
        assertEquals(0xFF212121.toInt(), SimpsonsColors.BackgroundDark.toArgb())
        assertEquals(0xFFFFABBA.toInt(), SimpsonsColors.TertiaryDark.toArgb())
    }

    @Test
    fun `spacing and sizing tokens keep their expected values`() {
        assertEquals(4f, Dimens.spacing_xs.value)
        assertEquals(16f, Dimens.padding_md.value)
        assertEquals(56f, Dimens.fab_size.value)
    }
}
