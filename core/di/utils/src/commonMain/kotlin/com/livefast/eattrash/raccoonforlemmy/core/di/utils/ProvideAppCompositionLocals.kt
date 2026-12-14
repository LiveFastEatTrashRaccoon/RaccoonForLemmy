package com.livefast.eattrash.raccoonforlemmy.core.di.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.Density
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.scaleFactor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toFontScale
import com.livefast.eattrash.raccoonforlemmy.core.resources.toLanguageDirection

// Forces in-place recomposition of the subtree when the app language changes so Compose
// stringResource() re-reads Locale.current without resetting ViewModels or remember state.
private val LocalAppLang = staticCompositionLocalOf<String?> { null }

@Composable
fun ProvideAppCompositionLocals(
    uiDeps: UiDeps? = null,
    lang: String? = null,
    fontScale: Float? = null,
    uriHandler: UriHandler? = null,
    content: @Composable () -> Unit,
) {
    val defaultDensity = LocalDensity.current
    val scaleFactor = fontScale?.toFontScale()?.scaleFactor ?: 1f
    val targetDensity =
        remember(defaultDensity, scaleFactor) {
            if (scaleFactor == 1f) {
                defaultDensity
            } else {
                Density(
                    density = defaultDensity.density,
                    fontScale = defaultDensity.fontScale * scaleFactor,
                )
            }
        }

    val providers =
        buildList<ProvidedValue<*>> {
            uiDeps?.let { deps ->
                add(LocalUiDeps provides deps)
            }
            if (lang != null) {
                add(LocalLayoutDirection provides lang.toLanguageDirection())
                add(LocalAppLang provides lang)
            }
            if (scaleFactor != 1f) {
                add(LocalDensity provides targetDensity)
            }
            if (uriHandler != null) {
                add(LocalUriHandler provides uriHandler)
            }
        }

    CompositionLocalProvider(
        values = providers.toTypedArray(),
        content = content,
    )
}
