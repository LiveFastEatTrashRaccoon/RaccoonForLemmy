package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.PostLastSeenDateRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.AuthRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.AccountSettingsModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultLoginUseCase(
    private val authRepository: AuthRepository,
    private val apiConfigurationRepository: ApiConfigurationRepository,
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    private val siteRepository: SiteRepository,
    private val communitySortRepository: CommunitySortRepository,
    private val communityPreferredLanguageRepository: CommunityPreferredLanguageRepository,
    private val userSortRepository: UserSortRepository,
    private val postLastSeenDateRepository: PostLastSeenDateRepository,
    private val userTagHelper: UserTagHelper,
    private val activeAccountMonitor: ActiveAccountMonitor,
) : LoginUseCase {
    override suspend operator fun invoke(
        instance: String,
        username: String,
        password: String,
        totp2faToken: String?,
    ): Result<Unit> {
        val oldInstance = apiConfigurationRepository.instance.value
        apiConfigurationRepository.changeInstance(instance)

        val response =
            authRepository.login(
                username = username,
                password = password,
                totp2faToken = totp2faToken,
            )
        return response.mapCatching {
            if (it.error != null) {
                error("$instance says: ${it.error}")
            }

            val auth = it.token
            if (auth == null) {
                apiConfigurationRepository.changeInstance(oldInstance)
                error("Unable to log in")
            }

            val accountSettings = siteRepository.getAccountSettings(auth)
            val avatar = siteRepository.getCurrentUser(auth)?.avatar

            val existing = accountRepository.getBy(username = username, instance = instance)
            val accountId =
                if (existing == null) {
                    createAccountWithInitialSettings(
                        username = username,
                        instance = instance,
                        auth = auth,
                        avatar = avatar,
                        accountSettings = accountSettings,
                    )
                } else {
                    val existingId = existing.id ?: 0
                    accountRepository.update(
                        id = existingId,
                        avatar = avatar,
                        jwt = auth,
                    )
                    existingId
                }

            communitySortRepository.clear()
            communityPreferredLanguageRepository.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
            userTagHelper.clear()

            accountRepository.setActive(accountId, true)
            activeAccountMonitor.syncActiveAccount()
        }
    }

    private suspend fun createAccountWithInitialSettings(
        username: String,
        instance: String,
        auth: String,
        avatar: String?,
        accountSettings: AccountSettingsModel?,
    ): Long {
        val account =
            AccountModel(
                username = username,
                instance = instance,
                jwt = auth,
                avatar = avatar,
            )
        val newAccountId = accountRepository.createAccount(account)
        val anonymousAccountId = accountRepository.getBy(username = "", instance = "")?.id
        val baseSettings =
            if (anonymousAccountId != null) {
                settingsRepository.getSettings(anonymousAccountId)
            } else {
                SettingsModel()
            }
        val initialSettings =
            baseSettings.copy(
                showScores = accountSettings?.showScores ?: true,
                includeNsfw = accountSettings?.showNsfw ?: false,
                voteFormat = accountSettings.toVoteFormat(),
            )
        settingsRepository.createSettings(
            settings = initialSettings,
            accountId = newAccountId,
        )
        return newAccountId
    }
}

private fun AccountSettingsModel?.toVoteFormat(): VoteFormat = this?.let { settings ->
    val showPercentage = settings.showUpVotePercentage == true
    val separate =
        settings.showUpVotes == true &&
            settings.showDownVotes == true &&
            settings.showScores == false
    val hidden =
        settings.showUpVotes == false &&
            settings.showDownVotes == false &&
            settings.showScores == false
    when {
        showPercentage -> VoteFormat.Percentage
        separate -> VoteFormat.Separated
        hidden -> VoteFormat.Hidden
        else -> VoteFormat.Aggregated
    }
} ?: VoteFormat.Aggregated
