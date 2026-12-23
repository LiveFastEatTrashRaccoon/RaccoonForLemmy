package com.livefast.eattrash.raccoonforlemmy.feature.settings.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.L10nManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.CrashReportConfiguration
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.CustomTabsHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.UrlOpeningMode
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.toInt
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.toUrlOpeningMode
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toInt
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toSortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSiteSupportsHiddenPostsUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSiteSupportsMediaListUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSortTypesUseCase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class SettingsViewModel(
    private val themeRepository: ThemeRepository,
    private val identityRepository: IdentityRepository,
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
    private val notificationCenter: NotificationCenter,
    private val crashReportConfiguration: CrashReportConfiguration,
    private val l10nManager: L10nManager,
    private val getSortTypesUseCase: GetSortTypesUseCase,
    private val customTabsHelper: CustomTabsHelper,
    private val siteSupportsHiddenPosts: GetSiteSupportsHiddenPostsUseCase,
    private val siteSupportsMediaListUseCase: GetSiteSupportsMediaListUseCase,
) : ViewModel(),
    MviDelegate<SettingsMvi.Intent, SettingsMvi.UiState, SettingsMvi.Effect>
    by DefaultMviDelegate(initialState = SettingsMvi.UiState()),
    SettingsMvi {
    init {
        viewModelScope.launch {
            themeRepository.uiTheme
                .onEach { value ->
                    updateState { it.copy(uiTheme = value) }
                }.launchIn(this)

            l10nManager.lang
                .onEach { lang ->
                    updateState { it.copy(lang = lang) }
                }.launchIn(this)

            identityRepository.isLogged
                .onEach { logged ->
                    updateState { it.copy(isLogged = logged ?: false) }
                }.launchIn(this)

            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            defaultListingType = settings.defaultListingType.toListingType(),
                            defaultPostSortType = settings.defaultPostSortType.toSortType(),
                            defaultCommentSortType = settings.defaultCommentSortType.toSortType(),
                            defaultCommentSortTypeProfile = settings.defaultCommentSortTypeProfile.toSortType(),
                            includeNsfw = settings.includeNsfw,
                            blurNsfw = settings.blurNsfw,
                            urlOpeningMode = settings.urlOpeningMode.toUrlOpeningMode(),
                            enableSwipeActions = settings.enableSwipeActions,
                        )
                    }
                }.launchIn(this)

            val availableSortTypesForPosts = getSortTypesUseCase.getTypesForPosts()
            val availableSortTypesForComments = getSortTypesUseCase.getTypesForComments()
            val supportsHiddenPosts = siteSupportsHiddenPosts()
            val supportsMediaList = siteSupportsMediaListUseCase()
            updateState {
                it.copy(
                    availableSortTypesForPosts = availableSortTypesForPosts,
                    availableSortTypesForComments = availableSortTypesForComments,
                    // Top is not supported for user comments
                    availableSortTypesForCommentsInProfile = availableSortTypesForComments - SortType.Top.Generic,
                    supportsHiddenPosts = supportsHiddenPosts,
                    supportsMediaList = supportsMediaList,
                    crashReportEnabled = crashReportConfiguration.isEnabled(),
                    customTabsEnabled = customTabsHelper.isSupported,
                )
            }
        }
    }

    override fun reduce(intent: SettingsMvi.Intent) {
        when (intent) {
            is SettingsMvi.Intent.ChangeBlurNsfw -> handleChangeBlurNsfw(intent.value)
            is SettingsMvi.Intent.ChangeIncludeNsfw -> handleChangeIncludeNsfw(intent.value)
            is SettingsMvi.Intent.ChangeEnableSwipeActions -> handleChangeEnableSwipeActions(intent.value)
            is SettingsMvi.Intent.ChangeCrashReportEnabled -> handleChangeCrashReportEnabled(intent.value)
            is SettingsMvi.Intent.ChangeCommentSortType -> handleChangeCommentSortType(intent.value)
            is SettingsMvi.Intent.ChangeCommentSortTypeProfile -> handleChangeCommentSortTypeProfile(intent.value)
            is SettingsMvi.Intent.ChangeFeedType -> handleChangeFeedType(intent.value)
            is SettingsMvi.Intent.ChangeLanguage -> handleChangeLanguage(intent.value)
            is SettingsMvi.Intent.ChangePostSortType -> handleChangePostSortType(intent.value)
            is SettingsMvi.Intent.ChangeUrlOpeningMode -> handleChangeUrlOpeningMode(intent.value)
        }
    }

    private fun handleChangeLanguage(value: String) {
        l10nManager.changeLanguage(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    locale = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeFeedType(value: ListingType) {
        viewModelScope.launch {
            updateState { it.copy(defaultListingType = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    defaultListingType = value.toInt(),
                )
            saveSettings(settings)
            notificationCenter.send(NotificationCenterEvent.ResetHome)
        }
    }

    private fun handleChangePostSortType(value: SortType) {
        viewModelScope.launch {
            updateState { it.copy(defaultPostSortType = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    defaultPostSortType = value.toInt(),
                )
            saveSettings(settings)
            notificationCenter.send(NotificationCenterEvent.ResetHome)
        }
    }

    private fun handleChangeCommentSortType(value: SortType) {
        viewModelScope.launch {
            updateState { it.copy(defaultCommentSortType = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    defaultCommentSortType = value.toInt(),
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeCommentSortTypeProfile(value: SortType) {
        viewModelScope.launch {
            updateState { it.copy(defaultCommentSortTypeProfile = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    defaultCommentSortTypeProfile = value.toInt(),
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeIncludeNsfw(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(includeNsfw = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    includeNsfw = value,
                )
            saveSettings(settings)
            notificationCenter.send(NotificationCenterEvent.ResetHome)
            notificationCenter.send(NotificationCenterEvent.ResetExplore)
        }
    }

    private fun handleChangeBlurNsfw(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(blurNsfw = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    blurNsfw = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeUrlOpeningMode(value: UrlOpeningMode) {
        viewModelScope.launch {
            updateState { it.copy(urlOpeningMode = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    urlOpeningMode = value.toInt(),
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeEnableSwipeActions(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(enableSwipeActions = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    enableSwipeActions = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeCrashReportEnabled(value: Boolean) {
        viewModelScope.launch {
            crashReportConfiguration.setEnabled(value)
            updateState { it.copy(crashReportEnabled = value) }
        }
    }

    private suspend fun saveSettings(settings: SettingsModel) {
        val accountId = accountRepository.getActive()?.id ?: return
        settingsRepository.updateSettings(settings, accountId)
        settingsRepository.changeCurrentSettings(settings)
    }
}
