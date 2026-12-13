package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DomainBlocklistRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.StopWordRepository
import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DefaultSetupAnonymousAccountUseCaseTest {
    private val accountRepository = mock<AccountRepository>(MockMode.autoUnit)
    private val settingsRepository = mock<SettingsRepository>(MockMode.autoUnit)
    private val bottomNavItemsRepository =
        mock<BottomNavItemsRepository>(MockMode.autoUnit) {
            everySuspend { get(null) } returns BottomNavItemsRepository.DEFAULT_ITEMS
        }
    private val stopWordRepository =
        mock<StopWordRepository>(MockMode.autoUnit) {
            everySuspend { get(null) } returns emptyList()
        }
    private val domainBlocklistRepository =
        mock<DomainBlocklistRepository>(MockMode.autoUnit) {
            everySuspend { get(null) } returns emptyList()
        }
    private val keyStore =
        mock<TemporaryKeyStore>(MockMode.autoUnit) {
            everySuspend { containsKey(any()) } returns false
        }

    private val sut =
        DefaultSetupAnonymousAccountUseCase(
            accountRepository = accountRepository,
            settingsRepository = settingsRepository,
            bottomNavItemsRepository = bottomNavItemsRepository,
            stopWordRepository = stopWordRepository,
            domainBlocklistRepository = domainBlocklistRepository,
            keyStore = keyStore,
        )

    @Test
    fun `given fresh install when invoke then anonymous account is created and activated`() = runTest {
        val anonymousId = 1L
        everySuspend { accountRepository.getBy("", "") } returns null
        everySuspend { accountRepository.createAccount(any()) } returns anonymousId
        everySuspend { accountRepository.getActive() } returns null

        sut()

        verifySuspend {
            accountRepository.createAccount(
                matches { it.username.isEmpty() && it.instance.isEmpty() && it.jwt.isEmpty() },
            )
            settingsRepository.createSettings(
                settings = SettingsModel(),
                accountId = anonymousId,
            )
            accountRepository.setActive(anonymousId, true)
        }
        verifySuspend(VerifyMode.not) {
            bottomNavItemsRepository.update(any(), any())
            stopWordRepository.update(any(), any())
            domainBlocklistRepository.update(any(), any())
        }
    }

    @Test
    fun `given existing logged account when invoke then anonymous account does not override active account`() =
        runTest {
            val anonymousId = 2L
            val loggedAccount = AccountModel(id = 1L, username = "alice", instance = "lemmy.world", jwt = "jwt")
            everySuspend { accountRepository.getBy("", "") } returns null
            everySuspend { accountRepository.createAccount(any()) } returns anonymousId
            everySuspend { accountRepository.getActive() } returns loggedAccount

            sut()

            verifySuspend {
                accountRepository.createAccount(any())
                settingsRepository.createSettings(SettingsModel(), anonymousId)
            }
            verifySuspend(VerifyMode.not) {
                accountRepository.setActive(any(), any())
            }
        }

    @Test
    fun `given legacy settings and auxiliary data when invoke then data is migrated and cleaned up`() = runTest {
        val anonymousId = 1L
        val customBottomNav = listOf(TabNavigationSection.Home, TabNavigationSection.Explore)
        val legacyStopWords = listOf("spam", "spoiler")
        val legacyBlockedDomains = listOf("example.com")
        everySuspend { accountRepository.getBy("", "") } returns null
        everySuspend { accountRepository.createAccount(any()) } returns anonymousId
        everySuspend { accountRepository.getActive() } returns null
        everySuspend { bottomNavItemsRepository.get(null) } returns customBottomNav
        everySuspend { stopWordRepository.get(null) } returns legacyStopWords
        everySuspend { domainBlocklistRepository.get(null) } returns legacyBlockedDomains
        everySuspend { keyStore.containsKey(any()) } calls { args ->
            val key = args.arg<String>(0)
            key == "uiTheme" || key == "customPrimaryColor"
        }
        everySuspend { keyStore.get(any(), any<Int>()) } calls { args ->
            val key = args.arg<String>(0)
            val default = args.arg<Int>(1)
            when (key) {
                "uiTheme" -> 2
                "customPrimaryColor" -> 0x123456
                else -> default
            }
        }
        everySuspend { keyStore.get(any(), any<Float>()) } calls { args -> args.arg<Float>(1) }
        everySuspend { keyStore.get(any(), any<Long>()) } calls { args -> args.arg<Long>(1) }
        everySuspend { keyStore.get(any(), any<Boolean>()) } calls { args ->
            val key = args.arg<String>(0)
            val default = args.arg<Boolean>(1)
            when (key) {
                "includeNsfw" -> true
                else -> default
            }
        }
        everySuspend { keyStore.get(any(), any<String>()) } calls { args ->
            val key = args.arg<String>(0)
            val default = args.arg<String>(1)
            when (key) {
                "locale" -> "it"
                else -> default
            }
        }

        sut()

        verifySuspend {
            settingsRepository.createSettings(
                settings =
                matches {
                    it.theme == 2 &&
                        it.customSeedColor == 0x123456 &&
                        it.includeNsfw &&
                        it.locale == "it"
                },
                accountId = anonymousId,
            )
            keyStore.remove("uiTheme")
            keyStore.remove("customPrimaryColor")
            bottomNavItemsRepository.update(anonymousId, customBottomNav)
            stopWordRepository.update(anonymousId, legacyStopWords)
            domainBlocklistRepository.update(anonymousId, legacyBlockedDomains)
            accountRepository.setActive(anonymousId, true)
        }
        verifySuspend(VerifyMode.not) {
            keyStore.remove("enableAlternateMarkdownRendering")
        }
    }

    @Test
    fun `given existing anonymous account with settings when invoke then no duplicate is created`() = runTest {
        val anonymousAccount = AccountModel(id = 1L, username = "", instance = "", jwt = "")
        everySuspend { accountRepository.getBy("", "") } returns anonymousAccount
        everySuspend { settingsRepository.getSettings(1L) } returns SettingsModel(id = 10L)
        everySuspend { accountRepository.getActive() } returns anonymousAccount

        sut()

        verifySuspend(VerifyMode.not) {
            accountRepository.createAccount(any())
            settingsRepository.createSettings(any(), any())
            accountRepository.setActive(any(), any())
        }
    }

    @Test
    fun `given existing anonymous account without settings when invoke then default settings are created`() = runTest {
        val anonymousAccount = AccountModel(id = 1L, username = "", instance = "", jwt = "")
        everySuspend { accountRepository.getBy("", "") } returns anonymousAccount
        everySuspend { settingsRepository.getSettings(1L) } returns SettingsModel(id = null)
        everySuspend { accountRepository.getActive() } returns anonymousAccount

        sut()

        verifySuspend {
            settingsRepository.createSettings(SettingsModel(), 1L)
        }
        verifySuspend(VerifyMode.not) {
            accountRepository.createAccount(any())
        }
    }
}
