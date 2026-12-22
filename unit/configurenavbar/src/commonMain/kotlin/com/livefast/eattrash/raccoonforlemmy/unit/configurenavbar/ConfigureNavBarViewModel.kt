package com.livefast.eattrash.raccoonforlemmy.unit.configurenavbar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toInts
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class ConfigureNavBarViewModel(
    private val accountRepository: AccountRepository,
    private val identityRepository: IdentityRepository,
    private val bottomNavItemsRepository: BottomNavItemsRepository,
    private val settingsRepository: SettingsRepository,
    private val hapticFeedback: HapticFeedback,
) : ViewModel(),
    MviDelegate<ConfigureNavBarMvi.Intent, ConfigureNavBarMvi.UiState, ConfigureNavBarMvi.Effect>
    by DefaultMviDelegate(initialState = ConfigureNavBarMvi.UiState()),
    ConfigureNavBarMvi {
    init {
        viewModelScope.launch {
            refresh()
        }
    }

    override fun reduce(intent: ConfigureNavBarMvi.Intent) {
        when (intent) {
            ConfigureNavBarMvi.Intent.HapticFeedback -> handleHapticFeedback()
            ConfigureNavBarMvi.Intent.Reset -> handleReset()
            is ConfigureNavBarMvi.Intent.Delete -> handleDelete(intent.section)
            is ConfigureNavBarMvi.Intent.SwapItems -> handleSwapItems(intent.from, intent.to)
            ConfigureNavBarMvi.Intent.Save -> handleSave()
            is ConfigureNavBarMvi.Intent.Add -> handleAdd(intent.value)
        }
    }

    private fun handleHapticFeedback() {
        hapticFeedback.vibrate()
    }

    private suspend fun refresh() {
        val accountId = accountRepository.getActive()?.id
        val currentSections = bottomNavItemsRepository.get(accountId)
        updateState {
            it.copy(
                sections = currentSections,
                availableSections = getAvailableSections(currentSections),
            )
        }
    }

    private fun getAvailableSections(
        excludeSections: List<TabNavigationSection> = emptyList(),
    ): List<TabNavigationSection> {
        val availableSections =
            buildList {
                this += TabNavigationSection.Home
                this += TabNavigationSection.Explore
                this += TabNavigationSection.Inbox
                this += TabNavigationSection.Profile
                this += TabNavigationSection.Settings
                if (identityRepository.isLogged.value == true) {
                    this += TabNavigationSection.Bookmarks
                }
            }
        return availableSections.filter { section -> section !in excludeSections }
    }

    private fun handleReset() {
        viewModelScope.launch {
            val oldSections = uiState.value.sections
            val newSections = BottomNavItemsRepository.DEFAULT_ITEMS
            updateState {
                it.copy(
                    sections = newSections,
                    availableSections = getAvailableSections(newSections),
                    hasUnsavedChanges = newSections != oldSections,
                )
            }
        }
    }

    private fun handleAdd(section: TabNavigationSection) {
        val newSections = uiState.value.sections + section
        viewModelScope.launch {
            updateState {
                it.copy(
                    sections = newSections,
                    availableSections = getAvailableSections(newSections),
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleDelete(section: TabNavigationSection) {
        val newSections = uiState.value.sections - section
        viewModelScope.launch {
            updateState {
                it.copy(
                    sections = newSections,
                    availableSections = getAvailableSections(newSections),
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleSwapItems(from: Int, to: Int) {
        val newSections =
            uiState.value.sections.toMutableList().apply {
                val element = removeAt(from)
                add(to, element)
            }
        viewModelScope.launch {
            updateState {
                it.copy(
                    sections = newSections,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleSave() {
        viewModelScope.launch {
            val currentSections = uiState.value.sections
            val accountId = accountRepository.getActive()?.id
            bottomNavItemsRepository.update(accountId, currentSections)
            updateState {
                it.copy(hasUnsavedChanges = false)
            }
            settingsRepository.changeCurrentBottomBarSections(currentSections.toInts())
        }
    }
}
