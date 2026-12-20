package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme

interface ColorSchemeProvider {
    val supportsDynamicColors: Boolean

    fun getColorScheme(
        theme: UiTheme,
        dynamic: Boolean,
        customSeed: Color? = null,
        isSystemInDarkTheme: Boolean = false,
    ): ColorScheme
}
