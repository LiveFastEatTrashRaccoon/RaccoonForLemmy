package com.livefast.eattrash.raccoonforlemmy.unit.usertags.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviModelDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserTagRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.launch

@AssistedInject
class UserTagDetailViewModel(@Assisted private val tagId: Long, private val userTagRepository: UserTagRepository) :
    ViewModel(),
    MviModelDelegate<UserTagDetailMviModel.Intent, UserTagDetailMviModel.UiState, UserTagDetailMviModel.Effect>
    by DefaultMviModelDelegate(initialState = UserTagDetailMviModel.UiState()),
    UserTagDetailMviModel {
    init {
        viewModelScope.launch {
            if (uiState.value.initial) {
                val tag = userTagRepository.getById(tagId)
                updateState { it.copy(tag = tag) }
                refresh()
            }
        }
    }

    override fun reduce(intent: UserTagDetailMviModel.Intent) {
        when (intent) {
            UserTagDetailMviModel.Intent.Refresh -> viewModelScope.launch { refresh() }
            is UserTagDetailMviModel.Intent.Remove -> removeUser(intent.username)
        }
    }

    private suspend fun refresh() {
        val users = userTagRepository.getMembers(tagId)
        updateState {
            it.copy(
                users = users,
                initial = false,
            )
        }
    }

    private fun removeUser(username: String) {
        viewModelScope.launch {
            userTagRepository.removeMember(
                username = username,
                userTagId = tagId,
            )
            refresh()
        }
    }

    companion object {
        fun getExtras(tagId: Long) = CreationExtras {
            this[KEY_TAG_ID] = tagId
        }
    }
}

private val KEY_TAG_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(UserTagDetailViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface UserTagDetailViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): UserTagDetailViewModel = create(
        tagId = extras[KEY_TAG_ID] ?: error("tagId argument not found"),
    )

    fun create(@Assisted tagId: Long): UserTagDetailViewModel
}
