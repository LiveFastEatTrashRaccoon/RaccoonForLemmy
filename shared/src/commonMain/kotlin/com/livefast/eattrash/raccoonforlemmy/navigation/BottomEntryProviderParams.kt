package com.livefast.eattrash.raccoonforlemmy.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import com.livefast.eattrash.raccoonforlemmy.feature.inbox.main.InboxMvi
import com.livefast.eattrash.raccoonforlemmy.feature.profile.main.ProfileMainMvi
import com.livefast.eattrash.raccoonforlemmy.feature.settings.main.SettingsMvi
import com.livefast.eattrash.raccoonforlemmy.unit.explore.ExploreMvi
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsMvi
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedMvi
import com.livefast.eattrash.raccoonforlemmy.unit.postlist.PostListMvi

internal data class BottomEntryProviderParams(
    val postListViewModel: PostListMvi,
    val postListLazyListState: LazyListState,
    val exploreViewModel: ExploreMvi,
    val exploreLazyListState: LazyListState,
    val profileViewModel: ProfileMainMvi,
    val profileLoggedViewModel: ProfileLoggedMvi,
    val profileLoggedLazyListState: LazyListState,
    val inboxViewModel: InboxMvi,
    val settingsViewModel: SettingsMvi,
    val settingsScrollState: ScrollState,
    val bookmarksViewModel: FilteredContentsMvi,
    val bookmarksLazyListState: LazyListState,
)
