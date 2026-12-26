package com.livefast.eattrash.raccoonforlemmy.unit.drafts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.removeMatching
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenterEvent
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.DraftModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.DraftType
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DraftRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class DraftsViewModel(
    private val themeRepository: ThemeRepository,
    private val accountRepository: AccountRepository,
    private val draftRepository: DraftRepository,
    private val notificationCenter: NotificationCenter,
) : ViewModel(),
    MviDelegate<DraftsMvi.Intent, DraftsMvi.State, DraftsMvi.Effect>
    by DefaultMviDelegate(initialState = DraftsMvi.State()),
    DraftsMvi {
    init {
        viewModelScope.launch {
            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)

            notificationCenter
                .subscribe(NotificationCenterEvent.DraftDeleted::class)
                .onEach {
                    refresh()
                }.launchIn(this)

            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: DraftsMvi.Intent) {
        when (intent) {
            is DraftsMvi.Intent.ChangeSection -> handleChangeSection(intent.section)
            is DraftsMvi.Intent.Delete -> handleDelete(intent.model)
            DraftsMvi.Intent.Refresh -> handleRefresh()
        }
    }

    private fun handleChangeSection(section: DraftsSection) {
        viewModelScope.launch {
            updateState {
                it.copy(section = section)
            }
        }
    }

    private fun handleRefresh() {
        refresh()
    }

    private fun refresh(initial: Boolean = false) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    refreshing = !initial,
                    initial = initial,
                    loading = false,
                )
            }
            val currentState = uiState.value
            updateState { it.copy(loading = true) }
            val refreshing = currentState.refreshing
            val section = currentState.section
            val accountId = accountRepository.getActive()?.id ?: 0
            if (section == DraftsSection.Posts) {
                coroutineScope {
                    val itemList =
                        async {
                            draftRepository.getAll(
                                type = DraftType.Post,
                                accountId = accountId,
                            )
                        }.await()
                    val commentDrafts =
                        async {
                            if (initial && (currentState.commentDrafts.isEmpty() || refreshing)) {
                                // this is needed because otherwise on first selector change
                                // the lazy column scrolls back to top (it must have an empty data set)
                                draftRepository.getAll(
                                    type = DraftType.Comment,
                                    accountId = accountId,
                                )
                            } else {
                                currentState.commentDrafts
                            }
                        }.await()
                    updateState {
                        val postDrafts =
                            if (refreshing) {
                                itemList
                            } else {
                                it.postDrafts + itemList
                            }
                        it.copy(
                            postDrafts = postDrafts,
                            commentDrafts = commentDrafts,
                            loading = false,
                            refreshing = false,
                            initial = false,
                        )
                    }
                }
            } else {
                val itemList =
                    draftRepository.getAll(
                        type = DraftType.Comment,
                        accountId = accountId,
                    )
                updateState {
                    val commentDrafts =
                        if (refreshing) {
                            itemList
                        } else {
                            it.commentDrafts + itemList
                        }
                    it.copy(
                        commentDrafts = commentDrafts,
                        loading = false,
                        refreshing = false,
                        initial = false,
                    )
                }
            }
        }
    }

    private fun handleDelete(model: DraftModel) {
        viewModelScope.launch {
            model.id?.also { id ->
                draftRepository.delete(id)
            }
            updateState {
                if (model.type == DraftType.Post) {
                    it.copy(
                        postDrafts = it.postDrafts.removeMatching { e -> e.id == model.id },
                    )
                } else {
                    it.copy(
                        commentDrafts = it.commentDrafts.removeMatching { e -> e.id == model.id },
                    )
                }
            }
        }
    }
}
