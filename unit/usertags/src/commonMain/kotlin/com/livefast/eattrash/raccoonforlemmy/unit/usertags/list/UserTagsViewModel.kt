package com.livefast.eattrash.raccoonforlemmy.unit.usertags.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagType
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.isSpecial
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserTagRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.UserTagHelper
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class UserTagsViewModel(
    private val accountRepository: AccountRepository,
    private val userTagRepository: UserTagRepository,
    private val userTagHelper: UserTagHelper,
) : ViewModel(),
    MviDelegate<UserTagsMvi.Intent, UserTagsMvi.UiState, UserTagsMvi.Effect>
    by DefaultMviDelegate(initialState = UserTagsMvi.UiState()),
    UserTagsMvi {
    init {
        viewModelScope.launch {
            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: UserTagsMvi.Intent) {
        when (intent) {
            UserTagsMvi.Intent.Refresh -> handleRefresh()

            is UserTagsMvi.Intent.Add ->
                handleAdd(name = intent.name, color = intent.color)

            is UserTagsMvi.Intent.Edit ->
                handleEdit(
                    id = intent.id,
                    name = intent.name,
                    color = intent.color,
                    type = intent.type,
                )

            is UserTagsMvi.Intent.Delete -> handleDelete(intent.id)
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        val accountId = accountRepository.getActive()?.id ?: return
        updateState {
            it.copy(
                initial = initial,
                refreshing = !initial,
            )
        }
        val (specialTags, regularTags) =
            userTagRepository
                .getAll(accountId)
                .partition { it.isSpecial }
                .let { (specialTags, regularTags) ->
                    specialTags.sortedBy { it.name } to regularTags.sortedBy { it.name }
                }
        updateState {
            it.copy(
                specialTags = specialTags,
                regularTags = regularTags,
                initial = false,
                refreshing = false,
            )
        }
    }

    private fun handleAdd(name: String, color: Int?) {
        viewModelScope.launch {
            val accountId = accountRepository.getActive()?.id ?: return@launch
            val tag = UserTagModel(name = name, color = color)
            userTagRepository.create(tag, accountId)
            userTagHelper.clear()
            refresh()
        }
    }

    private fun handleEdit(id: Long, name: String, color: Int?, type: UserTagType) {
        viewModelScope.launch {
            userTagRepository.update(
                id = id,
                name = name,
                color = color,
                type = type.toInt(),
            )
            userTagHelper.clear()
            refresh()
        }
    }

    private fun handleDelete(id: Long) {
        viewModelScope.launch {
            userTagRepository.delete(id)
            userTagHelper.clear()
            refresh()
        }
    }
}
