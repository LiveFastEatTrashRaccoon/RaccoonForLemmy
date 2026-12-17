package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.SettingsDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.FabAction
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.persistence.settings.GetBy
import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.DurationUnit

class DefaultSettingsRepositoryTest {
    private val query = FakeQuery<GetBy>()
    private val dao =
        mock<SettingsDao>(MockMode.autoUnit) {
            every { getBy(any()) } returns query
        }
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)

    private val sut =
        DefaultSettingsRepository(
            dao = dao,
            keyStore = keyStore,
        )

    @Test
    fun `given existing settings when get settings then result is as expected`() = runTest {
        query.setItem(createFake(id = 2))
        everySuspend { keyStore.get("enableAlternateMarkdownRendering", false) } returns true

        val res = sut.getSettings(1)

        assertEquals(2, res.id)
        assertTrue(res.enableAlternateMarkdownRendering)

        verify {
            dao.getBy(accountId = 1)
        }
    }

    @Test
    fun `given stored FAB actions when get settings then they are mapped`() = runTest {
        query.setItem(
            createFake(
                id = 2,
                fabActionHome = 3,
                fabActionCommunity = 1,
                fabActionPostDetail = 5,
            ),
        )
        everySuspend { keyStore.get("enableAlternateMarkdownRendering", false) } returns false

        val res = sut.getSettings(1)

        assertEquals(FabAction.ClearRead, res.fabActionHome)
        assertEquals(FabAction.Hidden, res.fabActionCommunity)
        assertEquals(FabAction.Reply, res.fabActionPostDetail)
    }

    @Test
    fun `given missing settings when get settings then default model is returned`() = runTest {
        query.setItem(null)
        everySuspend { keyStore.get("enableAlternateMarkdownRendering", false) } returns true

        val res = sut.getSettings(1)

        assertNull(res.id)
        assertTrue(res.enableAlternateMarkdownRendering)

        verify {
            dao.getBy(accountId = 1)
        }
    }

    @Test
    fun `when change current settings then value is updated`() = runTest {
        val model = SettingsModel(defaultListingType = 1)
        sut.changeCurrentSettings(model)
        val value = sut.currentSettings.value
        assertEquals(model, value)
    }

    @Test
    fun `when change current bottom bar sections then value is updated`() = runTest {
        val sectionIds = listOf(0, 1, 2)
        sut.changeCurrentBottomBarSections(sectionIds)
        val value = sut.currentBottomBarSections.value
        assertEquals(sectionIds, value)
    }

    @Test
    fun `when create then result is as expected`() = runTest {
        val model = SettingsModel()
        sut.createSettings(model, 1)

        verify {
            dao.create(
                theme = model.theme.toLong(),
                uiFontScale = model.uiFontScale.toDouble(),
                uiFontFamily = model.uiFontFamily.toLong(),
                titleFontScale = model.contentFontScale.title.toDouble(),
                contentFontScale = model.contentFontScale.body.toDouble(),
                commentFontScale = model.contentFontScale.comment.toDouble(),
                ancillaryFontScale = model.contentFontScale.ancillary.toDouble(),
                locale = model.locale,
                defaultListingType = model.defaultListingType.toLong(),
                defaultPostSortType = model.defaultPostSortType.toLong(),
                defaultCommentSortType = model.defaultCommentSortType.toLong(),
                defaultCommentSortTypeProfile = model.defaultCommentSortTypeProfile.toLong(),
                defaultInboxType = model.defaultInboxType.toLong(),
                includeNsfw = model.includeNsfw.toFlag(),
                blurNsfw = model.blurNsfw.toFlag(),
                navigationTitlesVisible = model.navigationTitlesVisible.toFlag(),
                dynamicColors = model.dynamicColors.toFlag(),
                openUrlsInExternalBrowser = model.urlOpeningMode.toLong(),
                enableSwipeActions = model.enableSwipeActions.toFlag(),
                enableDoubleTapAction = model.enableDoubleTapAction.toFlag(),
                customSeedColor = model.customSeedColor?.toLong(),
                postLayout = model.postLayout.toLong(),
                separateUpAndDownVotes = (model.voteFormat == VoteFormat.Separated).toFlag(),
                autoLoadImages = model.autoLoadImages.toFlag(),
                autoExpandComments = model.autoExpandComments.toFlag(),
                fullHeightImages = model.fullHeightImages.toFlag(),
                upvoteColor = model.upVoteColor?.toLong(),
                downvoteColor = model.downVoteColor?.toLong(),
                hideNavigationBarWhileScrolling = model.hideNavigationBarWhileScrolling.toFlag(),
                zombieModeInterval = model.zombieModeInterval.toLong(DurationUnit.MILLISECONDS),
                zombieModeScrollAmount = model.zombieModeScrollAmount.toDouble(),
                markAsReadWhileScrolling = model.markAsReadWhileScrolling.toFlag(),
                commentBarTheme = model.commentBarTheme.toLong(),
                replyColor = model.replyColor?.toLong(),
                saveColor = model.saveColor?.toLong(),
                searchPostTitleOnly = model.searchPostTitleOnly.toFlag(),
                contentFontFamily = model.contentFontFamily.toLong(),
                edgeToEdge = model.edgeToEdge.toFlag(),
                postBodyMaxLines = model.postBodyMaxLines?.toLong(),
                infiniteScrollEnabled = model.infiniteScrollEnabled.toFlag(),
                actionsOnSwipeToStartPosts = model.actionsOnSwipeToStartPosts.serialized(),
                actionsOnSwipeToEndPosts = model.actionsOnSwipeToEndPosts.serialized(),
                actionsOnSwipeToStartComments = model.actionsOnSwipeToStartComments.serialized(),
                actionsOnSwipeToEndComments = model.actionsOnSwipeToEndComments.serialized(),
                actionsOnSwipeToStartInbox = model.actionsOnSwipeToStartInbox.serialized(),
                actionsOnSwipeToEndInbox = model.actionsOnSwipeToEndInbox.serialized(),
                opaqueSystemBars = model.systemBarTheme.toLong(),
                showScores = model.showScores.toFlag(),
                preferUserNicknames = model.preferUserNicknames.toFlag(),
                commentBarThickness = model.commentBarThickness.toLong(),
                imageSourcePath = model.imageSourcePath.toFlag(),
                defaultExploreType = model.defaultExploreType.toLong(),
                defaultLanguageId = model.defaultLanguageId,
                inboxBackgroundCheckPeriod = model.inboxBackgroundCheckPeriod?.inWholeMilliseconds,
                enableButtonsToScrollBetweenComments = model.enableButtonsToScrollBetweenComments.toFlag(),
                fadeReadPosts = model.fadeReadPosts.toFlag(),
                fullWidthImages = model.fullWidthImages.toFlag(),
                showUnreadComments = model.showUnreadComments.toFlag(),
                commentIndentAmount = model.commentIndentAmount.toLong(),
                enableToggleFavoriteInNavDrawer = model.enableToggleFavoriteInNavDrawer.toFlag(),
                accountId = 1,
                inboxPreviewMaxLines = model.inboxPreviewMaxLines?.toLong(),
                defaultExploreResultType = model.defaultExploreResultType.toLong(),
                useAvatarAsProfileNavigationIcon = model.useAvatarAsProfileNavigationIcon.toFlag(),
                randomThemeColor = model.randomThemeColor.toFlag(),
                openPostWebPageOnImageClick = model.openPostWebPageOnImageClick.toFlag(),
                restrictLocalUserSearch = model.restrictLocalUserSearch.toFlag(),
                markAsReadOnInteraction = model.markAsReadOnInteraction.toFlag(),
                fabActionHome = model.fabActionHome.toInt().toLong(),
                fabActionCommunity = model.fabActionCommunity.toInt().toLong(),
                fabActionPostDetail = model.fabActionPostDetail.toInt().toLong(),
            )
        }
    }

    @Test
    fun `when update then result is as expected`() = runTest {
        val model =
            SettingsModel(
                defaultListingType = 1,
                enableAlternateMarkdownRendering = true,
            )
        sut.updateSettings(model, 1)

        verify {
            dao.update(
                theme = model.theme.toLong(),
                uiFontScale = model.uiFontScale.toDouble(),
                uiFontFamily = model.uiFontFamily.toLong(),
                titleFontScale = model.contentFontScale.title.toDouble(),
                contentFontScale = model.contentFontScale.body.toDouble(),
                commentFontScale = model.contentFontScale.comment.toDouble(),
                ancillaryFontScale = model.contentFontScale.ancillary.toDouble(),
                locale = model.locale,
                defaultListingType = model.defaultListingType.toLong(),
                defaultPostSortType = model.defaultPostSortType.toLong(),
                defaultCommentSortType = model.defaultCommentSortType.toLong(),
                defaultCommentSortTypeProfile = model.defaultCommentSortTypeProfile.toLong(),
                defaultInboxType = model.defaultInboxType.toLong(),
                includeNsfw = model.includeNsfw.toFlag(),
                blurNsfw = model.blurNsfw.toFlag(),
                navigationTitlesVisible = model.navigationTitlesVisible.toFlag(),
                dynamicColors = model.dynamicColors.toFlag(),
                openUrlsInExternalBrowser = model.urlOpeningMode.toLong(),
                enableSwipeActions = model.enableSwipeActions.toFlag(),
                enableDoubleTapAction = model.enableDoubleTapAction.toFlag(),
                customSeedColor = model.customSeedColor?.toLong(),
                postLayout = model.postLayout.toLong(),
                separateUpAndDownVotes = (model.voteFormat == VoteFormat.Separated).toFlag(),
                autoLoadImages = model.autoLoadImages.toFlag(),
                autoExpandComments = model.autoExpandComments.toFlag(),
                fullHeightImages = model.fullHeightImages.toFlag(),
                upvoteColor = model.upVoteColor?.toLong(),
                downvoteColor = model.downVoteColor?.toLong(),
                hideNavigationBarWhileScrolling = model.hideNavigationBarWhileScrolling.toFlag(),
                zombieModeInterval = model.zombieModeInterval.toLong(DurationUnit.MILLISECONDS),
                zombieModeScrollAmount = model.zombieModeScrollAmount.toDouble(),
                markAsReadWhileScrolling = model.markAsReadWhileScrolling.toFlag(),
                commentBarTheme = model.commentBarTheme.toLong(),
                replyColor = model.replyColor?.toLong(),
                saveColor = model.saveColor?.toLong(),
                searchPostTitleOnly = model.searchPostTitleOnly.toFlag(),
                contentFontFamily = model.contentFontFamily.toLong(),
                edgeToEdge = model.edgeToEdge.toFlag(),
                postBodyMaxLines = model.postBodyMaxLines?.toLong(),
                infiniteScrollEnabled = model.infiniteScrollEnabled.toFlag(),
                actionsOnSwipeToStartPosts = model.actionsOnSwipeToStartPosts.serialized(),
                actionsOnSwipeToEndPosts = model.actionsOnSwipeToEndPosts.serialized(),
                actionsOnSwipeToStartComments = model.actionsOnSwipeToStartComments.serialized(),
                actionsOnSwipeToEndComments = model.actionsOnSwipeToEndComments.serialized(),
                actionsOnSwipeToStartInbox = model.actionsOnSwipeToStartInbox.serialized(),
                actionsOnSwipeToEndInbox = model.actionsOnSwipeToEndInbox.serialized(),
                opaqueSystemBars = model.systemBarTheme.toLong(),
                showScores = model.showScores.toFlag(),
                preferUserNicknames = model.preferUserNicknames.toFlag(),
                commentBarThickness = model.commentBarThickness.toLong(),
                imageSourcePath = model.imageSourcePath.toFlag(),
                defaultExploreType = model.defaultExploreType.toLong(),
                defaultLanguageId = model.defaultLanguageId,
                inboxBackgroundCheckPeriod = model.inboxBackgroundCheckPeriod?.inWholeMilliseconds,
                enableButtonsToScrollBetweenComments = model.enableButtonsToScrollBetweenComments.toFlag(),
                fadeReadPosts = model.fadeReadPosts.toFlag(),
                fullWidthImages = model.fullWidthImages.toFlag(),
                showUnreadComments = model.showUnreadComments.toFlag(),
                commentIndentAmount = model.commentIndentAmount.toLong(),
                enableToggleFavoriteInNavDrawer = model.enableToggleFavoriteInNavDrawer.toFlag(),
                accountId = 1,
                inboxPreviewMaxLines = model.inboxPreviewMaxLines?.toLong(),
                defaultExploreResultType = model.defaultExploreResultType.toLong(),
                useAvatarAsProfileNavigationIcon = model.useAvatarAsProfileNavigationIcon.toFlag(),
                randomThemeColor = model.randomThemeColor.toFlag(),
                openPostWebPageOnImageClick = model.openPostWebPageOnImageClick.toFlag(),
                restrictLocalUserSearch = model.restrictLocalUserSearch.toFlag(),
                markAsReadOnInteraction = model.markAsReadOnInteraction.toFlag(),
                fabActionHome = model.fabActionHome.toInt().toLong(),
                fabActionCommunity = model.fabActionCommunity.toInt().toLong(),
                fabActionPostDetail = model.fabActionPostDetail.toInt().toLong(),
            )
        }
        verifySuspend {
            keyStore.save("enableAlternateMarkdownRendering", true)
        }
    }

    private fun List<ActionOnSwipe>.serialized(): String = map { it.toInt() }.joinToString(",")

    private fun createFake(
        id: Long = 0,
        theme: Long? = null,
        uiFontFamily: Long = 0,
        uiFontScale: Double = 1.0,
        contentFontScale: Double = 1.0,
        ancillaryFontScale: Double = 1.0,
        commentFontScale: Double = 1.0,
        titleFontScale: Double = 1.0,
        contentFontFamily: Long = 0,
        locale: String? = null,
        defaultListingType: Long = 2,
        defaultPostSortType: Long = 1,
        defaultInboxType: Long = 0,
        defaultCommentSortType: Long = 3,
        defaultCommentSortTypeProfile: Long = 3,
        defaultExploreType: Long = 2,
        includeNsfw: Boolean = false,
        blurNsfw: Boolean = true,
        navigationTitlesVisible: Boolean = true,
        dynamicColors: Boolean = false,
        openUrlsInExternalBrowser: Boolean = true,
        enableSwipeActions: Boolean = true,
        enableDoubleTapAction: Boolean = false,
        customSeedColor: Long? = null,
        upVoteColor: Long? = null,
        downVoteColor: Long? = null,
        postLayout: Long = 0,
        fullHeightImages: Boolean = true,
        autoLoadImages: Boolean = true,
        autoExpandComments: Boolean = true,
        hideNavigationBarWhileScrolling: Boolean = true,
        zombieModeInterval: Long = 1,
        zombieModeScrollAmount: Double = 55.0,
        markAsReadWhileScrolling: Boolean = false,
        commentBarTheme: Long = 0,
        replyColor: Long? = null,
        saveColor: Long? = null,
        searchPostTitleOnly: Boolean = false,
        edgeToEdge: Boolean = true,
        postBodyMaxLines: Long? = null,
        infiniteScrollEnabled: Boolean = true,
        actionsOnSwipeToStartPosts: String = "",
        actionsOnSwipeToEndPosts: String = "",
        actionsOnSwipeToStartComments: String = "",
        actionsOnSwipeToEndComments: String = "",
        actionsOnSwipeToStartInbox: String = "",
        actionsOnSwipeToEndInbox: String = "",
        opaqueSystemBars: Boolean = false,
        showScores: Boolean = true,
        preferUserNicknames: Boolean = true,
        commentBarThickness: Long = 1,
        imageSourcePath: Boolean = false,
        separateUpAndDownVotes: Boolean = false,
        defaultLanguageId: Long? = null,
        inboxBackgroundCheckPeriod: Duration? = null,
        enableButtonsToScrollBetweenComments: Boolean = false,
        fadeReadPosts: Boolean = false,
        fullWidthImages: Boolean = false,
        showUnreadComments: Boolean = true,
        commentIndentAmount: Int = 2,
        enableToggleFavoriteInNavDrawer: Boolean = false,
        inboxPreviewMaxLines: Int? = null,
        defaultExploreResultType: Int = 2,
        useAvatarAsProfileNavigationIcon: Boolean = false,
        randomThemeColor: Boolean = true,
        openPostWebPageOnImageClick: Boolean = true,
        restrictLocalUserSearch: Boolean = false,
        fabActionHome: Long = 0,
        fabActionCommunity: Long = 0,
        fabActionPostDetail: Long = 0,
    ) = GetBy(
        id = id,
        theme = theme,
        uiFontFamily = uiFontFamily,
        uiFontScale = uiFontScale,
        contentFontScale = contentFontScale,
        contentFontFamily = contentFontFamily,
        locale = locale,
        defaultListingType = defaultListingType,
        defaultPostSortType = defaultPostSortType,
        defaultInboxType = defaultInboxType,
        defaultCommentSortType = defaultCommentSortType,
        defaultCommentSortTypeProfile = defaultCommentSortTypeProfile,
        defaultExploreType = defaultExploreType,
        includeNsfw = if (includeNsfw) 1 else 0,
        blurNsfw = if (blurNsfw) 1 else 0,
        navigationTitlesVisible = if (navigationTitlesVisible) 1 else 0,
        dynamicColors = if (dynamicColors) 1 else 0,
        openUrlsInExternalBrowser = if (openUrlsInExternalBrowser) 1 else 0,
        enableSwipeActions = if (enableSwipeActions) 1 else 0,
        enableDoubleTapAction = if (enableDoubleTapAction) 1 else 0,
        customSeedColor = customSeedColor,
        upvoteColor = upVoteColor,
        downvoteColor = downVoteColor,
        postLayout = postLayout,
        fullHeightImages = if (fullHeightImages) 1 else 0,
        autoLoadImages = if (autoLoadImages) 1 else 0,
        autoExpandComments = if (autoExpandComments) 1 else 0,
        hideNavigationBarWhileScrolling = if (hideNavigationBarWhileScrolling) 1 else 0,
        zombieModeInterval = zombieModeInterval,
        zombieModeScrollAmount = zombieModeScrollAmount,
        markAsReadWhileScrolling = if (markAsReadWhileScrolling) 1 else 0,
        commentBarTheme = commentBarTheme,
        replyColor = replyColor,
        saveColor = saveColor,
        searchPostTitleOnly = if (searchPostTitleOnly) 1 else 0,
        edgeToEdge = if (edgeToEdge) 1 else 0,
        postBodyMaxLines = postBodyMaxLines,
        infiniteScrollEnabled = if (infiniteScrollEnabled) 1 else 0,
        actionsOnSwipeToStartPosts = actionsOnSwipeToStartPosts,
        actionsOnSwipeToEndPosts = actionsOnSwipeToEndPosts,
        actionsOnSwipeToStartComments = actionsOnSwipeToStartComments,
        actionsOnSwipeToEndComments = actionsOnSwipeToEndComments,
        actionsOnSwipeToStartInbox = actionsOnSwipeToStartInbox,
        actionsOnSwipeToEndInbox = actionsOnSwipeToEndInbox,
        opaqueSystemBars = if (opaqueSystemBars) 1 else 0,
        showScores = if (showScores) 1 else 0,
        preferUserNicknames = if (preferUserNicknames) 1 else 0,
        commentBarThickness = commentBarThickness,
        imageSourcePath = if (imageSourcePath) 1 else 0,
        ancillaryFontScale = ancillaryFontScale,
        commentFontScale = commentFontScale,
        titleFontScale = titleFontScale,
        separateUpAndDownVotes = if (separateUpAndDownVotes) 1 else 0,
        defaultLanguageId = defaultLanguageId,
        inboxBackgroundCheckPeriod = inboxBackgroundCheckPeriod?.inWholeMilliseconds,
        enableButtonsToScrollBetweenComments = if (enableButtonsToScrollBetweenComments) 1 else 0,
        fadeReadPosts = if (fadeReadPosts) 1 else 0,
        fullWidthImages = if (fullWidthImages) 1 else 0,
        showUnreadComments = if (showUnreadComments) 1 else 0,
        commentIndentAmount = commentIndentAmount.toLong(),
        enableToggleFavoriteInNavDrawer = if (enableToggleFavoriteInNavDrawer) 1 else 0,
        inboxPreviewMaxLines = inboxPreviewMaxLines?.toLong(),
        defaultExploreResultType = defaultExploreResultType.toLong(),
        useAvatarAsProfileNavigationIcon = if (useAvatarAsProfileNavigationIcon) 1 else 0,
        randomThemeColor = if (randomThemeColor) 1 else 0,
        openPostWebPageOnImageClick = if (openPostWebPageOnImageClick) 1 else 0,
        restrictLocalUserSearch = if (restrictLocalUserSearch) 1 else 0,
        markAsReadOnInteraction = if (restrictLocalUserSearch) 1 else 0,
        fabActionHome = fabActionHome,
        fabActionCommunity = fabActionCommunity,
        fabActionPostDetail = fabActionPostDetail,
    )

    private fun Boolean.toFlag(): Long = if (this) 1L else 0L
}
