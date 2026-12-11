package com.livefast.eattrash.raccoonforlemmy.unit.configureswipeactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsHeader
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipeDirection
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.ActionOnSwipeTarget
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toModifier
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.article
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_reset
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment_action_delete
import com.livefast.eattrash.raccoonforlemmy.core.resources.configure_actions_side_end
import com.livefast.eattrash.raccoonforlemmy.core.resources.configure_actions_side_start
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.keyboard_arrow_left
import com.livefast.eattrash.raccoonforlemmy.core.resources.keyboard_arrow_right
import com.livefast.eattrash.raccoonforlemmy.core.resources.keyboard_double_arrow_left
import com.livefast.eattrash.raccoonforlemmy.core.resources.keyboard_double_arrow_right
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_inbox
import com.livefast.eattrash.raccoonforlemmy.core.resources.select_action_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_configure_swipe_actions
import com.livefast.eattrash.raccoonforlemmy.core.resources.swipe_action_end_one
import com.livefast.eattrash.raccoonforlemmy.core.resources.swipe_action_end_two
import com.livefast.eattrash.raccoonforlemmy.core.resources.swipe_action_start_one
import com.livefast.eattrash.raccoonforlemmy.core.resources.swipe_action_start_two
import com.livefast.eattrash.raccoonforlemmy.unit.configureswipeactions.ui.components.ConfigureActionItem
import com.livefast.eattrash.raccoonforlemmy.unit.configureswipeactions.ui.components.ConfigureAddAction
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private data class ActionConfig(val target: ActionOnSwipeTarget, val direction: ActionOnSwipeDirection)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigureSwipeActionsScreen(modifier: Modifier = Modifier) {
    val model: ConfigureSwipeActionsMviModel = getViewModel<ConfigureSwipeActionsViewModel>()
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    var selectActionBottomSheet by remember { mutableStateOf<ActionConfig?>(null) }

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
                        text = stringResource(CoreRes.string.settings_configure_swipe_actions),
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
    ) { padding ->
        Box(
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
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                // posts
                item {
                    SettingsHeader(
                        title = stringResource(CoreRes.string.explore_result_type_posts),
                        icon = vectorResource(CoreRes.drawable.article),
                        rightButton = @Composable {
                            TextButton(
                                contentPadding =
                                PaddingValues(
                                    horizontal = Spacing.xs,
                                    vertical = Spacing.xxs,
                                ),
                                onClick = {
                                    model.reduce(ConfigureSwipeActionsMviModel.Intent.ResetActionsPosts)
                                },
                            ) {
                                Text(
                                    text = stringResource(CoreRes.string.button_reset),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        },
                    )
                }
                item {
                    Row(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Spacing.xxs,
                                horizontal = Spacing.s,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.configure_actions_side_start),
                        )
                    }
                }
                itemsIndexed(uiState.actionsOnSwipeToStartPosts) { idx, action ->
                    ConfigureActionItem(
                        icon =
                        when (idx) {
                            1 -> vectorResource(CoreRes.drawable.keyboard_double_arrow_left)
                            else -> vectorResource(CoreRes.drawable.keyboard_arrow_left)
                        },
                        iconContentDescription =
                        when (idx) {
                            1 -> stringResource(CoreRes.string.swipe_action_start_two)
                            else -> stringResource(CoreRes.string.swipe_action_start_one)
                        },
                        action = action,
                        options =
                        buildList {
                            this +=
                                Option(
                                    OptionId.Remove,
                                    stringResource(CoreRes.string.comment_action_delete),
                                )
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Remove -> {
                                    model.reduce(
                                        ConfigureSwipeActionsMviModel.Intent.DeleteActionPosts(
                                            value = action,
                                            direction = ActionOnSwipeDirection.ToStart,
                                        ),
                                    )
                                }

                                else -> Unit
                            }
                        },
                    )
                }
                if (uiState.availableOptionsPosts.isNotEmpty() && uiState.actionsOnSwipeToStartPosts.size < 2) {
                    item {
                        ConfigureAddAction {
                            selectActionBottomSheet =
                                ActionConfig(
                                    direction = ActionOnSwipeDirection.ToStart,
                                    target = ActionOnSwipeTarget.Posts,
                                )
                        }
                    }
                }
                item {
                    Row(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Spacing.xxs,
                                horizontal = Spacing.s,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.configure_actions_side_end),
                        )
                    }
                }
                itemsIndexed(uiState.actionsOnSwipeToEndPosts) { idx, action ->
                    ConfigureActionItem(
                        icon =
                        when (idx) {
                            1 -> vectorResource(CoreRes.drawable.keyboard_double_arrow_right)
                            else -> vectorResource(CoreRes.drawable.keyboard_arrow_right)
                        },
                        iconContentDescription =
                        when (idx) {
                            1 -> stringResource(CoreRes.string.swipe_action_end_two)
                            else -> stringResource(CoreRes.string.swipe_action_end_one)
                        },
                        action = action,
                        options =
                        buildList {
                            this +=
                                Option(
                                    OptionId.Remove,
                                    stringResource(CoreRes.string.comment_action_delete),
                                )
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Remove -> {
                                    model.reduce(
                                        ConfigureSwipeActionsMviModel.Intent.DeleteActionPosts(
                                            value = action,
                                            direction = ActionOnSwipeDirection.ToEnd,
                                        ),
                                    )
                                }

                                else -> Unit
                            }
                        },
                    )
                }
                if (uiState.availableOptionsPosts.isNotEmpty() && uiState.actionsOnSwipeToEndPosts.size < 2) {
                    item {
                        ConfigureAddAction {
                            selectActionBottomSheet =
                                ActionConfig(
                                    direction = ActionOnSwipeDirection.ToEnd,
                                    target = ActionOnSwipeTarget.Posts,
                                )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(Spacing.interItem))
                }

                // comments
                item {
                    SettingsHeader(
                        title = stringResource(CoreRes.string.explore_result_type_comments),
                        icon = vectorResource(CoreRes.drawable.comment),
                        rightButton = @Composable {
                            TextButton(
                                contentPadding =
                                PaddingValues(
                                    horizontal = Spacing.xs,
                                    vertical = Spacing.xxs,
                                ),
                                onClick = {
                                    model.reduce(ConfigureSwipeActionsMviModel.Intent.ResetActionsComments)
                                },
                            ) {
                                Text(
                                    text = stringResource(CoreRes.string.button_reset),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        },
                    )
                }
                item {
                    Row(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Spacing.xxs,
                                horizontal = Spacing.s,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.configure_actions_side_start),
                        )
                    }
                }
                itemsIndexed(uiState.actionsOnSwipeToStartComments) { idx, action ->
                    ConfigureActionItem(
                        icon =
                        when (idx) {
                            1 -> vectorResource(CoreRes.drawable.keyboard_double_arrow_left)
                            else -> vectorResource(CoreRes.drawable.keyboard_arrow_left)
                        },
                        iconContentDescription =
                        when (idx) {
                            1 -> stringResource(CoreRes.string.swipe_action_start_two)
                            else -> stringResource(CoreRes.string.swipe_action_start_one)
                        },
                        action = action,
                        options =
                        buildList {
                            this +=
                                Option(
                                    OptionId.Remove,
                                    stringResource(CoreRes.string.comment_action_delete),
                                )
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Remove -> {
                                    model.reduce(
                                        ConfigureSwipeActionsMviModel.Intent.DeleteActionComments(
                                            value = action,
                                            direction = ActionOnSwipeDirection.ToStart,
                                        ),
                                    )
                                }

                                else -> Unit
                            }
                        },
                    )
                }
                if (uiState.availableOptionsComments.isNotEmpty() &&
                    uiState.actionsOnSwipeToStartComments.size < 2
                ) {
                    item {
                        ConfigureAddAction {
                            selectActionBottomSheet =
                                ActionConfig(
                                    direction = ActionOnSwipeDirection.ToStart,
                                    target = ActionOnSwipeTarget.Comments,
                                )
                        }
                    }
                }
                item {
                    Row(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Spacing.xxs,
                                horizontal = Spacing.s,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.configure_actions_side_end),
                        )
                    }
                }
                itemsIndexed(uiState.actionsOnSwipeToEndComments) { idx, action ->
                    ConfigureActionItem(
                        icon =
                        when (idx) {
                            1 -> vectorResource(CoreRes.drawable.keyboard_double_arrow_right)
                            else -> vectorResource(CoreRes.drawable.keyboard_arrow_right)
                        },
                        iconContentDescription =
                        when (idx) {
                            1 -> stringResource(CoreRes.string.swipe_action_end_two)
                            else -> stringResource(CoreRes.string.swipe_action_end_one)
                        },
                        action = action,
                        options =
                        buildList {
                            this +=
                                Option(
                                    OptionId.Remove,
                                    stringResource(CoreRes.string.comment_action_delete),
                                )
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Remove -> {
                                    model.reduce(
                                        ConfigureSwipeActionsMviModel.Intent.DeleteActionComments(
                                            value = action,
                                            direction = ActionOnSwipeDirection.ToEnd,
                                        ),
                                    )
                                }

                                else -> Unit
                            }
                        },
                    )
                }
                if (uiState.availableOptionsComments.isNotEmpty() && uiState.actionsOnSwipeToEndComments.size < 2) {
                    item {
                        ConfigureAddAction {
                            selectActionBottomSheet =
                                ActionConfig(
                                    direction = ActionOnSwipeDirection.ToEnd,
                                    target = ActionOnSwipeTarget.Comments,
                                )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(Spacing.interItem))
                }

                // inbox
                item {
                    SettingsHeader(
                        title = stringResource(CoreRes.string.navigation_inbox),
                        icon = vectorResource(CoreRes.drawable.inbox_fill),
                        rightButton = @Composable {
                            TextButton(
                                contentPadding =
                                PaddingValues(
                                    horizontal = Spacing.xs,
                                    vertical = Spacing.xxs,
                                ),
                                onClick = {
                                    model.reduce(ConfigureSwipeActionsMviModel.Intent.ResetActionsInbox)
                                },
                            ) {
                                Text(
                                    text = stringResource(CoreRes.string.button_reset),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        },
                    )
                }
                item {
                    Row(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Spacing.xxs,
                                horizontal = Spacing.s,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.configure_actions_side_start),
                        )
                    }
                }
                itemsIndexed(uiState.actionsOnSwipeToStartInbox) { idx, action ->
                    ConfigureActionItem(
                        icon =
                        when (idx) {
                            1 -> vectorResource(CoreRes.drawable.keyboard_double_arrow_left)
                            else -> vectorResource(CoreRes.drawable.keyboard_arrow_left)
                        },
                        iconContentDescription =
                        when (idx) {
                            1 -> stringResource(CoreRes.string.swipe_action_start_two)
                            else -> stringResource(CoreRes.string.swipe_action_start_one)
                        },
                        action = action,
                        options =
                        buildList {
                            this +=
                                Option(
                                    OptionId.Remove,
                                    stringResource(CoreRes.string.comment_action_delete),
                                )
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Remove -> {
                                    model.reduce(
                                        ConfigureSwipeActionsMviModel.Intent.DeleteActionInbox(
                                            value = action,
                                            direction = ActionOnSwipeDirection.ToStart,
                                        ),
                                    )
                                }

                                else -> Unit
                            }
                        },
                    )
                }
                if (uiState.availableOptionsInbox.isNotEmpty() && uiState.actionsOnSwipeToStartInbox.size < 2) {
                    item {
                        ConfigureAddAction {
                            selectActionBottomSheet =
                                ActionConfig(
                                    direction = ActionOnSwipeDirection.ToStart,
                                    target = ActionOnSwipeTarget.Inbox,
                                )
                        }
                    }
                }
                item {
                    Row(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Spacing.xxs,
                                horizontal = Spacing.s,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.configure_actions_side_end),
                        )
                    }
                }
                itemsIndexed(uiState.actionsOnSwipeToEndInbox) { idx, action ->
                    ConfigureActionItem(
                        icon =
                        when (idx) {
                            1 -> vectorResource(CoreRes.drawable.keyboard_double_arrow_right)
                            else -> vectorResource(CoreRes.drawable.keyboard_arrow_right)
                        },
                        iconContentDescription =
                        when (idx) {
                            1 -> stringResource(CoreRes.string.swipe_action_end_two)
                            else -> stringResource(CoreRes.string.swipe_action_end_one)
                        },
                        action = action,
                        options =
                        buildList {
                            this +=
                                Option(
                                    OptionId.Remove,
                                    stringResource(CoreRes.string.comment_action_delete),
                                )
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Remove -> {
                                    model.reduce(
                                        ConfigureSwipeActionsMviModel.Intent.DeleteActionInbox(
                                            value = action,
                                            direction = ActionOnSwipeDirection.ToEnd,
                                        ),
                                    )
                                }

                                else -> Unit
                            }
                        },
                    )
                }
                if (uiState.availableOptionsInbox.isNotEmpty() && uiState.actionsOnSwipeToEndInbox.size < 2) {
                    item {
                        ConfigureAddAction {
                            selectActionBottomSheet =
                                ActionConfig(
                                    direction = ActionOnSwipeDirection.ToEnd,
                                    target = ActionOnSwipeTarget.Inbox,
                                )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(Spacing.xxxl))
                }
            }
        }
    }

    selectActionBottomSheet?.also { config ->
        val values =
            when (config.target) {
                ActionOnSwipeTarget.Comments -> uiState.availableOptionsComments
                ActionOnSwipeTarget.Inbox -> uiState.availableOptionsInbox
                ActionOnSwipeTarget.Posts -> uiState.availableOptionsPosts
            }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.select_action_title),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(
                    label = value.toReadableName(),
                    trailingContent = {
                        val icon = value.toIcon()
                        if (icon != null) {
                            Icon(
                                modifier = Modifier.size(IconSize.m).then(value.toModifier()),
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    },
                )
            },
            onSelect = { index ->
                selectActionBottomSheet = null
                if (index != null) {
                    model.reduce(
                        ConfigureSwipeActionsMviModel.Intent.ActionSelected(
                            value = values[index],
                            direction = config.direction,
                            target = config.target,
                        ),
                    )
                }
            },
        )
    }
}
