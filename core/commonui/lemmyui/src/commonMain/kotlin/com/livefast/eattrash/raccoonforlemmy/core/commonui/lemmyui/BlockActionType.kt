package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.block_action_community
import com.livefast.eattrash.raccoonforlemmy.core.resources.block_action_user
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_detail_block_instance
import org.jetbrains.compose.resources.stringResource

sealed interface BlockActionType {
    data object User : BlockActionType

    data object Community : BlockActionType

    data object Instance : BlockActionType
}

@Composable
fun BlockActionType.toReadableName(): String = when (this) {
    BlockActionType.Community -> stringResource(CoreRes.string.block_action_community)
    BlockActionType.Instance -> stringResource(CoreRes.string.community_detail_block_instance)
    BlockActionType.User -> stringResource(CoreRes.string.block_action_user)
}
