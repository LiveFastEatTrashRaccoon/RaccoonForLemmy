package com.livefast.eattrash.raccoonforlemmy.feature.profile.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsRow
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_create_community
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_logout
import com.livefast.eattrash.raccoonforlemmy.core.resources.add_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.book
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.change_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.logout
import com.livefast.eattrash.raccoonforlemmy.core.resources.manage_accounts_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.moderator_zone_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_drawer_title_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_drawer_title_drafts
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_drawer_title_subscriptions
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_upvotes_downvotes
import com.livefast.eattrash.raccoonforlemmy.core.resources.shield
import com.livefast.eattrash.raccoonforlemmy.core.resources.stylus_fountain_pen_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.thumbs_up_down_fill
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun ProfileMenuContent(
    onManageAccounts: () -> Unit,
    onManageSubscriptions: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDrafts: () -> Unit,
    onOpenVotes: () -> Unit,
    onModeratorZone: () -> Unit,
    onCreateCommunity: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    isModerator: Boolean = false,
    canCreateCommunity: Boolean = false,
    isBookmarksVisible: Boolean = true,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        SettingsRow(
            title = stringResource(CoreRes.string.navigation_drawer_title_subscriptions),
            icon = vectorResource(CoreRes.drawable.book),
            onTap = onManageSubscriptions,
        )
        if (isBookmarksVisible) {
            SettingsRow(
                title = stringResource(CoreRes.string.navigation_drawer_title_bookmarks),
                icon = vectorResource(CoreRes.drawable.bookmark_fill),
                onTap = onOpenBookmarks,
            )
        }
        SettingsRow(
            title = stringResource(CoreRes.string.navigation_drawer_title_drafts),
            icon = vectorResource(CoreRes.drawable.stylus_fountain_pen_fill),
            onTap = onOpenDrafts,
        )
        SettingsRow(
            title = stringResource(CoreRes.string.profile_upvotes_downvotes),
            icon = vectorResource(CoreRes.drawable.thumbs_up_down_fill),
            onTap = onOpenVotes,
        )

        if (isModerator) {
            SettingsRow(
                title = stringResource(CoreRes.string.moderator_zone_title),
                icon = vectorResource(CoreRes.drawable.shield),
                onTap = onModeratorZone,
            )
        }
        if (canCreateCommunity) {
            SettingsRow(
                title = stringResource(CoreRes.string.action_create_community),
                icon = vectorResource(CoreRes.drawable.add_circle),
                onTap = onCreateCommunity,
            )
        }

        SettingsRow(
            title = stringResource(CoreRes.string.manage_accounts_title),
            icon = vectorResource(CoreRes.drawable.change_circle),
            onTap = onManageAccounts,
        )

        HorizontalDivider()

        SettingsRow(
            title = stringResource(CoreRes.string.action_logout),
            icon = vectorResource(CoreRes.drawable.logout),
            onTap = onLogout,
        )
    }
}
