package com.livefast.eattrash.raccoonforlemmy.core.utils.appicon

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.app_icon_classical
import com.livefast.eattrash.raccoonforlemmy.core.resources.app_icon_default
import org.jetbrains.compose.resources.stringResource

sealed interface AppIconVariant {
    data object Default : AppIconVariant

    data object Classical : AppIconVariant
}

interface AppIconManager {
    val supportsMultipleIcons: Boolean

    fun changeIcon(variant: AppIconVariant)
}

@Composable
fun AppIconVariant.toReadableName(): String =
    when (this) {
        AppIconVariant.Classical -> stringResource(CoreRes.string.app_icon_classical)
        AppIconVariant.Default -> stringResource(CoreRes.string.app_icon_default)
    }

fun AppIconVariant.toInt(): Int =
    when (this) {
        AppIconVariant.Classical -> 1
        AppIconVariant.Default -> 0
    }
