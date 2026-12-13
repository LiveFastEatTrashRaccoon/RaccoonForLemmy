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
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSwitchAccountUseCase(
    private val accountRepository: AccountRepository,
    private val notificationCenter: NotificationCenter,
    private val communitySortRepository: CommunitySortRepository,
    private val communityPreferredLanguageRepository: CommunityPreferredLanguageRepository,
    private val userTagHelper: UserTagHelper,
    private val userSortRepository: UserSortRepository,
    private val postLastSeenDateRepository: PostLastSeenDateRepository,
    private val activeAccountMonitor: ActiveAccountMonitor,
) : SwitchAccountUseCase {
    override suspend fun invoke(account: AccountModel) {
        val accountId = account.id
        val jwt = account.jwt
        val instance = account.instance
        val oldActiveAccountId = accountRepository.getActive()?.id.takeIf { it != accountId }
        if (accountId == null || jwt.isEmpty() || instance.isEmpty() || oldActiveAccountId == null) {
            return
        }

        communitySortRepository.clear()
        userSortRepository.clear()
        postLastSeenDateRepository.clear()
        communityPreferredLanguageRepository.clear()
        userTagHelper.clear()

        accountRepository.setActive(accountId, true)
        activeAccountMonitor.syncActiveAccount()

        notificationCenter.send(NotificationCenterEvent.Logout)
    }
}
