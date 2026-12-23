package com.livefast.eattrash.raccoonforlemmy.unit.createcomment

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CreatePostSection
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.DraftModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.DraftType
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.CommunityPreferredLanguageRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DraftRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import com.livefast.eattrash.raccoonforlemmy.core.utils.datetime.epochMillis
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyItemCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyValueCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.MediaRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AssistedInject
class CreateCommentViewModel(
    @Assisted private val postId: Long,
    @Assisted private val parentId: Long,
    @Assisted private val editedCommentId: Long,
    @Assisted private val draftId: Long,
    private val identityRepository: IdentityRepository,
    private val commentRepository: CommentRepository,
    private val postRepository: PostRepository,
    private val mediaRepository: MediaRepository,
    private val siteRepository: SiteRepository,
    private val themeRepository: ThemeRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationCenter: NotificationCenter,
    private val itemCache: LemmyItemCache,
    private val accountRepository: AccountRepository,
    private val draftRepository: DraftRepository,
    private val communityPreferredLanguageRepository: CommunityPreferredLanguageRepository,
    private val lemmyValueCache: LemmyValueCache,
) : ViewModel(),
    MviDelegate<CreateCommentMvi.Intent, CreateCommentMvi.UiState, CreateCommentMvi.Effect>
    by DefaultMviDelegate(initialState = CreateCommentMvi.UiState()),
    CreateCommentMvi {
    init {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value.orEmpty()
            val originalPostFromCache = postId.let { itemCache.getPost(it) }
            val originalCommentFromCache = parentId.let { itemCache.getComment(it) }
            val editedComment = editedCommentId.let { itemCache.getComment(it) }
            val originalPost =
                if (originalPostFromCache != null && originalPostFromCache.title.isEmpty()) {
                    postRepository.get(originalPostFromCache.id) ?: originalPostFromCache
                } else {
                    originalPostFromCache
                }
            val originalComment =
                if (originalCommentFromCache != null && originalCommentFromCache.text.isNullOrEmpty()) {
                    commentRepository.getBy(
                        id = originalCommentFromCache.id,
                        auth = auth,
                    ) ?: originalCommentFromCache
                } else {
                    originalCommentFromCache
                }
            val communityHandle = originalPost?.community?.readableHandle.orEmpty()
            val preferredLanguageId = communityPreferredLanguageRepository.get(communityHandle)
            updateState {
                it.copy(
                    originalPost = originalPost,
                    originalComment = originalComment,
                    editedComment = editedComment,
                )
            }

            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)

            lemmyValueCache.isDownVoteEnabled
                .onEach { value ->
                    updateState {
                        it.copy(downVoteEnabled = value)
                    }
                }.launchIn(this)

            if (uiState.value.currentUser.isEmpty()) {
                val currentUser = siteRepository.getCurrentUser(auth)
                val languages = siteRepository.getLanguages(auth)
                if (currentUser != null) {
                    updateState {
                        it.copy(
                            currentUser = currentUser.name,
                            currentInstance = currentUser.host,
                            availableLanguages = languages,
                        )
                    }
                }
            }
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            voteFormat = settings.voteFormat,
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                            fullHeightImages = settings.fullHeightImages,
                            fullWidthImages = settings.fullWidthImages,
                            showScores = settings.showScores,
                            currentLanguageId = preferredLanguageId ?: settings.defaultLanguageId,
                        )
                    }
                }.launchIn(this)
        }
    }

    override fun reduce(intent: CreateCommentMvi.Intent) {
        when (intent) {
            is CreateCommentMvi.Intent.ChangeSection -> handleChangeSection(intent.value)
            is CreateCommentMvi.Intent.ImageSelected -> handleImageSelected(intent.value)
            is CreateCommentMvi.Intent.ChangeLanguage -> handleChangeLanguage(intent.value)
            is CreateCommentMvi.Intent.ChangeTextValue -> handleChangeTextValue(intent.value)
            is CreateCommentMvi.Intent.Send -> handleSend()
            is CreateCommentMvi.Intent.SaveDraft -> handleSaveDraft()
        }
    }

    private fun handleChangeSection(value: CreatePostSection) {
        viewModelScope.launch {
            updateState { it.copy(section = value) }
        }
    }

    private fun handleChangeLanguage(value: Long?) {
        viewModelScope.launch {
            updateState { it.copy(currentLanguageId = value) }
        }
    }

    private fun handleChangeTextValue(value: TextFieldValue) {
        viewModelScope.launch {
            updateState { it.copy(textValue = value) }
        }
    }

    private fun handleSend() {
        val currentState = uiState.value
        if (currentState.loading) {
            return
        }

        viewModelScope.launch {
            updateState {
                it.copy(
                    textError = null,
                )
            }
        }
        val text = currentState.textValue.text.trim()
        val languageId = currentState.currentLanguageId

        var valid = true
        if (text.isEmpty()) {
            viewModelScope.launch {
                updateState {
                    it.copy(
                        textError = ValidationError.MissingField,
                    )
                }
            }
            valid = false
        }
        if (!valid) {
            return
        }

        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            safeCallSuspend {
                val auth = identityRepository.authToken.value.orEmpty()
                when {
                    editedCommentId != 0L -> {
                        commentRepository.edit(
                            commentId = editedCommentId,
                            text = text,
                            languageId = languageId,
                            auth = auth,
                        )
                    }

                    postId != 0L -> {
                        commentRepository.create(
                            postId = postId,
                            parentId = parentId,
                            text = text,
                            languageId = languageId,
                            auth = auth,
                        )
                    }
                }
                // the comment count has changed, emits update
                emitPostUpdateNotification()
                if (draftId != 0L) {
                    deleteDraft()
                }
                emitEffect(CreateCommentMvi.Effect.Success(new = editedCommentId == 0L))
            } ?: emitEffect(CreateCommentMvi.Effect.Failure)
            updateState { it.copy(loading = false) }
        }
    }

    private suspend fun emitPostUpdateNotification() {
        val postId = postId.takeIf { it != 0L } ?: return
        val auth = identityRepository.authToken.value
        val newPost = postRepository.get(postId, auth)
        if (newPost != null) {
            notificationCenter.send(NotificationCenterEvent.PostUpdated(newPost))
        }
    }

    private fun handleImageSelected(bytes: ByteArray) {
        if (bytes.isEmpty()) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val url = mediaRepository.uploadImage(auth, bytes)
            if (url != null) {
                val newValue =
                    uiState.value.textValue.let {
                        it.copy(text = it.text + "\n![]($url)")
                    }
                updateState {
                    it.copy(
                        textValue = newValue,
                        loading = false,
                    )
                }
            } else {
                updateState {
                    it.copy(
                        loading = false,
                    )
                }
            }
        }
    }

    private fun handleSaveDraft() {
        val currentState = uiState.value
        if (currentState.loading) {
            return
        }
        val body = currentState.textValue.text
        val languageId = currentState.currentLanguageId

        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            updateState { it.copy(loading = true) }
            val draft =
                DraftModel(
                    id = draftId,
                    type = DraftType.Comment,
                    body = body,
                    postId = postId,
                    parentId = parentId,
                    languageId = languageId,
                    date = epochMillis(),
                    reference =
                    if (currentState.originalComment != null) {
                        currentState.originalComment.text
                    } else {
                        currentState.originalPost?.title
                    },
                )
            if (draftId == 0L) {
                draftRepository.create(
                    model = draft,
                    accountId = accountId,
                )
            } else {
                draftRepository.update(draft)
            }
            updateState { it.copy(loading = false) }
            emitEffect(CreateCommentMvi.Effect.DraftSaved)
        }
    }

    private suspend fun deleteDraft() {
        if (draftId != 0L) {
            draftRepository.delete(draftId)
        }
        notificationCenter.send(NotificationCenterEvent.DraftDeleted)
    }

    companion object {
        fun getExtras(postId: Long, parentId: Long, editedCommentId: Long, draftId: Long) = CreationExtras {
            this[KEY_POST_ID] = postId
            this[KEY_PARENT_ID] = parentId
            this[KEY_EDITED_COMMENT_ID] = editedCommentId
            this[KEY_DRAFT_ID] = draftId
        }
    }
}

private val KEY_POST_ID = CreationExtras.Key<Long>()
private val KEY_PARENT_ID = CreationExtras.Key<Long>()
private val KEY_EDITED_COMMENT_ID = CreationExtras.Key<Long>()
private val KEY_DRAFT_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(CreateCommentViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface CreateCommentViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): CreateCommentViewModel = create(
        postId = extras[KEY_POST_ID] ?: error("postId argument not found"),
        parentId = extras[KEY_PARENT_ID] ?: error("parentId argument not found"),
        editedCommentId = extras[KEY_EDITED_COMMENT_ID] ?: error("editedCommentId argument not found"),
        draftId = extras[KEY_DRAFT_ID] ?: error("draftId argument not found"),
    )

    fun create(
        @Assisted postId: Long,
        @Assisted parentId: Long,
        @Assisted editedCommentId: Long,
        @Assisted draftId: Long,
    ): CreateCommentViewModel
}
