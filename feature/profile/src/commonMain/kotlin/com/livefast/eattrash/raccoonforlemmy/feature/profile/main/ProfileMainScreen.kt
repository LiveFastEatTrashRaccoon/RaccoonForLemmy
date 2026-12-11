package com.livefast.eattrash.raccoonforlemmy.feature.profile.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.ModeratorZoneAction
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.di.rememberFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_logout
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_side_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_confirm
import com.livefast.eattrash.raccoonforlemmy.core.resources.chevron_forward
import com.livefast.eattrash.raccoonforlemmy.core.resources.menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.menu_open
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_are_you_sure
import com.livefast.eattrash.raccoonforlemmy.core.resources.moderator_zone_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_profile
import com.livefast.eattrash.raccoonforlemmy.feature.profile.menu.ProfileSideMenu
import com.livefast.eattrash.raccoonforlemmy.feature.profile.notlogged.ProfileNotLoggedScreen
import com.livefast.eattrash.raccoonforlemmy.unit.manageaccounts.ManageAccountsBottomSheet
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedMviModel
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedScreen
import com.livefast.eattrash.raccoonforlemmy.unit.myaccount.ProfileLoggedViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileMainScreen(
    modifier: Modifier = Modifier,
    model: ProfileMainMviModel = getViewModel<ProfileMainViewModel>(),
    loggedModel: ProfileLoggedMviModel = getViewModel<ProfileLoggedViewModel>(),
    loggedLazyListState: LazyListState = rememberLazyListState(),
) {
    val uiState by model.uiState.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val drawerCoordinator = rememberDrawerCoordinator()
    val navigationCoordinator = rememberNavigationCoordinator()
    val mainRouter = rememberMainRouter()
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val connection = navigationCoordinator.getBottomBarScrollConnection()
    val scope = rememberCoroutineScope()
    val fabNestedScrollConnection = rememberFabNestedScrollConnection()
    var logoutConfirmDialogOpened by remember { mutableStateOf(false) }
    var moderatorZoneBottomSheetOpened by remember { mutableStateOf(false) }
    var manageAccountsBottomSheetOpened by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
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
                },
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.navigation_profile),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    if (uiState.logged == true) {
                        IconButton(
                            onClick = {
                                navigationCoordinator.openSideMenu {
                                    ProfileSideMenu(
                                        onManageAccounts = {
                                            manageAccountsBottomSheetOpened = true
                                        },
                                        onManageSubscriptions = {
                                            mainRouter.openManageSubscriptions()
                                        },
                                        onOpenBookmarks = {
                                            mainRouter.openBookmarks()
                                        },
                                        onOpenDrafts = {
                                            mainRouter.openDrafts()
                                        },
                                        onOpenVotes = {
                                            mainRouter.openVotes()
                                        },
                                        onModeratorZone = {
                                            moderatorZoneBottomSheetOpened = true
                                        },
                                        onCreateCommunity = {
                                            mainRouter.openEditCommunity()
                                        },
                                        onLogout = {
                                            logoutConfirmDialogOpened = true
                                        },
                                    )
                                }
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.menu_open),
                                contentDescription = stringResource(CoreRes.string.action_open_side_menu),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                ).nestedScroll(fabNestedScrollConnection)
                .then(
                    if (connection != null && settings.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(connection)
                    } else {
                        Modifier
                    },
                ).then(
                    if (settings.hideNavigationBarWhileScrolling) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            // wait until logging status is determined
            val logged = uiState.logged
            when (logged) {
                true -> ProfileLoggedScreen(
                    model = loggedModel,
                    lazyListState = loggedLazyListState,
                    onLogout = {
                        logoutConfirmDialogOpened = true
                    },
                )

                false -> ProfileNotLoggedScreen(
                    onManageAccounts = {
                        manageAccountsBottomSheetOpened = true
                    },
                )

                else -> Unit
            }
        }
    }

    if (logoutConfirmDialogOpened) {
        AlertDialog(
            onDismissRequest = {
                logoutConfirmDialogOpened = false
            },
            title = {
                Text(
                    text = stringResource(CoreRes.string.action_logout),
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                Text(text = stringResource(CoreRes.string.message_are_you_sure))
            },
            dismissButton = {
                Button(
                    onClick = {
                        logoutConfirmDialogOpened = false
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        logoutConfirmDialogOpened = false
                        navigationCoordinator.closeSideMenu()
                        model.reduce(ProfileMainMviModel.Intent.Logout)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            },
        )
    }

    if (moderatorZoneBottomSheetOpened) {
        val values =
            listOf(
                ModeratorZoneAction.GlobalReports,
                ModeratorZoneAction.GlobalModLog,
                ModeratorZoneAction.ModeratedContents,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.moderator_zone_title),
            items =
            values.map {
                CustomModalBottomSheetItem(
                    label = it.toReadableName(),
                    trailingContent = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                        ) {
                            Icon(
                                modifier = Modifier.size(IconSize.m),
                                imageVector = it.toIcon(),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.chevron_forward),
                                tint = MaterialTheme.colorScheme.onBackground,
                                contentDescription = null,
                            )
                        }
                    },
                )
            },
            onSelect = { index ->
                moderatorZoneBottomSheetOpened = false
                if (index != null) {
                    when (values[index]) {
                        ModeratorZoneAction.GlobalModLog -> {
                            mainRouter.openModlog()
                        }

                        ModeratorZoneAction.GlobalReports -> {
                            mainRouter.openReports()
                        }

                        ModeratorZoneAction.ModeratedContents -> {
                            mainRouter.openModeratedContents()
                        }
                    }
                }
            },
        )
    }

    if (manageAccountsBottomSheetOpened) {
        ManageAccountsBottomSheet(
            onDismiss = { openLogin ->
                manageAccountsBottomSheetOpened = false
                if (openLogin) {
                    mainRouter.openLogin()
                }
            },
        )
    }
}
