package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class UiThemeTest {
    @Test
    fun `given UiTheme when toInt then returns expected integer`() {
        assertEquals(0, UiTheme.Default.toInt())
        assertEquals(1, UiTheme.Light.toInt())
        assertEquals(2, UiTheme.Dark.toInt())
        assertEquals(3, UiTheme.Black.toInt())
    }

    @Test
    fun `given integer when toUiTheme then returns expected theme`() {
        assertEquals(UiTheme.Default, 0.toUiTheme())
        assertEquals(UiTheme.Light, 1.toUiTheme())
        assertEquals(UiTheme.Dark, 2.toUiTheme())
        assertEquals(UiTheme.Black, 3.toUiTheme())
        assertEquals(UiTheme.Default, (-1).toUiTheme())
        assertEquals(UiTheme.Default, 99.toUiTheme())
    }

    @Test
    fun `given all themes when round trip via toInt then preserves value`() {
        val values = listOf(UiTheme.Default, UiTheme.Light, UiTheme.Dark, UiTheme.Black)

        values.forEach { theme ->
            assertEquals(theme, theme.toInt().toUiTheme())
        }
    }
}
