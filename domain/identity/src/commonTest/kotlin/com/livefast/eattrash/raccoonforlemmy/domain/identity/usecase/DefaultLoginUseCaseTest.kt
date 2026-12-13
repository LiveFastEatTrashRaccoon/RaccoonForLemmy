package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginResponse
import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunitySortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.PostLastSeenDateRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserSortRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase.CreateSpecialTagsUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.AuthRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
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
    private val identityRepository = mock<IdentityRepository>(MockMode.autoUnit)
    private val accountRepository = mock<AccountRepository>(MockMode.autoUnit)
    private val settingsRepository = mock<SettingsRepository>(MockMode.autoUnit)
    private val siteRepository = mock<SiteRepository>(MockMode.autoUnit)
    private val communitySortRepository = mock<CommunitySortRepository>(MockMode.autoUnit)
    private val communityPreferredLanguageRepository =
        mock<CommunityPreferredLanguageRepository>(MockMode.autoUnit)
    private val userSortRepository = mock<UserSortRepository>(MockMode.autoUnit)
    private val postLastSeenDateRepository = mock<PostLastSeenDateRepository>(MockMode.autoUnit)
    private val bottomNavItemsRepository =
        mock<BottomNavItemsRepository>(MockMode.autoUnit) {
            everySuspend { get(accountId = any()) } returns BottomNavItemsRepository.DEFAULT_ITEMS
        }
    private val lemmyValueCache = mock<LemmyValueCache>(MockMode.autoUnit)
    private val createSpecialTagsUseCase = mock<CreateSpecialTagsUseCase>(MockMode.autoUnit)
    private val sut =
        DefaultLoginUseCase(
            authRepository = authRepository,
            apiConfigurationRepository = apiConfigurationRepository,
            identityRepository = identityRepository,
            accountRepository = accountRepository,
            settingsRepository = settingsRepository,
            siteRepository = siteRepository,
            communitySortRepository = communitySortRepository,
            communityPreferredLanguageRepository = communityPreferredLanguageRepository,
            bottomNavItemsRepository = bottomNavItemsRepository,
            lemmyValueCache = lemmyValueCache,
            createSpecialTagsUseCase = createSpecialTagsUseCase,
            userSortRepository = userSortRepository,
            postLastSeenDateRepository = postLastSeenDateRepository,
        )

    @Test
    fun `given new account when execute then interactions are as expected`() = runTest {
        val accountId = 1L
        val anonymousSettings = SettingsModel()
        everySuspend {
            authRepository.login(any(), any())
        } returns Result.success(LoginResponse("fake-token", registrationCreated = false, verifyEmailSent = true))
        everySuspend {
            siteRepository.getAccountSettings(any())
        } returns null
        everySuspend {
            accountRepository.getBy(any(), any())
        } returns null
        everySuspend {
            accountRepository.getActive()
        } returns null
        everySuspend {
            accountRepository.createAccount(any())
        } returns accountId
        everySuspend {
            settingsRepository.getSettings(any())
        } returns anonymousSettings

        val res = sut("fake-instance", "fake-username", "fake-password")

        assertTrue(res.isSuccess)
        verify {
            apiConfigurationRepository.changeInstance("fake-instance")
            settingsRepository.changeCurrentSettings(anonymousSettings)
        }
        verifySuspend {
            authRepository.login("fake-username", "fake-password")
            siteRepository.getAccountSettings("fake-token")
            accountRepository.getBy("fake-username", "fake-instance")
            accountRepository.createAccount(
                matches { it.username == "fake-username" },
            )
            accountRepository.setActive(accountId, true)
            settingsRepository.createSettings(anonymousSettings, accountId)
            communitySortRepository.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
        }
    }

    @Test
    fun `given previous different account when execute then interactions are as expected`() = runTest {
        val accountId = 2L
        val oldAccountId = 1L
        val anonymousSettings = SettingsModel()
        everySuspend {
            authRepository.login(any(), any())
        } returns Result.success(LoginResponse("fake-token", registrationCreated = false, verifyEmailSent = true))
        everySuspend {
            siteRepository.getAccountSettings(any())
        } returns null
        everySuspend {
            accountRepository.getBy(any(), any())
        } returns null
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = oldAccountId,
                username = "old-username",
                instance = "old-instance",
                jwt = "old-token",
            )
        everySuspend {
            accountRepository.createAccount(any())
        } returns accountId
        everySuspend {
            settingsRepository.getSettings(any())
        } returns anonymousSettings

        val res = sut("fake-instance", "fake-username", "fake-password")

        assertTrue(res.isSuccess)
        verify {
            apiConfigurationRepository.changeInstance("fake-instance")
            settingsRepository.changeCurrentSettings(anonymousSettings)
        }
        verifySuspend {
            authRepository.login("fake-username", "fake-password")
            siteRepository.getAccountSettings("fake-token")
            accountRepository.getBy("fake-username", "fake-instance")
            accountRepository.createAccount(
                matches { it.username == "fake-username" },
            )
            accountRepository.setActive(oldAccountId, false)
            accountRepository.setActive(accountId, true)
            settingsRepository.createSettings(anonymousSettings, accountId)
            communitySortRepository.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
        }
    }

    @Test
    fun `given previous existing account when execute then interactions are as expected`() = runTest {
        val accountId = 2L
        val oldSettings = SettingsModel(id = 1)
        everySuspend {
            authRepository.login(any(), any())
        } returns Result.success(LoginResponse("fake-token", registrationCreated = false, verifyEmailSent = true))
        everySuspend {
            siteRepository.getAccountSettings(any())
        } returns null
        everySuspend {
            accountRepository.getBy(any(), any())
        } returns
            AccountModel(
                id = accountId,
                username = "old-username",
                instance = "old-instance",
                jwt = "old-token",
            )
        everySuspend {
            accountRepository.getActive()
        } returns null
        everySuspend {
            accountRepository.createAccount(any())
        } returns accountId
        everySuspend {
            settingsRepository.getSettings(accountId)
        } returns oldSettings

        val res = sut("fake-instance", "fake-username", "fake-password")

        assertTrue(res.isSuccess)
        verify {
            apiConfigurationRepository.changeInstance("fake-instance")
            settingsRepository.changeCurrentSettings(oldSettings)
        }
        verifySuspend {
            authRepository.login("fake-username", "fake-password")
            siteRepository.getAccountSettings("fake-token")
            accountRepository.getBy("fake-username", "fake-instance")
            accountRepository.setActive(accountId, true)
            communitySortRepository.clear()
            communityPreferredLanguageRepository.clear()
            userSortRepository.clear()
            postLastSeenDateRepository.clear()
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
