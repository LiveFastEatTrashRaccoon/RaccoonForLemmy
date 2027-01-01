package com.livefast.eattrash.raccoonforlemmy.unit.ban

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.BanUserParams
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.launch

@AssistedInject
class BanUserViewModel(
    @Assisted private val userId: Long,
    @Assisted private val communityId: Long,
    @Assisted private val newValue: Boolean,
    @Assisted private val postId: Long,
    @Assisted private val commentId: Long,
    private val identityRepository: IdentityRepository,
    private val communityRepository: CommunityRepository,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<BanUserMvi.Intent, BanUserMvi.UiState, BanUserMvi.Effect>
    by DefaultMviDelegate(initialState = BanUserMvi.UiState()),
    BanUserMvi {
    init {
        viewModelScope.launch {
            updateState {
                it.copy(targetBanValue = newValue)
            }
        }
    }

    override fun reduce(intent: BanUserMvi.Intent) {
        when (intent) {
            BanUserMvi.Intent.IncrementDays -> handleIncrementDays()
            BanUserMvi.Intent.DecrementDays -> handleDecrementDays()
            is BanUserMvi.Intent.ChangePermanent -> handleChangePermanent(intent.value)
            is BanUserMvi.Intent.ChangeRemoveData -> handleChangeRemoveData(intent.value)
            is BanUserMvi.Intent.SetText -> handleSetText(intent.value)
            BanUserMvi.Intent.Submit -> handleSubmit()
        }
    }

    private fun handleChangePermanent(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(permanent = value) }
        }
    }

    private fun handleChangeRemoveData(value: Boolean) {
        viewModelScope.launch {
            updateState { it.copy(removeData = value) }
        }
    }

    private fun handleSetText(value: String) {
        viewModelScope.launch {
            updateState { it.copy(text = value) }
        }
    }

    private fun handleIncrementDays() {
        viewModelScope.launch {
            val newValue = uiState.value.days + 1
            updateState { it.copy(days = newValue) }
        }
    }

    private fun handleDecrementDays() {
        viewModelScope.launch {
            val newValue = (uiState.value.days - 1).coerceAtLeast(1)
            updateState { it.copy(days = newValue) }
        }
    }

    private fun handleSubmit() {
        val currentState = uiState.value
        if (currentState.loading) {
            return
        }
        val text = currentState.text
        val removeData = currentState.removeData.takeIf { newValue } ?: false
        val days = currentState.days.toLong().takeIf { newValue }

        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            safeCallSuspend {
                val auth = identityRepository.authToken.value.orEmpty()
                val newUser =
                    communityRepository.banUser(
                        auth = auth,
                        params =
                        BanUserParams(
                            userId = userId,
                            communityId = communityId,
                            ban = newValue,
                            expires = days,
                            reason = text,
                            removeData = removeData,
                        ),
                    )
                if (newUser != null) {
                    postId.takeIf { it != 0L }?.also {
                        val evt =
                            NotificationCenterEvent.UserBannedPost(
                                postId = it,
                                user = newUser,
                            )
                        notificationCenter.send(evt)
                    }
                    commentId.takeIf { it != 0L }?.also {
                        val evt =
                            NotificationCenterEvent.UserBannedComment(
                                commentId = it,
                                user = newUser,
                            )
                        notificationCenter.send(evt)
                    }
                }
                emitEffect(BanUserMvi.Effect.Success)
            } ?: emitEffect(BanUserMvi.Effect.Failure)
            updateState { it.copy(loading = false) }
        }
    }

    companion object {
        fun getExtras(userId: Long, communityId: Long, newValue: Boolean, postId: Long, commentId: Long) =
            CreationExtras {
                this[KEY_USER_ID] = userId
                this[KEY_COMMUNITY_ID] = communityId
                this[KEY_NEW_VALUE] = newValue
                this[KEY_POST_ID] = postId
                this[KEY_COMMENT_ID] = commentId
            }
    }
}

private val KEY_USER_ID = CreationExtras.Key<Long>()
private val KEY_COMMUNITY_ID = CreationExtras.Key<Long>()
private val KEY_NEW_VALUE = CreationExtras.Key<Boolean>()
private val KEY_POST_ID = CreationExtras.Key<Long>()
private val KEY_COMMENT_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(BanUserViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface BanUserViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): BanUserViewModel = create(
        userId = extras[KEY_USER_ID] ?: error("userId argument not found"),
        communityId = extras[KEY_COMMUNITY_ID] ?: error("communityId argument not found"),
        newValue = extras[KEY_NEW_VALUE] ?: error("newValue argument not found"),
        postId = extras[KEY_POST_ID] ?: error("postId argument not found"),
        commentId = extras[KEY_COMMENT_ID] ?: error("commentId argument not found"),
    )

    fun create(
        @Assisted userId: Long,
        @Assisted communityId: Long,
        @Assisted newValue: Boolean,
        @Assisted postId: Long,
        @Assisted commentId: Long,
    ): BanUserViewModel
}
