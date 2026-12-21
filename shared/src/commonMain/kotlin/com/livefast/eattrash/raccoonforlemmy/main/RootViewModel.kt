package com.livefast.eattrash.raccoonforlemmy.main

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toCommentBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toPostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.navigation.ComposeEvent
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.NavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig.AppConfigStore
import com.livefast.eattrash.raccoonforlemmy.core.resources.L10nManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.AppInfoRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.LogInitializer
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.ActiveAccountMonitor
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.SetupAnonymousAccountUseCase
import com.livefast.eattrash.raccoonforlemmy.unit.drawer.cache.SubscriptionsCache
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val DEFAULT_LOCALE = "en"
private val INIT_TIMEOUT = 1.5.seconds
private val POST_INIT_DELAY = 50.milliseconds
private val COMPOSE_EVENT_DEBOUNCE = 750.milliseconds

@OptIn(FlowPreview::class)
@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class RootViewModel(
    private val setupAnonymousAccount: SetupAnonymousAccountUseCase,
    private val activeAccountMonitor: ActiveAccountMonitor,
    private val settingsRepository: SettingsRepository,
    private val themeRepository: ThemeRepository,
    private val l10nManager: L10nManager,
    private val subscriptionsCache: SubscriptionsCache,
    private val appConfigStore: AppConfigStore,
    private val navigationCoordinator: NavigationCoordinator,
    private val mainRouter: MainRouter,
    appInfoRepository: AppInfoRepository,
    logInitializer: LogInitializer,
) : ViewModel(),
    MviModelDelegate<RootMviModel.Intent, RootMviModel.UiState, RootMviModel.Effect>
    by DefaultMviModelDelegate(
        initialState =
            RootMviModel.UiState(
                currentSettings = settingsRepository.currentSettings.value,
                lang = l10nManager.lang.value,
                useDynamicColors = themeRepository.dynamicColors.value,
                uiFontScale = themeRepository.uiFontScale.value,
            ),
    ),
    RootMviModel {
    private val initMutex = Mutex()
    private var initialized = false

    init {
        logInitializer.initialize(isDebug = appInfoRepository.geInfo().isDebug)
        viewModelScope.launch {
            launch {
                delay(INIT_TIMEOUT)
                finishInitialization()
            }

            observeSettings()
            observeThemeAndLocale()
            observeComposeEvents()
            initializeApp()
        }
    }

    private suspend fun initializeApp() {
        setupAnonymousAccount()
        activeAccountMonitor.start()
        activeAccountMonitor.isReady.first { it }

        subscriptionsCache.initialize()
        appConfigStore.initialize()

        delay(POST_INIT_DELAY)
        finishInitialization()
    }

    private fun CoroutineScope.observeSettings() {
        settingsRepository.currentSettings
            .onEach { settings ->
                applySettings(settings)
                updateState { it.copy(currentSettings = settings) }
            }.launchIn(this)
    }

    private fun applySettings(settings: SettingsModel) {
        l10nManager.changeLanguage(settings.locale ?: DEFAULT_LOCALE)
        with(themeRepository) {
            changeUiTheme(settings.theme.toUiTheme())
            changeNavItemTitles(settings.navigationTitlesVisible)
            changeDynamicColors(settings.dynamicColors)
            changeCustomSeedColor(settings.customSeedColor?.let { Color(it) })
            changePostLayout(settings.postLayout.toPostLayout())
            changeContentFontScale(settings.contentFontScale)
            changeUiFontScale(settings.uiFontScale)
            changeUiFontFamily(settings.uiFontFamily.toUiFontFamily())
            changeContentFontFamily(settings.contentFontFamily.toUiFontFamily())
            changeUpVoteColor(settings.upVoteColor?.let { Color(it) })
            changeDownVoteColor(settings.downVoteColor?.let { Color(it) })
            changeReplyColor(settings.replyColor?.let { Color(it) })
            changeSaveColor(settings.saveColor?.let { Color(it) })
            changeCommentBarTheme(settings.commentBarTheme.toCommentBarTheme())
        }
    }

    private fun CoroutineScope.observeThemeAndLocale() {
        l10nManager.lang
            .onEach { lang ->
                updateState { it.copy(lang = lang) }
            }.launchIn(this)
        themeRepository.dynamicColors
            .onEach { useDynamicColors ->
                updateState { it.copy(useDynamicColors = useDynamicColors) }
            }.launchIn(this)
        themeRepository.uiFontScale
            .onEach { uiFontScale ->
                updateState { it.copy(uiFontScale = uiFontScale) }
            }.launchIn(this)
    }

    private fun CoroutineScope.observeComposeEvents() {
        navigationCoordinator.composeEvents
            .debounce(COMPOSE_EVENT_DEBOUNCE)
            .onEach { event ->
                when (event) {
                    is ComposeEvent.WithText ->
                        mainRouter.openCreatePost(
                            initialText = event.text,
                            forceCommunitySelection = true,
                        )

                    is ComposeEvent.WithUrl ->
                        mainRouter.openCreatePost(
                            initialUrl = event.url,
                            forceCommunitySelection = true,
                        )

                    else -> Unit
                }
            }.launchIn(this)
    }

    private suspend fun finishInitialization() = initMutex.withLock {
        if (!initialized) {
            initialized = true
            updateState { it.copy(isInitialized = true) }
            emitEffect(RootMviModel.Effect.InitializationFinished)
        }
    }
}
