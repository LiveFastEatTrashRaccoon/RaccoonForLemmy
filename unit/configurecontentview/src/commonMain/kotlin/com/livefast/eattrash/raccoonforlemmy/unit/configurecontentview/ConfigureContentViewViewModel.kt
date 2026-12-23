package com.livefast.eattrash.raccoonforlemmy.unit.configurecontentview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

private val COMMENT_BAR_THICKNESS_RANGE = 1..5
private val COMMENT_INDENT_AMOUNT_RANGE = 1..20

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class ConfigureContentViewViewModel(
    private val themeRepository: ThemeRepository,
    private val settingsRepository: SettingsRepository,
    private val accountRepository: AccountRepository,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<
        ConfigureContentViewMvi.Intent,
        ConfigureContentViewMvi.UiState,
        ConfigureContentViewMvi.Effect,
        >
    by DefaultMviDelegate(initialState = ConfigureContentViewMvi.UiState()),
    ConfigureContentViewMvi {
    init {
        viewModelScope.launch {
            themeRepository.postLayout
                .onEach { value ->
                    updateState { it.copy(postLayout = value) }
                }.launchIn(this)
            themeRepository.contentFontScale
                .onEach { value ->
                    updateState { it.copy(contentFontScale = value) }
                }.launchIn(this)
            themeRepository.contentFontFamily
                .onEach { value ->
                    updateState { it.copy(contentFontFamily = value) }
                }.launchIn(this)

            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(downVoteEnabled = value)
                    }
                }.launchIn(this)

            val settings = settingsRepository.currentSettings.value
            updateState {
                it.copy(
                    voteFormat = if (!settings.showScores) VoteFormat.Hidden else settings.voteFormat,
                    fullHeightImages = settings.fullHeightImages,
                    fullWidthImages = settings.fullWidthImages,
                    postBodyMaxLines = settings.postBodyMaxLines,
                    preferUserNicknames = settings.preferUserNicknames,
                    commentBarThickness = settings.commentBarThickness,
                    commentIndentAmount = settings.commentIndentAmount,
                )
            }
        }
    }

    override fun reduce(intent: ConfigureContentViewMvi.Intent) {
        when (intent) {
            is ConfigureContentViewMvi.Intent.ChangeFullHeightImages -> handleChangeFullHeightImages(intent.value)

            is ConfigureContentViewMvi.Intent.ChangeFullWidthImages -> handleChangeFullWidthImages(intent.value)

            is ConfigureContentViewMvi.Intent.ChangePreferUserNicknames -> handleChangePreferUserNicknames(intent.value)

            ConfigureContentViewMvi.Intent.IncrementCommentBarThickness -> handleIncrementCommentBarThickness()

            ConfigureContentViewMvi.Intent.DecrementCommentBarThickness -> handleDecrementCommentBarThickness()

            ConfigureContentViewMvi.Intent.IncrementCommentIndentAmount -> handleIncrementCommentIndentAmount()

            ConfigureContentViewMvi.Intent.DecrementCommentIndentAmount -> handleDecrementCommentIndentAmount()

            is ConfigureContentViewMvi.Intent.ChangeContentFontFamily -> handleChangeContentFontFamily(intent.value)

            is ConfigureContentViewMvi.Intent.ChangeContentFontSize ->
                handleChangeContentFontSize(
                    value = intent.value,
                    contentClass = intent.contentClass,
                )

            is ConfigureContentViewMvi.Intent.ChangePostLayout -> handleChangePostLayout(intent.value)

            is ConfigureContentViewMvi.Intent.ChangeVoteFormat -> handleChangeVoteFormat(intent.value)

            is ConfigureContentViewMvi.Intent.SelectPostBodyMaxLines -> handleSelectPostBodyMaxLines(intent.value)
        }
    }

    private fun handleIncrementCommentBarThickness() {
        val value = (uiState.value.commentBarThickness + 1).coerceIn(COMMENT_BAR_THICKNESS_RANGE)
        changeCommentBarThickness(value)
    }

    private fun handleDecrementCommentBarThickness() {
        val value = (uiState.value.commentBarThickness - 1).coerceIn(COMMENT_BAR_THICKNESS_RANGE)
        changeCommentBarThickness(value)
    }

    private fun handleIncrementCommentIndentAmount() {
        val value = (uiState.value.commentIndentAmount + 1).coerceIn(COMMENT_INDENT_AMOUNT_RANGE)
        changeCommentIndentAmount(value)
    }

    private fun handleDecrementCommentIndentAmount() {
        val value = (uiState.value.commentIndentAmount - 1).coerceIn(COMMENT_INDENT_AMOUNT_RANGE)
        changeCommentIndentAmount(value)
    }

    private fun handleChangePostLayout(value: PostLayout) {
        themeRepository.changePostLayout(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    postLayout = value.toInt(),
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeVoteFormat(value: VoteFormat) {
        viewModelScope.launch {
            updateState { it.copy(voteFormat = value) }
            val settings =
                settingsRepository.currentSettings.value.let {
                    if (value == VoteFormat.Hidden) {
                        it.copy(showScores = false)
                    } else {
                        it.copy(
                            voteFormat = value,
                            showScores = true,
                        )
                    }
                }
            saveSettings(settings)
        }
    }

    private fun handleChangeFullHeightImages(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(fullHeightImages = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    fullHeightImages = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeFullWidthImages(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(fullWidthImages = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    fullWidthImages = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangePreferUserNicknames(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(preferUserNicknames = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    preferUserNicknames = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleSelectPostBodyMaxLines(value: Int?) {
        viewModelScope.launch {
            updateState { it.copy(postBodyMaxLines = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    postBodyMaxLines = value,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeContentFontSize(value: Float, contentClass: ContentFontClass) {
        val contentFontScale =
            themeRepository.contentFontScale.value.let {
                when (contentClass) {
                    ContentFontClass.Title -> it.copy(title = value)
                    ContentFontClass.Body -> it.copy(body = value)
                    ContentFontClass.Comment -> it.copy(comment = value)
                    ContentFontClass.AncillaryText -> it.copy(ancillary = value)
                }
            }
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    contentFontScale = contentFontScale,
                )
            saveSettings(settings)
        }
    }

    private fun handleChangeContentFontFamily(value: UiFontFamily) {
        themeRepository.changeContentFontFamily(value)
        viewModelScope.launch {
            val settings =
                settingsRepository.currentSettings.value.copy(
                    contentFontFamily = value.toInt(),
                )
            saveSettings(settings)
        }
    }

    private fun changeCommentBarThickness(value: Int) {
        viewModelScope.launch {
            updateState { it.copy(commentBarThickness = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    commentBarThickness = value,
                )
            saveSettings(settings)
        }
    }

    private fun changeCommentIndentAmount(value: Int) {
        viewModelScope.launch {
            updateState { it.copy(commentIndentAmount = value) }
            val settings =
                settingsRepository.currentSettings.value.copy(
                    commentIndentAmount = value,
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
