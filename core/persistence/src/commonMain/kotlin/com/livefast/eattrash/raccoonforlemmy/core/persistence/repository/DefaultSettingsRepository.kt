package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toLong
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toVoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontScales
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.SettingsDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.SettingsUpsertParams
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toFabAction
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.persistence.settings.GetBy
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSettingsRepository(private val dao: SettingsDao) : SettingsRepository {
    override val currentSettings = MutableStateFlow(SettingsModel())
    override val currentBottomBarSections = MutableStateFlow<List<Int>>(emptyList())

    override suspend fun createSettings(settings: SettingsModel, accountId: Long) {
        dao.create(settings.toUpsertParams(accountId))
    }

    override suspend fun getSettings(accountId: Long): SettingsModel {
        val entity = dao.getBy(accountId).executeAsOneOrNull()
        return entity?.toModel() ?: SettingsModel()
    }

    override suspend fun updateSettings(settings: SettingsModel, accountId: Long) {
        dao.update(settings.toUpsertParams(accountId))
    }

    override fun changeCurrentSettings(settings: SettingsModel) {
        currentSettings.update { settings }
    }

    override fun changeCurrentBottomBarSections(sectionIds: List<Int>) {
        currentBottomBarSections.update { sectionIds }
    }
}

private fun Boolean.toDbLong(): Long = if (this) 1L else 0L

private fun List<ActionOnSwipe>.toDbString(): String = joinToString(",") { it.toInt().toString() }

private fun SettingsModel.toUpsertParams(accountId: Long) = SettingsUpsertParams(
    theme = theme.toLong(),
    uiFontScale = uiFontScale.toDouble(),
    uiFontFamily = uiFontFamily.toLong(),
    titleFontScale = contentFontScale.title.toDouble(),
    contentFontScale = contentFontScale.body.toDouble(),
    commentFontScale = contentFontScale.comment.toDouble(),
    ancillaryFontScale = contentFontScale.ancillary.toDouble(),
    locale = locale,
    defaultListingType = defaultListingType.toLong(),
    defaultPostSortType = defaultPostSortType.toLong(),
    defaultCommentSortType = defaultCommentSortType.toLong(),
    defaultCommentSortTypeProfile = defaultCommentSortTypeProfile.toLong(),
    defaultInboxType = defaultInboxType.toLong(),
    includeNsfw = includeNsfw.toDbLong(),
    blurNsfw = blurNsfw.toDbLong(),
    navigationTitlesVisible = navigationTitlesVisible.toDbLong(),
    dynamicColors = dynamicColors.toDbLong(),
    openUrlsInExternalBrowser = urlOpeningMode.toLong(),
    enableSwipeActions = enableSwipeActions.toDbLong(),
    enableDoubleTapAction = enableDoubleTapAction.toDbLong(),
    customSeedColor = customSeedColor?.toLong(),
    accountId = accountId,
    postLayout = postLayout.toLong(),
    separateUpAndDownVotes = voteFormat.toLong(),
    autoLoadImages = autoLoadImages.toDbLong(),
    autoExpandComments = autoExpandComments.toDbLong(),
    fullHeightImages = fullHeightImages.toDbLong(),
    upvoteColor = upVoteColor?.toLong(),
    downvoteColor = downVoteColor?.toLong(),
    hideNavigationBarWhileScrolling = hideNavigationBarWhileScrolling.toDbLong(),
    zombieModeInterval = zombieModeInterval.inWholeMilliseconds,
    zombieModeScrollAmount = zombieModeScrollAmount.toDouble(),
    markAsReadWhileScrolling = markAsReadWhileScrolling.toDbLong(),
    commentBarTheme = commentBarTheme.toLong(),
    replyColor = replyColor?.toLong(),
    saveColor = saveColor?.toLong(),
    searchPostTitleOnly = searchPostTitleOnly.toDbLong(),
    contentFontFamily = contentFontFamily.toLong(),
    edgeToEdge = edgeToEdge.toDbLong(),
    postBodyMaxLines = postBodyMaxLines?.toLong(),
    infiniteScrollEnabled = infiniteScrollEnabled.toDbLong(),
    actionsOnSwipeToStartPosts = actionsOnSwipeToStartPosts.toDbString(),
    actionsOnSwipeToEndPosts = actionsOnSwipeToEndPosts.toDbString(),
    actionsOnSwipeToStartComments = actionsOnSwipeToStartComments.toDbString(),
    actionsOnSwipeToEndComments = actionsOnSwipeToEndComments.toDbString(),
    actionsOnSwipeToStartInbox = actionsOnSwipeToStartInbox.toDbString(),
    actionsOnSwipeToEndInbox = actionsOnSwipeToEndInbox.toDbString(),
    opaqueSystemBars = systemBarTheme.toLong(),
    showScores = showScores.toDbLong(),
    preferUserNicknames = preferUserNicknames.toDbLong(),
    commentBarThickness = commentBarThickness.toLong(),
    commentIndentAmount = commentIndentAmount.toLong(),
    imageSourcePath = imageSourcePath.toDbLong(),
    defaultExploreType = defaultExploreType.toLong(),
    defaultLanguageId = defaultLanguageId,
    inboxBackgroundCheckPeriod = inboxBackgroundCheckPeriod?.inWholeMinutes,
    fadeReadPosts = fadeReadPosts.toDbLong(),
    showUnreadComments = showUnreadComments.toDbLong(),
    enableButtonsToScrollBetweenComments = enableButtonsToScrollBetweenComments.toDbLong(),
    fullWidthImages = fullWidthImages.toDbLong(),
    enableToggleFavoriteInNavDrawer = enableToggleFavoriteInNavDrawer.toDbLong(),
    inboxPreviewMaxLines = inboxPreviewMaxLines?.toLong(),
    defaultExploreResultType = defaultExploreResultType.toLong(),
    useAvatarAsProfileNavigationIcon = useAvatarAsProfileNavigationIcon.toDbLong(),
    randomThemeColor = randomThemeColor.toDbLong(),
    openPostWebPageOnImageClick = openPostWebPageOnImageClick.toDbLong(),
    restrictLocalUserSearch = restrictLocalUserSearch.toDbLong(),
    markAsReadOnInteraction = markAsReadOnInteraction.toDbLong(),
    fabActionHome = fabActionHome.toInt().toLong(),
    fabActionCommunity = fabActionCommunity.toInt().toLong(),
    fabActionPostDetail = fabActionPostDetail.toInt().toLong(),
)

private fun GetBy.toModel() = SettingsModel(
    id = id,
    theme = theme?.toInt() ?: 0,
    uiFontScale = uiFontScale.toFloat(),
    uiFontFamily = uiFontFamily.toInt(),
    contentFontScale =
    ContentFontScales(
        title = titleFontScale.toFloat(),
        body = contentFontScale.toFloat(),
        comment = commentFontScale.toFloat(),
        ancillary = ancillaryFontScale.toFloat(),
    ),
    locale = locale,
    defaultListingType = defaultListingType.toInt(),
    defaultPostSortType = defaultPostSortType.toInt(),
    defaultCommentSortType = defaultCommentSortType.toInt(),
    defaultCommentSortTypeProfile = defaultCommentSortTypeProfile.toInt(),
    defaultInboxType = defaultInboxType.toInt(),
    includeNsfw = includeNsfw != 0L,
    blurNsfw = blurNsfw != 0L,
    navigationTitlesVisible = navigationTitlesVisible != 0L,
    dynamicColors = dynamicColors != 0L,
    urlOpeningMode = openUrlsInExternalBrowser.toInt(),
    enableSwipeActions = enableSwipeActions != 0L,
    enableDoubleTapAction = enableDoubleTapAction != 0L,
    customSeedColor = customSeedColor?.toInt(),
    postLayout = postLayout.toInt(),
    voteFormat = separateUpAndDownVotes.toVoteFormat(),
    autoLoadImages = autoLoadImages != 0L,
    autoExpandComments = autoExpandComments != 0L,
    fullHeightImages = fullHeightImages != 0L,
    upVoteColor = upvoteColor?.toInt(),
    downVoteColor = downvoteColor?.toInt(),
    hideNavigationBarWhileScrolling = hideNavigationBarWhileScrolling != 0L,
    zombieModeInterval = zombieModeInterval.milliseconds,
    zombieModeScrollAmount = zombieModeScrollAmount.toFloat(),
    markAsReadWhileScrolling = markAsReadWhileScrolling != 0L,
    commentBarTheme = commentBarTheme.toInt(),
    replyColor = replyColor?.toInt(),
    saveColor = saveColor?.toInt(),
    searchPostTitleOnly = searchPostTitleOnly != 0L,
    contentFontFamily = contentFontFamily.toInt(),
    edgeToEdge = edgeToEdge != 0L,
    postBodyMaxLines = postBodyMaxLines?.toInt(),
    infiniteScrollEnabled = infiniteScrollEnabled != 0L,
    actionsOnSwipeToStartPosts =
    actionsOnSwipeToStartPosts
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull()?.toActionOnSwipe() }
        ?: ActionOnSwipe.DEFAULT_SWIPE_TO_START_POSTS,
    actionsOnSwipeToEndPosts =
    actionsOnSwipeToEndPosts
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull()?.toActionOnSwipe() }
        ?: ActionOnSwipe.DEFAULT_SWIPE_TO_END_POSTS,
    actionsOnSwipeToStartComments =
    actionsOnSwipeToStartComments
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull()?.toActionOnSwipe() }
        ?: ActionOnSwipe.DEFAULT_SWIPE_TO_START_COMMENTS,
    actionsOnSwipeToEndComments =
    actionsOnSwipeToEndComments
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull()?.toActionOnSwipe() }
        ?: ActionOnSwipe.DEFAULT_SWIPE_TO_END_COMMENTS,
    actionsOnSwipeToStartInbox =
    actionsOnSwipeToStartInbox
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull()?.toActionOnSwipe() }
        ?: ActionOnSwipe.DEFAULT_SWIPE_TO_START_INBOX,
    actionsOnSwipeToEndInbox =
    actionsOnSwipeToEndInbox
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull()?.toActionOnSwipe() }
        ?: ActionOnSwipe.DEFAULT_SWIPE_TO_END_INBOX,
    systemBarTheme = opaqueSystemBars?.toInt() ?: 0,
    showScores = showScores == 1L,
    preferUserNicknames = preferUserNicknames == 1L,
    commentBarThickness = commentBarThickness.toInt(),
    commentIndentAmount = commentIndentAmount.toInt(),
    imageSourcePath = imageSourcePath == 1L,
    defaultExploreType = defaultExploreType.toInt(),
    defaultLanguageId = defaultLanguageId,
    inboxBackgroundCheckPeriod = inboxBackgroundCheckPeriod?.minutes,
    fadeReadPosts = fadeReadPosts == 1L,
    showUnreadComments = showUnreadComments == 1L,
    enableButtonsToScrollBetweenComments = enableButtonsToScrollBetweenComments == 1L,
    fullWidthImages = fullWidthImages == 1L,
    enableToggleFavoriteInNavDrawer = enableToggleFavoriteInNavDrawer == 1L,
    inboxPreviewMaxLines = inboxPreviewMaxLines?.toInt(),
    defaultExploreResultType = defaultExploreResultType.toInt(),
    useAvatarAsProfileNavigationIcon = useAvatarAsProfileNavigationIcon == 1L,
    randomThemeColor = randomThemeColor == 1L,
    openPostWebPageOnImageClick = openPostWebPageOnImageClick == 1L,
    restrictLocalUserSearch = restrictLocalUserSearch == 1L,
    markAsReadOnInteraction = markAsReadOnInteraction == 1L,
    fabActionHome = fabActionHome.toInt().toFabAction(),
    fabActionCommunity = fabActionCommunity.toInt().toFabAction(),
    fabActionPostDetail = fabActionPostDetail.toInt().toFabAction(),
)
