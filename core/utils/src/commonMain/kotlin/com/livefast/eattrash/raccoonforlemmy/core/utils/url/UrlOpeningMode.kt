package com.livefast.eattrash.raccoonforlemmy.core.utils.url

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_url_opening_mode_custom_tabs
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_url_opening_mode_external
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_url_opening_mode_internal
import org.jetbrains.compose.resources.stringResource

sealed interface UrlOpeningMode {
    data object CustomTabs : UrlOpeningMode

    data object External : UrlOpeningMode

    data object Internal : UrlOpeningMode
}

fun UrlOpeningMode.toInt(): Int =
    when (this) {
        UrlOpeningMode.CustomTabs -> 2
        UrlOpeningMode.External -> 1
        else -> 0
    }

fun Int.toUrlOpeningMode(): UrlOpeningMode =
    when (this) {
        2 -> UrlOpeningMode.CustomTabs
        1 -> UrlOpeningMode.External
        else -> UrlOpeningMode.Internal
    }

@Composable
fun UrlOpeningMode.toReadableName(): String =
    when (this) {
        UrlOpeningMode.CustomTabs -> stringResource(CoreRes.string.settings_url_opening_mode_custom_tabs)
        UrlOpeningMode.External -> stringResource(CoreRes.string.settings_url_opening_mode_external)
        UrlOpeningMode.Internal -> stringResource(CoreRes.string.settings_url_opening_mode_internal)
    }
