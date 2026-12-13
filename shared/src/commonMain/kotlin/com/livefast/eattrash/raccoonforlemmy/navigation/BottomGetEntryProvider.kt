package com.livefast.eattrash.raccoonforlemmy.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.feature.home.ui.HomeTab
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.main.InboxMviModel
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.ui.InboxTab
import com.livefast.eattrash.raccoonforlemmy.feature.profile.main.ProfileMainMviModel
import com.livefast.eattrash.raccoonforlemmy.feature.profile.ui.ProfileTab
import com.livefast.eattrash.raccoonforlemmy.feature.search.ui.ExploreTab
import com.livefast.eattrash.raccoonforlemmy.feature.settings.SettingsTab
import com.livefast.eattrash.raccoonforlemmy.feature.settings.main.SettingsMviModel
import com.livefast.eattrash.raccoonforlemmy.unit.explore.ExploreMviModel
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsMviModel
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedMviModel
import com.livefast.eattrash.raccoonforlemmy.unit.postlist.PostListMviModel

internal fun bottomGetEntryProvider(
    postListViewModel: PostListMviModel,
    postListLazyListState: LazyListState,
    exploreViewModel: ExploreMviModel,
    exploreLazyListState: LazyListState,
    profileViewModel: ProfileMainMviModel,
    profileLoggedViewModel: ProfileLoggedMviModel,
    profileLoggedLazyListState: LazyListState,
    inboxViewModel: InboxMviModel,
    settingsViewModel: SettingsMviModel,
    settingsScrollState: ScrollState,
    bookmarksViewModel: FilteredContentsMviModel,
    bookmarksLazyListState: LazyListState,
): (NavKey) -> NavEntry<NavKey> = entryProvider {
    entry<TabNavigationSection.Home> {
        HomeTab(
            model = postListViewModel,
            lazyListState = postListLazyListState,
        )
    }
    entry<TabNavigationSection.Explore> {
        ExploreTab(
            model = exploreViewModel,
            lazyListState = exploreLazyListState,
        )
    }
    entry<TabNavigationSection.Profile> {
        ProfileTab(
            model = profileViewModel,
            loggedModel = profileLoggedViewModel,
            loggedLazyListState = profileLoggedLazyListState,
        )
    }
    entry<TabNavigationSection.Inbox> {
        InboxTab(model = inboxViewModel)
    }
    entry<TabNavigationSection.Settings> {
        SettingsTab(
            model = settingsViewModel,
            scrollState = settingsScrollState,
        )
    }
    entry<TabNavigationSection.Bookmarks> {
        BookmarksTab(
            model = bookmarksViewModel,
            lazyListState = bookmarksLazyListState,
        )
    }
}
