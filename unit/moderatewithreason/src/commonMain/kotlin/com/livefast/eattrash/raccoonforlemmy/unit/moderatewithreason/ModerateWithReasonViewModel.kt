package com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.launch

@AssistedInject
class ModerateWithReasonViewModel(
    @Assisted private val actionId: Int,
    @Assisted private val contentId: Long,
    private val identityRepository: IdentityRepository,
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository,
    private val communityRepository: CommunityRepository,
) : ViewModel(),
    MviDelegate<
        ModerateWithReasonMvi.Intent,
        ModerateWithReasonMvi.UiState,
        ModerateWithReasonMvi.Effect,
        >
    by DefaultMviDelegate(initialState = ModerateWithReasonMvi.UiState()),
    ModerateWithReasonMvi {
    init {
        viewModelScope.launch {
            updateState { it.copy(action = actionId.toModerateWithReasonAction()) }
        }
    }

    override fun reduce(intent: ModerateWithReasonMvi.Intent) {
        when (intent) {
            is ModerateWithReasonMvi.Intent.SetText -> handleSetText(intent.value)
            ModerateWithReasonMvi.Intent.Submit -> handleSubmit()
        }
    }

    private fun handleSetText(value: String) {
        viewModelScope.launch {
            updateState {
                it.copy(text = value)
            }
        }
    }

    private fun handleSubmit() {
        if (uiState.value.loading) {
            return
        }
        val text = uiState.value.text

        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            safeCallSuspend {
                when (uiState.value.action) {
                    is ModerateWithReasonAction.HideCommunity -> {
                        communityRepository.hide(
                            communityId = contentId,
                            reason = text,
                            auth = auth,
                            hidden = true,
                        )
                    }

                    is ModerateWithReasonAction.PurgeComment -> {
                        commentRepository.purge(
                            commentId = contentId,
                            reason = text,
                            auth = auth,
                        )
                    }

                    is ModerateWithReasonAction.PurgeCommunity -> {
                        communityRepository.purge(
                            communityId = contentId,
                            reason = text,
                            auth = auth,
                        )
                    }

                    is ModerateWithReasonAction.PurgePost -> {
                        postRepository.purge(
                            postId = contentId,
                            reason = text,
                            auth = auth,
                        )
                    }

                    is ModerateWithReasonAction.PurgeUser -> {
                        userRepository.purge(
                            id = contentId,
                            reason = text,
                            auth = auth,
                        )
                    }

                    is ModerateWithReasonAction.RemoveComment -> {
                        commentRepository.remove(
                            commentId = contentId,
                            reason = text,
                            removed = true,
                            auth = auth,
                        )
                    }

                    is ModerateWithReasonAction.RemovePost -> {
                        postRepository.remove(
                            postId = contentId,
                            reason = text,
                            removed = true,
                            auth = auth,
                        )
                    }

                    is ModerateWithReasonAction.ReportComment -> {
                        commentRepository.report(
                            commentId = contentId,
                            reason = text,
                            auth = auth,
                        )
                    }

                    is ModerateWithReasonAction.ReportPost -> {
                        postRepository.report(
                            postId = contentId,
                            reason = text,
                            auth = auth,
                        )
                    }
                }
                emitEffect(ModerateWithReasonMvi.Effect.Success)
            } ?: emitEffect(ModerateWithReasonMvi.Effect.Failure)
            updateState { it.copy(loading = false) }
        }
    }

    companion object {
        fun getExtras(actionId: Int, contentId: Long) = CreationExtras {
            this[KEY_ACTION_ID] = actionId
            this[KEY_CONTENT_ID] = contentId
        }
    }
}

private val KEY_ACTION_ID = CreationExtras.Key<Int>()
private val KEY_CONTENT_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(ModerateWithReasonViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface ModerateWithReasonViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): ModerateWithReasonViewModel = create(
        actionId = extras[KEY_ACTION_ID] ?: error("actionId argument not found"),
        contentId = extras[KEY_CONTENT_ID] ?: error("contentId argument not found"),
    )

    fun create(@Assisted actionId: Int, @Assisted contentId: Long): ModerateWithReasonViewModel
}
