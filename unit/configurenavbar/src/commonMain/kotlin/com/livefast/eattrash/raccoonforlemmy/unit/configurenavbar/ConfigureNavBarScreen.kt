package com.livefast.eattrash.raccoonforlemmy.unit.configurenavbar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toInt
import com.livefast.eattrash.raccoonforlemmy.core.navigation.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_save
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_no_stay
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_reset
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_yes_quit
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_unsaved_changes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_item_configure_bottom_navigation_bar
import com.livefast.eattrash.raccoonforlemmy.unit.configurenavbar.composable.ConfigureAddAction
import com.livefast.eattrash.raccoonforlemmy.unit.configurenavbar.composable.ConfigureNavBarItem
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ConfigureNavBarScreen(modifier: Modifier = Modifier) {
    val model: ConfigureNavBarMviModel = getViewModel<ConfigureNavBarViewModel>()
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val lazyListState = rememberLazyListState()
    val reorderableLazyColumnState =
        rememberReorderableLazyListState(lazyListState) { from, to ->
            model.reduce(
                ConfigureNavBarMviModel.Intent.SwapItems(
                    from = from.index - 1,
                    to = to.index - 1,
                ),
            )
        }
    var confirmBackWithUnsavedChangesDialogOpened by remember { mutableStateOf(false) }
    var selectTabNavigationSectionBottomSheetOpened by remember { mutableStateOf(false) }
    val navState = rememberNavigationEventState(NavigationEventInfo.None)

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
                        text = stringResource(CoreRes.string.settings_item_configure_bottom_navigation_bar),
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
                    TextButton(
                        contentPadding =
                        PaddingValues(
                            horizontal = Spacing.xs,
                            vertical = Spacing.xxs,
                        ),
                        onClick = {
                            model.reduce(ConfigureNavBarMviModel.Intent.Reset)
                        },
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.button_reset),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                },
            )
        },
        bottomBar = {
            BottomAppBar {
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    enabled = uiState.hasUnsavedChanges,
                    onClick = {
                        model.reduce(ConfigureNavBarMviModel.Intent.Save)
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.action_save))
                }
                Spacer(modifier = Modifier.weight(1f))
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
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                state = lazyListState,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                if (uiState.sections.isEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                            textAlign = TextAlign.Center,
                            text = stringResource(CoreRes.string.message_empty_list),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                } else {
                    item {
                        // workaround for https://github.com/Calvin-LL/Reorderable/issues/4
                        ReorderableItem(
                            state = reorderableLazyColumnState,
                            key = "dummy",
                            enabled = false,
                            modifier = Modifier.fillMaxWidth().height(Dp.Hairline),
                        ) {}
                    }
                }
                items(
                    items = uiState.sections,
                    key = { it.toInt().toString() },
                ) { section ->
                    ReorderableItem(
                        state = reorderableLazyColumnState,
                        key = section.toInt().toString(),
                    ) { isDragging ->
                        val elevation by animateDpAsState(if (isDragging) 4.dp else 0.dp)
                        Surface(
                            shadowElevation = elevation,
                        ) {
                            ConfigureNavBarItem(
                                reorderableScope = this,
                                title = section.toReadableName(),
                                onStartDrag = {
                                    model.reduce(ConfigureNavBarMviModel.Intent.HapticFeedback)
                                },
                                onDelete = {
                                    model.reduce(ConfigureNavBarMviModel.Intent.Delete(section))
                                },
                            )
                        }
                    }
                }
                if (uiState.availableSections.isNotEmpty() && uiState.sections.size < 5) {
                    item {
                        ConfigureAddAction(
                            onAdd = {
                                selectTabNavigationSectionBottomSheetOpened = true
                            },
                        )
                    }
                }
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

    if (selectTabNavigationSectionBottomSheetOpened) {
        val values = model.uiState.value.availableSections
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.inbox_listing_type_title),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value.toReadableName())
            },
            onSelect = { index ->
                selectTabNavigationSectionBottomSheetOpened = false
                if (index != null) {
                    model.reduce(ConfigureNavBarMviModel.Intent.Add(value = values[index]))
                }
            },
        )
    }
}
