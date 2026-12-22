package com.livefast.eattrash.raccoonforlemmy.feature.settings.colors

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.CommentBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ColorSchemeProvider
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.feature.settings.colors.SettingsColorAndFontMvi.Effect
import com.livefast.eattrash.raccoonforlemmy.feature.settings.colors.SettingsColorAndFontMvi.Intent
import com.livefast.eattrash.raccoonforlemmy.feature.settings.colors.SettingsColorAndFontMvi.UiState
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
class SettingsColorAndFontViewModel(
    private val themeRepository: ThemeRepository,
    private val colorSchemeProvider: ColorSchemeProvider,
    private val identityRepository: IdentityRepository,
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
) : ViewModel(),
    MviDelegate<Intent, UiState, Effect> by DefaultMviDelegate(initialState = UiState()),
    SettingsColorAndFontMvi {
    init {
        viewModelScope.launch {
            themeRepository.uiTheme
                .onEach { value ->
                    updateState { it.copy(uiTheme = value) }
                }.launchIn(this)
            themeRepository.uiFontFamily
                .onEach { value ->
                    updateState { it.copy(uiFontFamily = value) }
                }.launchIn(this)
            themeRepository.uiFontScale
                .onEach { value ->
                    updateState { it.copy(uiFontScale = value) }
                }.launchIn(this)
            themeRepository.dynamicColors
                .onEach { value ->
                    updateState { it.copy(dynamicColors = value) }
                }.launchIn(this)
            themeRepository.customSeedColor
                .onEach { value ->
                    updateState { it.copy(customSeedColor = value) }
                }.launchIn(this)
            themeRepository.upVoteColor
                .onEach { value ->
                    updateState { it.copy(upVoteColor = value) }
                }.launchIn(this)
            themeRepository.downVoteColor
                .onEach { value ->
                    updateState { it.copy(downVoteColor = value) }
                }.launchIn(this)
            themeRepository.replyColor
                .onEach { value ->
                    updateState { it.copy(replyColor = value) }
                }.launchIn(this)
            themeRepository.saveColor
                .onEach { value ->
                    updateState { it.copy(saveColor = value) }
                }.launchIn(this)
            themeRepository.commentBarTheme
                .onEach { value ->
                    updateState { it.copy(commentBarTheme = value) }
                }.launchIn(this)
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState { it.copy(randomColor = settings.randomThemeColor) }
                }.launchIn(this)

            identityRepository.isLogged
                .onEach { logged ->
                    updateState { it.copy(isLogged = logged ?: false) }
                }.launchIn(this)

            updateState {
                it.copy(
                    supportsDynamicColors = colorSchemeProvider.supportsDynamicColors,
                )
            }
        }
    }

    override fun reduce(intent: Intent) {
        when (intent) {
            is Intent.ChangeDynamicColors -> handleChangeDynamicColors(intent.value)
            is Intent.ChangeRandomColor -> handleChangeRandomColor(intent.value)
            is Intent.ChangeCommentBarTheme -> handleChangeCommentBarTheme(intent.value)
            is Intent.ChangeFontFamily -> handleChangeFontFamily(intent.value)
            is Intent.ChangeFontSize -> handleChangeFontSize(intent.value)
            is Intent.ChangeTheme -> handleChangeTheme(intent.value)
            is Intent.ChangeThemeColor -> handleChangeThemeColor(intent.value)
            is Intent.ChangeActionColor -> handleChangeActionColor(type = intent.type, value = intent.value)
        }
    }

    private fun handleChangeActionColor(type: CustomColorType, value: Color?) {
        when (type) {
            CustomColorType.SaveColor -> changeSaveColor(value)
            CustomColorType.ReplyColor -> changeReplyColor(value)
            CustomColorType.DownvoteColor -> changeDownVoteColor(value)
            CustomColorType.UpvoteColor -> changeUpVoteColor(value)
            CustomColorType.None -> Unit
        }
    }

    private fun handleChangeTheme(value: UiTheme) {
        themeRepository.changeUiTheme(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(theme = value.toInt())
            saveSettings(settings)
        }
    }

    private fun handleChangeFontFamily(value: UiFontFamily) {
        themeRepository.changeUiFontFamily(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    uiFontFamily = value.toInt(),
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeFontSize(value: Float) {
        themeRepository.changeUiFontScale(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    uiFontScale = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeDynamicColors(value: Boolean) {
        themeRepository.changeDynamicColors(value)
        viewModelScope.launch {
            val oldSettings = settingsRepository.currentSettings.value
            val newRandomThemeColor = if (value) false else oldSettings.randomThemeColor
            val settings =
                oldSettings.copy(
                    dynamicColors = value,
                    randomThemeColor = newRandomThemeColor,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeRandomColor(value: Boolean) {
        viewModelScope.launch {
            val oldSettings = settingsRepository.currentSettings.value
            val newDynamicColors = if (value) false else oldSettings.dynamicColors
            themeRepository.changeDynamicColors(newDynamicColors)
            val settings =
                oldSettings.copy(
                    randomThemeColor = value,
                    dynamicColors = newDynamicColors,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeThemeColor(value: Color?) {
        themeRepository.changeCustomSeedColor(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    customSeedColor = value?.toArgb(),
                )
            saveSettings(settings)
        }
    }

    private fun changeUpVoteColor(value: Color?) {
        themeRepository.changeUpVoteColor(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    upVoteColor = value?.toArgb(),
                )
            saveSettings(settings)
        }
    }

    private fun changeDownVoteColor(value: Color?) {
        themeRepository.changeDownVoteColor(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    downVoteColor = value?.toArgb(),
                )
            saveSettings(settings)
        }
    }

    private fun changeReplyColor(value: Color?) {
        themeRepository.changeReplyColor(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    replyColor = value?.toArgb(),
                )
            saveSettings(settings)
        }
    }

    private fun changeSaveColor(value: Color?) {
        themeRepository.changeSaveColor(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    saveColor = value?.toArgb(),
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeCommentBarTheme(value: CommentBarTheme) {
        themeRepository.changeCommentBarTheme(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    commentBarTheme = value.toInt(),
                )
            saveSettings(settings)
        }
    }

    private suspend fun saveSettings(settings: SettingsModel) {
        val accountId = accountRepository.getActive()?.id ?: return
        settingsRepository.updateSettings(settings, accountId)
        settingsRepository.changeCurrentSettings(settings)
    }
}
