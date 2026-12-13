package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.PostLastSeenDateRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.ofType
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DefaultSwitchAccountUseCaseTest {
    private val identityRepository = mock<IdentityRepository>(MockMode.autoUnit)
    private val accountRepository = mock<AccountRepository>(MockMode.autoUnit)
    private val settingsRepository = mock<SettingsRepository>(MockMode.autoUnit)
    private val apiConfigurationRepository = mock<ApiConfigurationRepository>(MockMode.autoUnit)
    private val notificationCenter = mock<NotificationCenter>(MockMode.autoUnit)
    private val communitySortRepository = mock<CommunitySortRepository>(MockMode.autoUnit)
    private val communityPreferredLanguageRepository =
        mock<CommunityPreferredLanguageRepository>(MockMode.autoUnit)
    private val userSortRepository = mock<UserSortRepository>(MockMode.autoUnit)
    private val postLastSeenDateRepository = mock<PostLastSeenDateRepository>(MockMode.autoUnit)
    private val lemmyValueCache = mock<LemmyValueCache>(MockMode.autoUnit)
    private val bottomNavItemsRepository =
        mock<BottomNavItemsRepository>(MockMode.autoUnit) {
            everySuspend { get(accountId = any()) } returns BottomNavItemsRepository.DEFAULT_ITEMS
        }
    private val userTagHelper = mock<UserTagHelper>(MockMode.autoUnit)
    private val sut =
        DefaultSwitchAccountUseCase(
            identityRepository = identityRepository,
            accountRepository = accountRepository,
            apiConfigurationRepository = apiConfigurationRepository,
            settingsRepository = settingsRepository,
            notificationCenter = notificationCenter,
            communitySortRepository = communitySortRepository,
            communityPreferredLanguageRepository = communityPreferredLanguageRepository,
            bottomNavItemsRepository = bottomNavItemsRepository,
            lemmyValueCache = lemmyValueCache,
            userTagHelper = userTagHelper,
            userSortRepository = userSortRepository,
            postLastSeenDateRepository = postLastSeenDateRepository,
        )

    @Test
    fun `when execute then interactions are as expected`() = runTest {
        val accountId = 2L
        val oldAccountId = 1L
        val newAccount =
            AccountModel(
                id = accountId,
                username = "new-username",
                instance = "new-instance",
                jwt = "new-token",
            )
        val oldAccount =
            AccountModel(
                id = oldAccountId,
                username = "old-username",
                instance = "old-instance",
                jwt = "old-token",
            )
        val oldSettings = SettingsModel(id = 1)
        val newSettings = SettingsModel(id = 2)
        everySuspend {
            accountRepository.getBy(any(), any())
        } returns null
        everySuspend {
            accountRepository.getActive()
        } returns oldAccount
        everySuspend {
            settingsRepository.getSettings(oldAccountId)
        } returns oldSettings
        everySuspend {
            settingsRepository.getSettings(accountId)
        } returns newSettings

        sut(newAccount)

        verify {
            settingsRepository.changeCurrentSettings(newSettings)
            notificationCenter.send(ofType<NotificationCenterEvent.Logout>())
            identityRepository.storeToken("new-token")
            apiConfigurationRepository.changeInstance("new-instance")
        }
        verifySuspend {
            accountRepository.setActive(oldAccountId, false)
            accountRepository.setActive(accountId, true)
            settingsRepository.getSettings(accountId)
            communitySortRepository.clear()
            communityPreferredLanguageRepository.clear()
            identityRepository.refreshLoggedState()
            userTagHelper.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
        }
    }
}
