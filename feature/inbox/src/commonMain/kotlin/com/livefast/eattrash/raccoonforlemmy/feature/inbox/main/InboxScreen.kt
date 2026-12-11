package com.livefast.eattrash.raccoonforlemmy.feature.inbox.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SectionSelector
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_mark_all_as_read
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_side_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.done_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_listing_type_unread
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_not_logged_message
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_section_mentions
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_section_messages
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_section_replies
import com.livefast.eattrash.raccoonforlemmy.core.resources.menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_read_all_inbox_success
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_inbox
import com.livefast.eattrash.raccoonforlemmy.unit.mentions.InboxMentionsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.messages.InboxMessagesScreen
import com.livefast.eattrash.raccoonforlemmy.unit.replies.InboxRepliesScreen
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(modifier: Modifier = Modifier, model: InboxMviModel = getViewModel<InboxViewModel>()) {
    val uiState by model.uiState.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val drawerCoordinator = rememberDrawerCoordinator()
    val navigationCoordinator = rememberNavigationCoordinator()
    val settingsRepository = rememberSettingsRepository()
    val settings by settingsRepository.currentSettings.collectAsState()
    val scope = rememberCoroutineScope()
    val connection = navigationCoordinator.getBottomBarScrollConnection()
    var inboxTypeBottomSheetOpened by remember { mutableStateOf(false) }
    val inboxReadAllSuccessMessage = stringResource(CoreRes.string.message_read_all_inbox_success)

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    InboxMviModel.Effect.ReadAllInboxSuccess -> {
                        navigationCoordinator.showGlobalMessage(inboxReadAllSuccessMessage)
                    }

                    else -> Unit
                }
            }.launchIn(this)
    }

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
                    Column(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CornerSize.xl))
                            .clickable {
                                inboxTypeBottomSheetOpened = true
                            }.padding(horizontal = Spacing.s),
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.navigation_inbox),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val text =
                            when (uiState.unreadOnly) {
                                true -> stringResource(CoreRes.string.inbox_listing_type_unread)
                                else -> stringResource(CoreRes.string.inbox_listing_type_all)
                            }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                },
                actions = {
                    if (uiState.isLogged == true) {
                        IconButton(
                            onClick = {
                                model.reduce(InboxMviModel.Intent.ReadAll)
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.done_all),
                                contentDescription = stringResource(CoreRes.string.action_mark_all_as_read),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        when (uiState.isLogged) {
            false -> {
                Column(
                    modifier =
                    Modifier
                        .padding(
                            top = padding.calculateTopPadding(),
                        ).padding(horizontal = Spacing.m),
                ) {
                    Text(
                        text = stringResource(CoreRes.string.inbox_not_logged_message),
                    )
                }
            }

            true -> {
                Column(
                    modifier =
                    Modifier
                        .padding(
                            top = padding.calculateTopPadding(),
                        ).then(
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
                    verticalArrangement = Arrangement.spacedBy(Spacing.s),
                ) {
                    SectionSelector(
                        modifier = Modifier.padding(vertical = Spacing.xs),
                        titles =
                        listOf(
                            buildString {
                                append(stringResource(CoreRes.string.inbox_section_replies))
                                if (uiState.unreadReplies > 0) {
                                    append(" (")
                                    append(uiState.unreadReplies)
                                    append(")")
                                }
                            },
                            buildString {
                                append(stringResource(CoreRes.string.inbox_section_mentions))
                                if (uiState.unreadMentions > 0) {
                                    append(" (")
                                    append(uiState.unreadMentions)
                                    append(")")
                                }
                            },
                            buildString {
                                append(stringResource(CoreRes.string.inbox_section_messages))
                                if (uiState.unreadMessages > 0) {
                                    append(" (")
                                    append(uiState.unreadMessages)
                                    append(")")
                                }
                            },
                        ),
                        currentSection =
                        when (uiState.section) {
                            InboxSection.Mentions -> 1
                            InboxSection.Messages -> 2
                            else -> 0
                        },
                        onSectionSelected = {
                            val section =
                                when (it) {
                                    1 -> InboxSection.Mentions
                                    2 -> InboxSection.Messages
                                    else -> InboxSection.Replies
                                }
                            model.reduce(InboxMviModel.Intent.ChangeSection(section))
                        },
                    )
                    when (uiState.section) {
                        InboxSection.Replies -> InboxRepliesScreen()
                        InboxSection.Mentions -> InboxMentionsScreen()
                        InboxSection.Messages -> InboxMessagesScreen()
                    }
                }
            }

            else -> Unit
        }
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
                    model.reduce(InboxMviModel.Intent.ChangeInboxType(unreadOnly = index == 0))
                }
            },
        )
    }
}
