package com.livefast.eattrash.raccoonforlemmy.core.utils

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_circle_down
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_circle_up
import org.jetbrains.compose.resources.vectorResource

sealed interface VoteAction {
    data object UpVote : VoteAction

    data object DownVote : VoteAction
}

@Composable
fun VoteAction.toIcon() =
    when (this) {
        VoteAction.DownVote -> vectorResource(CoreRes.drawable.arrow_circle_down)
        VoteAction.UpVote -> vectorResource(CoreRes.drawable.arrow_circle_up)
    }

@Composable
fun VoteAction.toModifier(): Modifier = Modifier.padding(horizontal = 1.dp)
