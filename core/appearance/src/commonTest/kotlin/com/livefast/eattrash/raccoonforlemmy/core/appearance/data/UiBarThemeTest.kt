package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UiBarThemeTest {
    @Test
    fun `given UiBarTheme when toInt then returns expected integer`() {
        assertEquals(0, UiBarTheme.Transparent.toInt())
        assertEquals(1, UiBarTheme.Solid.toInt())
        assertEquals(2, UiBarTheme.Opaque.toInt())
        assertEquals(0, (null as UiBarTheme?).toInt())
    }

    @Test
    fun `given integer when toUiBarTheme then returns expected bar theme`() {
        assertEquals(UiBarTheme.Transparent, 0.toUiBarTheme())
        assertEquals(UiBarTheme.Solid, 1.toUiBarTheme())
        assertEquals(UiBarTheme.Opaque, 2.toUiBarTheme())
        assertEquals(UiBarTheme.Transparent, (-1).toUiBarTheme())
        assertEquals(UiBarTheme.Transparent, 42.toUiBarTheme())
    }

    @Test
    fun `given all bar themes when round trip via toInt then preserves value`() {
        val values = listOf(UiBarTheme.Transparent, UiBarTheme.Solid, UiBarTheme.Opaque)

        values.forEach { barTheme ->
            assertEquals(barTheme, barTheme.toInt().toUiBarTheme())
        }
    }
}
