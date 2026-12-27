package com.livefast.eattrash.raccoonforlemmy.navigation

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.feature.home.ui.HomeTab
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.ui.InboxTab
import com.livefast.eattrash.raccoonforlemmy.feature.profile.ui.ProfileTab
import com.livefast.eattrash.raccoonforlemmy.feature.search.ui.ExploreTab
import com.livefast.eattrash.raccoonforlemmy.feature.settings.SettingsTab

internal fun bottomGetEntryProvider(params: BottomEntryProviderParams): (NavKey) -> NavEntry<NavKey> = entryProvider {
    entry<TabNavigationSection.Home> {
        HomeTab(
            model = params.postListViewModel,
            lazyListState = params.postListLazyListState,
        )
    }
    entry<TabNavigationSection.Explore> {
        ExploreTab(
            model = params.exploreViewModel,
            lazyListState = params.exploreLazyListState,
        )
    }
    entry<TabNavigationSection.Profile> {
        ProfileTab(
            model = params.profileViewModel,
            loggedModel = params.profileLoggedViewModel,
            loggedLazyListState = params.profileLoggedLazyListState,
        )
    }
    entry<TabNavigationSection.Inbox> {
        InboxTab(model = params.inboxViewModel)
    }
    entry<TabNavigationSection.Settings> {
        SettingsTab(
            model = params.settingsViewModel,
            scrollState = params.settingsScrollState,
        )
    }
    entry<TabNavigationSection.Bookmarks> {
        BookmarksTab(
            model = params.bookmarksViewModel,
            lazyListState = params.bookmarksLazyListState,
        )
    }
}
