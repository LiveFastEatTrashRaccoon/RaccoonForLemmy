package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginResponse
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
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultLoginUseCaseTest {
    private val authRepository = mock<AuthRepository>()
    private val apiConfigurationRepository =
        mock<ApiConfigurationRepository>(MockMode.autoUnit) {
            every { instance } returns MutableStateFlow("")
        }
    private val accountRepository = mock<AccountRepository>(MockMode.autoUnit)
    private val settingsRepository = mock<SettingsRepository>(MockMode.autoUnit)
    private val siteRepository = mock<SiteRepository>(MockMode.autoUnit)
    private val communitySortRepository = mock<CommunitySortRepository>(MockMode.autoUnit)
    private val communityPreferredLanguageRepository =
        mock<CommunityPreferredLanguageRepository>(MockMode.autoUnit)
    private val userSortRepository = mock<UserSortRepository>(MockMode.autoUnit)
    private val postLastSeenDateRepository = mock<PostLastSeenDateRepository>(MockMode.autoUnit)
    private val userTagHelper = mock<UserTagHelper>(MockMode.autoUnit)
    private val activeAccountMonitor = mock<ActiveAccountMonitor>(MockMode.autoUnit)
    private val sut =
        DefaultLoginUseCase(
            authRepository = authRepository,
            apiConfigurationRepository = apiConfigurationRepository,
            accountRepository = accountRepository,
            settingsRepository = settingsRepository,
            siteRepository = siteRepository,
            communitySortRepository = communitySortRepository,
            communityPreferredLanguageRepository = communityPreferredLanguageRepository,
            userSortRepository = userSortRepository,
            postLastSeenDateRepository = postLastSeenDateRepository,
            userTagHelper = userTagHelper,
            activeAccountMonitor = activeAccountMonitor,
        )

    @Test
    fun `given new account when execute then interactions are as expected`() = runTest {
        val accountId = 2L
        val anonymousAccountId = 1L
        val anonymousSettings = SettingsModel(theme = 2)
        everySuspend {
            authRepository.login(any(), any())
        } returns Result.success(LoginResponse("fake-token", registrationCreated = false, verifyEmailSent = true))
        everySuspend {
            siteRepository.getAccountSettings(any())
        } returns null
        everySuspend {
            siteRepository.getCurrentUser(any())
        } returns UserModel(id = 1, avatar = "fake-avatar")
        everySuspend {
            accountRepository.getBy("fake-username", "fake-instance")
        } returns null
        everySuspend {
            accountRepository.getBy("", "")
        } returns AccountModel(id = anonymousAccountId, username = "", instance = "", jwt = "")
        everySuspend {
            accountRepository.createAccount(any())
        } returns accountId
        everySuspend {
            settingsRepository.getSettings(anonymousAccountId)
        } returns anonymousSettings

        val res = sut("fake-instance", "fake-username", "fake-password")

        assertTrue(res.isSuccess)
        verify {
            apiConfigurationRepository.changeInstance("fake-instance")
        }
        verifySuspend {
            authRepository.login("fake-username", "fake-password")
            siteRepository.getAccountSettings("fake-token")
            siteRepository.getCurrentUser("fake-token")
            accountRepository.getBy("fake-username", "fake-instance")
            accountRepository.createAccount(
                matches { it.username == "fake-username" && it.avatar == "fake-avatar" },
            )
            accountRepository.getBy("", "")
            settingsRepository.getSettings(anonymousAccountId)
            settingsRepository.createSettings(anonymousSettings, accountId)
            communitySortRepository.clear()
            communityPreferredLanguageRepository.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
            userTagHelper.clear()
            accountRepository.setActive(accountId, true)
            activeAccountMonitor.syncActiveAccount()
        }
    }

    @Test
    fun `given previous existing account when execute then interactions are as expected`() = runTest {
        val accountId = 2L
        everySuspend {
            authRepository.login(any(), any())
        } returns Result.success(LoginResponse("fake-token", registrationCreated = false, verifyEmailSent = true))
        everySuspend {
            siteRepository.getAccountSettings(any())
        } returns null
        everySuspend {
            siteRepository.getCurrentUser(any())
        } returns UserModel(id = 1, avatar = "new-avatar")
        everySuspend {
            accountRepository.getBy("fake-username", "fake-instance")
        } returns
            AccountModel(
                id = accountId,
                username = "fake-username",
                instance = "fake-instance",
                jwt = "old-token",
            )

        val res = sut("fake-instance", "fake-username", "fake-password")

        assertTrue(res.isSuccess)
        verify {
            apiConfigurationRepository.changeInstance("fake-instance")
        }
        verifySuspend {
            authRepository.login("fake-username", "fake-password")
            siteRepository.getAccountSettings("fake-token")
            siteRepository.getCurrentUser("fake-token")
            accountRepository.getBy("fake-username", "fake-instance")
            accountRepository.update(id = accountId, avatar = "new-avatar", jwt = "fake-token")
            communitySortRepository.clear()
            communityPreferredLanguageRepository.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
            userTagHelper.clear()
            accountRepository.setActive(accountId, true)
            activeAccountMonitor.syncActiveAccount()
        }
        verifySuspend(VerifyMode.not) {
            accountRepository.createAccount(any())
            settingsRepository.createSettings(any(), any())
        }
    }

    @Test
    fun `given auth fails when executed then exception is thrown`() = runTest {
        val errorMessage = "fake-error-message"
        everySuspend {
            authRepository.login(any(), any())
        } returns Result.failure(Exception(errorMessage))

        val res = sut("fake-instance", "fake-username", "fake-password")

        assertTrue(res.isFailure)
        val exc = res.exceptionOrNull()
        assertEquals(errorMessage, exc?.message)
    }
}
