package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.SettingsDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.SettingsUpsertParams
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipe
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.FabAction
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.persistence.settings.GetBy
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.DurationUnit

class DefaultSettingsRepositoryTest {
    private val query = FakeQuery<GetBy>()
    private val dao =
        mock<SettingsDao>(MockMode.autoUnit) {
            every { getBy(any()) } returns query
        }
    private val sut =
        DefaultSettingsRepository(
            dao = dao,
        )

    @Test
    fun `given existing settings when get settings then result is as expected`() = runTest {
        query.setItem(createFake(id = 2))

        val res = sut.getSettings(1)

        assertEquals(2, res.id)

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

        val res = sut.getSettings(1)

        assertEquals(FabAction.ClearRead, res.fabActionHome)
        assertEquals(FabAction.Hidden, res.fabActionCommunity)
        assertEquals(FabAction.Reply, res.fabActionPostDetail)
    }

    @Test
    fun `given missing settings when get settings then default model is returned`() = runTest {
        query.setItem(null)

        val res = sut.getSettings(1)

        assertNull(res.id)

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
            dao.create(expectedUpsertParams(model, accountId = 1))
        }
    }

    @Test
    fun `when update then result is as expected`() = runTest {
        val model =
            SettingsModel(
                defaultListingType = 1,
            )
        sut.updateSettings(model, 1)

        verify {
            dao.update(expectedUpsertParams(model, accountId = 1))
        }
    }

    private fun expectedUpsertParams(model: SettingsModel, accountId: Long) = SettingsUpsertParams(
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
        inboxBackgroundCheckPeriod = model.inboxBackgroundCheckPeriod?.inWholeMinutes,
        enableButtonsToScrollBetweenComments = model.enableButtonsToScrollBetweenComments.toFlag(),
        fadeReadPosts = model.fadeReadPosts.toFlag(),
        fullWidthImages = model.fullWidthImages.toFlag(),
        showUnreadComments = model.showUnreadComments.toFlag(),
        commentIndentAmount = model.commentIndentAmount.toLong(),
        enableToggleFavoriteInNavDrawer = model.enableToggleFavoriteInNavDrawer.toFlag(),
        accountId = accountId,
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

    private fun List<ActionOnSwipe>.serialized(): String = map { it.toInt() }.joinToString(",")

    private fun createFake(
        id: Long = 0,
        fabActionHome: Long = 0,
        fabActionCommunity: Long = 0,
        fabActionPostDetail: Long = 0,
    ) = GetBy(
        id = id,
        theme = null,
        uiFontFamily = 0,
        uiFontScale = 1.0,
        contentFontScale = 1.0,
        contentFontFamily = 0,
        locale = null,
        defaultListingType = 2,
        defaultPostSortType = 1,
        defaultInboxType = 0,
        defaultCommentSortType = 3,
        defaultCommentSortTypeProfile = 3,
        defaultExploreType = 2,
        includeNsfw = 0,
        blurNsfw = 1,
        navigationTitlesVisible = 1,
        dynamicColors = 0,
        openUrlsInExternalBrowser = 1,
        enableSwipeActions = 1,
        enableDoubleTapAction = 0,
        customSeedColor = null,
        upvoteColor = null,
        downvoteColor = null,
        postLayout = 0,
        fullHeightImages = 1,
        autoLoadImages = 1,
        autoExpandComments = 1,
        hideNavigationBarWhileScrolling = 1,
        zombieModeInterval = 1,
        zombieModeScrollAmount = 55.0,
        markAsReadWhileScrolling = 0,
        commentBarTheme = 0,
        replyColor = null,
        saveColor = null,
        searchPostTitleOnly = 0,
        edgeToEdge = 1,
        postBodyMaxLines = null,
        infiniteScrollEnabled = 1,
        actionsOnSwipeToStartPosts = "",
        actionsOnSwipeToEndPosts = "",
        actionsOnSwipeToStartComments = "",
        actionsOnSwipeToEndComments = "",
        actionsOnSwipeToStartInbox = "",
        actionsOnSwipeToEndInbox = "",
        opaqueSystemBars = 0,
        showScores = 1,
        preferUserNicknames = 1,
        commentBarThickness = 1,
        imageSourcePath = 0,
        ancillaryFontScale = 1.0,
        commentFontScale = 1.0,
        titleFontScale = 1.0,
        separateUpAndDownVotes = 0,
        defaultLanguageId = null,
        inboxBackgroundCheckPeriod = null,
        enableButtonsToScrollBetweenComments = 0,
        fadeReadPosts = 0,
        fullWidthImages = 0,
        showUnreadComments = 1,
        commentIndentAmount = 2,
        enableToggleFavoriteInNavDrawer = 0,
        inboxPreviewMaxLines = null,
        defaultExploreResultType = 2,
        useAvatarAsProfileNavigationIcon = 0,
        randomThemeColor = 1,
        openPostWebPageOnImageClick = 1,
        restrictLocalUserSearch = 0,
        markAsReadOnInteraction = 0,
        fabActionHome = fabActionHome,
        fabActionCommunity = fabActionCommunity,
        fabActionPostDetail = fabActionPostDetail,
    )

    private fun Boolean.toFlag(): Long = if (this) 1L else 0L
}
