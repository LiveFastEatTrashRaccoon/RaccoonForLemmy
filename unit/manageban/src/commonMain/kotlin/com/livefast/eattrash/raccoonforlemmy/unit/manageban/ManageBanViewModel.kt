package com.livefast.eattrash.raccoonforlemmy.unit.manageban

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DomainBlocklistRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.StopWordRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.AccountBansModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.InstanceModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.removeMatching
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class ManageBanViewModel(
    private val identityRepository: IdentityRepository,
    private val accountRepository: AccountRepository,
    private val siteRepository: SiteRepository,
    private val settingsRepository: SettingsRepository,
    private val userRepository: UserRepository,
    private val communityRepository: CommunityRepository,
    private val blocklistRepository: DomainBlocklistRepository,
    private val stopWordRepository: StopWordRepository,
) : ViewModel(),
    MviDelegate<ManageBanMvi.Intent, ManageBanMvi.UiState, ManageBanMvi.Effect>
    by DefaultMviDelegate(initialState = ManageBanMvi.UiState()),
    ManageBanMvi {
    private var originalBans: AccountBansModel? = null
    private var originalBlockedDomains: List<String> = emptyList()
    private var originalStopWords: List<String> = emptyList()
    private val mutex = Mutex()

    init {
        viewModelScope.launch {
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                        )
                    }
                }.launchIn(this)

            uiState
                .map { it.searchText }
                .distinctUntilChanged()
                .drop(1)
                .debounce(1_000)
                .onEach { query ->
                    if (!uiState.value.initial) {
                        emitEffect(ManageBanMvi.Effect.BackToTop)
                        delay(50.milliseconds)
                        filterResults(query)
                    }
                }.launchIn(this)

            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: ManageBanMvi.Intent) {
        when (intent) {
            is ManageBanMvi.Intent.ChangeSection -> handleChangeSection(intent.section)
            ManageBanMvi.Intent.Refresh -> handleRefresh()
            is ManageBanMvi.Intent.UnblockCommunity -> handleUnblockCommunity(intent.id)
            is ManageBanMvi.Intent.UnblockInstance -> handleUnblockInstance(intent.id)
            is ManageBanMvi.Intent.UnblockUser -> handleUnblockUser(intent.id)
            is ManageBanMvi.Intent.BlockDomain -> handleBlockDomain(intent.value)
            is ManageBanMvi.Intent.UnblockDomain -> handleUnblockDomain(intent.value)
            is ManageBanMvi.Intent.SetSearch -> handleSetSearch(intent.value)
            is ManageBanMvi.Intent.AddStopWord -> handleAddStopWord(intent.value)
            is ManageBanMvi.Intent.RemoveStopWord -> handleRemoveStopWord(intent.value)
        }
    }

    private fun handleChangeSection(section: ManageBanSection) {
        viewModelScope.launch {
            updateState { it.copy(section = section) }
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        updateState { it.copy(refreshing = !initial) }
        mutex.withLock {
            val auth = identityRepository.authToken.value.orEmpty()
            val accountId = accountRepository.getActive()?.id
            originalBans = siteRepository.getBans(auth)
            originalBlockedDomains = blocklistRepository.get(accountId)
            originalStopWords = stopWordRepository.get(accountId)
        }
        val query = uiState.value.searchText
        filterResults(query)
    }

    private fun handleUnblockUser(id: Long) {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            safeCallSuspend {
                userRepository.block(
                    id = id,
                    blocked = false,
                    auth = auth,
                )
                updateState {
                    it.copy(bannedUsers = it.bannedUsers.removeMatching { e -> e.id == id })
                }
                emitEffect(ManageBanMvi.Effect.Success)
            } ?: emitEffect(ManageBanMvi.Effect.Failure)
        }
    }

    private fun handleUnblockCommunity(id: Long) {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            safeCallSuspend {
                communityRepository.block(
                    id = id,
                    blocked = false,
                    auth = auth,
                )
                updateState {
                    it.copy(bannedCommunities = it.bannedCommunities.removeMatching(id))
                }
                emitEffect(ManageBanMvi.Effect.Success)
            } ?: emitEffect(ManageBanMvi.Effect.Failure)
        }
    }

    private fun handleUnblockInstance(id: Long) {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            safeCallSuspend {
                siteRepository.block(
                    id = id,
                    blocked = false,
                    auth = auth,
                )
                updateState {
                    it.copy(bannedInstances = it.bannedInstances.removeMatching { e -> e.id == id })
                }
                emitEffect(ManageBanMvi.Effect.Success)
            } ?: emitEffect(ManageBanMvi.Effect.Failure)
        }
    }

    private fun handleSetSearch(value: String) {
        viewModelScope.launch {
            updateState { it.copy(searchText = value) }
        }
    }

    private suspend fun filterResults(query: String) {
        mutex.withLock {
            val bans = originalBans ?: AccountBansModel()
            updateState {
                it.copy(
                    bannedUsers = bans.users.filterUsersBy(query),
                    bannedCommunities = bans.communities.filterCommunitiesBy(query),
                    bannedInstances = bans.instances.filterInstancesBy(query),
                    blockedDomains = originalBlockedDomains.filterBy(query),
                    stopWords = originalStopWords.filterBy(query),
                    initial = false,
                    refreshing = false,
                )
            }
        }
    }

    private fun handleBlockDomain(domain: String) {
        if (domain.isBlank()) {
            return
        }
        viewModelScope.launch {
            mutex.withLock {
                val newValues =
                    if (originalBlockedDomains.contains(domain)) {
                        originalBlockedDomains
                    } else {
                        originalBlockedDomains + domain
                    }
                val accountId = accountRepository.getActive()?.id
                originalBlockedDomains = newValues
                blocklistRepository.update(accountId = accountId, items = newValues)
            }
            val query = uiState.value.searchText
            filterResults(query)
        }
    }

    private fun handleUnblockDomain(domain: String) {
        viewModelScope.launch {
            mutex.withLock {
                val newValues = originalBlockedDomains - domain
                val accountId = accountRepository.getActive()?.id
                originalBlockedDomains = newValues
                blocklistRepository.update(accountId = accountId, items = newValues)
            }
            val query = uiState.value.searchText
            filterResults(query)
        }
    }

    private fun handleAddStopWord(word: String) {
        if (word.isBlank()) {
            return
        }
        viewModelScope.launch {
            mutex.withLock {
                val newValues =
                    if (originalStopWords.contains(word)) {
                        originalStopWords
                    } else {
                        originalStopWords + word
                    }
                val accountId = accountRepository.getActive()?.id
                originalStopWords = newValues
                stopWordRepository.update(accountId = accountId, items = newValues)
            }
            val query = uiState.value.searchText
            filterResults(query)
        }
    }

    private fun handleRemoveStopWord(word: String) {
        viewModelScope.launch {
            mutex.withLock {
                val newValues = originalStopWords - word
                val accountId = accountRepository.getActive()?.id
                originalStopWords = newValues
                stopWordRepository.update(accountId = accountId, items = newValues)
            }
            val query = uiState.value.searchText
            filterResults(query)
        }
    }
}

private fun List<UserModel>.filterUsersBy(query: String): List<UserModel> = if (query.isEmpty()) {
    this
} else {
    filter { it.readableHandle.contains(query, ignoreCase = true) }
}

private fun List<CommunityModel>.filterCommunitiesBy(query: String): List<CommunityModel> = if (query.isEmpty()) {
    this
} else {
    filter { it.readableHandle.contains(query, ignoreCase = true) }
}

private fun List<InstanceModel>.filterInstancesBy(query: String): List<InstanceModel> = if (query.isEmpty()) {
    this
} else {
    filter { it.domain.contains(query, ignoreCase = true) }
}

private fun List<String>.filterBy(query: String): List<String> = if (query.isEmpty()) {
    this
} else {
    filter { it.contains(query, ignoreCase = true) }
}
