package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class FontScaleTest {
    @Test
    fun `given font scale when scaleFactor then returns expected multiplier`() {
        assertEquals(1.25f, FontScale.Largest.scaleFactor)
        assertEquals(1.2f, FontScale.Larger.scaleFactor)
        assertEquals(1.15f, FontScale.Normal.scaleFactor)
        assertEquals(1.1f, FontScale.Smaller.scaleFactor)
        assertEquals(1f, FontScale.Smallest.scaleFactor)
    }

    @Test
    fun `given all font scales when round trip via scaleFactor then preserves value`() {
        val values =
            listOf(
                FontScale.Largest,
                FontScale.Larger,
                FontScale.Normal,
                FontScale.Smaller,
                FontScale.Smallest,
            )

        values.forEach { scale ->
            assertEquals(scale, scale.scaleFactor.toFontScale())
        }
    }

    @Test
    fun `given legacy persisted float values when toFontScale then maps monotonically`() {
        assertEquals(FontScale.Largest, 1.5f.toFontScale())
        assertEquals(FontScale.Largest, 1.35f.toFontScale())
        assertEquals(FontScale.Normal, 1.15f.toFontScale())
        assertEquals(FontScale.Smallest, 1f.toFontScale())
        assertEquals(FontScale.Smallest, 0.85f.toFontScale())
        assertEquals(FontScale.Smallest, 0.7f.toFontScale())
        assertEquals(FontScale.Smallest, 0.6f.toFontScale())
    }

    @Test
    fun `given invalid float values when toFontScale then falls back to Normal`() {
        assertEquals(FontScale.Normal, 0f.toFontScale())
        assertEquals(FontScale.Normal, (-1f).toFontScale())
        assertEquals(FontScale.Normal, Float.NaN.toFontScale())
    }
}
