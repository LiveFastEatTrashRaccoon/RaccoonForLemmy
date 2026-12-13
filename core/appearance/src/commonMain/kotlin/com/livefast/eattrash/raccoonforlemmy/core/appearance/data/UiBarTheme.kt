package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.bar_theme_opaque
import com.livefast.eattrash.raccoonforlemmy.core.resources.bar_theme_solid
import com.livefast.eattrash.raccoonforlemmy.core.resources.bar_theme_transparent
import org.jetbrains.compose.resources.stringResource

sealed interface UiBarTheme {
    data object Solid : UiBarTheme

    data object Transparent : UiBarTheme

    data object Opaque : UiBarTheme
}

fun UiBarTheme?.toInt(): Int =
    when (this) {
        UiBarTheme.Solid -> 1
        UiBarTheme.Opaque -> 2
        else -> 0
    }

fun Int.toUiBarTheme(): UiBarTheme =
    when (this) {
        2 -> UiBarTheme.Opaque
        1 -> UiBarTheme.Solid
        else -> UiBarTheme.Transparent
    }

@Composable
fun UiBarTheme?.toReadableName(): String =
    when (this) {
        UiBarTheme.Transparent -> stringResource(CoreRes.string.bar_theme_transparent)
        UiBarTheme.Opaque -> stringResource(CoreRes.string.bar_theme_opaque)
        UiBarTheme.Solid -> stringResource(CoreRes.string.bar_theme_solid)
        else -> ""
    }
