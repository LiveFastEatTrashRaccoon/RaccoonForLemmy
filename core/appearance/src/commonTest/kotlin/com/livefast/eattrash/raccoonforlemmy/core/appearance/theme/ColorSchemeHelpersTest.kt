package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ColorSchemeHelpersTest {
    @Test
    fun `given Light theme when isDark then returns false regardless of system theme`() {
        assertFalse(UiTheme.Light.isDark(isSystemInDarkTheme = false))
        assertFalse(UiTheme.Light.isDark(isSystemInDarkTheme = true))
    }

    @Test
    fun `given Dark or Black theme when isDark then returns true regardless of system theme`() {
        assertTrue(UiTheme.Dark.isDark(isSystemInDarkTheme = false))
        assertTrue(UiTheme.Dark.isDark(isSystemInDarkTheme = true))
        assertTrue(UiTheme.Black.isDark(isSystemInDarkTheme = false))
        assertTrue(UiTheme.Black.isDark(isSystemInDarkTheme = true))
    }

    @Test
    fun `given Default theme when isDark then follows system theme`() {
        assertFalse(UiTheme.Default.isDark(isSystemInDarkTheme = false))
        assertTrue(UiTheme.Default.isDark(isSystemInDarkTheme = true))
    }

    @Test
    fun `given no custom seed when getStaticOrCustomColorScheme then returns expected static scheme`() {
        assertEquals(
            LightColors,
            getStaticOrCustomColorScheme(
                theme = UiTheme.Light,
                customSeed = null,
                isSystemInDarkTheme = true,
            ),
        )
        assertEquals(
            DarkColors,
            getStaticOrCustomColorScheme(
                theme = UiTheme.Dark,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertEquals(
            BlackColors,
            getStaticOrCustomColorScheme(
                theme = UiTheme.Black,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertEquals(
            LightColors,
            getStaticOrCustomColorScheme(
                theme = UiTheme.Default,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertEquals(
            DarkColors,
            getStaticOrCustomColorScheme(
                theme = UiTheme.Default,
                customSeed = null,
                isSystemInDarkTheme = true,
            ),
        )
    }

    @Test
    fun `given custom seed when getStaticOrCustomColorScheme then returns dynamic scheme with expected flags`() {
        val seed = Color(0xFF0EAD69)

        assertColorSchemeEquals(
            dynamicColorScheme(
                seedColor = seed,
                isDark = false,
                isAmoled = false,
                style = PaletteStyle.Expressive,
            ),
            getStaticOrCustomColorScheme(
                theme = UiTheme.Light,
                customSeed = seed,
                isSystemInDarkTheme = true,
            ),
        )
        assertColorSchemeEquals(
            dynamicColorScheme(
                seedColor = seed,
                isDark = true,
                isAmoled = false,
                style = PaletteStyle.Expressive,
            ),
            getStaticOrCustomColorScheme(
                theme = UiTheme.Dark,
                customSeed = seed,
                isSystemInDarkTheme = false,
            ),
        )
        val blackScheme =
            getStaticOrCustomColorScheme(
                theme = UiTheme.Black,
                customSeed = seed,
                isSystemInDarkTheme = false,
            )
        assertColorSchemeEquals(
            dynamicColorScheme(
                seedColor = seed,
                isDark = true,
                isAmoled = true,
                style = PaletteStyle.Expressive,
            ),
            blackScheme,
        )
        assertEquals(Color.Black, blackScheme.background)
        assertColorSchemeEquals(
            dynamicColorScheme(
                seedColor = seed,
                isDark = true,
                isAmoled = false,
                style = PaletteStyle.Expressive,
            ),
            getStaticOrCustomColorScheme(
                theme = UiTheme.Default,
                customSeed = seed,
                isSystemInDarkTheme = true,
            ),
        )
        assertColorSchemeEquals(
            dynamicColorScheme(
                seedColor = seed,
                isDark = false,
                isAmoled = false,
                style = PaletteStyle.Expressive,
            ),
            getStaticOrCustomColorScheme(
                theme = UiTheme.Default,
                customSeed = seed,
                isSystemInDarkTheme = false,
            ),
        )
    }

    @Test
    fun `given color scheme when blackify then overrides surface and container slots and preserves accents`() {
        val res = DarkColors.blackify()

        assertEquals(md_theme_black_background, res.background)
        assertEquals(md_theme_black_onBackground, res.onBackground)
        assertEquals(md_theme_black_surface, res.surface)
        assertEquals(md_theme_black_onSurface, res.onSurface)
        assertEquals(md_theme_black_surfaceVariant, res.surfaceVariant)
        assertEquals(md_theme_black_onSurfaceVariant, res.onSurfaceVariant)
        assertEquals(md_theme_black_primaryContainer, res.primaryContainer)
        assertEquals(md_theme_black_onPrimaryContainer, res.onPrimaryContainer)
        assertEquals(md_theme_black_secondaryContainer, res.secondaryContainer)
        assertEquals(md_theme_black_onSecondaryContainer, res.onSecondaryContainer)
        assertEquals(md_theme_black_tertiaryContainer, res.tertiaryContainer)
        assertEquals(md_theme_black_onTertiaryContainer, res.onTertiaryContainer)

        assertEquals(DarkColors.primary, res.primary)
        assertEquals(DarkColors.onPrimary, res.onPrimary)
        assertEquals(DarkColors.secondary, res.secondary)
        assertEquals(DarkColors.onSecondary, res.onSecondary)
        assertEquals(DarkColors.tertiary, res.tertiary)
        assertEquals(DarkColors.onTertiary, res.onTertiary)
        assertEquals(DarkColors.error, res.error)
        assertEquals(DarkColors.outline, res.outline)
    }
}
