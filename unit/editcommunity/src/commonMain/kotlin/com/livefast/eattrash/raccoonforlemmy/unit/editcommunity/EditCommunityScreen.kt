package com.livefast.eattrash.raccoonforlemmy.unit.editcommunity

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toTypography
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsFormattedInfo
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsHeader
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsImageInfo
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsSwitchRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsTextualInfo
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.EditFormattedInfoDialog
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.EditTextualInfoDialog
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.abc
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_create_community
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_save
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_no_stay
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_yes_quit
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_detail_info
import com.livefast.eattrash.raccoonforlemmy.core.resources.create_post_nsfw
import com.livefast.eattrash.raccoonforlemmy.core.resources.edit_community_header_textual
import com.livefast.eattrash.raccoonforlemmy.core.resources.edit_community_item_posting_restricted_to_mods
import com.livefast.eattrash.raccoonforlemmy.core.resources.edit_community_item_sidebar
import com.livefast.eattrash.raccoonforlemmy.core.resources.edit_community_item_visibility
import com.livefast.eattrash.raccoonforlemmy.core.resources.image
import com.livefast.eattrash.raccoonforlemmy.core.resources.info
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_unsaved_changes
import com.livefast.eattrash.raccoonforlemmy.core.resources.multi_community_editor_icon
import com.livefast.eattrash.raccoonforlemmy.core.resources.multi_community_editor_name
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_settings
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_applications
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_title_pictures
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_banner
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_bio
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_display_name
import com.livefast.eattrash.raccoonforlemmy.core.resources.sync
import com.livefast.eattrash.raccoonforlemmy.core.utils.di.rememberGalleryHelper
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityVisibilityType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.unit.editcommunity.di.EditCommunityMviModelParams
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun EditCommunityScreen(modifier: Modifier = Modifier, communityId: Long? = null) {
    val model: EditCommunityMviModel =
        getViewModel<EditCommunityViewModel>(EditCommunityMviModelParams(communityId ?: 0))
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val scrollState = rememberScrollState()
    val themeRepository = rememberThemeRepository()
    val contentFontFamily by themeRepository.contentFontFamily.collectAsState()
    val contentTypography = contentFontFamily.toTypography()
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    var openNameEditDialog by remember { mutableStateOf(false) }
    var openTitleEditDialog by remember { mutableStateOf(false) }
    var openDescriptionEditDialog by remember { mutableStateOf(false) }
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    val snackbarHostState = remember { SnackbarHostState() }
    val galleryHelper = rememberGalleryHelper()
    var openIconPicker by remember { mutableStateOf(false) }
    var openBannerPicker by remember { mutableStateOf(false) }
    var confirmBackWithUnsavedChangesDialogOpened by remember { mutableStateOf(false) }
    var visibilityBottomSheetOpened by remember { mutableStateOf(false) }
    val navState = rememberNavigationEventState(NavigationEventInfo.None)

    LaunchedEffect(model) {
        model.reduce(EditCommunityMviModel.Intent.Refresh)

        model.effects
            .onEach { evt ->
                when (evt) {
                    EditCommunityMviModel.Effect.Failure -> {
                        snackbarHostState.showSnackbar(errorMessage)
                    }

                    EditCommunityMviModel.Effect.Success -> {
                        snackbarHostState.showSnackbar(successMessage)
                    }
                }
            }.launchIn(this)
    }

    NavigationBackHandler(
        state = navState,
        isBackEnabled = uiState.hasUnsavedChanges,
        onBackCompleted = {
            confirmBackWithUnsavedChangesDialogOpened = true
        },
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text =
                        if (communityId == null) {
                            stringResource(CoreRes.string.action_create_community)
                        } else {
                            buildString {
                                append(stringResource(CoreRes.string.post_action_edit))
                                append(" ")
                                append(uiState.title)
                            }
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                if (uiState.hasUnsavedChanges) {
                                    confirmBackWithUnsavedChangesDialogOpened = true
                                } else {
                                    navigationCoordinator.pop()
                                }
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.arrow_back),
                                contentDescription = stringResource(CoreRes.string.action_go_back),
                            )
                        }
                    }
                },
                actions = {
                    val transition = rememberInfiniteTransition()
                    val iconRotate by transition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec =
                        InfiniteRepeatableSpec(
                            animation = tween(1000),
                        ),
                    )
                    Icon(
                        modifier =
                        Modifier
                            .padding(horizontal = Spacing.xs)
                            .then(
                                if (!uiState.loading) {
                                    Modifier
                                } else {
                                    Modifier.rotate(iconRotate)
                                },
                            ),
                        imageVector = vectorResource(CoreRes.drawable.sync),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                },
            )
        },
        bottomBar = {
            BottomAppBar {
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    enabled = uiState.hasUnsavedChanges,
                    onClick = {
                        model.reduce(EditCommunityMviModel.Intent.Submit)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.action_save))
                }
                Spacer(modifier = Modifier.weight(1f))
            }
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
        Column(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                    bottom = Spacing.m,
                ).then(
                    if (settings.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
        ) {
            Column(
                modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
            ) {
                if (communityId == null) {
                    SettingsHeader(
                        icon = vectorResource(CoreRes.drawable.info),
                        title = stringResource(CoreRes.string.community_detail_info),
                    )

                    // name (handle prefix)
                    SettingsTextualInfo(
                        title = stringResource(CoreRes.string.multi_community_editor_name),
                        value = uiState.name,
                        valueStyle = contentTypography.bodyMedium,
                        onEdit = {
                            openNameEditDialog = true
                        },
                    )
                }

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.image),
                    title = stringResource(CoreRes.string.settings_title_pictures),
                )

                // icon
                val avatarSize = IconSize.xxl
                SettingsImageInfo(
                    title = stringResource(CoreRes.string.multi_community_editor_icon),
                    imageModifier =
                    Modifier
                        .size(avatarSize)
                        .clip(RoundedCornerShape(avatarSize / 2)),
                    url = uiState.icon,
                    onEdit = {
                        openIconPicker = true
                    },
                )

                // banner
                SettingsImageInfo(
                    title = stringResource(CoreRes.string.settings_web_banner),
                    imageModifier = Modifier.fillMaxWidth().aspectRatio(3.5f),
                    contentScale = ContentScale.Crop,
                    url = uiState.banner,
                    onEdit = {
                        openBannerPicker = true
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.abc),
                    title = stringResource(CoreRes.string.edit_community_header_textual),
                )

                // display name
                SettingsTextualInfo(
                    title = stringResource(CoreRes.string.settings_web_display_name),
                    value = uiState.title,
                    valueStyle = contentTypography.bodyMedium,
                    onEdit = {
                        openTitleEditDialog = true
                    },
                )
                // sidebar
                SettingsFormattedInfo(
                    title = stringResource(CoreRes.string.edit_community_item_sidebar),
                    value = uiState.description,
                    onEdit = {
                        openDescriptionEditDialog = true
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.settings_applications),
                    title = stringResource(CoreRes.string.navigation_settings),
                )

                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.create_post_nsfw),
                    value = uiState.nsfw,
                    onChangeValue = { value ->
                        model.reduce(EditCommunityMviModel.Intent.ChangeNsfw(value))
                    },
                )
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.edit_community_item_posting_restricted_to_mods),
                    value = uiState.postingRestrictedToMods,
                    onChangeValue = { value ->
                        model.reduce(
                            EditCommunityMviModel.Intent.ChangePostingRestrictedToMods(
                                value,
                            ),
                        )
                    },
                )

                SettingsRow(
                    title = stringResource(CoreRes.string.edit_community_item_visibility),
                    value = uiState.visibilityType.toReadableName(),
                    onTap = {
                        visibilityBottomSheetOpened = true
                    },
                )

                Spacer(modifier = Modifier.height(Spacing.m))
            }
        }
    }

    if (openNameEditDialog) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.post_action_edit),
            label = stringResource(CoreRes.string.multi_community_editor_name),
            value = uiState.title,
            onClose = { newValue ->
                openNameEditDialog = false
                newValue?.also {
                    model.reduce(EditCommunityMviModel.Intent.ChangeName(it))
                }
            },
        )
    }

    if (openTitleEditDialog) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.post_action_edit),
            label = stringResource(CoreRes.string.settings_web_display_name),
            value = uiState.title,
            onClose = { newValue ->
                openTitleEditDialog = false
                newValue?.also {
                    model.reduce(EditCommunityMviModel.Intent.ChangeTitle(it))
                }
            },
        )
    }

    if (openDescriptionEditDialog) {
        EditFormattedInfoDialog(
            title = stringResource(CoreRes.string.settings_web_bio),
            value = uiState.description,
            onClose = { newValue ->
                openDescriptionEditDialog = false
                newValue?.also {
                    model.reduce(EditCommunityMviModel.Intent.ChangeDescription(it))
                }
            },
        )
    }

    if (openIconPicker) {
        galleryHelper.getImageFromGallery { bytes ->
            openIconPicker = false
            if (bytes.isNotEmpty()) {
                model.reduce(EditCommunityMviModel.Intent.IconSelected(bytes))
            }
        }
    }
    if (openBannerPicker) {
        galleryHelper.getImageFromGallery { bytes ->
            openBannerPicker = false
            if (bytes.isNotEmpty()) {
                model.reduce(EditCommunityMviModel.Intent.BannerSelected(bytes))
            }
        }
    }

    if (confirmBackWithUnsavedChangesDialogOpened) {
        AlertDialog(
            onDismissRequest = {
                confirmBackWithUnsavedChangesDialogOpened = false
            },
            dismissButton = {
                Button(
                    onClick = {
                        confirmBackWithUnsavedChangesDialogOpened = false
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_no_stay))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmBackWithUnsavedChangesDialogOpened = false
                        navigationCoordinator.pop()
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_yes_quit))
                }
            },
            text = {
                Text(text = stringResource(CoreRes.string.message_unsaved_changes))
            },
        )
    }

    if (visibilityBottomSheetOpened) {
        val values =
            listOf(
                CommunityVisibilityType.LocalOnly,
                CommunityVisibilityType.Public,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.edit_community_item_visibility),
            items =
            values.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = it.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                visibilityBottomSheetOpened = false
                if (index != null) {
                    model.reduce(EditCommunityMviModel.Intent.ChangeVisibility(value = values[index]))
                }
            },
        )
    }
}
