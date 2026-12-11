package com.livefast.eattrash.raccoonforlemmy.core.persistence.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_save
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_toggle_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark
import com.livefast.eattrash.raccoonforlemmy.core.resources.edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.mark_chat_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface ActionOnSwipeDirection {
    data object ToStart : ActionOnSwipeDirection

    data object ToEnd : ActionOnSwipeDirection
}

sealed interface ActionOnSwipeTarget {
    data object Posts : ActionOnSwipeTarget

    data object Comments : ActionOnSwipeTarget

    data object Inbox : ActionOnSwipeTarget
}

sealed interface ActionOnSwipe {
    data object None : ActionOnSwipe

    data object UpVote : ActionOnSwipe

    data object DownVote : ActionOnSwipe

    data object Reply : ActionOnSwipe

    data object Save : ActionOnSwipe

    data object ToggleRead : ActionOnSwipe

    data object Edit : ActionOnSwipe

    companion object {
        val DEFAULT_SWIPE_TO_START_POSTS =
            listOf(
                UpVote,
                Save,
            )

        val DEFAULT_SWIPE_TO_END_POSTS =
            listOf(
                DownVote,
                Reply,
            )

        val DEFAULT_SWIPE_TO_START_COMMENTS =
            listOf(
                UpVote,
                Save,
            )

        val DEFAULT_SWIPE_TO_END_COMMENTS =
            listOf(
                DownVote,
                Reply,
            )

        val DEFAULT_SWIPE_TO_START_INBOX =
            listOf(
                UpVote,
                ToggleRead,
            )

        val DEFAULT_SWIPE_TO_END_INBOX =
            listOf(
                DownVote,
            )
    }
}

internal fun ActionOnSwipe.toInt(): Int = when (this) {
    ActionOnSwipe.None -> 0
    ActionOnSwipe.UpVote -> 1
    ActionOnSwipe.DownVote -> 2
    ActionOnSwipe.Reply -> 3
    ActionOnSwipe.Save -> 4
    ActionOnSwipe.ToggleRead -> 5
    ActionOnSwipe.Edit -> 6
}

internal fun Int.toActionOnSwipe(): ActionOnSwipe = when (this) {
    1 -> ActionOnSwipe.UpVote
    2 -> ActionOnSwipe.DownVote
    3 -> ActionOnSwipe.Reply
    4 -> ActionOnSwipe.Save
    5 -> ActionOnSwipe.ToggleRead
    6 -> ActionOnSwipe.Edit
    else -> ActionOnSwipe.None
}

@Composable
fun ActionOnSwipe.toReadableName(): String = when (this) {
    ActionOnSwipe.DownVote -> stringResource(CoreRes.string.action_downvote)
    ActionOnSwipe.None -> ""
    ActionOnSwipe.Reply -> stringResource(CoreRes.string.action_reply)
    ActionOnSwipe.Save -> stringResource(CoreRes.string.action_save)
    ActionOnSwipe.ToggleRead -> stringResource(CoreRes.string.action_toggle_read)
    ActionOnSwipe.UpVote -> stringResource(CoreRes.string.action_upvote)
    ActionOnSwipe.Edit -> stringResource(CoreRes.string.post_action_edit)
}

@Composable
fun ActionOnSwipe.toIcon(): ImageVector? = when (this) {
    ActionOnSwipe.DownVote -> VoteAction.DownVote.toIcon()
    ActionOnSwipe.None -> null
    ActionOnSwipe.Reply -> vectorResource(CoreRes.drawable.reply)
    ActionOnSwipe.Save -> vectorResource(CoreRes.drawable.bookmark)
    ActionOnSwipe.ToggleRead -> vectorResource(CoreRes.drawable.mark_chat_read)
    ActionOnSwipe.UpVote -> VoteAction.UpVote.toIcon()
    ActionOnSwipe.Edit -> vectorResource(CoreRes.drawable.edit)
}

@Composable
fun ActionOnSwipe.toModifier(): Modifier = when (this) {
    ActionOnSwipe.DownVote -> VoteAction.DownVote.toModifier()
    ActionOnSwipe.UpVote -> VoteAction.UpVote.toModifier()
    else -> Modifier
}
