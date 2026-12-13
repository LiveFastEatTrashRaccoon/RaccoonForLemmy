package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import platform.UIKit.UIApplication
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.setStatusBarStyle

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultBarColorProvider : BarColorProvider {
    override val isBarThemeSupported = false
    override val isOpaqueThemeSupported = false

    @Composable
    override fun setBarColorAccordingToTheme(
        theme: UiTheme,
        barTheme: UiBarTheme,
    ) {
        LaunchedEffect(theme) {
            val style =
                when {
                    theme == UiTheme.Light -> UIStatusBarStyleLightContent
                    else -> UIStatusBarStyleDarkContent
                }
            UIApplication.sharedApplication().setStatusBarStyle(style)
        }
    }
}
