package com.livefast.eattrash.raccoonforlemmy.feature.settings.advanced

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.BarColorProvider
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.FabAction
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase.ExportSettingsUseCase
import com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase.ImportSettingsUseCase
import com.livefast.eattrash.raccoonforlemmy.core.utils.appicon.AppIconManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.appicon.AppIconVariant
import com.livefast.eattrash.raccoonforlemmy.core.utils.fs.FileSystemManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.gallery.GalleryHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.toInboxDefaultType
import com.livefast.eattrash.raccoonforlemmy.core.utils.toInboxUnreadOnly
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toInt
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toSearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class AdvancedSettingsViewModel(
    private val themeRepository: ThemeRepository,
    private val identityRepository: IdentityRepository,
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
    private val siteRepository: SiteRepository,
    private val notificationCenter: NotificationCenter,
    private val galleryHelper: GalleryHelper,
    private val appIconManager: AppIconManager,
    private val fileSystemManager: FileSystemManager,
    private val importSettings: ImportSettingsUseCase,
    private val exportSettings: ExportSettingsUseCase,
    private val barColorProvider: BarColorProvider,
) : ViewModel(),
    MviDelegate<AdvancedSettingsMvi.Intent, AdvancedSettingsMvi.UiState, AdvancedSettingsMvi.Effect>
    by DefaultMviDelegate(initialState = AdvancedSettingsMvi.UiState()),
    AdvancedSettingsMvi {
    init {
        viewModelScope.launch {
            themeRepository.navItemTitles
                .onEach { value ->
                    updateState { it.copy(navBarTitlesVisible = value) }
                }.launchIn(this)

            identityRepository.isLogged
                .onEach { logged ->
                    updateState { it.copy(isLogged = logged ?: false) }
                }.launchIn(this)

            updateAvailableLanguages()

            val settings = settingsRepository.currentSettings.value
            updateState {
                it.copy(
                    defaultExploreType = settings.defaultExploreType.toListingType(),
                    defaultInboxUnreadOnly = settings.defaultInboxType.toInboxUnreadOnly(),
                    enableDoubleTapAction = settings.enableDoubleTapAction,
                    autoLoadImages = settings.autoLoadImages,
                    autoExpandComments = settings.autoExpandComments,
                    hideNavigationBarWhileScrolling = settings.hideNavigationBarWhileScrolling,
                    zombieModeInterval = settings.zombieModeInterval,
                    zombieModeScrollAmount = settings.zombieModeScrollAmount,
                    markAsReadWhileScrolling = settings.markAsReadWhileScrolling,
                    searchPostTitleOnly = settings.searchPostTitleOnly,
                    infiniteScrollDisabled = !settings.infiniteScrollEnabled,
                    systemBarTheme = settings.systemBarTheme.toUiBarTheme(),
                    imageSourceSupported = galleryHelper.supportsCustomPath,
                    imageSourcePath = settings.imageSourcePath,
                    defaultLanguageId = settings.defaultLanguageId,
                    appIconChangeSupported = appIconManager.supportsMultipleIcons,
                    fadeReadPosts = settings.fadeReadPosts,
                    showUnreadComments = settings.showUnreadComments,
                    inboxBackgroundCheckPeriod = settings.inboxBackgroundCheckPeriod,
                    supportSettingsImportExport = fileSystemManager.isSupported,
                    enableButtonsToScrollBetweenComments = settings.enableButtonsToScrollBetweenComments,
                    enableToggleFavoriteInNavDrawer = settings.enableToggleFavoriteInNavDrawer,
                    inboxPreviewMaxLines = settings.inboxPreviewMaxLines,
                    defaultExploreResultType = settings.defaultExploreResultType.toSearchResultType(),
                    useAvatarAsProfileNavigationIcon = settings.useAvatarAsProfileNavigationIcon,
                    openPostWebPageOnImageClick = settings.openPostWebPageOnImageClick,
                    restrictLocalUserSearch = settings.restrictLocalUserSearch,
                    isBarThemeSupported = barColorProvider.isBarThemeSupported,
                    isBarOpaqueThemeSupported = barColorProvider.isOpaqueThemeSupported,
                    markAsReadOnInteraction = settings.markAsReadOnInteraction,
                    fabActionHome = settings.fabActionHome,
                    fabActionCommunity = settings.fabActionCommunity,
                    fabActionPostDetail = settings.fabActionPostDetail,
                )
            }
        }
    }

    override fun reduce(intent: AdvancedSettingsMvi.Intent) {
        when (intent) {
            is AdvancedSettingsMvi.Intent.ChangeNavBarTitlesVisible ->
                handleChangeNavBarTitlesVisible(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeEnableDoubleTapAction ->
                handleChangeEnableDoubleTapAction(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeAutoLoadImages ->
                handleChangeAutoLoadImages(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeAutoExpandComments ->
                handleChangeAutoExpandComments(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeHideNavigationBarWhileScrolling ->
                handleChangeHideNavigationBarWhileScrolling(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeMarkAsReadWhileScrolling ->
                handleChangeMarkAsReadWhileScrolling(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeMarkAsReadOnInteraction ->
                handleChangeMarkAsReadOnInteraction(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeSearchPostTitleOnly ->
                handleChangeSearchPostTitleOnly(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeInfiniteScrollDisabled ->
                handleChangeInfiniteScrollDisabled(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeImageSourcePath ->
                handleChangeImageSourcePath(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeDefaultLanguage ->
                handleChangeDefaultLanguage(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeFadeReadPosts ->
                handleChangeFadeReadPosts(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeShowUnreadComments ->
                handleChangeShowUnreadComments(intent.value)

            is AdvancedSettingsMvi.Intent.ExportSettings ->
                handleExportSettings()

            is AdvancedSettingsMvi.Intent.ImportSettings ->
                handleImportSettings(intent.content)

            is AdvancedSettingsMvi.Intent.ChangeEnableButtonsToScrollBetweenComments ->
                handleChangeEnableButtonsToScrollBetweenComments(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeEnableToggleFavoriteInNavDrawer ->
                handleChangeEnableToggleFavoriteInNavDrawer(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeUseAvatarAsProfileNavigationIcon ->
                handleChangeUseAvatarAsProfileNavigationIcon(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeOpenPostWebPageOnImageClick ->
                handleChangeOpenPostWebPageOnImageClick(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeRestrictLocalUserSearch ->
                handleChangeRestrictLocalUserSearch(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeAppIconVariant ->
                handleChangeAppIconVariant(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeExploreFeedType ->
                handleChangeExploreFeedType(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeExploreResultType ->
                handleChangeExploreResultType(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeFabAction ->
                handleChangeFabAction(intent.target, intent.value)

            is AdvancedSettingsMvi.Intent.ChangeInboxBackgroundCheckPeriod ->
                handleChangeInboxBackgroundCheckPeriod(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeInboxType ->
                handleChangeInboxType(intent.unreadOnly)

            is AdvancedSettingsMvi.Intent.ChangeSystemBarTheme ->
                handleChangeSystemBarTheme(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeZombieInterval ->
                handleChangeZombieInterval(intent.value)

            is AdvancedSettingsMvi.Intent.ChangeZombieScrollAmount ->
                handleChangeZombieScrollAmount(intent.value)

            is AdvancedSettingsMvi.Intent.SelectInboxPreviewMaxLines ->
                handleSelectInboxPreviewMaxLines(intent.value)
        }
    }

    private fun handleChangeNavBarTitlesVisible(value: Boolean) {
        themeRepository.changeNavItemTitles(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(navigationTitlesVisible = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeEnableDoubleTapAction(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(enableDoubleTapAction = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(enableDoubleTapAction = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeAutoLoadImages(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(autoLoadImages = value) }
            val settings = settingsRepository.currentSettings.value.copy(autoLoadImages = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeAutoExpandComments(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(autoExpandComments = value) }
            val settings = settingsRepository.currentSettings.value.copy(autoExpandComments = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeHideNavigationBarWhileScrolling(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(hideNavigationBarWhileScrolling = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(hideNavigationBarWhileScrolling = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeMarkAsReadWhileScrolling(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(markAsReadWhileScrolling = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(markAsReadWhileScrolling = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeMarkAsReadOnInteraction(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(markAsReadOnInteraction = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(markAsReadOnInteraction = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeZombieInterval(value: Duration) {
        viewModelScope.launch {
            updateState { it.copy(zombieModeInterval = value) }
            val settings = settingsRepository.currentSettings.value.copy(zombieModeInterval = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeZombieScrollAmount(value: Float) {
        viewModelScope.launch {
            updateState { it.copy(zombieModeScrollAmount = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(zombieModeScrollAmount = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeInboxType(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(defaultInboxUnreadOnly = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(defaultInboxType = value.toInboxDefaultType())
            saveSettings(settings)
            notificationCenter.send(NotificationCenterEvent.ResetInbox)
        }
    }

    private fun handleChangeSearchPostTitleOnly(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(searchPostTitleOnly = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(searchPostTitleOnly = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeExploreFeedType(value: ListingType) {
        viewModelScope.launch {
            updateState { it.copy(defaultExploreType = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(defaultExploreType = value.toInt())
            saveSettings(settings)
            notificationCenter.send(NotificationCenterEvent.ResetExplore)
        }
    }

    private fun handleChangeExploreResultType(value: SearchResultType) {
        viewModelScope.launch {
            updateState { it.copy(defaultExploreResultType = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(defaultExploreResultType = value.toInt())
            saveSettings(settings)
            notificationCenter.send(NotificationCenterEvent.ResetExplore)
        }
    }

    private fun handleChangeInfiniteScrollDisabled(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(infiniteScrollDisabled = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(infiniteScrollEnabled = !value)
            saveSettings(settings)
        }
    }

    private fun handleChangeSystemBarTheme(value: UiBarTheme) {
        viewModelScope.launch {
            updateState { it.copy(systemBarTheme = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(systemBarTheme = value.toInt())
            saveSettings(settings)
        }
    }

    private fun handleChangeImageSourcePath(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(imageSourcePath = value) }
            val settings = settingsRepository.currentSettings.value.copy(imageSourcePath = value)
            saveSettings(settings)
        }
    }

    private fun updateAvailableLanguages() {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value
            val languages = siteRepository.getLanguages(auth)
            updateState { it.copy(availableLanguages = languages) }
        }
    }

    private fun handleChangeDefaultLanguage(value: Long?) {
        viewModelScope.launch {
            updateState { it.copy(defaultLanguageId = value) }
            val settings = settingsRepository.currentSettings.value.copy(defaultLanguageId = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeInboxBackgroundCheckPeriod(value: Duration?) {
        viewModelScope.launch {
            updateState { it.copy(inboxBackgroundCheckPeriod = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(inboxBackgroundCheckPeriod = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeFadeReadPosts(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(fadeReadPosts = value) }
            val settings = settingsRepository.currentSettings.value.copy(fadeReadPosts = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeShowUnreadComments(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(showUnreadComments = value) }
            val settings = settingsRepository.currentSettings.value.copy(showUnreadComments = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeEnableButtonsToScrollBetweenComments(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(enableButtonsToScrollBetweenComments = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(enableButtonsToScrollBetweenComments = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeEnableToggleFavoriteInNavDrawer(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(enableToggleFavoriteInNavDrawer = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(enableToggleFavoriteInNavDrawer = value)
            saveSettings(settings)
        }
    }

    private fun handleSelectInboxPreviewMaxLines(value: Int?) {
        viewModelScope.launch {
            updateState { it.copy(inboxPreviewMaxLines = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(inboxPreviewMaxLines = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeUseAvatarAsProfileNavigationIcon(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(useAvatarAsProfileNavigationIcon = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(useAvatarAsProfileNavigationIcon = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeOpenPostWebPageOnImageClick(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(openPostWebPageOnImageClick = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(openPostWebPageOnImageClick = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeRestrictLocalUserSearch(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(restrictLocalUserSearch = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(restrictLocalUserSearch = value)
            saveSettings(settings)
        }
    }

    private fun handleChangeFabAction(target: FabActionTarget, value: FabAction) {
        viewModelScope.launch {
            updateState { state ->
                when (target) {
                    FabActionTarget.Home -> state.copy(fabActionHome = value)
                    FabActionTarget.Community -> state.copy(fabActionCommunity = value)
                    FabActionTarget.PostDetail -> state.copy(fabActionPostDetail = value)
                }
            }
            val currentSettings = settingsRepository.currentSettings.value
            val newSettings =
                when (target) {
                    FabActionTarget.Home -> currentSettings.copy(fabActionHome = value)
                    FabActionTarget.Community -> currentSettings.copy(fabActionCommunity = value)
                    FabActionTarget.PostDetail -> currentSettings.copy(fabActionPostDetail = value)
                }
            saveSettings(newSettings)
        }
    }

    private suspend fun saveSettings(settings: SettingsModel) {
        val accountId = accountRepository.getActive()?.id ?: return
        settingsRepository.updateSettings(settings, accountId)
        settingsRepository.changeCurrentSettings(settings)
    }

    private fun handleChangeAppIconVariant(value: AppIconVariant) {
        appIconManager.changeIcon(value)
    }

    private fun handleImportSettings(content: String) {
        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            importSettings(content)
            updateState { it.copy(loading = false) }
        }
    }

    private fun handleExportSettings() {
        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val content = exportSettings()
            updateState { it.copy(loading = false) }
            emitEffect(AdvancedSettingsMvi.Effect.SaveSettings(content))
        }
    }
}
