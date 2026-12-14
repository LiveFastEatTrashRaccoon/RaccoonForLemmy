package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UiFontFamilyTest {
    @Test
    fun `given UiFontFamily when toInt then returns expected integer`() {
        assertEquals(0, UiFontFamily.Poppins.toInt())
        assertEquals(3, UiFontFamily.NotoSans.toInt())
        assertEquals(4, UiFontFamily.AtkinsonHyperlegible.toInt())
        assertEquals(7, UiFontFamily.Default.toInt())
    }

    @Test
    fun `given integer when toUiFontFamily then returns expected font family`() {
        assertEquals(UiFontFamily.Poppins, 0.toUiFontFamily())
        assertEquals(UiFontFamily.NotoSans, 3.toUiFontFamily())
        assertEquals(UiFontFamily.AtkinsonHyperlegible, 4.toUiFontFamily())
        assertEquals(UiFontFamily.Default, 7.toUiFontFamily())
        assertEquals(UiFontFamily.Default, (-1).toUiFontFamily())
        assertEquals(UiFontFamily.Default, 99.toUiFontFamily())
    }

    @Test
    fun `given all font families when round trip via toInt then preserves value`() {
        UiFontFamily.entries.forEach { family ->
            assertEquals(family, family.toInt().toUiFontFamily())
        }
    }
}
