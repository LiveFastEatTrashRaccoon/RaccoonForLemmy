package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.PostLastSeenDateRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.ofType
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DefaultSwitchAccountUseCaseTest {
    private val accountRepository = mock<AccountRepository>(MockMode.autoUnit)
    private val notificationCenter = mock<NotificationCenter>(MockMode.autoUnit)
    private val communitySortRepository = mock<CommunitySortRepository>(MockMode.autoUnit)
    private val communityPreferredLanguageRepository =
        mock<CommunityPreferredLanguageRepository>(MockMode.autoUnit)
    private val userTagHelper = mock<UserTagHelper>(MockMode.autoUnit)
    private val userSortRepository = mock<UserSortRepository>(MockMode.autoUnit)
    private val postLastSeenDateRepository = mock<PostLastSeenDateRepository>(MockMode.autoUnit)
    private val activeAccountMonitor = mock<ActiveAccountMonitor>(MockMode.autoUnit)
    private val sut =
        DefaultSwitchAccountUseCase(
            accountRepository = accountRepository,
            notificationCenter = notificationCenter,
            communitySortRepository = communitySortRepository,
            communityPreferredLanguageRepository = communityPreferredLanguageRepository,
            userTagHelper = userTagHelper,
            userSortRepository = userSortRepository,
            postLastSeenDateRepository = postLastSeenDateRepository,
            activeAccountMonitor = activeAccountMonitor,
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
        everySuspend {
            accountRepository.getActive()
        } returns oldAccount

        sut(newAccount)

        verify {
            notificationCenter.send(ofType<NotificationCenterEvent.Logout>())
        }
        verifySuspend {
            communitySortRepository.clear()
            communityPreferredLanguageRepository.clear()
            userTagHelper.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
            accountRepository.setActive(accountId, true)
            activeAccountMonitor.syncActiveAccount()
        }
    }

    @Test
    fun `given same active account when execute then nothing happens`() = runTest {
        val accountId = 2L
        val account =
            AccountModel(
                id = accountId,
                username = "username",
                instance = "instance",
                jwt = "token",
            )
        everySuspend {
            accountRepository.getActive()
        } returns account

        sut(account)

        verifySuspend(VerifyMode.not) {
            accountRepository.setActive(any(), any())
            activeAccountMonitor.syncActiveAccount()
        }
    }
}
