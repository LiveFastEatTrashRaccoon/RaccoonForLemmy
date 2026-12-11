package com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_send
import com.livefast.eattrash.raccoonforlemmy.core.resources.admin_action_purge
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_close
import com.livefast.eattrash.raccoonforlemmy.core.resources.close
import com.livefast.eattrash.raccoonforlemmy.core.resources.create_report_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.create_report_title_comment
import com.livefast.eattrash.raccoonforlemmy.core.resources.create_report_title_post
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_remove
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_hide
import com.livefast.eattrash.raccoonforlemmy.core.resources.send
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeImePadding
import com.livefast.eattrash.raccoonforlemmy.core.utils.toReadableMessage
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.di.ModerateWithReasonMviModelParams
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModerateWithReasonScreen(actionId: Int, contentId: Long, modifier: Modifier = Modifier) {
    val model: ModerateWithReasonMviModel =
        getViewModel<ModerateWithReasonViewModel>(
            ModerateWithReasonMviModelParams(
                actionId = actionId,
                contentId = contentId,
            ),
        )
    val uiState by model.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val navigationCoordinator = rememberNavigationCoordinator()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topAppBarState)
    val focusManager = LocalFocusManager.current

    LaunchedEffect(model) {
        model.effects
            .onEach {
                when (it) {
                    is ModerateWithReasonMviModel.Effect.Failure -> {
                        snackbarHostState.showSnackbar(it.message ?: genericError)
                    }

                    ModerateWithReasonMviModel.Effect.Success -> {
                        navigationCoordinator.showGlobalMessage(message = successMessage, delay = 1.seconds)
                        navigationCoordinator.pop()
                    }
                }
            }.launchIn(this)
    }

    Scaffold(
        modifier = modifier.navigationBarsPadding().safeImePadding(),
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navigationCoordinator.pop()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.close),
                            contentDescription = stringResource(CoreRes.string.button_close),
                        )
                    }
                },
                title = {
                    val title =
                        when (uiState.action) {
                            is ModerateWithReasonAction.HideCommunity -> stringResource(CoreRes.string.post_action_hide)

                            is ModerateWithReasonAction.PurgeComment -> stringResource(
                                CoreRes.string.admin_action_purge,
                            )

                            is ModerateWithReasonAction.PurgeCommunity -> stringResource(
                                CoreRes.string.admin_action_purge,
                            )

                            is ModerateWithReasonAction.PurgePost -> stringResource(CoreRes.string.admin_action_purge)

                            is ModerateWithReasonAction.PurgeUser -> stringResource(CoreRes.string.admin_action_purge)

                            is ModerateWithReasonAction.RemoveComment -> stringResource(
                                CoreRes.string.mod_action_remove,
                            )

                            is ModerateWithReasonAction.RemovePost -> stringResource(CoreRes.string.mod_action_remove)

                            is ModerateWithReasonAction.ReportComment ->
                                stringResource(CoreRes.string.create_report_title_comment)

                            is ModerateWithReasonAction.ReportPost -> stringResource(
                                CoreRes.string.create_report_title_post,
                            )
                        }
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    IconButton(
                        modifier = Modifier.padding(horizontal = Spacing.xs),
                        onClick = {
                            focusManager.clearFocus()
                            model.reduce(ModerateWithReasonMviModel.Intent.Submit)
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.send),
                            contentDescription = stringResource(CoreRes.string.action_send),
                        )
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
        Column(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                ).consumeWindowInsets(padding)
                .safeImePadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val commentFocusRequester = remember { FocusRequester() }
            TextField(
                modifier =
                Modifier
                    .focusRequester(commentFocusRequester)
                    .heightIn(min = 300.dp, max = 500.dp)
                    .fillMaxWidth(),
                colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                ),
                label = {
                    Text(text = stringResource(CoreRes.string.create_report_placeholder))
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                value = uiState.text,
                keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    autoCorrectEnabled = true,
                ),
                onValueChange = { value ->
                    model.reduce(ModerateWithReasonMviModel.Intent.SetText(value))
                },
                isError = uiState.textError != null,
                supportingText = {
                    val error = uiState.textError
                    if (error != null) {
                        Text(
                            text = error.toReadableMessage(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )
            Spacer(Modifier.height(Spacing.xxl))
        }

        if (uiState.loading) {
            ProgressHud()
        }
    }
}
