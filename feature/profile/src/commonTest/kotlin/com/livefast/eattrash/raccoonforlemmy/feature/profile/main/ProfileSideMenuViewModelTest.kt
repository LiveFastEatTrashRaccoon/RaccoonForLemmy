package com.livefast.eattrash.raccoonforlemmy.feature.profile.main

import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toInt
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.feature.profile.menu.ProfileSideMenuViewModel
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSideMenuViewModelTest {
    private val settingsRepository =
        mock<SettingsRepository> {
            every { currentBottomBarSections } returns
                MutableStateFlow(
                    listOf(
                        TabNavigationSection.Home.toInt(),
                        TabNavigationSection.Explore.toInt(),
                        TabNavigationSection.Inbox.toInt(),
                        TabNavigationSection.Profile.toInt(),
                    ),
                )
        }
    private val lemmyValueCache =
        mock<LemmyValueCache> {
            every { isCurrentUserModerator } returns MutableStateFlow(false)
            every { isCurrentUserAdmin } returns MutableStateFlow(false)
            every { isCommunityCreationAdminOnly } returns MutableStateFlow(false)
        }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `given not mod community not restricted default bottom bar items when initialized then state is as expected`() =
        runTest {
            val sut =
                ProfileSideMenuViewModel(
                    settingsRepository = settingsRepository,
                    lemmyValueCache = lemmyValueCache,
                )

            assertTrue(sut.uiState.value.isBookmarksVisible)
            assertTrue(sut.uiState.value.canCreateCommunity)
            assertFalse(sut.uiState.value.isModerator)
        }
}
