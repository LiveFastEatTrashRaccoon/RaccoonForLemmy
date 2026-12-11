package com.livefast.eattrash.raccoonforlemmy.feature.settings.main

import androidx.compose.foundation.ScrollState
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.buildAnnotatedString
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsHeader
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsSwitchRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SortBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.Locales
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_side_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_panel_settings
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.bug_report
import com.livefast.eattrash.raccoonforlemmy.core.resources.explicit_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_settings
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_advanced
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_applications
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_blur_nsfw
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_colors_and_fonts
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_configure_content
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_configure_swipe_actions
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_comment_sort_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_comment_sort_type_profile
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_listing_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_post_sort_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_enable_crash_report
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_enable_swipe_actions
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_hidden_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_include_nsfw
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_language
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_manage_ban
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_media_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_open_url_external
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_section_account
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_section_appearance
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_section_debug
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_section_general
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_section_nsfw
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_user_manual
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_preferences
import com.livefast.eattrash.raccoonforlemmy.core.resources.style_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.toLanguageFlag
import com.livefast.eattrash.raccoonforlemmy.core.resources.toLanguageName
import com.livefast.eattrash.raccoonforlemmy.core.resources.user_tags_title
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.UrlOpeningMode
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.toReadableName
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.unit.about.AboutDialog
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    model: SettingsMviModel = getViewModel<SettingsViewModel>(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val uiState by model.uiState.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val drawerCoordinator = rememberDrawerCoordinator()
    val navigationCoordinator = rememberNavigationCoordinator()
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val mainRouter = rememberMainRouter()
    var infoDialogOpened by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var defaultListingTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var urlOpeningBottomSheetOpened by remember { mutableStateOf(false) }
    var languageBottomSheetOpened by remember { mutableStateOf(false) }
    var sortPostBottomSheetOpened by remember { mutableStateOf(false) }
    var sortCommentsBottomSheetOpened by remember { mutableStateOf(false) }
    var sortCommentsProfileBottomSheetOpened by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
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
                    } else {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    drawerCoordinator.toggleDrawer()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.menu),
                                contentDescription = stringResource(CoreRes.string.action_open_side_menu),
                            )
                        }
                    }
                },
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.navigation_settings),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
            )
        },
    ) { padding ->
        Box(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                ).nestedScroll(scrollBehavior.nestedScrollConnection),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
            ) {
                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.style_fill),
                    title = stringResource(CoreRes.string.settings_section_appearance),
                )

                // language
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_language),
                    annotatedValue =
                    buildAnnotatedString {
                        with(uiState.lang) {
                            append(toLanguageFlag())
                            append("  ")
                            append(toLanguageName())
                        }
                    },
                    onTap = {
                        languageBottomSheetOpened = true
                    },
                )

                // colors and fonts
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_colors_and_fonts),
                    disclosureIndicator = true,
                    onTap = {
                        mainRouter.openColorAndFont()
                    },
                )

                // content view configuration
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_configure_content),
                    disclosureIndicator = true,
                    onTap = {
                        mainRouter.openConfigureContentView()
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.settings_applications),
                    title = stringResource(CoreRes.string.settings_section_general),
                )

                // default listing type
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_listing_type),
                    value = uiState.defaultListingType.toReadableName(),
                    onTap = {
                        defaultListingTypeBottomSheetOpened = true
                    },
                )

                // default post sort type
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_post_sort_type),
                    value = uiState.defaultPostSortType.toReadableName(),
                    onTap = {
                        sortPostBottomSheetOpened = true
                    },
                )

                // default comment sort type
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_comment_sort_type),
                    value = uiState.defaultCommentSortType.toReadableName(),
                    onTap = {
                        sortCommentsBottomSheetOpened = true
                    },
                )
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_comment_sort_type_profile),
                    value = uiState.defaultCommentSortTypeProfile.toReadableName(),
                    onTap = {
                        sortCommentsProfileBottomSheetOpened = true
                    },
                )

                if (uiState.isLogged) {
                    // swipe actions
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_enable_swipe_actions),
                        value = uiState.enableSwipeActions,
                        onChangeValue = { value ->
                            model.reduce(
                                SettingsMviModel.Intent.ChangeEnableSwipeActions(value),
                            )
                        },
                    )
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_configure_swipe_actions),
                        disclosureIndicator = true,
                        onTap = {
                            mainRouter.openConfigureSwipeActions()
                        },
                    )
                }

                // URL open
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_open_url_external),
                    value = uiState.urlOpeningMode.toReadableName(),
                    onTap = {
                        urlOpeningBottomSheetOpened = true
                    },
                )

                // advanced settings
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_advanced),
                    disclosureIndicator = true,
                    onTap = {
                        mainRouter.openAdvancedSettings()
                    },
                )

                if (uiState.isLogged) {
                    SettingsHeader(
                        icon = vectorResource(CoreRes.drawable.admin_panel_settings),
                        title = stringResource(CoreRes.string.settings_section_account),
                    )

                    // web preferences
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_web_preferences),
                        disclosureIndicator = true,
                        onTap = {
                            mainRouter.openAccountSettings()
                        },
                    )

                    // uploaded media
                    if (uiState.supportsMediaList) {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_media_list),
                            disclosureIndicator = true,
                            onTap = {
                                mainRouter.openMediaList()
                            },
                        )
                    }

                    // bans and filters
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_manage_ban),
                        disclosureIndicator = true,
                        onTap = {
                            mainRouter.openManageBans()
                        },
                    )

                    if (uiState.supportsHiddenPosts) {
                        SettingsRow(
                            title = stringResource(CoreRes.string.settings_hidden_posts),
                            disclosureIndicator = true,
                            onTap = {
                                mainRouter.openHidden()
                            },
                        )
                    }

                    // user tags
                    SettingsRow(
                        title = stringResource(CoreRes.string.user_tags_title),
                        disclosureIndicator = true,
                        onTap = {
                            mainRouter.openUserTags()
                        },
                    )
                }

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.explicit_fill),
                    title = stringResource(CoreRes.string.settings_section_nsfw),
                )

                // NSFW options
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_include_nsfw),
                    value = uiState.includeNsfw,
                    onChangeValue = { value ->
                        model.reduce(SettingsMviModel.Intent.ChangeIncludeNsfw(value))
                    },
                )
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_blur_nsfw),
                    value = uiState.blurNsfw,
                    onChangeValue = { value ->
                        model.reduce(SettingsMviModel.Intent.ChangeBlurNsfw(value))
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.bug_report),
                    title = stringResource(CoreRes.string.settings_section_debug),
                )

                // enable crash report
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_enable_crash_report),
                    value = uiState.crashReportEnabled,
                    onChangeValue = { value ->
                        model.reduce(SettingsMviModel.Intent.ChangeCrashReportEnabled(value))
                    },
                )

                // about
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_about),
                    value = "",
                    disclosureIndicator = true,
                    onTap = {
                        infoDialogOpened = true
                    },
                )

                // user manual
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_user_manual),
                    value = "",
                    disclosureIndicator = true,
                    onTap = {
                        uriHandler.openUri(SettingsConstants.USER_MANUAL_URL)
                    },
                )

                Spacer(modifier = Modifier.height(Spacing.xxxl))
            }
        }
    }

    if (infoDialogOpened) {
        AboutDialog(
            onDismiss = {
                infoDialogOpened = false
            },
        )
    }

    if (defaultListingTypeBottomSheetOpened) {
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
                defaultListingTypeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(SettingsMviModel.Intent.ChangeFeedType(value = values[index]))
                }
            },
        )
    }

    if (urlOpeningBottomSheetOpened) {
        val values =
            buildList {
                this += UrlOpeningMode.Internal
                if (uiState.customTabsEnabled) {
                    this += UrlOpeningMode.CustomTabs
                }
                this += UrlOpeningMode.External
            }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_open_url_external),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value.toReadableName())
            },
            onSelect = { index ->
                urlOpeningBottomSheetOpened = false
                if (index != null) {
                    model.reduce(SettingsMviModel.Intent.ChangeUrlOpeningMode(value = values[index]))
                }
            },
        )
    }

    if (languageBottomSheetOpened) {
        val values = Locales.ALL
        CustomModalBottomSheet(
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            title = stringResource(CoreRes.string.settings_language),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label =
                    buildString {
                        with(value) {
                            append(toLanguageFlag())
                            append("  ")
                            append(toLanguageName())
                        }
                    },
                )
            },
            onSelect = { index ->
                languageBottomSheetOpened = false
                if (index != null) {
                    model.reduce(SettingsMviModel.Intent.ChangeLanguage(value = values[index]))
                }
            },
        )
    }

    if (sortPostBottomSheetOpened) {
        SortBottomSheet(
            values = uiState.availableSortTypesForPosts,
            expandTop = true,
            onSelect = { value ->
                sortPostBottomSheetOpened = false
                if (value != null) {
                    model.reduce(SettingsMviModel.Intent.ChangePostSortType(value = value))
                }
            },
        )
    }

    if (sortCommentsBottomSheetOpened) {
        SortBottomSheet(
            values = uiState.availableSortTypesForComments,
            expandTop = false,
            onSelect = { value ->
                sortCommentsBottomSheetOpened = false
                if (value != null) {
                    model.reduce(SettingsMviModel.Intent.ChangeCommentSortType(value = value))
                }
            },
        )
    }
    if (sortCommentsProfileBottomSheetOpened) {
        SortBottomSheet(
            values = uiState.availableSortTypesForCommentsInProfile,
            expandTop = false,
            onSelect = { value ->
                sortCommentsProfileBottomSheetOpened = false
                if (value != null) {
                    model.reduce(SettingsMviModel.Intent.ChangeCommentSortTypeProfile(value = value))
                }
            },
        )
    }
}
