package com.livefast.eattrash.raccoonforlemmy.unit.ban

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsIntValueRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsSwitchRow
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_send
import com.livefast.eattrash.raccoonforlemmy.core.resources.ban_item_duration_days
import com.livefast.eattrash.raccoonforlemmy.core.resources.ban_item_permanent
import com.livefast.eattrash.raccoonforlemmy.core.resources.ban_item_remove_data
import com.livefast.eattrash.raccoonforlemmy.core.resources.ban_reason_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_close
import com.livefast.eattrash.raccoonforlemmy.core.resources.close
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_allow
import com.livefast.eattrash.raccoonforlemmy.core.resources.mod_action_ban
import com.livefast.eattrash.raccoonforlemmy.core.resources.send
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeImePadding
import com.livefast.eattrash.raccoonforlemmy.core.utils.toReadableMessage
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanUserScreen(
    userId: Long,
    communityId: Long,
    newValue: Boolean,
    modifier: Modifier = Modifier,
    postId: Long? = null,
    commentId: Long? = null,
) {
    val model: BanUserMviModel =
        assistedMetroViewModel<BanUserViewModel>(
            key = "ban_${userId}_${communityId}_${newValue}_${postId}_$commentId",
            extras =
            BanUserViewModel.getExtras(
                userId = userId,
                communityId = communityId,
                newValue = newValue,
                postId = postId ?: 0L,
                commentId = commentId ?: 0L,
            ),
        )
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topAppBarState)
    val focusManager = LocalFocusManager.current

    LaunchedEffect(model) {
        model.effects
            .onEach {
                when (it) {
                    is BanUserMviModel.Effect.Failure -> {
                        snackbarHostState.showSnackbar(it.message ?: genericError)
                    }

                    BanUserMviModel.Effect.Success -> {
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
                        if (newValue) {
                            stringResource(CoreRes.string.mod_action_ban)
                        } else {
                            stringResource(CoreRes.string.mod_action_allow)
                        }
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            focusManager.clearFocus()
                            model.reduce(BanUserMviModel.Intent.Submit)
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
                .padding(padding)
                .consumeWindowInsets(padding)
                .safeImePadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val focusRequester = remember { FocusRequester() }
            TextField(
                modifier =
                Modifier
                    .focusRequester(focusRequester)
                    .heightIn(min = 300.dp, max = 500.dp)
                    .fillMaxWidth(),
                colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                ),
                label = {
                    Text(text = stringResource(CoreRes.string.ban_reason_placeholder))
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                value = uiState.text,
                keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    autoCorrectEnabled = true,
                ),
                onValueChange = { value ->
                    model.reduce(BanUserMviModel.Intent.SetText(value))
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

            if (uiState.targetBanValue) {
                // it is a ban (as opposed to unban)
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.ban_item_permanent),
                    value = uiState.permanent,
                    onChangeValue = { value ->
                        model.reduce(BanUserMviModel.Intent.ChangePermanent(value))
                    },
                )

                if (!uiState.permanent) {
                    SettingsIntValueRow(
                        title = stringResource(CoreRes.string.ban_item_duration_days),
                        value = uiState.days,
                        onIncrement = {
                            model.reduce(BanUserMviModel.Intent.IncrementDays)
                        },
                        onDecrement = {
                            model.reduce(BanUserMviModel.Intent.DecrementDays)
                        },
                    )
                }

                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.ban_item_remove_data),
                    value = uiState.removeData,
                    onChangeValue = { value ->
                        model.reduce(BanUserMviModel.Intent.ChangeRemoveData(value))
                    },
                )
            }

            Spacer(Modifier.height(Spacing.xxl))
        }

        if (uiState.loading) {
            ProgressHud()
        }

        SnackbarHost(
            modifier = Modifier.padding(bottom = Spacing.xxxl),
            hostState = snackbarHostState,
        ) { data ->
            Snackbar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                snackbarData = data,
            )
        }
    }
}
