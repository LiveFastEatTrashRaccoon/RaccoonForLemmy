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
    val targetDensity =
        remember(defaultDensity, fontScale) {
            if (fontScale == null) {
                defaultDensity
            } else {
                Density(
                    density = defaultDensity.density,
                    fontScale = fontScale,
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
            if (fontScale != null) {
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
