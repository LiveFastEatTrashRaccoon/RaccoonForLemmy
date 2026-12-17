package com.livefast.eattrash.raccoonforlemmy.core.persistence.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_back_to_top
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_clear_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_create_post
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_action_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.fab_action_hidden
import org.jetbrains.compose.resources.stringResource

// Values stored in the database and in exported settings: never change them, only add new ones
private const val STORED_OPEN_MENU = 0
private const val STORED_HIDDEN = 1
private const val STORED_BACK_TO_TOP = 2
private const val STORED_CLEAR_READ = 3
private const val STORED_CREATE_POST = 4
private const val STORED_REPLY = 5

/**
 * What tapping the floating action button of a screen does.
 */
sealed interface FabAction {
    /** Open the menu with all the actions of the screen (default). */
    data object OpenMenu : FabAction

    /** Do not show the floating action button at all. */
    data object Hidden : FabAction

    data object BackToTop : FabAction

    data object ClearRead : FabAction

    data object CreatePost : FabAction

    data object Reply : FabAction

    companion object {
        /** Actions that can be chosen for post lists (home and communities). */
        val POST_LIST_OPTIONS =
            listOf(
                OpenMenu,
                Hidden,
                BackToTop,
                ClearRead,
                CreatePost,
            )

        /** Actions that can be chosen for the post detail. */
        val POST_DETAIL_OPTIONS =
            listOf(
                OpenMenu,
                Hidden,
                BackToTop,
                Reply,
            )
    }
}

internal fun FabAction.toInt(): Int = when (this) {
    FabAction.OpenMenu -> STORED_OPEN_MENU
    FabAction.Hidden -> STORED_HIDDEN
    FabAction.BackToTop -> STORED_BACK_TO_TOP
    FabAction.ClearRead -> STORED_CLEAR_READ
    FabAction.CreatePost -> STORED_CREATE_POST
    FabAction.Reply -> STORED_REPLY
}

internal fun Int.toFabAction(): FabAction = when (this) {
    STORED_HIDDEN -> FabAction.Hidden
    STORED_BACK_TO_TOP -> FabAction.BackToTop
    STORED_CLEAR_READ -> FabAction.ClearRead
    STORED_CREATE_POST -> FabAction.CreatePost
    STORED_REPLY -> FabAction.Reply
    else -> FabAction.OpenMenu
}

@Composable
fun FabAction.toReadableName(): String = when (this) {
    FabAction.OpenMenu -> stringResource(CoreRes.string.action_open_action_menu)
    FabAction.Hidden -> stringResource(CoreRes.string.fab_action_hidden)
    FabAction.BackToTop -> stringResource(CoreRes.string.action_back_to_top)
    FabAction.ClearRead -> stringResource(CoreRes.string.action_clear_read)
    FabAction.CreatePost -> stringResource(CoreRes.string.action_create_post)
    FabAction.Reply -> stringResource(CoreRes.string.action_reply)
}
