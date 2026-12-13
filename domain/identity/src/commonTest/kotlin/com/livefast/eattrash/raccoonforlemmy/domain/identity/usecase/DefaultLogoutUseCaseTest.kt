package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.PostLastSeenDateRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.AuthRepository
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

class DefaultLogoutUseCaseTest {
    private val identityRepository = mock<IdentityRepository>(MockMode.autoUnit)
    private val accountRepository = mock<AccountRepository>(MockMode.autoUnit)
    private val authRepository = mock<AuthRepository>(MockMode.autoUnit)
    private val settingsRepository = mock<SettingsRepository>(MockMode.autoUnit)
    private val notificationCenter = mock<NotificationCenter>(MockMode.autoUnit)
    private val communitySortRepository = mock<CommunitySortRepository>(MockMode.autoUnit)
    private val lemmyValueCache = mock<LemmyValueCache>(MockMode.autoUnit)
    private val userSortRepository = mock<UserSortRepository>(MockMode.autoUnit)
    private val postLastSeenDateRepository = mock<PostLastSeenDateRepository>(MockMode.autoUnit)
    private val bottomNavItemsRepository =
        mock<BottomNavItemsRepository>(MockMode.autoUnit) {
            everySuspend { get(accountId = any()) } returns BottomNavItemsRepository.DEFAULT_ITEMS
        }
    private val userTagHelper = mock<UserTagHelper>(MockMode.autoUnit)
    private val sut =
        DefaultLogoutUseCase(
            identityRepository = identityRepository,
            accountRepository = accountRepository,
            authRepository = authRepository,
            settingsRepository = settingsRepository,
            notificationCenter = notificationCenter,
            communitySortRepository = communitySortRepository,
            bottomNavItemsRepository = bottomNavItemsRepository,
            lemmyValueCache = lemmyValueCache,
            userTagHelper = userTagHelper,
            userSortRepository = userSortRepository,
            postLastSeenDateRepository = postLastSeenDateRepository,
        )

    @Test
    fun `given success when execute then interactions are as expected`() = runTest {
        everySuspend { authRepository.logout() } returns Result.success(Unit)
        val accountId = 1L
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                instance = "fake-instance",
                username = "fake-username",
                jwt = "fake-token",
            )
        val anonymousSettings = SettingsModel()
        everySuspend {
            settingsRepository.getSettings(any())
        } returns anonymousSettings

        sut()

        verify {
            notificationCenter.send(ofType<NotificationCenterEvent.ResetHome>())
            notificationCenter.send(ofType<NotificationCenterEvent.ResetExplore>())
            notificationCenter.send(ofType<NotificationCenterEvent.Logout>())
            identityRepository.clearToken()
            settingsRepository.changeCurrentSettings(anonymousSettings)
        }
        verifySuspend {
            authRepository.logout()
            accountRepository.setActive(accountId, false)
            userTagHelper.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
        }
    }
}
