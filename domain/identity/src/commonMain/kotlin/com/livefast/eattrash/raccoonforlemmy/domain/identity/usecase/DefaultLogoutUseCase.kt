package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.PostLastSeenDateRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.AuthRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultLogoutUseCase(
    private val identityRepository: IdentityRepository,
    private val accountRepository: AccountRepository,
    private val authRepository: AuthRepository,
    private val notificationCenter: NotificationCenter,
    private val communitySortRepository: CommunitySortRepository,
    private val communityPreferredLanguageRepository: CommunityPreferredLanguageRepository,
    private val userTagHelper: UserTagHelper,
    private val userSortRepository: UserSortRepository,
    private val postLastSeenDateRepository: PostLastSeenDateRepository,
    private val activeAccountMonitor: ActiveAccountMonitor,
) : LogoutUseCase {
    override suspend operator fun invoke() {
        authRepository.logout()
        identityRepository.clearToken()
        communitySortRepository.clear()
        communityPreferredLanguageRepository.clear()
        userSortRepository.clear()
        postLastSeenDateRepository.clear()
        userTagHelper.clear()

        val anonymousAccountId = accountRepository.getBy(username = "", instance = "")?.id
        if (anonymousAccountId != null) {
            accountRepository.setActive(anonymousAccountId, true)
        } else {
            val oldAccountId = accountRepository.getActive()?.id
            if (oldAccountId != null) {
                accountRepository.setActive(oldAccountId, false)
            }
        }
        activeAccountMonitor.syncActiveAccount()

        notificationCenter.send(NotificationCenterEvent.ResetExplore)
        notificationCenter.send(NotificationCenterEvent.ResetHome)
        notificationCenter.send(NotificationCenterEvent.Logout)
    }
}
