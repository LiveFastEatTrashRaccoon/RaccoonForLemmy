package com.livefast.eattrash.raccoonforlemmy.unit.reportlist

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentReportModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostReportModel

enum class ReportListSection {
    Posts,
    Comments,
}

interface ReportListMvi : Mvi<ReportListMvi.Intent, ReportListMvi.UiState, ReportListMvi.Effect> {
    sealed interface Intent {
        data object HapticIndication : Intent

        data class ChangeSection(val value: ReportListSection) : Intent

        data class ChangeUnresolvedOnly(val value: Boolean) : Intent

        data object LoadNextPage : Intent

        data object Refresh : Intent

        data class ResolvePost(val id: Long) : Intent

        data class ResolveComment(val id: Long) : Intent

        data class ChangeType(val unresolvedOnly: Boolean) : Intent
    }

    data class UiState(
        val section: ReportListSection = ReportListSection.Posts,
        val unresolvedOnly: Boolean = true,
        val refreshing: Boolean = false,
        val loading: Boolean = false,
        val initial: Boolean = true,
        val asyncInProgress: Boolean = false,
        val swipeActionsEnabled: Boolean = true,
        val autoLoadImages: Boolean = true,
        val preferNicknames: Boolean = true,
        val postLayout: PostLayout = PostLayout.Card,
        val canFetchMore: Boolean = true,
        val postReports: List<PostReportModel> = emptyList(),
        val commentReports: List<CommentReportModel> = emptyList(),
    ) {
        val canLoadMore: Boolean
            get() {
                val isBusy = initial || loading || refreshing
                return canFetchMore && !isBusy
            }
    }

    sealed interface Effect {
        data object BackToTop : Effect
    }
}
