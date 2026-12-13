package com.livefast.eattrash.raccoonforlemmy.unit.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PrivateMessageModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.MediaRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PrivateMessageRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserRepository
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
class InboxChatViewModel(
    @Assisted private val otherUserId: Long,
    private val identityRepository: IdentityRepository,
    private val siteRepository: SiteRepository,
    private val messageRepository: PrivateMessageRepository,
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    private val mediaRepository: MediaRepository,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviModelDelegate<InboxChatMviModel.Intent, InboxChatMviModel.UiState, InboxChatMviModel.Effect>
    by DefaultMviModelDelegate(initialState = InboxChatMviModel.UiState()),
    InboxChatMviModel {
    private var currentPage: Int = 1

    init {
        viewModelScope.launch {
            launch {
                val auth = identityRepository.authToken.value.orEmpty()

                settingsRepository.currentSettings
                    .onEach { settings ->
                        updateState {
                            it.copy(
                                autoLoadImages = settings.autoLoadImages,
                                preferNicknames = settings.preferUserNicknames,
                            )
                        }
                    }.launchIn(this)
                notificationCenter
                    .subscribe(NotificationCenterEvent.Logout::class)
                    .onEach {
                        handleLogout()
                    }.launchIn(this)

                val currentUserId = siteRepository.getCurrentUser(auth)?.id ?: 0
                updateState { it.copy(currentUserId = currentUserId) }

                val user =
                    userRepository.get(
                        id = otherUserId,
                        auth = auth,
                    )
                updateState {
                    it.copy(
                        otherUserName = user?.name.orEmpty(),
                        otherUserAvatar = user?.avatar,
                    )
                }

                if (uiState.value.initial) {
                    refresh(initial = true)
                }
            }
        }
    }

    override fun reduce(intent: InboxChatMviModel.Intent) {
        when (intent) {
            InboxChatMviModel.Intent.LoadNextPage -> {
                viewModelScope.launch {
                    loadNextPage()
                }
            }

            is InboxChatMviModel.Intent.SubmitNewMessage -> {
                submitNewMessage(intent.value)
            }

            is InboxChatMviModel.Intent.ImageSelected -> {
                loadImageAndAppendUrlInBody(intent.value)
            }

            is InboxChatMviModel.Intent.EditMessage -> {
                uiState.value.messages.firstOrNull { it.id == intent.value }?.also { message ->
                    startEditingMessage(message)
                }
            }

            is InboxChatMviModel.Intent.DeleteMessage -> {
                uiState.value.messages.firstOrNull { it.id == intent.value }?.also { message ->
                    deleteMessage(message)
                }
            }
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        currentPage = 1
        updateState {
            it.copy(
                initial = initial,
                canFetchMore = true,
                refreshing = !initial,
                loading = false,
            )
        }
        loadNextPage()
    }

    private suspend fun loadNextPage(tryCount: Int = 0) {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }

        updateState { it.copy(loading = true) }
        val auth = identityRepository.authToken.value
        val refreshing = currentState.refreshing
        val itemList =
            messageRepository
                .getAll(
                    creatorId = otherUserId,
                    auth = auth,
                    page = currentPage,
                    unreadOnly = false,
                )?.onEach {
                    if (!it.read) {
                        markAsRead(true, it.id)
                    }
                }
        if (!itemList.isNullOrEmpty()) {
            currentPage++
        }

        val itemsToAdd =
            itemList.orEmpty().filter {
                it.creator?.id == otherUserId || it.recipient?.id == otherUserId
            }
        val shouldTryNextPage = itemsToAdd.isEmpty() && tryCount < 10
        updateState {
            val newItems =
                if (refreshing) {
                    itemsToAdd
                } else {
                    it.messages + itemsToAdd
                }
            it.copy(
                messages = newItems,
                loading = false,
                canFetchMore = itemList?.isEmpty() != true,
                refreshing = false,
                initial = !shouldTryNextPage,
            )
        }
        if (currentState.initial && shouldTryNextPage) {
            loadNextPage(tryCount + 1)
        }
    }

    private suspend fun markAsRead(read: Boolean, messageId: Long) {
        val auth = identityRepository.authToken.value
        val newMessage =
            messageRepository.markAsRead(
                read = read,
                messageId = messageId,
                auth = auth,
            )
        if (newMessage != null) {
            handleMessageUpdate(newMessage)
        }
    }

    private fun handleMessageUpdate(newMessage: PrivateMessageModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    messages =
                    it.messages.map { msg ->
                        if (msg.id == newMessage.id) {
                            newMessage
                        } else {
                            msg
                        }
                    },
                )
            }
        }
    }

    private fun loadImageAndAppendUrlInBody(bytes: ByteArray) {
        if (bytes.isEmpty()) {
            return
        }
        viewModelScope.launch {
            updateState { it.copy(loading = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val url = mediaRepository.uploadImage(auth, bytes)
            if (url != null) {
                emitEffect(InboxChatMviModel.Effect.AddImageToText(url))
            }
            updateState {
                it.copy(
                    loading = false,
                )
            }
        }
    }

    private fun startEditingMessage(message: PrivateMessageModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    editedMessageId = message.id,
                )
            }
        }
    }

    private fun submitNewMessage(text: String) {
        val editedMessageId = uiState.value.editedMessageId
        val isEditing = editedMessageId != null
        if (text.isNotEmpty()) {
            viewModelScope.launch {
                val auth = identityRepository.authToken.value
                val newMessage =
                    if (isEditing) {
                        messageRepository.edit(
                            messageId = editedMessageId,
                            message = text,
                            auth = auth,
                        )
                    } else {
                        messageRepository.create(
                            message = text,
                            recipientId = otherUserId,
                            auth = auth,
                        )
                    }
                val newMessages =
                    if (isEditing) {
                        uiState.value.messages.map { msg ->
                            if (msg.id == newMessage?.id) {
                                newMessage
                            } else {
                                msg
                            }
                        }
                    } else {
                        listOfNotNull(newMessage) + uiState.value.messages
                    }
                updateState {
                    it.copy(
                        messages = newMessages,
                        editedMessageId = null,
                    )
                }
                if (!isEditing) {
                    emitEffect(InboxChatMviModel.Effect.ScrollToBottom)
                }
            }
        }
    }

    private fun handleLogout() {
        viewModelScope.launch {
            updateState { it.copy(messages = emptyList()) }
        }
    }

    private fun deleteMessage(message: PrivateMessageModel) {
        viewModelScope.launch {
            val auth = identityRepository.authToken.value
            safeCallSuspend {
                messageRepository.delete(
                    messageId = message.id,
                    auth = auth,
                )
                updateState {
                    it.copy(messages = it.messages.filter { msg -> msg.id != message.id })
                }
            }
        }
    }

    companion object {
        fun getExtras(otherUserId: Long) = CreationExtras {
            this[KEY_OTHER_USER_ID] = otherUserId
        }
    }
}

private val KEY_OTHER_USER_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(InboxChatViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface InboxChatViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): InboxChatViewModel = create(
        otherUserId = extras[KEY_OTHER_USER_ID] ?: error("otherUserId argument not found"),
    )

    fun create(@Assisted otherUserId: Long): InboxChatViewModel
}
