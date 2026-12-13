package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toLong
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toVoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontScales
import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.DomainBlocklistRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.StopWordRepository
import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Duration.Companion.milliseconds

private object LegacyKeyStoreKeys {
    const val UI_THEME = "uiTheme"
    const val UI_FONT_FAMILY = "uiFontFamily"
    const val UI_FONT_SCALE = "uiFontSize"
    const val CONTENT_TITLE_FONT_SCALE = "titleFontSize"
    const val CONTENT_BODY_FONT_SCALE = "contentFontSize"
    const val CONTENT_COMMENT_FONT_SCALE = "commentFontSize"
    const val CONTENT_ANCILLARY_FONT_SCALE = "ancillaryFontSize"
    const val LOCALE = "locale"
    const val DEFAULT_LISTING_TYPE = "defaultListingType"
    const val DEFAULT_POST_SORT_TYPE = "defaultPostSortType"
    const val DEFAULT_INBOX_TYPE = "defaultInboxType"
    const val DEFAULT_COMMENT_SORT_TYPE = "defaultCommentSortType"
    const val DEFAULT_COMMENT_SORT_TYPE_PROFILE = "defaultCommentSortTypeProfile"
    const val DEFAULT_EXPLORE_TYPE = "defaultExploreType"
    const val INCLUDE_NSFW = "includeNsfw"
    const val BLUR_NSFW = "blurNsfw"
    const val NAV_ITEM_TITLES_VISIBLE = "navItemTitlesVisible"
    const val DYNAMIC_COLORS = "dynamicColors"
    const val OPEN_URLS_IN_EXTERNAL_BROWSER = "openUrlsInExternalBrowser"
    const val ENABLE_SWIPE_ACTIONS = "enableSwipeActions"
    const val ENABLE_DOUBLE_TAP_ACTION = "enableDoubleTapAction"
    const val CUSTOM_SEED_COLOR = "customPrimaryColor"
    const val POST_LAYOUT = "postLayout"
    const val SEPARATE_UP_AND_DOWN_VOTES = "separateUpAndDownVotes"
    const val AUTO_LOAD_IMAGES = "autoLoadImages"
    const val AUTO_EXPAND_COMMENTS = "autoExpandComments"
    const val FULL_HEIGHT_IMAGES = "fullHeightImages"
    const val HIDE_NAVIGATION_BAR_WHILE_SCROLLING = "hideNavigationBarWhileScrolling"
    const val ZOMBIE_MODE_INTERVAL = "zombieModeInterval"
    const val ZOMBIE_MODE_SCROLL_AMOUNT = "zombieModeScrollAmount"
    const val MARK_AS_READ_WHILE_SCROLLING = "markAsReadWhileScrolling"
    const val COMMENT_BAR_THEME = "commentBarTheme"
    const val SEARCH_POST_TITLE_ONLY = "searchPostTitleOnly"
    const val CONTENT_FONT_FAMILY = "contentFontFamily"
    const val EDGE_TO_EDGE = "edgeToEdge"
    const val POST_BODY_MAX_LINES = "postBodyMaxLines"
    const val INFINITE_SCROLL_ENABLED = "infiniteScrollEnabled"
    const val OPAQUE_SYSTEM_BARS = "opaqueSystemBars"
    const val SHOW_SCORES = "showScores"
    const val PREFER_USER_NICKNAMES = "preferUserNicknames"
    const val COMMENT_BAR_THICKNESS = "commentBarThickness"
    const val IMAGE_SOURCE_PATH = "imageSourcePath"
    const val DEFAULT_LANGUAGE_ID = "defaultLanguageId"
    const val FADE_READ_POSTS = "fadeReadPosts"
    const val ENABLE_BUTTONS_TO_SCROLL_BETWEEN_COMMENTS = "enableButtonsToScrollBetweenComments"
    const val FULL_WIDTH_IMAGES = "fullWidthImages"
    const val COMMENT_INDENT_AMOUNT = "commentIndentAmount"
    const val DEFAULT_EXPLORE_RESULT_TYPE = "defaultExploreResultType"
    const val RANDOM_THEME_COLOR = "randomThemeColor"
    const val OPEN_POST_WEB_PAGE_ON_IMAGE_CLICK = "openPostWebPageOnImageClick"
    const val RESTRICT_LOCAL_USER_SEARCH = "restrictLocalUserSearch"

    val ALL =
        listOf(
            UI_THEME,
            UI_FONT_FAMILY,
            UI_FONT_SCALE,
            CONTENT_TITLE_FONT_SCALE,
            CONTENT_BODY_FONT_SCALE,
            CONTENT_COMMENT_FONT_SCALE,
            CONTENT_ANCILLARY_FONT_SCALE,
            LOCALE,
            DEFAULT_LISTING_TYPE,
            DEFAULT_POST_SORT_TYPE,
            DEFAULT_INBOX_TYPE,
            DEFAULT_COMMENT_SORT_TYPE,
            DEFAULT_COMMENT_SORT_TYPE_PROFILE,
            DEFAULT_EXPLORE_TYPE,
            INCLUDE_NSFW,
            BLUR_NSFW,
            NAV_ITEM_TITLES_VISIBLE,
            DYNAMIC_COLORS,
            OPEN_URLS_IN_EXTERNAL_BROWSER,
            ENABLE_SWIPE_ACTIONS,
            ENABLE_DOUBLE_TAP_ACTION,
            CUSTOM_SEED_COLOR,
            POST_LAYOUT,
            SEPARATE_UP_AND_DOWN_VOTES,
            AUTO_LOAD_IMAGES,
            AUTO_EXPAND_COMMENTS,
            FULL_HEIGHT_IMAGES,
            HIDE_NAVIGATION_BAR_WHILE_SCROLLING,
            ZOMBIE_MODE_INTERVAL,
            ZOMBIE_MODE_SCROLL_AMOUNT,
            MARK_AS_READ_WHILE_SCROLLING,
            COMMENT_BAR_THEME,
            SEARCH_POST_TITLE_ONLY,
            CONTENT_FONT_FAMILY,
            EDGE_TO_EDGE,
            POST_BODY_MAX_LINES,
            INFINITE_SCROLL_ENABLED,
            OPAQUE_SYSTEM_BARS,
            SHOW_SCORES,
            PREFER_USER_NICKNAMES,
            COMMENT_BAR_THICKNESS,
            IMAGE_SOURCE_PATH,
            DEFAULT_LANGUAGE_ID,
            FADE_READ_POSTS,
            ENABLE_BUTTONS_TO_SCROLL_BETWEEN_COMMENTS,
            FULL_WIDTH_IMAGES,
            COMMENT_INDENT_AMOUNT,
            DEFAULT_EXPLORE_RESULT_TYPE,
            RANDOM_THEME_COLOR,
            OPEN_POST_WEB_PAGE_ON_IMAGE_CLICK,
            RESTRICT_LOCAL_USER_SEARCH,
        )
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSetupAnonymousAccountUseCase(
    private val accountRepository: AccountRepository,
    private val settingsRepository: SettingsRepository,
    private val bottomNavItemsRepository: BottomNavItemsRepository,
    private val stopWordRepository: StopWordRepository,
    private val domainBlocklistRepository: DomainBlocklistRepository,
    private val keyStore: TemporaryKeyStore,
) : SetupAnonymousAccountUseCase {
    override suspend operator fun invoke() {
        val existingAnonymous = accountRepository.getBy(username = "", instance = "")
        val anonymousId =
            if (existingAnonymous == null) {
                val createdId =
                    accountRepository.createAccount(
                        AccountModel(
                            username = "",
                            instance = "",
                            jwt = "",
                        ),
                    )
                val initialSettings = migrateLegacySettings()
                settingsRepository.createSettings(
                    settings = initialSettings,
                    accountId = createdId,
                )
                migrateLegacyAuxiliaryData(createdId)
                createdId
            } else {
                val existingId = existingAnonymous.id ?: return
                val existingSettings = settingsRepository.getSettings(existingId)
                if (existingSettings.id == null) {
                    settingsRepository.createSettings(
                        settings = SettingsModel(),
                        accountId = existingId,
                    )
                }
                existingId
            }

        if (accountRepository.getActive() == null) {
            accountRepository.setActive(anonymousId, true)
        }
    }

    private suspend fun migrateLegacySettings(): SettingsModel {
        val hasLegacyKeys = LegacyKeyStoreKeys.ALL.any { keyStore.containsKey(it) }
        if (!hasLegacyKeys) {
            return SettingsModel()
        }

        val defaults = SettingsModel()
        val withAppearance = readLegacyAppearanceSettings(defaults)
        val withContent = readLegacyContentSettings(withAppearance)
        val migrated = readLegacyBehaviorSettings(withContent)

        for (key in LegacyKeyStoreKeys.ALL) {
            keyStore.remove(key)
        }
        return migrated
    }

    private suspend fun readLegacyAppearanceSettings(base: SettingsModel): SettingsModel {
        val contentFontScale =
            ContentFontScales(
                title = keyStore.get(LegacyKeyStoreKeys.CONTENT_TITLE_FONT_SCALE, base.contentFontScale.title),
                body = keyStore.get(LegacyKeyStoreKeys.CONTENT_BODY_FONT_SCALE, base.contentFontScale.body),
                comment = keyStore.get(LegacyKeyStoreKeys.CONTENT_COMMENT_FONT_SCALE, base.contentFontScale.comment),
                ancillary =
                keyStore.get(LegacyKeyStoreKeys.CONTENT_ANCILLARY_FONT_SCALE, base.contentFontScale.ancillary),
            )
        return base.copy(
            theme = keyStore.get(LegacyKeyStoreKeys.UI_THEME, base.theme),
            uiFontScale = keyStore.get(LegacyKeyStoreKeys.UI_FONT_SCALE, base.uiFontScale),
            uiFontFamily = keyStore.get(LegacyKeyStoreKeys.UI_FONT_FAMILY, base.uiFontFamily),
            contentFontScale = contentFontScale,
            contentFontFamily = keyStore.get(LegacyKeyStoreKeys.CONTENT_FONT_FAMILY, base.contentFontFamily),
            locale = keyStore.get(LegacyKeyStoreKeys.LOCALE, "").takeIf { it.isNotEmpty() },
            navigationTitlesVisible =
            keyStore.get(LegacyKeyStoreKeys.NAV_ITEM_TITLES_VISIBLE, base.navigationTitlesVisible),
            dynamicColors = keyStore.get(LegacyKeyStoreKeys.DYNAMIC_COLORS, base.dynamicColors),
            customSeedColor = getNullableInt(LegacyKeyStoreKeys.CUSTOM_SEED_COLOR),
            postLayout = keyStore.get(LegacyKeyStoreKeys.POST_LAYOUT, base.postLayout),
            commentBarTheme = keyStore.get(LegacyKeyStoreKeys.COMMENT_BAR_THEME, base.commentBarTheme),
            commentBarThickness = keyStore.get(LegacyKeyStoreKeys.COMMENT_BAR_THICKNESS, base.commentBarThickness),
            commentIndentAmount = keyStore.get(LegacyKeyStoreKeys.COMMENT_INDENT_AMOUNT, base.commentIndentAmount),
            edgeToEdge = keyStore.get(LegacyKeyStoreKeys.EDGE_TO_EDGE, base.edgeToEdge),
            systemBarTheme = keyStore.get(LegacyKeyStoreKeys.OPAQUE_SYSTEM_BARS, base.systemBarTheme),
            randomThemeColor = keyStore.get(LegacyKeyStoreKeys.RANDOM_THEME_COLOR, base.randomThemeColor),
        )
    }

    private suspend fun readLegacyContentSettings(base: SettingsModel): SettingsModel = base.copy(
        defaultListingType = keyStore.get(LegacyKeyStoreKeys.DEFAULT_LISTING_TYPE, base.defaultListingType),
        defaultPostSortType = keyStore.get(LegacyKeyStoreKeys.DEFAULT_POST_SORT_TYPE, base.defaultPostSortType),
        defaultCommentSortType =
        keyStore.get(LegacyKeyStoreKeys.DEFAULT_COMMENT_SORT_TYPE, base.defaultCommentSortType),
        defaultCommentSortTypeProfile =
        keyStore.get(LegacyKeyStoreKeys.DEFAULT_COMMENT_SORT_TYPE_PROFILE, base.defaultCommentSortTypeProfile),
        defaultInboxType = keyStore.get(LegacyKeyStoreKeys.DEFAULT_INBOX_TYPE, base.defaultInboxType),
        defaultExploreType = keyStore.get(LegacyKeyStoreKeys.DEFAULT_EXPLORE_TYPE, base.defaultExploreType),
        defaultExploreResultType =
        keyStore.get(LegacyKeyStoreKeys.DEFAULT_EXPLORE_RESULT_TYPE, base.defaultExploreResultType),
        includeNsfw = keyStore.get(LegacyKeyStoreKeys.INCLUDE_NSFW, base.includeNsfw),
        blurNsfw = keyStore.get(LegacyKeyStoreKeys.BLUR_NSFW, base.blurNsfw),
        voteFormat =
        keyStore
            .get(LegacyKeyStoreKeys.SEPARATE_UP_AND_DOWN_VOTES, base.voteFormat.toLong())
            .toVoteFormat(),
        autoLoadImages = keyStore.get(LegacyKeyStoreKeys.AUTO_LOAD_IMAGES, base.autoLoadImages),
        autoExpandComments = keyStore.get(LegacyKeyStoreKeys.AUTO_EXPAND_COMMENTS, base.autoExpandComments),
        fullHeightImages = keyStore.get(LegacyKeyStoreKeys.FULL_HEIGHT_IMAGES, base.fullHeightImages),
        fullWidthImages = keyStore.get(LegacyKeyStoreKeys.FULL_WIDTH_IMAGES, base.fullWidthImages),
        postBodyMaxLines = getNullableInt(LegacyKeyStoreKeys.POST_BODY_MAX_LINES),
        showScores = keyStore.get(LegacyKeyStoreKeys.SHOW_SCORES, base.showScores),
        preferUserNicknames = keyStore.get(LegacyKeyStoreKeys.PREFER_USER_NICKNAMES, base.preferUserNicknames),
        defaultLanguageId = getNullableLong(LegacyKeyStoreKeys.DEFAULT_LANGUAGE_ID),
    )

    private suspend fun readLegacyBehaviorSettings(base: SettingsModel): SettingsModel = base.copy(
        urlOpeningMode = keyStore.get(LegacyKeyStoreKeys.OPEN_URLS_IN_EXTERNAL_BROWSER, base.urlOpeningMode),
        enableSwipeActions = keyStore.get(LegacyKeyStoreKeys.ENABLE_SWIPE_ACTIONS, base.enableSwipeActions),
        enableDoubleTapAction =
        keyStore.get(LegacyKeyStoreKeys.ENABLE_DOUBLE_TAP_ACTION, base.enableDoubleTapAction),
        hideNavigationBarWhileScrolling =
        keyStore.get(
            LegacyKeyStoreKeys.HIDE_NAVIGATION_BAR_WHILE_SCROLLING,
            base.hideNavigationBarWhileScrolling,
        ),
        zombieModeInterval =
        keyStore
            .get(LegacyKeyStoreKeys.ZOMBIE_MODE_INTERVAL, base.zombieModeInterval.inWholeMilliseconds)
            .milliseconds,
        zombieModeScrollAmount =
        keyStore.get(LegacyKeyStoreKeys.ZOMBIE_MODE_SCROLL_AMOUNT, base.zombieModeScrollAmount),
        markAsReadWhileScrolling =
        keyStore.get(LegacyKeyStoreKeys.MARK_AS_READ_WHILE_SCROLLING, base.markAsReadWhileScrolling),
        searchPostTitleOnly = keyStore.get(LegacyKeyStoreKeys.SEARCH_POST_TITLE_ONLY, base.searchPostTitleOnly),
        infiniteScrollEnabled =
        keyStore.get(LegacyKeyStoreKeys.INFINITE_SCROLL_ENABLED, base.infiniteScrollEnabled),
        imageSourcePath = keyStore.get(LegacyKeyStoreKeys.IMAGE_SOURCE_PATH, base.imageSourcePath),
        fadeReadPosts = keyStore.get(LegacyKeyStoreKeys.FADE_READ_POSTS, base.fadeReadPosts),
        enableButtonsToScrollBetweenComments =
        keyStore.get(
            LegacyKeyStoreKeys.ENABLE_BUTTONS_TO_SCROLL_BETWEEN_COMMENTS,
            base.enableButtonsToScrollBetweenComments,
        ),
        openPostWebPageOnImageClick =
        keyStore.get(LegacyKeyStoreKeys.OPEN_POST_WEB_PAGE_ON_IMAGE_CLICK, base.openPostWebPageOnImageClick),
        restrictLocalUserSearch =
        keyStore.get(LegacyKeyStoreKeys.RESTRICT_LOCAL_USER_SEARCH, base.restrictLocalUserSearch),
    )

    private suspend fun getNullableInt(key: String): Int? = if (keyStore.containsKey(key)) {
        keyStore.get(key, 0)
    } else {
        null
    }

    private suspend fun getNullableLong(key: String): Long? = if (keyStore.containsKey(key)) {
        keyStore.get(key, 0L)
    } else {
        null
    }

    private suspend fun migrateLegacyAuxiliaryData(anonymousId: Long) {
        val legacyBottomNav = bottomNavItemsRepository.get(null)
        if (legacyBottomNav != BottomNavItemsRepository.DEFAULT_ITEMS) {
            bottomNavItemsRepository.update(anonymousId, legacyBottomNav)
        }
        val legacyStopWords = stopWordRepository.get(null)
        if (legacyStopWords.isNotEmpty()) {
            stopWordRepository.update(anonymousId, legacyStopWords)
        }
        val legacyBlockedDomains = domainBlocklistRepository.get(null)
        if (legacyBlockedDomains.isNotEmpty()) {
            domainBlocklistRepository.update(anonymousId, legacyBlockedDomains)
        }
    }
}
