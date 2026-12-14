package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultColorSchemeProvider(
    private val context: Context,
) : ColorSchemeProvider {
    override val supportsDynamicColors: Boolean
        @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    override fun getColorScheme(
        theme: UiTheme,
        dynamic: Boolean,
        customSeed: Color?,
        isSystemInDarkTheme: Boolean,
    ): ColorScheme =
        if (dynamic) {
            getDynamicColorScheme(
                isDark = theme.isDark(isSystemInDarkTheme),
                isAmoled = theme == UiTheme.Black,
            )
        } else {
            getStaticOrCustomColorScheme(
                theme = theme,
                customSeed = customSeed,
                isSystemInDarkTheme = isSystemInDarkTheme,
            )
        }

    @SuppressLint("NewApi")
    private fun getDynamicColorScheme(isDark: Boolean, isAmoled: Boolean): ColorScheme {
        val scheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        return if (isAmoled) scheme.blackify() else scheme
    }
}
