package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_layout_card
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_layout_compact
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_layout_full
import org.jetbrains.compose.resources.stringResource

sealed interface PostLayout {
    data object Card : PostLayout

    data object Compact : PostLayout

    data object Full : PostLayout
}

@Composable
fun PostLayout.toReadableName(): String =
    when (this) {
        PostLayout.Full -> stringResource(CoreRes.string.settings_post_layout_full)
        PostLayout.Compact -> stringResource(CoreRes.string.settings_post_layout_compact)
        else -> stringResource(CoreRes.string.settings_post_layout_card)
    }

fun Int.toPostLayout(): PostLayout =
    when (this) {
        1 -> PostLayout.Compact
        2 -> PostLayout.Full
        else -> PostLayout.Card
    }

fun PostLayout.toInt(): Int =
    when (this) {
        PostLayout.Full -> 2
        PostLayout.Compact -> 1
        else -> 0
    }
