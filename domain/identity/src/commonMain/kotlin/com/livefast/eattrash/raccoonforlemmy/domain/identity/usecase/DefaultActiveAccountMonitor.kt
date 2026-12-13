@file:Suppress("UnusedImport")

package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import androidx.compose.ui.graphics.toArgb
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.AppColorRepository
import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toInts
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase.CreateSpecialTagsUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultActiveAccountMonitor(
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    private val appColorRepository: AppColorRepository,
    private val apiConfigurationRepository: ApiConfigurationRepository,
    private val identityRepository: IdentityRepository,
    private val bottomNavItemsRepository: BottomNavItemsRepository,
    private val lemmyValueCache: LemmyValueCache,
    private val createSpecialTagsUseCase: CreateSpecialTagsUseCase,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ActiveAccountMonitor {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val startMutex = Mutex()
    private val processMutex = Mutex()
    private var started = false
    private var lastProcessedKey: Pair<Long?, String>? = null

    override val isReady = MutableStateFlow(false)

    override fun start() {
        scope.launch {
            val shouldStart =
                startMutex.withLock {
                    if (started) {
                        false
                    } else {
                        started = true
                        true
                    }
                }
            if (!shouldStart) {
                return@launch
            }

            accountRepository
                .observeActive()
                .distinctUntilChangedBy { account -> account?.let { it.id to it.jwt } }
                .onEach { account ->
                    process(account = account, force = false)
                }.launchIn(this)
        }
    }

    override suspend fun syncActiveAccount() {
        val account = accountRepository.getActive()
        process(account = account, force = false)
    }

    override suspend fun forceRefresh() {
        val account = accountRepository.getActive()
        process(account = account, force = true)
    }

    private suspend fun process(account: AccountModel?, force: Boolean) {
        processMutex.withLock {
            val resolvedAccount = account ?: accountRepository.getBy(username = "", instance = "")
            val key = resolvedAccount?.let { it.id to it.jwt }
            if (!force && isReady.value && lastProcessedKey == key) {
                return
            }
            lastProcessedKey = key

            applyLocalAccountState(resolvedAccount)
            isReady.update { true }

            refreshRemoteAccountState(resolvedAccount)
        }
    }

    private suspend fun applyLocalAccountState(account: AccountModel?) {
        val accountId = account?.id
        if (account != null && !account.isAnonymous && account.instance.isNotEmpty()) {
            apiConfigurationRepository.changeInstance(account.instance)
        }

        if (accountId != null) {
            val settings = settingsRepository.getSettings(accountId)
            val seedColor =
                if (settings.randomThemeColor) {
                    appColorRepository
                        .getRandomColor()
                        .toColor()
                        .toArgb()
                } else {
                    settings.customSeedColor
                }
            settingsRepository.changeCurrentSettings(settings.copy(customSeedColor = seedColor))

            val bottomBarSections = bottomNavItemsRepository.get(accountId)
            settingsRepository.changeCurrentBottomBarSections(bottomBarSections.toInts())
        }

        if (account == null || account.isAnonymous) {
            identityRepository.clearToken()
        } else {
            identityRepository.storeToken(account.jwt)
        }
    }

    private suspend fun refreshRemoteAccountState(account: AccountModel?) {
        val auth = account?.jwt?.takeIf { it.isNotEmpty() }
        if (auth != null) {
            safeCall {
                identityRepository.refreshLoggedState()
            }
        }
        safeCall {
            lemmyValueCache.refresh(auth)
        }
        safeCall {
            createSpecialTagsUseCase()
        }
    }

    private suspend inline fun safeCall(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            // ignore non-cancellation errors so monitoring continues
        }
    }
}
