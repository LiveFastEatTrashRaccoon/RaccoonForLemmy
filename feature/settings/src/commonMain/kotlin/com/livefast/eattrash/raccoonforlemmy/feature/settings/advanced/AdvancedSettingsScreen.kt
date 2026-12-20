package com.livefast.eattrash.raccoonforlemmy.feature.settings.advanced

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsHeader
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsSwitchRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SelectLanguageDialog
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SelectNumberBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SliderBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.advanced_settings_default_language
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.article
import com.livefast.eattrash.raccoonforlemmy.core.resources.display_settings
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_6_hours
import com.livefast.eattrash.raccoonforlemmy.core.resources.ic_classical
import com.livefast.eattrash.raccoonforlemmy.core.resources.ic_default
import com.livefast.eattrash.raccoonforlemmy.core.resources.image
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_unread
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.never
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_hour_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_minute_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_second_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_day_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.requires_restart
import com.livefast.eattrash.raccoonforlemmy.core.resources.science
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_advanced
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_app_icon
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_auto_expand_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_auto_load_images
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_bar_theme
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_explore_result_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_explore_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_inbox_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_enable_buttons_to_scroll_between_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_enable_double_tap
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_enable_toggle_favorite_in_nav_drawer
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_export
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_fade_read_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_hide_navigation_bar
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_import
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_inbox_background_check_period
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_inbox_preview_max_lines
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_infinite_scroll_disabled
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_item_alternate_markdown_rendering
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_item_configure_bottom_navigation_bar
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_item_image_source_path
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_item_open_post_web_page_on_image_click
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_mark_as_read_on_interaction
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_mark_as_read_on_interaction_subtitle
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_mark_as_read_while_scrolling
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_navigation_bar_titles_visible
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_points_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_body_max_lines_unlimited
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_search_posts_restrict_local_user_search
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_search_posts_restrict_local_user_search_subtitle
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_search_posts_title_only
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_search_posts_title_only_subtitle
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_show_unread_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_subtitle_image_source_path
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_subtitle_open_post_web_page_on_image_click
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_title_display
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_title_experimental
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_title_pictures
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_title_reading
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_use_avatar_as_profile_navigation_icon
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_zombie_mode_interval
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_zombie_mode_scroll_amount
import com.livefast.eattrash.raccoonforlemmy.core.resources.undetermined
import com.livefast.eattrash.raccoonforlemmy.core.utils.appicon.AppIconVariant
import com.livefast.eattrash.raccoonforlemmy.core.utils.appicon.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.utils.datetime.getPrettyDuration
import com.livefast.eattrash.raccoonforlemmy.core.utils.toLocalDp
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val SETTINGS_MIME_TYPE = "application/json"
private const val SETTINGS_FILE_NAME = "raccoon4lemmy_settings.json"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSettingsScreen(
    modifier: Modifier = Modifier,
    model: AdvancedSettingsMviModel = metroViewModel<AdvancedSettingsViewModel>(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val uiDeps = LocalUiDeps.current
    val navigationCoordinator = uiDeps.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val mainRouter = uiDeps.mainRouter
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val scrollState = rememberScrollState()
    var screenWidth by remember { mutableFloatStateOf(0f) }
    val snackbarHostState = remember { SnackbarHostState() }
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    val scope = rememberCoroutineScope()
    val fileSystemManager = uiDeps.fileSystemManager
    var languageDialogOpened by remember { mutableStateOf(false) }
    var fileInputOpened by remember { mutableStateOf(false) }
    var settingsContent by remember { mutableStateOf<String?>(null) }
    var appIconBottomSheetOpened by remember { mutableStateOf(false) }
    var barThemeBottomSheetOpened by remember { mutableStateOf(false) }
    var zombieModeDurationBottomSheetOpened by remember { mutableStateOf(false) }
    var inboxCheckDurationBottomSheetOpened by remember { mutableStateOf(false) }
    var inboxTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var exploreListingTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var exploreResultTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var fabActionBottomSheetTarget by remember { mutableStateOf<FabActionTarget?>(null) }
    var selectInboxPreviewMaxLinesBottomSheetOpened by remember { mutableStateOf(false) }
    var selectZombieModeAmount by remember { mutableStateOf(false) }

    LaunchedEffect(model) {
        model.effects
            .onEach { evt ->
                when (evt) {
                    is AdvancedSettingsMviModel.Effect.SaveSettings -> {
                        settingsContent = evt.content
                    }
                }
            }.launchIn(this)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier =
        modifier
            .onGloballyPositioned {
                screenWidth = it.size.toSize().width
            },
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.settings_advanced),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                navigationCoordinator.pop()
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.arrow_back),
                                contentDescription = stringResource(CoreRes.string.action_go_back),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
    ) { padding ->
        Box(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding(),
                ).nestedScroll(scrollBehavior.nestedScrollConnection),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
            ) {
                SettingsHeader(
                    title = stringResource(CoreRes.string.settings_title_display),
                    icon = vectorResource(CoreRes.drawable.display_settings),
                )
                // navigation bar titles
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_navigation_bar_titles_visible),
                    value = uiState.navBarTitlesVisible,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeNavBarTitlesVisible(value),
                        )
                    },
                )

                // system bar theme
                if (uiState.isBarThemeSupported) {
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_bar_theme),
                        value = uiState.systemBarTheme.toReadableName(),
                        onTap = {
                            barThemeBottomSheetOpened = true
                        },
                    )
                }

                // bottom navigation hiding
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_hide_navigation_bar),
                    value = uiState.hideNavigationBarWhileScrolling,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeHideNavigationBarWhileScrolling(
                                value,
                            ),
                        )
                    },
                )

                // floating action button of each screen
                for (target in FabActionTarget.ALL) {
                    SettingsRow(
                        title = target.toReadableName(),
                        value = uiState.fabAction(target).toReadableName(),
                        onTap = {
                            fabActionBottomSheetTarget = target
                        },
                    )
                }

                SettingsHeader(
                    title = stringResource(CoreRes.string.settings_title_reading),
                    icon = vectorResource(CoreRes.drawable.article),
                )
                if (uiState.isLogged) {
                    // visually differentiate read posts
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_fade_read_posts),
                        value = uiState.fadeReadPosts,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeFadeReadPosts(value),
                            )
                        },
                    )

                    // show unread comment number
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_show_unread_comments),
                        value = uiState.showUnreadComments,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeShowUnreadComments(value),
                            )
                        },
                    )
                }

                // default explore result type
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_explore_result_type),
                    value = uiState.defaultExploreResultType.toReadableName(),
                    onTap = {
                        exploreResultTypeBottomSheetOpened = true
                    },
                )

                // default explore listing type
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_explore_type),
                    value = uiState.defaultExploreType.toReadableName(),
                    onTap = {
                        exploreListingTypeBottomSheetOpened = true
                    },
                )
                if (uiState.isLogged) {
                    // default inbox type
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_default_inbox_type),
                        value =
                        if (uiState.defaultInboxUnreadOnly) {
                            stringResource(CoreRes.string.inbox_listing_type_unread)
                        } else {
                            stringResource(CoreRes.string.inbox_listing_type_all)
                        },
                        onTap = {
                            inboxTypeBottomSheetOpened = true
                        },
                    )

                    // inbox preview max lines
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_inbox_preview_max_lines),
                        value =
                        if (uiState.inboxPreviewMaxLines == null) {
                            stringResource(CoreRes.string.settings_post_body_max_lines_unlimited)
                        } else {
                            uiState.inboxPreviewMaxLines.toString()
                        },
                        onTap = {
                            selectInboxPreviewMaxLinesBottomSheetOpened = true
                        },
                    )
                }

                // default language
                val languageValue =
                    uiState.availableLanguages
                        .firstOrNull { l ->
                            l.id == uiState.defaultLanguageId
                        }?.takeIf { l ->
                            l.id > 0 // undetermined language
                        }?.name ?: stringResource(CoreRes.string.undetermined)
                SettingsRow(
                    title = stringResource(CoreRes.string.advanced_settings_default_language),
                    value = languageValue,
                    onTap = {
                        languageDialogOpened = true
                    },
                )

                // open post web page on image click
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_item_open_post_web_page_on_image_click),
                    subtitle = stringResource(CoreRes.string.settings_subtitle_open_post_web_page_on_image_click),
                    value = uiState.openPostWebPageOnImageClick,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeOpenPostWebPageOnImageClick(
                                value,
                            ),
                        )
                    },
                )

                // infinite scrolling
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_infinite_scroll_disabled),
                    value = uiState.infiniteScrollDisabled,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeInfiniteScrollDisabled(value),
                        )
                    },
                )

                // auto-expand comments
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_auto_expand_comments),
                    value = uiState.autoExpandComments,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeAutoExpandComments(value),
                        )
                    },
                )

                if (uiState.isLogged) {
                    // mark as read while scrolling
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_mark_as_read_while_scrolling),
                        value = uiState.markAsReadWhileScrolling,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeMarkAsReadWhileScrolling(
                                    value,
                                ),
                            )
                        },
                    )
                    // mark as read on vote or save
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_mark_as_read_on_interaction),
                        subtitle = stringResource(CoreRes.string.settings_mark_as_read_on_interaction_subtitle),
                        value = uiState.markAsReadOnInteraction,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeMarkAsReadOnInteraction(
                                    value,
                                ),
                            )
                        },
                    )
                }

                // zombie mode interval
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_zombie_mode_interval),
                    value =
                    uiState.zombieModeInterval.getPrettyDuration(
                        secondsLabel = stringResource(CoreRes.string.post_second_short),
                        minutesLabel = stringResource(CoreRes.string.post_minute_short),
                        hoursLabel = stringResource(CoreRes.string.home_sort_type_top_6_hours),
                        daysLabel = stringResource(CoreRes.string.profile_day_short),
                    ),
                    onTap = {
                        zombieModeDurationBottomSheetOpened = true
                    },
                )

                // zombie scroll amount
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_zombie_mode_scroll_amount),
                    value =
                    buildString {
                        val pt =
                            uiState.zombieModeScrollAmount
                                .toLocalDp()
                                .value
                                .roundToInt()
                        append(pt)
                        append(stringResource(CoreRes.string.settings_points_short))
                    },
                    onTap = {
                        selectZombieModeAmount = true
                    },
                )

                // enable buttons to scroll between comments
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_enable_buttons_to_scroll_between_comments),
                    value = uiState.enableButtonsToScrollBetweenComments,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeEnableButtonsToScrollBetweenComments(
                                value,
                            ),
                        )
                    },
                )

                SettingsHeader(
                    title = stringResource(CoreRes.string.settings_title_pictures),
                    icon = vectorResource(CoreRes.drawable.image),
                )
                // image loading
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_auto_load_images),
                    value = uiState.autoLoadImages,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeAutoLoadImages(value),
                        )
                    },
                )

                if (uiState.imageSourceSupported) {
                    // image source path
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_image_source_path),
                        subtitle = stringResource(CoreRes.string.settings_subtitle_image_source_path),
                        value = uiState.imageSourcePath,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeImageSourcePath(value),
                            )
                        },
                    )
                }

                SettingsHeader(
                    title = stringResource(CoreRes.string.settings_title_experimental),
                    icon = vectorResource(CoreRes.drawable.science),
                )
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_item_configure_bottom_navigation_bar),
                    disclosureIndicator = true,
                    onTap = {
                        mainRouter.openConfigureNavBar()
                    },
                )
                if (uiState.alternateMarkdownRenderingItemVisible) {
                    // alternate Markdown rendering
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_item_alternate_markdown_rendering),
                        value = uiState.enableAlternateMarkdownRendering,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeEnableAlternateMarkdownRendering(
                                    value,
                                ),
                            )
                        },
                    )
                }
                if (uiState.isLogged) {
                    // edit favorites in navigation drawer
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_enable_toggle_favorite_in_nav_drawer),
                        value = uiState.enableToggleFavoriteInNavDrawer,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeEnableToggleFavoriteInNavDrawer(
                                    value,
                                ),
                            )
                        },
                    )

                    // double tap
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_enable_double_tap),
                        value = uiState.enableDoubleTapAction,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeEnableDoubleTapAction(
                                    value,
                                ),
                            )
                        },
                    )
                }
                // search posts only in title
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_search_posts_title_only),
                    subtitle = stringResource(CoreRes.string.settings_search_posts_title_only_subtitle),
                    value = uiState.searchPostTitleOnly,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeSearchPostTitleOnly(value),
                        )
                    },
                )
                // restrict local user search to results
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_search_posts_restrict_local_user_search),
                    subtitle = stringResource(CoreRes.string.settings_search_posts_restrict_local_user_search_subtitle),
                    value = uiState.restrictLocalUserSearch,
                    onChangeValue = { value ->
                        model.reduce(
                            AdvancedSettingsMviModel.Intent.ChangeRestrictLocalUserSearch(value),
                        )
                    },
                )

                if (uiState.isLogged) {
                    // check inbox unread items
                    SettingsRow(
                        title =
                        buildString {
                            append(stringResource(CoreRes.string.settings_inbox_background_check_period))
                        },
                        value =
                        uiState.inboxBackgroundCheckPeriod.let { value ->
                            value?.getPrettyDuration(
                                secondsLabel = stringResource(CoreRes.string.post_second_short),
                                minutesLabel = stringResource(CoreRes.string.post_minute_short),
                                hoursLabel = stringResource(CoreRes.string.post_hour_short),
                                daysLabel = stringResource(CoreRes.string.profile_day_short),
                            ) ?: stringResource(CoreRes.string.never)
                        },
                        onTap = {
                            inboxCheckDurationBottomSheetOpened = true
                        },
                    )
                }

                // custom app icon
                if (uiState.appIconChangeSupported) {
                    SettingsRow(
                        title =
                        buildString {
                            append(stringResource(CoreRes.string.settings_app_icon))
                            append(" ")
                            append(stringResource(CoreRes.string.requires_restart))
                        },
                        onTap = {
                            appIconBottomSheetOpened = true
                        },
                    )
                }

                if (uiState.supportSettingsImportExport) {
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_export),
                        onTap = {
                            model.reduce(AdvancedSettingsMviModel.Intent.ExportSettings)
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_import),
                        onTap = {
                            fileInputOpened = true
                        },
                    )
                }

                if (uiState.isLogged) {
                    // use avatar as profile navigation icon
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_use_avatar_as_profile_navigation_icon),
                        value = uiState.useAvatarAsProfileNavigationIcon,
                        onChangeValue = { value ->
                            model.reduce(
                                AdvancedSettingsMviModel.Intent.ChangeUseAvatarAsProfileNavigationIcon(
                                    value,
                                ),
                            )
                        },
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.xxxl))
            }
        }
    }

    if (uiState.loading) {
        ProgressHud()
    }

    if (languageDialogOpened) {
        SelectLanguageDialog(
            currentLanguageId = uiState.defaultLanguageId,
            languages = uiState.availableLanguages,
            onSelect = { languageId ->
                model.reduce(AdvancedSettingsMviModel.Intent.ChangeDefaultLanguage(languageId))
            },
            onDismiss = {
                languageDialogOpened = false
            },
        )
    }

    if (fileInputOpened) {
        fileSystemManager.readFromFile(mimeTypes = arrayOf(SETTINGS_MIME_TYPE)) { content ->
            if (content != null) {
                model.reduce(AdvancedSettingsMviModel.Intent.ImportSettings(content))
            }
            fileInputOpened = false
        }
    }

    if (appIconBottomSheetOpened) {
        val values =
            listOf(
                AppIconVariant.Default,
                AppIconVariant.Classical,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_app_icon),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    leadingContent = {
                        val painter =
                            when (value) {
                                AppIconVariant.Classical -> painterResource(CoreRes.drawable.ic_classical)
                                else -> painterResource(CoreRes.drawable.ic_default)
                            }
                        Image(
                            modifier = Modifier.size(IconSize.m),
                            painter = painter,
                            contentDescription = null,
                        )
                    },
                    label = value.toReadableName(),
                )
            },
            onSelect = { index ->
                appIconBottomSheetOpened = false
                if (index != null) {
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeAppIconVariant(values[index]))
                }
            },
        )
    }

    if (barThemeBottomSheetOpened) {
        val values =
            buildList {
                this += UiBarTheme.Transparent
                if (uiState.isBarOpaqueThemeSupported) {
                    this += UiBarTheme.Opaque
                }
                this += UiBarTheme.Solid
            }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_bar_theme),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value.toReadableName())
            },
            onSelect = { index ->
                barThemeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeSystemBarTheme(values[index]))
                }
            },
        )
    }

    if (zombieModeDurationBottomSheetOpened) {
        val values =
            listOf(
                1.seconds,
                2.seconds,
                3.seconds,
                5.seconds,
                10.seconds,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_zombie_mode_interval),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label =
                    value.getPrettyDuration(
                        secondsLabel = stringResource(CoreRes.string.post_second_short),
                        minutesLabel = stringResource(CoreRes.string.post_minute_short),
                        hoursLabel = stringResource(CoreRes.string.post_hour_short),
                        daysLabel = stringResource(CoreRes.string.profile_day_short),
                    ),
                )
            },
            onSelect = { index ->
                zombieModeDurationBottomSheetOpened = false
                if (index != null) {
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeZombieInterval(values[index]))
                }
            },
        )
    }

    if (inboxCheckDurationBottomSheetOpened) {
        val values =
            listOf(
                null,
                15.minutes,
                30.minutes,
                1.hours,
                2.hours,
                5.hours,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_inbox_background_check_period),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label =
                    value?.getPrettyDuration(
                        secondsLabel = stringResource(CoreRes.string.post_second_short),
                        minutesLabel = stringResource(CoreRes.string.post_minute_short),
                        hoursLabel = stringResource(CoreRes.string.post_hour_short),
                        daysLabel = stringResource(CoreRes.string.profile_day_short),
                    ) ?: stringResource(CoreRes.string.never),
                )
            },
            onSelect = { index ->
                inboxCheckDurationBottomSheetOpened = false
                if (index != null) {
                    val value = values[index]
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeInboxBackgroundCheckPeriod(value))
                }
            },
        )
    }

    if (inboxTypeBottomSheetOpened) {
        val values =
            listOf(
                stringResource(CoreRes.string.inbox_listing_type_unread),
                stringResource(CoreRes.string.inbox_listing_type_all),
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.inbox_listing_type_title),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value)
            },
            onSelect = { index ->
                inboxTypeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeInboxType(unreadOnly = index == 0))
                }
            },
        )
    }

    if (exploreListingTypeBottomSheetOpened) {
        val values =
            buildList {
                if (uiState.isLogged) {
                    this += ListingType.Subscribed
                }
                this += ListingType.All
                this += ListingType.Local
            }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.inbox_listing_type_title),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label = value.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = value.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                exploreListingTypeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeExploreFeedType(value = values[index]))
                }
            },
        )
    }

    if (exploreResultTypeBottomSheetOpened) {
        val values =
            listOf(
                SearchResultType.Posts,
                SearchResultType.Communities,
                SearchResultType.Comments,
                SearchResultType.Users,
                SearchResultType.Urls,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.inbox_listing_type_title),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label = value.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = value.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                exploreResultTypeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeExploreResultType(value = values[index]))
                }
            },
        )
    }

    fabActionBottomSheetTarget?.also { target ->
        val values = target.options()
        CustomModalBottomSheet(
            title = target.toReadableName(),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label = value.toReadableName(),
                )
            },
            onSelect = { index ->
                fabActionBottomSheetTarget = null
                if (index != null) {
                    model.reduce(
                        AdvancedSettingsMviModel.Intent.ChangeFabAction(
                            target = target,
                            value = values[index],
                        ),
                    )
                }
            },
        )
    }

    settingsContent?.also { content ->
        fileSystemManager.writeToFile(
            mimeType = SETTINGS_MIME_TYPE,
            name = SETTINGS_FILE_NAME,
            data = content,
        ) { success ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (success) {
                        successMessage
                    } else {
                        errorMessage
                    },
                )
            }
            settingsContent = null
        }
    }

    if (selectInboxPreviewMaxLinesBottomSheetOpened) {
        SelectNumberBottomSheet(
            title = stringResource(CoreRes.string.settings_inbox_preview_max_lines),
            initialValue = uiState.inboxPreviewMaxLines,
            onSelect = { value ->
                selectInboxPreviewMaxLinesBottomSheetOpened = false
                if (value != null) {
                    model.reduce(
                        AdvancedSettingsMviModel.Intent.SelectInboxPreviewMaxLines(value = value.takeIf { it > 0 }),
                    )
                }
            },
        )
    }

    if (selectZombieModeAmount) {
        SliderBottomSheet(
            title = stringResource(CoreRes.string.settings_zombie_mode_scroll_amount),
            min = 0f,
            max = screenWidth,
            initial = uiState.zombieModeScrollAmount,
            onSelect = { value ->
                selectZombieModeAmount = false
                if (value != null) {
                    model.reduce(AdvancedSettingsMviModel.Intent.ChangeZombieScrollAmount(value))
                }
            },
        )
    }
}
