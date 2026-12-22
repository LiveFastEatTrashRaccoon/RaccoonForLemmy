package com.livefast.eattrash.raccoonforlemmy.unit.reportlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticEffect
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentReportModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostReportModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommentRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@AssistedInject
class ReportListViewModel(
    @Assisted private val communityId: Long,
    private val identityRepository: IdentityRepository,
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    private val themeRepository: ThemeRepository,
    private val settingsRepository: SettingsRepository,
    private val hapticFeedback: HapticFeedback,
) : ViewModel(),
    MviDelegate<ReportListMvi.Intent, ReportListMvi.UiState, ReportListMvi.Effect>
    by DefaultMviDelegate(initialState = ReportListMvi.UiState()),
    ReportListMvi {
    private val currentPage = mutableMapOf<ReportListSection, Int>()

    init {
        viewModelScope.launch {
            themeRepository.postLayout
                .onEach { layout ->
                    updateState { it.copy(postLayout = layout) }
                }.launchIn(this)
            settingsRepository.currentSettings
                .onEach { settings ->
                    updateState {
                        it.copy(
                            autoLoadImages = settings.autoLoadImages,
                            preferNicknames = settings.preferUserNicknames,
                            swipeActionsEnabled = settings.enableSwipeActions,
                        )
                    }
                }.launchIn(this)

            if (uiState.value.initial) {
                refresh(initial = true)
            }
        }
    }

    override fun reduce(intent: ReportListMvi.Intent) {
        when (intent) {
            is ReportListMvi.Intent.ChangeSection -> handleChangeSection(intent.value)
            is ReportListMvi.Intent.ChangeUnresolvedOnly -> handleChangeUnresolvedOnly(intent.value)
            ReportListMvi.Intent.Refresh -> handleRefresh()
            ReportListMvi.Intent.LoadNextPage -> handleLoadNextPage()
            is ReportListMvi.Intent.ResolveComment -> handleResolveComment(intent.id)
            is ReportListMvi.Intent.ResolvePost -> handleResolvePost(intent.id)
            ReportListMvi.Intent.HapticIndication -> handleHapticIndication()
            is ReportListMvi.Intent.ChangeType -> handleChangeUnresolvedOnly(intent.unresolvedOnly)
        }
    }

    private fun handleRefresh() {
        viewModelScope.launch {
            refresh()
        }
    }

    private fun handleLoadNextPage() {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    private fun handleHapticIndication() {
        hapticFeedback.vibrate(effect = HapticEffect.Tick)
    }

    private fun handleChangeSection(section: ReportListSection) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    section = section,
                )
            }
        }
    }

    private fun handleChangeUnresolvedOnly(value: Boolean) {
        viewModelScope.launch {
            updateState {
                it.copy(unresolvedOnly = value)
            }
            emitEffect(ReportListMvi.Effect.BackToTop)
            delay(50.milliseconds)
            refresh(initial = true)
        }
    }

    private suspend fun refresh(initial: Boolean = false) {
        currentPage[ReportListSection.Posts] = 1
        currentPage[ReportListSection.Comments] = 1
        updateState {
            it.copy(
                canFetchMore = true,
                refreshing = !initial,
                initial = initial,
                loading = false,
            )
        }
        loadNextPage()
    }

    private suspend fun loadNextPage() {
        val currentState = uiState.value
        if (!currentState.canFetchMore || currentState.loading) {
            updateState { it.copy(refreshing = false) }
            return
        }

        updateState { it.copy(loading = true) }
        val auth = identityRepository.authToken.value.orEmpty()
        val refreshing = currentState.refreshing
        val section = currentState.section
        val unresolvedOnly = currentState.unresolvedOnly
        if (section == ReportListSection.Posts) {
            val page = currentPage[ReportListSection.Posts] ?: 1
            coroutineScope {
                val itemList =
                    async {
                        postRepository.getReports(
                            auth = auth,
                            communityId = communityId.takeIf { it != 0L },
                            page = page,
                            unresolvedOnly = unresolvedOnly,
                        )
                    }.await()
                val commentReports =
                    async {
                        if (page == 1 && (currentState.commentReports.isEmpty() || refreshing)) {
                            // this is needed because otherwise on first selector change
                            // the lazy column scrolls back to top (it must have an empty data set)
                            commentRepository
                                .getReports(
                                    auth = auth,
                                    communityId = communityId.takeIf { it != 0L },
                                    page = 1,
                                    unresolvedOnly = unresolvedOnly,
                                ).orEmpty()
                        } else {
                            currentState.commentReports
                        }
                    }.await()
                updateState {
                    val postReports =
                        if (refreshing) {
                            itemList.orEmpty()
                        } else {
                            it.postReports + itemList.orEmpty()
                        }
                    it.copy(
                        postReports = postReports,
                        commentReports = commentReports,
                        loading = false,
                        canFetchMore = itemList?.isEmpty() != true,
                        refreshing = false,
                        initial = false,
                    )
                }
                if (!itemList.isNullOrEmpty()) {
                    currentPage[ReportListSection.Posts] = page + 1
                }
            }
        } else {
            val page = currentPage[ReportListSection.Comments] ?: 1
            val itemList =
                commentRepository.getReports(
                    auth = auth,
                    communityId = communityId.takeIf { it != 0L },
                    page = page,
                    unresolvedOnly = unresolvedOnly,
                )

            updateState {
                val commentReports =
                    if (refreshing) {
                        itemList.orEmpty()
                    } else {
                        it.commentReports + itemList.orEmpty()
                    }
                it.copy(
                    commentReports = commentReports,
                    loading = false,
                    canFetchMore = itemList?.isEmpty() != true,
                    refreshing = false,
                    initial = false,
                )
            }
            if (!itemList.isNullOrEmpty()) {
                currentPage[ReportListSection.Comments] = page + 1
            }
        }
    }

    private fun handleResolvePost(id: Long) {
        val report = uiState.value.postReports.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            updateState { it.copy(asyncInProgress = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val newReport =
                postRepository.resolveReport(
                    reportId = report.id,
                    auth = auth,
                    resolved = !report.resolved,
                )
            updateState { it.copy(asyncInProgress = false) }
            if (newReport != null) {
                if (uiState.value.unresolvedOnly && newReport.resolved) {
                    handleReporDelete(newReport)
                } else {
                    handleReportUpdate(newReport)
                }
            }
        }
    }

    private fun handleResolveComment(id: Long) {
        val report = uiState.value.commentReports.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            updateState { it.copy(asyncInProgress = true) }
            val auth = identityRepository.authToken.value.orEmpty()
            val newReport =
                commentRepository.resolveReport(
                    reportId = report.id,
                    auth = auth,
                    resolved = !report.resolved,
                )
            updateState { it.copy(asyncInProgress = false) }
            if (newReport != null) {
                if (uiState.value.unresolvedOnly && newReport.resolved) {
                    handleReporDelete(newReport)
                } else {
                    handleReportUpdate(newReport)
                }
            }
        }
    }

    private fun handleReportUpdate(report: PostReportModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    postReports =
                    it.postReports.map { r ->
                        if (r.id == report.id) {
                            report
                        } else {
                            r
                        }
                    },
                )
            }
        }
    }

    private fun handleReportUpdate(report: CommentReportModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    commentReports =
                    it.commentReports.map { r ->
                        if (r.id == report.id) {
                            report
                        } else {
                            r
                        }
                    },
                )
            }
        }
    }

    private fun handleReporDelete(report: PostReportModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    postReports = it.postReports.filter { r -> r.id != report.id },
                )
            }
        }
    }

    private fun handleReporDelete(report: CommentReportModel) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    commentReports = it.commentReports.filter { r -> r.id != report.id },
                )
            }
        }
    }

    companion object {
        fun getExtras(communityId: Long) = CreationExtras {
            this[KEY_COMMUNITY_ID] = communityId
        }
    }
}

private val KEY_COMMUNITY_ID = CreationExtras.Key<Long>()

@AssistedFactory
@ViewModelAssistedFactoryKey(ReportListViewModel::class)
@ContributesIntoMap(AppScope::class)
fun interface ReportListViewModelFactory : ViewModelAssistedFactory {
    override fun create(extras: CreationExtras): ReportListViewModel = create(
        communityId = extras[KEY_COMMUNITY_ID] ?: error("communityId argument not found"),
    )

    fun create(@Assisted communityId: Long): ReportListViewModel
}
