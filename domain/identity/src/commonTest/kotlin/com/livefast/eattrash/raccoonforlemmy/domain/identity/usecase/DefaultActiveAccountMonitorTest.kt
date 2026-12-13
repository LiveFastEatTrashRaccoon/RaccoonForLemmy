package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import androidx.compose.ui.graphics.toArgb
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.AppColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.AppColorRepository
import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toInts
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase.CreateSpecialTagsUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultActiveAccountMonitorTest {
    private val activeAccountFlow = MutableStateFlow<AccountModel?>(null)
    private val accountRepository =
        mock<AccountRepository>(MockMode.autoUnit) {
            every { observeActive() } returns activeAccountFlow
        }
    private val settingsRepository = mock<SettingsRepository>(MockMode.autoUnit)
    private val appColorRepository =
        mock<AppColorRepository>(MockMode.autoUnit) {
            every { getRandomColor() } returns AppColor.Blue
        }
    private val apiConfigurationRepository = mock<ApiConfigurationRepository>(MockMode.autoUnit)
    private val identityRepository = mock<IdentityRepository>(MockMode.autoUnit)
    private val bottomNavItemsRepository =
        mock<BottomNavItemsRepository>(MockMode.autoUnit) {
            everySuspend { get(any()) } returns BottomNavItemsRepository.DEFAULT_ITEMS
        }
    private val lemmyValueCache = mock<LemmyValueCache>(MockMode.autoUnit)
    private val createSpecialTagsUseCase = mock<CreateSpecialTagsUseCase>(MockMode.autoUnit)

    private fun createSut(dispatcher: CoroutineDispatcher) = DefaultActiveAccountMonitor(
        accountRepository = accountRepository,
        settingsRepository = settingsRepository,
        appColorRepository = appColorRepository,
        apiConfigurationRepository = apiConfigurationRepository,
        identityRepository = identityRepository,
        bottomNavItemsRepository = bottomNavItemsRepository,
        lemmyValueCache = lemmyValueCache,
        createSpecialTagsUseCase = createSpecialTagsUseCase,
        dispatcher = dispatcher,
    )

    @Test
    fun `given anonymous account active when start then local and remote state are synced`() = runTest {
        val anonymous = AccountModel(id = 1L, username = "", instance = "", jwt = "")
        val settings = SettingsModel(id = 10L, randomThemeColor = false, customSeedColor = 123)
        activeAccountFlow.value = anonymous
        everySuspend { settingsRepository.getSettings(1L) } returns settings

        val sut = createSut(UnconfinedTestDispatcher(testScheduler))
        sut.start()

        assertTrue(sut.isReady.value)
        verify {
            settingsRepository.changeCurrentSettings(settings)
            settingsRepository.changeCurrentBottomBarSections(BottomNavItemsRepository.DEFAULT_ITEMS.toInts())
            identityRepository.clearToken()
        }
        verify(VerifyMode.not) {
            apiConfigurationRepository.changeInstance(any())
            identityRepository.storeToken(any())
        }
        verifySuspend {
            lemmyValueCache.refresh(null)
            createSpecialTagsUseCase()
        }
        verifySuspend(VerifyMode.not) {
            identityRepository.refreshLoggedState()
        }
    }

    @Test
    fun `given logged account active when start then instance token and remote state are synced`() = runTest {
        val account = AccountModel(id = 2L, username = "alice", instance = "lemmy.world", jwt = "jwt-token")
        val settings = SettingsModel(id = 20L, randomThemeColor = false)
        activeAccountFlow.value = account
        everySuspend { settingsRepository.getSettings(2L) } returns settings

        val sut = createSut(UnconfinedTestDispatcher(testScheduler))
        sut.start()

        assertTrue(sut.isReady.value)
        verify {
            apiConfigurationRepository.changeInstance("lemmy.world")
            settingsRepository.changeCurrentSettings(settings)
            identityRepository.storeToken("jwt-token")
        }
        verifySuspend {
            identityRepository.refreshLoggedState()
            lemmyValueCache.refresh("jwt-token")
            createSpecialTagsUseCase()
        }
    }

    @Test
    fun `given random theme color enabled when syncActiveAccount then random color is applied`() = runTest {
        val account = AccountModel(id = 1L, username = "", instance = "", jwt = "")
        val settings = SettingsModel(id = 10L, randomThemeColor = true, customSeedColor = null)
        everySuspend { accountRepository.getActive() } returns account
        everySuspend { settingsRepository.getSettings(1L) } returns settings

        val sut = createSut(UnconfinedTestDispatcher(testScheduler))
        sut.syncActiveAccount()

        val expectedColor = AppColor.Blue.toColor().toArgb()
        verify {
            settingsRepository.changeCurrentSettings(settings.copy(customSeedColor = expectedColor))
        }
    }

    @Test
    fun `given same account already synced when syncActiveAccount called again then work is deduplicated`() = runTest {
        val account = AccountModel(id = 1L, username = "", instance = "", jwt = "")
        val settings = SettingsModel(id = 10L, randomThemeColor = false)
        everySuspend { accountRepository.getActive() } returns account
        everySuspend { settingsRepository.getSettings(1L) } returns settings

        val sut = createSut(UnconfinedTestDispatcher(testScheduler))
        sut.syncActiveAccount()
        sut.syncActiveAccount()

        verifySuspend(VerifyMode.exactly(1)) {
            settingsRepository.getSettings(1L)
            lemmyValueCache.refresh(null)
        }
    }

    @Test
    fun `given already synced account when forceRefresh then state is re-applied`() = runTest {
        val account = AccountModel(id = 1L, username = "", instance = "", jwt = "")
        val settings = SettingsModel(id = 10L, randomThemeColor = false)
        everySuspend { accountRepository.getActive() } returns account
        everySuspend { settingsRepository.getSettings(1L) } returns settings

        val sut = createSut(UnconfinedTestDispatcher(testScheduler))
        sut.syncActiveAccount()
        sut.forceRefresh()

        verifySuspend(VerifyMode.exactly(2)) {
            settingsRepository.getSettings(1L)
            lemmyValueCache.refresh(null)
        }
    }

    @Test
    fun `given remote refresh fails when syncActiveAccount then isReady is true and error is swallowed`() = runTest {
        val account = AccountModel(id = 2L, username = "alice", instance = "lemmy.world", jwt = "jwt-token")
        val settings = SettingsModel(id = 20L, randomThemeColor = false)
        everySuspend { accountRepository.getActive() } returns account
        everySuspend { settingsRepository.getSettings(2L) } returns settings
        everySuspend { identityRepository.refreshLoggedState() } throws RuntimeException("network error")
        everySuspend { lemmyValueCache.refresh(any()) } throws RuntimeException("cache error")

        val sut = createSut(UnconfinedTestDispatcher(testScheduler))
        sut.syncActiveAccount()

        assertTrue(sut.isReady.value)
        verifySuspend {
            createSpecialTagsUseCase()
        }
    }
}
