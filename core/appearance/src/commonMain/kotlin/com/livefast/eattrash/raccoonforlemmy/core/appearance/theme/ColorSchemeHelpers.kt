package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme

private val DefaultPaletteStyle = PaletteStyle.Expressive

internal fun UiTheme.isDark(isSystemInDarkTheme: Boolean): Boolean =
    when (this) {
        UiTheme.Dark, UiTheme.Black -> true
        UiTheme.Light -> false
        UiTheme.Default -> isSystemInDarkTheme
    }

internal fun getStaticOrCustomColorScheme(
    theme: UiTheme,
    customSeed: Color?,
    isSystemInDarkTheme: Boolean,
): ColorScheme {
    val isDark = theme.isDark(isSystemInDarkTheme)
    val isAmoled = theme == UiTheme.Black
    return when {
        customSeed != null ->
            dynamicColorScheme(
                seedColor = customSeed,
                isDark = isDark,
                isAmoled = isAmoled,
                style = DefaultPaletteStyle,
            )

        isAmoled -> BlackColors

        isDark -> DarkColors

        else -> LightColors
    }
}

internal fun ColorScheme.blackify(): ColorScheme =
    copy(
        background = md_theme_black_background,
        onBackground = md_theme_black_onBackground,
        surface = md_theme_black_surface,
        onSurface = md_theme_black_onSurface,
        surfaceVariant = md_theme_black_surfaceVariant,
        onSurfaceVariant = md_theme_black_onSurfaceVariant,
        primaryContainer = md_theme_black_primaryContainer,
        onPrimaryContainer = md_theme_black_onPrimaryContainer,
        secondaryContainer = md_theme_black_secondaryContainer,
        onSecondaryContainer = md_theme_black_onSecondaryContainer,
        tertiaryContainer = md_theme_black_tertiaryContainer,
        onTertiaryContainer = md_theme_black_onTertiaryContainer,
    )
