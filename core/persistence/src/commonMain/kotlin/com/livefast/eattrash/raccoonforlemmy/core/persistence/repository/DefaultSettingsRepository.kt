package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toLong
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toVoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontScales
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.SettingsDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toFabAction
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.persistence.settings.GetBy
import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

private const val KEY_ENABLE_ALTERNATE_MARKDOWN_RENDERING = "enableAlternateMarkdownRendering"

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSettingsRepository(private val dao: SettingsDao, private val keyStore: TemporaryKeyStore) :
    SettingsRepository {
    override val currentSettings = MutableStateFlow(SettingsModel())
    override val currentBottomBarSections = MutableStateFlow<List<Int>>(emptyList())

    override suspend fun createSettings(settings: SettingsModel, accountId: Long) {
        dao.create(
            theme = settings.theme.toLong(),
            uiFontScale = settings.uiFontScale.toDouble(),
            uiFontFamily = settings.uiFontFamily.toLong(),
            titleFontScale = settings.contentFontScale.title.toDouble(),
            contentFontScale = settings.contentFontScale.body.toDouble(),
            commentFontScale = settings.contentFontScale.comment.toDouble(),
            ancillaryFontScale = settings.contentFontScale.ancillary.toDouble(),
            locale = settings.locale,
            defaultListingType = settings.defaultListingType.toLong(),
            defaultPostSortType = settings.defaultPostSortType.toLong(),
            defaultCommentSortType = settings.defaultCommentSortType.toLong(),
            defaultCommentSortTypeProfile = settings.defaultCommentSortTypeProfile.toLong(),
            defaultInboxType = settings.defaultInboxType.toLong(),
            includeNsfw = if (settings.includeNsfw) 1L else 0L,
            blurNsfw = if (settings.blurNsfw) 1L else 0L,
            navigationTitlesVisible = if (settings.navigationTitlesVisible) 1L else 0L,
            dynamicColors = if (settings.dynamicColors) 1L else 0L,
            openUrlsInExternalBrowser = settings.urlOpeningMode.toLong(),
            enableSwipeActions = if (settings.enableSwipeActions) 1L else 0L,
            enableDoubleTapAction = if (settings.enableDoubleTapAction) 1L else 0L,
            customSeedColor = settings.customSeedColor?.toLong(),
            accountId = accountId,
            postLayout = settings.postLayout.toLong(),
            separateUpAndDownVotes = settings.voteFormat.toLong(),
            autoLoadImages = if (settings.autoLoadImages) 1 else 0,
            autoExpandComments = if (settings.autoExpandComments) 1 else 0,
            fullHeightImages = if (settings.fullHeightImages) 1 else 0,
            upvoteColor = settings.upVoteColor?.toLong(),
            downvoteColor = settings.downVoteColor?.toLong(),
            hideNavigationBarWhileScrolling = if (settings.hideNavigationBarWhileScrolling) 1 else 0,
            zombieModeInterval = settings.zombieModeInterval.inWholeMilliseconds,
            zombieModeScrollAmount = settings.zombieModeScrollAmount.toDouble(),
            markAsReadWhileScrolling = if (settings.markAsReadWhileScrolling) 1 else 0,
            commentBarTheme = settings.commentBarTheme.toLong(),
            replyColor = settings.replyColor?.toLong(),
            saveColor = settings.saveColor?.toLong(),
            searchPostTitleOnly = if (settings.searchPostTitleOnly) 1 else 0,
            contentFontFamily = settings.contentFontFamily.toLong(),
            edgeToEdge = if (settings.edgeToEdge) 1 else 0,
            postBodyMaxLines = settings.postBodyMaxLines?.toLong(),
            infiniteScrollEnabled = if (settings.infiniteScrollEnabled) 1 else 0,
            actionsOnSwipeToStartPosts =
            settings.actionsOnSwipeToStartPosts
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToEndPosts =
            settings.actionsOnSwipeToEndPosts
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToStartComments =
            settings.actionsOnSwipeToStartComments
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToEndComments =
            settings.actionsOnSwipeToEndComments
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToStartInbox =
            settings.actionsOnSwipeToStartInbox
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToEndInbox =
            settings.actionsOnSwipeToEndInbox
                .map { it.toInt() }
                .joinToString(","),
            opaqueSystemBars = settings.systemBarTheme.toLong(),
            showScores = if (settings.showScores) 1L else 0L,
            preferUserNicknames = if (settings.preferUserNicknames) 1L else 0L,
            commentBarThickness = settings.commentBarThickness.toLong(),
            commentIndentAmount = settings.commentIndentAmount.toLong(),
            imageSourcePath = if (settings.imageSourcePath) 1L else 0L,
            defaultExploreType = settings.defaultExploreType.toLong(),
            defaultLanguageId = settings.defaultLanguageId,
            inboxBackgroundCheckPeriod = settings.inboxBackgroundCheckPeriod?.inWholeMinutes,
            fadeReadPosts = if (settings.fadeReadPosts) 1L else 0L,
            showUnreadComments = if (settings.showUnreadComments) 1L else 0L,
            enableButtonsToScrollBetweenComments = if (settings.enableButtonsToScrollBetweenComments) 1L else 0L,
            fullWidthImages = if (settings.fullWidthImages) 1L else 0L,
            enableToggleFavoriteInNavDrawer = if (settings.enableToggleFavoriteInNavDrawer) 1L else 0L,
            inboxPreviewMaxLines = settings.inboxPreviewMaxLines?.toLong(),
            defaultExploreResultType = settings.defaultExploreResultType.toLong(),
            useAvatarAsProfileNavigationIcon = if (settings.useAvatarAsProfileNavigationIcon) 1L else 0L,
            randomThemeColor = if (settings.randomThemeColor) 1L else 0L,
            openPostWebPageOnImageClick = if (settings.openPostWebPageOnImageClick) 1L else 0L,
            restrictLocalUserSearch = if (settings.restrictLocalUserSearch) 1L else 0L,
            markAsReadOnInteraction = if (settings.markAsReadOnInteraction) 1L else 0L,
            fabActionHome = settings.fabActionHome.toInt().toLong(),
            fabActionCommunity = settings.fabActionCommunity.toInt().toLong(),
            fabActionPostDetail = settings.fabActionPostDetail.toInt().toLong(),
        )
    }

    override suspend fun getSettings(accountId: Long): SettingsModel {
        val entity = dao.getBy(accountId).executeAsOneOrNull()
        val result = entity?.toModel() ?: SettingsModel()
        return result.copy(
            enableAlternateMarkdownRendering =
            keyStore.get(
                KEY_ENABLE_ALTERNATE_MARKDOWN_RENDERING,
                false,
            ),
        )
    }

    override suspend fun updateSettings(settings: SettingsModel, accountId: Long) {
        keyStore.save(
            KEY_ENABLE_ALTERNATE_MARKDOWN_RENDERING,
            settings.enableAlternateMarkdownRendering,
        )
        dao.update(
            theme = settings.theme.toLong(),
            uiFontScale = settings.uiFontScale.toDouble(),
            uiFontFamily = settings.uiFontFamily.toLong(),
            titleFontScale = settings.contentFontScale.title.toDouble(),
            contentFontScale = settings.contentFontScale.body.toDouble(),
            commentFontScale = settings.contentFontScale.comment.toDouble(),
            ancillaryFontScale = settings.contentFontScale.ancillary.toDouble(),
            locale = settings.locale,
            defaultListingType = settings.defaultListingType.toLong(),
            defaultPostSortType = settings.defaultPostSortType.toLong(),
            defaultCommentSortType = settings.defaultCommentSortType.toLong(),
            defaultCommentSortTypeProfile = settings.defaultCommentSortTypeProfile.toLong(),
            defaultInboxType = settings.defaultInboxType.toLong(),
            includeNsfw = if (settings.includeNsfw) 1L else 0L,
            blurNsfw = if (settings.blurNsfw) 1L else 0L,
            navigationTitlesVisible = if (settings.navigationTitlesVisible) 1L else 0L,
            dynamicColors = if (settings.dynamicColors) 1L else 0L,
            openUrlsInExternalBrowser = settings.urlOpeningMode.toLong(),
            enableSwipeActions = if (settings.enableSwipeActions) 1L else 0L,
            enableDoubleTapAction = if (settings.enableDoubleTapAction) 1L else 0L,
            customSeedColor = settings.customSeedColor?.toLong(),
            postLayout = settings.postLayout.toLong(),
            separateUpAndDownVotes = settings.voteFormat.toLong(),
            autoLoadImages = if (settings.autoLoadImages) 1L else 0L,
            autoExpandComments = if (settings.autoExpandComments) 1L else 0L,
            fullHeightImages = if (settings.fullHeightImages) 1L else 0L,
            accountId = accountId,
            upvoteColor = settings.upVoteColor?.toLong(),
            downvoteColor = settings.downVoteColor?.toLong(),
            hideNavigationBarWhileScrolling = if (settings.hideNavigationBarWhileScrolling) 1L else 0L,
            zombieModeInterval = settings.zombieModeInterval.inWholeMilliseconds,
            zombieModeScrollAmount = settings.zombieModeScrollAmount.toDouble(),
            markAsReadWhileScrolling = if (settings.markAsReadWhileScrolling) 1L else 0L,
            commentBarTheme = settings.commentBarTheme.toLong(),
            replyColor = settings.replyColor?.toLong(),
            saveColor = settings.saveColor?.toLong(),
            searchPostTitleOnly = if (settings.searchPostTitleOnly) 1L else 0L,
            contentFontFamily = settings.contentFontFamily.toLong(),
            edgeToEdge = if (settings.edgeToEdge) 1L else 0L,
            postBodyMaxLines = settings.postBodyMaxLines?.toLong(),
            infiniteScrollEnabled = if (settings.infiniteScrollEnabled) 1L else 0L,
            actionsOnSwipeToStartPosts =
            settings.actionsOnSwipeToStartPosts
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToEndPosts =
            settings.actionsOnSwipeToEndPosts
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToStartComments =
            settings.actionsOnSwipeToStartComments
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToEndComments =
            settings.actionsOnSwipeToEndComments
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToStartInbox =
            settings.actionsOnSwipeToStartInbox
                .map { it.toInt() }
                .joinToString(","),
            actionsOnSwipeToEndInbox =
            settings.actionsOnSwipeToEndInbox
                .map { it.toInt() }
                .joinToString(","),
            opaqueSystemBars = settings.systemBarTheme.toLong(),
            showScores = if (settings.showScores) 1L else 0L,
            preferUserNicknames = if (settings.preferUserNicknames) 1L else 0L,
            commentBarThickness = settings.commentBarThickness.toLong(),
            commentIndentAmount = settings.commentIndentAmount.toLong(),
            imageSourcePath = if (settings.imageSourcePath) 1L else 0L,
            defaultExploreType = settings.defaultExploreType.toLong(),
            defaultLanguageId = settings.defaultLanguageId,
            inboxBackgroundCheckPeriod = settings.inboxBackgroundCheckPeriod?.inWholeMinutes,
            fadeReadPosts = if (settings.fadeReadPosts) 1L else 0L,
            showUnreadComments = if (settings.showUnreadComments) 1L else 0L,
            enableButtonsToScrollBetweenComments = if (settings.enableButtonsToScrollBetweenComments) 1L else 0L,
            fullWidthImages = if (settings.fullWidthImages) 1L else 0L,
            enableToggleFavoriteInNavDrawer = if (settings.enableToggleFavoriteInNavDrawer) 1L else 0L,
            inboxPreviewMaxLines = settings.inboxPreviewMaxLines?.toLong(),
            defaultExploreResultType = settings.defaultExploreResultType.toLong(),
            useAvatarAsProfileNavigationIcon = if (settings.useAvatarAsProfileNavigationIcon) 1L else 0L,
            randomThemeColor = if (settings.randomThemeColor) 1L else 0L,
            openPostWebPageOnImageClick = if (settings.openPostWebPageOnImageClick) 1L else 0L,
            restrictLocalUserSearch = if (settings.restrictLocalUserSearch) 1L else 0L,
            markAsReadOnInteraction = if (settings.markAsReadOnInteraction) 1L else 0L,
            fabActionHome = settings.fabActionHome.toInt().toLong(),
            fabActionCommunity = settings.fabActionCommunity.toInt().toLong(),
            fabActionPostDetail = settings.fabActionPostDetail.toInt().toLong(),
        )
    }

    override fun changeCurrentSettings(settings: SettingsModel) {
        currentSettings.update { settings }
    }

    override fun changeCurrentBottomBarSections(sectionIds: List<Int>) {
        currentBottomBarSections.update { sectionIds }
    }
}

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
