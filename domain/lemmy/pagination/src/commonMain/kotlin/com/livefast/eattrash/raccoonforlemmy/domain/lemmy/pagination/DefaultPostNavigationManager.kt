package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.pagination

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultPostNavigationManager(private val postPaginationManager: PostPaginationManager) :
    PostNavigationManager {
    override val canNavigate = MutableStateFlow(false)

    private var states: MutableList<PostPaginationManagerState> = mutableListOf()

    override fun push(state: PostPaginationManagerState) {
        states += state
        canNavigate.value = true
        postPaginationManager.restoreState(state)
    }

    override fun pop() {
        states.removeLastOrNull()
        val canStillNavigate = states.isNotEmpty()
        canNavigate.value = canStillNavigate
        if (canStillNavigate) {
            states.lastOrNull()?.also { lastState ->
                postPaginationManager.restoreState(lastState)
            }
        } else {
            postPaginationManager.reset()
        }
    }

    override suspend fun getPrevious(postId: Long): PostModel? {
        val history = postPaginationManager.history
        val index =
            history
                .indexOfFirst { it.id == postId }
                .takeIf { it >= 0 } ?: return null
        return when (index) {
            0 -> null
            else -> history.getOrNull(index - 1)
        }
    }

    override suspend fun getNext(postId: Long): PostModel? {
        val history = postPaginationManager.history
        val index =
            history
                .indexOfFirst { it.id == postId }
                .takeIf { it >= 0 } ?: return null
        return when {
            index < history.lastIndex -> history[index + 1]

            !postPaginationManager.canFetchMore -> null

            else ->
                run {
                    val newPosts = postPaginationManager.loadNextPage()
                    val newIndex = newPosts.indexOfFirst { it.id == postId }
                    newPosts.getOrNull(newIndex + 1)
                }
        }
    }
}
