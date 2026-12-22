package com.livefast.eattrash.raccoonforlemmy.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.feature.home.ui.HomeTab
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.main.InboxMvi
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.ui.InboxTab
import com.livefast.eattrash.raccoonforlemmy.feature.profile.main.ProfileMainMvi
import com.livefast.eattrash.raccoonforlemmy.feature.profile.ui.ProfileTab
import com.livefast.eattrash.raccoonforlemmy.feature.search.ui.ExploreTab
import com.livefast.eattrash.raccoonforlemmy.feature.settings.SettingsTab
import com.livefast.eattrash.raccoonforlemmy.feature.settings.main.SettingsMvi
import com.livefast.eattrash.raccoonforlemmy.unit.explore.ExploreMvi
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsMvi
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedMvi
import com.livefast.eattrash.raccoonforlemmy.unit.postlist.PostListMvi

internal fun bottomGetEntryProvider(
    postListViewModel: PostListMvi,
    postListLazyListState: LazyListState,
    exploreViewModel: ExploreMvi,
    exploreLazyListState: LazyListState,
    profileViewModel: ProfileMainMvi,
    profileLoggedViewModel: ProfileLoggedMvi,
    profileLoggedLazyListState: LazyListState,
    inboxViewModel: InboxMvi,
    settingsViewModel: SettingsMvi,
    settingsScrollState: ScrollState,
    bookmarksViewModel: FilteredContentsMvi,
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
