package com.livefast.eattrash.raccoonforlemmy.unit.accountsettings

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontFamily
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toTypography
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.ProgressHud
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
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SortBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.account_circle_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_delete_account
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_save
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.article
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_no_stay
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_yes_quit
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_unsaved_changes
import com.livefast.eattrash.raccoonforlemmy.core.resources.notifications
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_edit
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_listing_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_default_post_sort_type
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_show_scores
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_percentage
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_avatar
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_banner
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_bio
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_bot
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_display_name
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_email
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_email_notifications
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_header_contents
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_header_notifications
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_header_personal
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_matrix
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_preferences
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_show_bot
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_show_nsfw
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_show_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.sync
import com.livefast.eattrash.raccoonforlemmy.core.resources.thumbs_up_down_fill
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import com.livefast.eattrash.raccoonforlemmy.core.utils.di.rememberGalleryHelper
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.unit.accountsettings.components.DeleteAccountDialog
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AccountSettingsScreen(modifier: Modifier = Modifier) {
    val model: AccountSettingsMviModel = getViewModel<AccountSettingsViewModel>()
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
    var openDisplayNameEditDialog by remember { mutableStateOf(false) }
    var openEmailEditDialog by remember { mutableStateOf(false) }
    var openMatrixUserIdEditDialog by remember { mutableStateOf(false) }
    var openBioEditDialog by remember { mutableStateOf(false) }
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    val snackbarHostState = remember { SnackbarHostState() }
    val galleryHelper = rememberGalleryHelper()
    var openAvatarPicker by remember { mutableStateOf(false) }
    var openBannerPicker by remember { mutableStateOf(false) }
    var confirmBackWithUnsavedChangesDialog by remember { mutableStateOf(false) }
    var defaultListingTypeBottomSheetOpened by remember { mutableStateOf(false) }
    var sortBottomSheetOpened by remember { mutableStateOf(false) }
    var deleteAccountDialogOpen by remember { mutableStateOf(false) }
    var deleteAccountValidationError by remember { mutableStateOf<ValidationError?>(null) }
    val navState = rememberNavigationEventState(NavigationEventInfo.None)

    LaunchedEffect(model) {
        model.effects
            .onEach { evt ->
                when (evt) {
                    AccountSettingsMviModel.Effect.Failure ->
                        snackbarHostState.showSnackbar(errorMessage)

                    AccountSettingsMviModel.Effect.Success ->
                        snackbarHostState.showSnackbar(successMessage)

                    AccountSettingsMviModel.Effect.CloseDeleteAccountDialog ->
                        deleteAccountDialogOpen = false

                    is AccountSettingsMviModel.Effect.SetDeleteAccountValidationError ->
                        deleteAccountValidationError = evt.error

                    AccountSettingsMviModel.Effect.Close -> navigationCoordinator.pop()
                }
            }.launchIn(this)
    }

    NavigationBackHandler(
        state = navState,
        isBackEnabled = uiState.hasUnsavedChanges,
        onBackCompleted = {
            confirmBackWithUnsavedChangesDialog = true
        },
    )

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.settings_web_preferences),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
                        IconButton(
                            onClick = {
                                if (uiState.hasUnsavedChanges) {
                                    confirmBackWithUnsavedChangesDialog = true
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
                        model.reduce(AccountSettingsMviModel.Intent.Submit)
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
                ).then(
                    if (settings.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
        ) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(scrollState),
            ) {
                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.account_circle_fill),
                    title = stringResource(CoreRes.string.settings_web_header_personal),
                )

                // avatar
                val avatarSize = IconSize.xxl
                SettingsImageInfo(
                    title = stringResource(CoreRes.string.settings_web_avatar),
                    imageModifier =
                    Modifier
                        .size(avatarSize)
                        .clip(RoundedCornerShape(avatarSize / 2)),
                    url = uiState.avatar,
                    onEdit = {
                        openAvatarPicker = true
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

                // display name
                SettingsTextualInfo(
                    title = stringResource(CoreRes.string.settings_web_display_name),
                    value = uiState.displayName,
                    valueStyle = contentTypography.bodyMedium,
                    onEdit = {
                        openDisplayNameEditDialog = true
                    },
                )

                // email
                SettingsTextualInfo(
                    title = stringResource(CoreRes.string.settings_web_email),
                    value = uiState.email,
                    valueStyle = contentTypography.bodyMedium,
                    onEdit = {
                        openEmailEditDialog = true
                    },
                )

                // Matrix user ID
                SettingsTextualInfo(
                    title = stringResource(CoreRes.string.settings_web_matrix),
                    value = uiState.matrixUserId,
                    valueStyle =
                    contentTypography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                    onEdit = {
                        openMatrixUserIdEditDialog = true
                    },
                )

                // bio
                SettingsFormattedInfo(
                    title = stringResource(CoreRes.string.settings_web_bio),
                    value = uiState.bio,
                    onEdit = {
                        openBioEditDialog = true
                    },
                )

                // bots account
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_web_bot),
                    value = uiState.bot,
                    onChangeValue = { value ->
                        model.reduce(AccountSettingsMviModel.Intent.ChangeBot(value))
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.article),
                    title = stringResource(CoreRes.string.settings_web_header_contents),
                )

                // default listing type
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_listing_type),
                    value = uiState.defaultListingType.toReadableName(),
                    onTap = {
                        defaultListingTypeBottomSheetOpened = true
                    },
                )

                // default sort type
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_default_post_sort_type),
                    value = uiState.defaultSortType.toReadableName(),
                    onTap = {
                        sortBottomSheetOpened = true
                    },
                )

                // show bots
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_web_show_bot),
                    value = uiState.showBotAccounts,
                    onChangeValue = { value ->
                        model.reduce(AccountSettingsMviModel.Intent.ChangeShowBotAccounts(value))
                    },
                )

                // show NSFW
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_web_show_nsfw),
                    value = uiState.showNsfw,
                    onChangeValue = { value ->
                        model.reduce(AccountSettingsMviModel.Intent.ChangeShowNsfw(value))
                    },
                )

                // show read posts
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_web_show_read),
                    value = uiState.showReadPosts,
                    onChangeValue = { value ->
                        model.reduce(AccountSettingsMviModel.Intent.ChangeShowReadPosts(value))
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.thumbs_up_down_fill),
                    title = stringResource(CoreRes.string.settings_vote_format),
                )

                // show scores
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_show_scores),
                    value = uiState.showScores,
                    onChangeValue = { value ->
                        model.reduce(AccountSettingsMviModel.Intent.ChangeShowScores(value))
                    },
                )

                // show positive votes
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.action_upvote),
                    value = uiState.showUpVotes,
                    onChangeValue = { value ->
                        model.reduce(AccountSettingsMviModel.Intent.ChangeShowUpVotes(value))
                    },
                )

                // show negative votes
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.action_downvote),
                    value = uiState.showDownVotes,
                    onChangeValue = { value ->
                        model.reduce(AccountSettingsMviModel.Intent.ChangeShowDownVotes(value))
                    },
                )

                // show vote percentage
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_vote_format_percentage),
                    value = uiState.showUpVotePercentage,
                    onChangeValue = { value ->
                        model.reduce(
                            AccountSettingsMviModel.Intent.ChangeShowUpVotePercentage(
                                value,
                            ),
                        )
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.notifications),
                    title = stringResource(CoreRes.string.settings_web_header_notifications),
                )

                // email notifications
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_web_email_notifications),
                    value = uiState.sendNotificationsToEmail,
                    onChangeValue = { value ->
                        model.reduce(
                            AccountSettingsMviModel.Intent.ChangeSendNotificationsToEmail(
                                value,
                            ),
                        )
                    },
                )

                Spacer(modifier = Modifier.height(Spacing.m))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    Button(
                        onClick = {
                            deleteAccountDialogOpen = true
                        },
                    ) {
                        Text(text = stringResource(CoreRes.string.action_delete_account))
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.m))
            }
        }
    }

    if (uiState.operationInProgress) {
        ProgressHud()
    }

    if (openDisplayNameEditDialog) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.post_action_edit),
            label = stringResource(CoreRes.string.settings_web_display_name),
            value = uiState.displayName,
            onClose = { newValue ->
                openDisplayNameEditDialog = false
                newValue?.also {
                    model.reduce(AccountSettingsMviModel.Intent.ChangeDisplayName(it))
                }
            },
        )
    }

    if (openEmailEditDialog) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.post_action_edit),
            label = stringResource(CoreRes.string.settings_web_email),
            value = uiState.email,
            onClose = { newValue ->
                openEmailEditDialog = false
                newValue?.also {
                    model.reduce(AccountSettingsMviModel.Intent.ChangeEmail(it))
                }
            },
        )
    }

    if (openMatrixUserIdEditDialog) {
        EditTextualInfoDialog(
            title = stringResource(CoreRes.string.post_action_edit),
            label = stringResource(CoreRes.string.settings_web_matrix),
            value = uiState.matrixUserId,
            onClose = { newValue ->
                openMatrixUserIdEditDialog = false
                newValue?.also {
                    model.reduce(AccountSettingsMviModel.Intent.ChangeMatrixUserId(it))
                }
            },
        )
    }

    if (openBioEditDialog) {
        EditFormattedInfoDialog(
            title = stringResource(CoreRes.string.settings_web_bio),
            value = uiState.bio,
            onClose = { newValue ->
                openBioEditDialog = false
                newValue?.also {
                    model.reduce(AccountSettingsMviModel.Intent.ChangeBio(it))
                }
            },
        )
    }

    if (openAvatarPicker) {
        galleryHelper.getImageFromGallery { bytes ->
            openAvatarPicker = false
            if (bytes.isNotEmpty()) {
                model.reduce(AccountSettingsMviModel.Intent.AvatarSelected(bytes))
            }
        }
    }
    if (openBannerPicker) {
        galleryHelper.getImageFromGallery { bytes ->
            openBannerPicker = false
            if (bytes.isNotEmpty()) {
                model.reduce(AccountSettingsMviModel.Intent.BannerSelected(bytes))
            }
        }
    }

    if (confirmBackWithUnsavedChangesDialog) {
        AlertDialog(
            onDismissRequest = {
                confirmBackWithUnsavedChangesDialog = false
            },
            dismissButton = {
                Button(
                    onClick = {
                        confirmBackWithUnsavedChangesDialog = false
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_no_stay))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmBackWithUnsavedChangesDialog = false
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

    if (defaultListingTypeBottomSheetOpened) {
        val values =
            buildList {
                this += ListingType.Subscribed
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
                    model.reduce(AccountSettingsMviModel.Intent.ChangeFeedType(value = values[index]))
                }
            },
        )
    }

    if (sortBottomSheetOpened) {
        SortBottomSheet(
            values = uiState.availableSortTypes,
            expandTop = true,
            onSelect = { value ->
                sortBottomSheetOpened = false
                if (value != null) {
                    model.reduce(AccountSettingsMviModel.Intent.ChangeSortType(value = value))
                }
            },
        )
    }

    if (deleteAccountDialogOpen) {
        DeleteAccountDialog(
            validationError = deleteAccountValidationError,
            onDismiss = {
                deleteAccountDialogOpen = false
            },
            onConfirm = { text, deleteContent ->
                model.reduce(
                    AccountSettingsMviModel.Intent.DeleteAccount(
                        deleteContent = deleteContent,
                        password = text,
                    ),
                )
            },
        )
    }
}
