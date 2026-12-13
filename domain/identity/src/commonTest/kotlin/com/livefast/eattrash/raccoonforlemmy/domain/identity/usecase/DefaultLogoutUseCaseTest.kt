package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.PostLastSeenDateRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.AuthRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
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
    private val notificationCenter = mock<NotificationCenter>(MockMode.autoUnit)
    private val communitySortRepository = mock<CommunitySortRepository>(MockMode.autoUnit)
    private val communityPreferredLanguageRepository =
        mock<CommunityPreferredLanguageRepository>(MockMode.autoUnit)
    private val userTagHelper = mock<UserTagHelper>(MockMode.autoUnit)
    private val userSortRepository = mock<UserSortRepository>(MockMode.autoUnit)
    private val postLastSeenDateRepository = mock<PostLastSeenDateRepository>(MockMode.autoUnit)
    private val activeAccountMonitor = mock<ActiveAccountMonitor>(MockMode.autoUnit)
    private val sut =
        DefaultLogoutUseCase(
            identityRepository = identityRepository,
            accountRepository = accountRepository,
            authRepository = authRepository,
            notificationCenter = notificationCenter,
            communitySortRepository = communitySortRepository,
            communityPreferredLanguageRepository = communityPreferredLanguageRepository,
            userTagHelper = userTagHelper,
            userSortRepository = userSortRepository,
            postLastSeenDateRepository = postLastSeenDateRepository,
            activeAccountMonitor = activeAccountMonitor,
        )

    @Test
    fun `given anonymous account exists when execute then anonymous account is activated`() = runTest {
        everySuspend { authRepository.logout() } returns Result.success(Unit)
        val anonymousAccountId = 1L
        everySuspend {
            accountRepository.getBy("", "")
        } returns
            AccountModel(
                id = anonymousAccountId,
                instance = "",
                username = "",
                jwt = "",
            )

        sut()

        verify {
            identityRepository.clearToken()
            notificationCenter.send(ofType<NotificationCenterEvent.ResetExplore>())
            notificationCenter.send(ofType<NotificationCenterEvent.ResetHome>())
            notificationCenter.send(ofType<NotificationCenterEvent.Logout>())
        }
        verifySuspend {
            authRepository.logout()
            communitySortRepository.clear()
            communityPreferredLanguageRepository.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
            userTagHelper.clear()
            accountRepository.getBy("", "")
            accountRepository.setActive(anonymousAccountId, true)
            activeAccountMonitor.syncActiveAccount()
        }
    }

    @Test
    fun `given no anonymous account when execute then active account is deactivated`() = runTest {
        everySuspend { authRepository.logout() } returns Result.success(Unit)
        val accountId = 2L
        everySuspend {
            accountRepository.getBy("", "")
        } returns null
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                instance = "fake-instance",
                username = "fake-username",
                jwt = "fake-token",
            )

        sut()

        verify {
            identityRepository.clearToken()
            notificationCenter.send(ofType<NotificationCenterEvent.ResetExplore>())
            notificationCenter.send(ofType<NotificationCenterEvent.ResetHome>())
            notificationCenter.send(ofType<NotificationCenterEvent.Logout>())
        }
        verifySuspend {
            authRepository.logout()
            accountRepository.setActive(accountId, false)
            activeAccountMonitor.syncActiveAccount()
        }
    }
}
