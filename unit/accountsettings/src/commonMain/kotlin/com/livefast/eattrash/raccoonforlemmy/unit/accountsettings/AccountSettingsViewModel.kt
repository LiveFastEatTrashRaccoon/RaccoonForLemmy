package com.livefast.eattrash.raccoonforlemmy.unit.accountsettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.LogoutUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.AccountSettingsModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.MediaRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase.GetSortTypesUseCase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class AccountSettingsViewModel(
    private val siteRepository: SiteRepository,
    private val identityRepository: IdentityRepository,
    private val mediaRepository: MediaRepository,
    private val userRepository: UserRepository,
    private val getSortTypesUseCase: GetSortTypesUseCase,
    private val logout: LogoutUseCase,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    MviDelegate<AccountSettingsMvi.Intent, AccountSettingsMvi.UiState, AccountSettingsMvi.Effect>
    by DefaultMviDelegate(initialState = AccountSettingsMvi.UiState()),
    AccountSettingsMvi {
    private var accountSettings: AccountSettingsModel? = null

    init {
        viewModelScope.launch {
            if (accountSettings == null) {
                refreshSettings()
                val availableSortTypes = getSortTypesUseCase.getTypesForPosts()
                updateState { it.copy(availableSortTypes = availableSortTypes) }
            }
        }
    }

    override fun reduce(intent: AccountSettingsMvi.Intent) {
        when (intent) {
            is AccountSettingsMvi.Intent.ChangeDisplayName -> handleChangeDisplayName(intent.value)

            is AccountSettingsMvi.Intent.ChangeEmail -> handleChangeEmail(intent.value)

            is AccountSettingsMvi.Intent.ChangeMatrixUserId -> handleChangeMatrixUserId(intent.value)

            is AccountSettingsMvi.Intent.ChangeBio -> handleChangeBio(intent.value)

            is AccountSettingsMvi.Intent.ChangeBot -> handleChangeBot(intent.value)

            is AccountSettingsMvi.Intent.ChangeSendNotificationsToEmail ->
                handleChangeSendNotificationsToEmail(intent.value)

            is AccountSettingsMvi.Intent.ChangeShowBotAccounts -> handleChangeShowBotAccounts(intent.value)

            is AccountSettingsMvi.Intent.ChangeShowNsfw -> handleChangeShowNsfw(intent.value)

            is AccountSettingsMvi.Intent.ChangeShowScores -> handleChangeShowScores(intent.value)

            is AccountSettingsMvi.Intent.ChangeShowDownVotes -> handleChangeShowDownVotes(intent.value)

            is AccountSettingsMvi.Intent.ChangeShowUpVotePercentage -> handleChangeShowUpVotePercentage(intent.value)

            is AccountSettingsMvi.Intent.ChangeShowUpVotes -> handleChangeShowUpVotes(intent.value)

            is AccountSettingsMvi.Intent.ChangeShowReadPosts -> handleChangeShowReadPosts(intent.value)

            is AccountSettingsMvi.Intent.AvatarSelected -> handleAvatarSelected(intent.value)

            is AccountSettingsMvi.Intent.BannerSelected -> handleBannerSelected(intent.value)

            is AccountSettingsMvi.Intent.DeleteAccount ->
                handleDeleteAccount(
                    deleteContent = intent.deleteContent,
                    password = intent.password,
                )

            AccountSettingsMvi.Intent.Submit -> handleSubmit()

            is AccountSettingsMvi.Intent.ChangeFeedType -> handleChangeFeedType(intent.value)

            is AccountSettingsMvi.Intent.ChangeSortType -> handleChangeSortType(intent.value)
        }
    }

    private fun handleChangeDisplayName(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    displayName = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeEmail(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    email = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeMatrixUserId(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    matrixUserId = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeBio(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    bio = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeBot(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    bot = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeSendNotificationsToEmail(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    sendNotificationsToEmail = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeShowBotAccounts(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    showBotAccounts = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeShowNsfw(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    showNsfw = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeShowScores(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    showScores = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeShowDownVotes(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    showDownVotes = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeShowUpVotePercentage(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    showUpVotePercentage = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeShowUpVotes(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    showUpVotes = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeShowReadPosts(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    showReadPosts = value,
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun handleChangeFeedType(value: ListingType) {
        viewModelScope.launch {
            updateState { it.copy(defaultListingType = value) }
        }
    }

    private fun handleChangeSortType(value: SortType) {
        viewModelScope.launch {
            updateState { it.copy(defaultSortType = value) }
        }
    }

    private suspend fun refreshSettings() {
        updateState { it.copy(loading = true) }
        val auth = identityRepository.authToken.value.orEmpty()
        accountSettings = siteRepository.getAccountSettings(auth)
        updateState {
            it.copy(
                loading = false,
                avatar = accountSettings?.avatar.orEmpty(),
                banner = accountSettings?.banner.orEmpty(),
                bio = accountSettings?.bio.orEmpty(),
                bot = accountSettings?.bot ?: false,
                sendNotificationsToEmail = accountSettings?.sendNotificationsToEmail ?: false,
                displayName = accountSettings?.displayName.orEmpty(),
                matrixUserId = accountSettings?.matrixUserId.orEmpty(),
                email = accountSettings?.email.orEmpty(),
                showBotAccounts = accountSettings?.showBotAccounts ?: false,
                showReadPosts = accountSettings?.showReadPosts ?: false,
                showNsfw = accountSettings?.showNsfw ?: false,
                defaultListingType = accountSettings?.defaultListingType ?: ListingType.All,
                defaultSortType = accountSettings?.defaultSortType ?: SortType.Active,
                showScores = accountSettings?.showScores ?: true,
                showUpVotes = accountSettings?.showUpVotes ?: false,
                showDownVotes = accountSettings?.showDownVotes ?: false,
                showUpVotePercentage = accountSettings?.showUpVotePercentage ?: false,
            )
        }
    }

    private fun handleAvatarSelected(bytes: ByteArray) {
        if (bytes.isEmpty()) {
            return
        }
        viewModelScope.launch(dispatcher) {
            updateState { it.copy(loading = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val url = mediaRepository.uploadImage(auth, bytes)
            if (url != null) {
                updateState {
                    it.copy(
                        avatar = url,
                        hasUnsavedChanges = true,
                        loading = false,
                    )
                }
            }
        }
    }

    private fun handleBannerSelected(bytes: ByteArray) {
        if (bytes.isEmpty()) {
            return
        }
        viewModelScope.launch(dispatcher) {
            updateState { it.copy(loading = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val url = mediaRepository.uploadImage(auth, bytes)
            if (url != null) {
                updateState {
                    it.copy(
                        banner = url,
                        hasUnsavedChanges = true,
                        loading = false,
                    )
                }
            }
        }
    }

    private fun handleDeleteAccount(deleteContent: Boolean, password: String) {
        viewModelScope.launch {
            if (password.isEmpty()) {
                emitEffect(
                    AccountSettingsMvi.Effect.SetDeleteAccountValidationError(
                        ValidationError.MissingField,
                    ),
                )
                return@launch
            }

            if (uiState.value.operationInProgress) {
                return@launch
            }

            emitEffect(AccountSettingsMvi.Effect.SetDeleteAccountValidationError(null))
            updateState { it.copy(operationInProgress = true) }

            val auth = identityRepository.authToken.value
            val success =
                userRepository.deleteAccount(
                    auth = auth,
                    deleteContent = deleteContent,
                    password = password,
                )

            if (success) {
                emitEffect(AccountSettingsMvi.Effect.CloseDeleteAccountDialog)
                logout()
                updateState { it.copy(operationInProgress = false) }
                emitEffect(AccountSettingsMvi.Effect.Close)
            } else {
                updateState { it.copy(operationInProgress = false) }
                emitEffect(
                    AccountSettingsMvi.Effect.SetDeleteAccountValidationError(
                        ValidationError.InvalidField,
                    ),
                )
            }
        }
    }

    private fun handleSubmit() {
        val currentState = uiState.value
        val settingsToSave =
            accountSettings?.copy(
                avatar = currentState.avatar,
                banner = currentState.banner,
                bio = currentState.bio,
                bot = currentState.bot,
                defaultListingType = currentState.defaultListingType,
                defaultSortType = currentState.defaultSortType,
                displayName = currentState.displayName,
                email = currentState.email,
                matrixUserId = currentState.matrixUserId,
                sendNotificationsToEmail = currentState.sendNotificationsToEmail,
                showBotAccounts = currentState.showBotAccounts,
                showNsfw = currentState.showNsfw,
                showReadPosts = currentState.showReadPosts,
                showScores = currentState.showScores,
                showUpVotes = currentState.showUpVotes,
                showDownVotes = currentState.showDownVotes,
                showUpVotePercentage = currentState.showUpVotePercentage,
            ) ?: return
        viewModelScope.launch(dispatcher) {
            updateState { it.copy(loading = true) }
            safeCallSuspend {
                val auth = identityRepository.authToken.value.orEmpty()
                siteRepository.updateAccountSettings(
                    auth = auth,
                    value = settingsToSave,
                )
                refreshSettings()
                updateState {
                    it.copy(
                        loading = false,
                        hasUnsavedChanges = false,
                    )
                }
                emitEffect(
                    AccountSettingsMvi.Effect.Success,
                )
            } ?: run {
                updateState { it.copy(loading = false) }
                emitEffect(
                    AccountSettingsMvi.Effect.Failure,
                )
            }
        }
    }
}
