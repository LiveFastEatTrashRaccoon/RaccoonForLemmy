package com.livefast.eattrash.raccoonforlemmy.unit.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_clear
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_toggle_visibility
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_confirm
import com.livefast.eattrash.raccoonforlemmy.core.resources.cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.login_field_instance_name
import com.livefast.eattrash.raccoonforlemmy.core.resources.login_field_label_optional
import com.livefast.eattrash.raccoonforlemmy.core.resources.login_field_password
import com.livefast.eattrash.raccoonforlemmy.core.resources.login_field_token
import com.livefast.eattrash.raccoonforlemmy.core.resources.login_field_user_name
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.more_info
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_button_login
import com.livefast.eattrash.raccoonforlemmy.core.resources.support
import com.livefast.eattrash.raccoonforlemmy.core.resources.visibility
import com.livefast.eattrash.raccoonforlemmy.core.resources.visibility_off
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.autofill
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeImePadding
import com.livefast.eattrash.raccoonforlemmy.core.utils.toReadableMessage
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun LoginScreen(modifier: Modifier = Modifier, model: LoginMviModel = metroViewModel<LoginViewModel>()) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator

    LaunchedEffect(model) {
        model.effects
            .onEach {
                when (it) {
                    is LoginMviModel.Effect.LoginError -> {
                        snackbarHostState.showSnackbar(
                            message = it.message ?: genericError,
                        )
                    }

                    LoginMviModel.Effect.LoginSuccess -> {
                        navigationCoordinator.pop()
                    }
                }
            }.launchIn(this)
    }

    LoginScreenContent(
        uiState = uiState,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
        onIntent = model::reduce,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoginScreenContent(
    uiState: LoginMviModel.UiState,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onIntent: (LoginMviModel.Intent) -> Unit = {},
) {
    val topAppBarState = rememberTopAppBarState()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val uriHandler = LocalUriHandler.current
    val instanceFocusRequester = remember { FocusRequester() }
    val usernameFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val tokenFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier.navigationBarsPadding(),
        topBar = {
            LoginTopBar(
                topAppBarState = topAppBarState,
                onBack = { navigationCoordinator.pop() },
                onHelp = { uriHandler.openUri(HELP_URL) },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
        content = { padding ->
            Column(
                modifier =
                Modifier
                    .padding(
                        top = padding.calculateTopPadding(),
                        start = Spacing.l,
                        end = Spacing.l,
                    ).consumeWindowInsets(padding)
                    .safeImePadding()
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(Spacing.m))

                LoginInstanceField(
                    value = uiState.instanceName,
                    error = uiState.instanceNameError,
                    focusRequester = instanceFocusRequester,
                    onNext = { usernameFocusRequester.requestFocus() },
                    onValueChange = { onIntent(LoginMviModel.Intent.SetInstanceName(it)) },
                )

                LoginUsernameField(
                    value = uiState.username,
                    error = uiState.usernameError,
                    focusRequester = usernameFocusRequester,
                    onNext = { passwordFocusRequester.requestFocus() },
                    onValueChange = { onIntent(LoginMviModel.Intent.SetUsername(it)) },
                )

                LoginPasswordField(
                    value = uiState.password,
                    error = uiState.passwordError,
                    focusRequester = passwordFocusRequester,
                    onNext = { tokenFocusRequester.requestFocus() },
                    onValueChange = { onIntent(LoginMviModel.Intent.SetPassword(it)) },
                )

                LoginTotpField(
                    value = uiState.totp2faToken,
                    focusRequester = tokenFocusRequester,
                    onValueChange = { onIntent(LoginMviModel.Intent.SetTotp2faToken(it)) },
                )

                Spacer(modifier = Modifier.height(Spacing.m))

                Button(
                    modifier = Modifier.padding(top = Spacing.l),
                    onClick = {
                        focusManager.clearFocus()
                        onIntent(LoginMviModel.Intent.Confirm)
                    },
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (uiState.loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(IconSize.s),
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Text(stringResource(CoreRes.string.button_confirm))
                    }
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginTopBar(topAppBarState: TopAppBarState, onBack: () -> Unit, onHelp: () -> Unit) {
    TopAppBar(
        windowInsets = topAppBarState.toWindowInsets(),
        title = {
            Text(
                text = stringResource(CoreRes.string.profile_button_login),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = vectorResource(CoreRes.drawable.arrow_back),
                    contentDescription = stringResource(CoreRes.string.action_go_back),
                )
            }
        },
        actions = {
            IconButton(onClick = onHelp) {
                Icon(
                    imageVector = vectorResource(CoreRes.drawable.support),
                    contentDescription = stringResource(CoreRes.string.more_info),
                )
            }
        },
    )
}

@Composable
private fun LoginInstanceField(
    value: String,
    error: ValidationError?,
    focusRequester: FocusRequester,
    onNext: () -> Unit,
    onValueChange: (String) -> Unit,
) {
    TextField(
        modifier =
        Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        label = { Text(text = stringResource(CoreRes.string.login_field_instance_name)) },
        singleLine = true,
        value = value,
        isError = error != null,
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        keyboardOptions =
        KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        ),
        onValueChange = onValueChange,
        supportingText = {
            if (error != null) {
                Text(
                    text = error.toReadableMessage(),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                Icon(
                    modifier = Modifier.onClick(onClick = { onValueChange("") }),
                    imageVector = vectorResource(CoreRes.drawable.cancel),
                    contentDescription = stringResource(CoreRes.string.action_clear),
                )
            }
        },
    )
}

@Composable
private fun LoginUsernameField(
    value: String,
    error: ValidationError?,
    focusRequester: FocusRequester,
    onNext: () -> Unit,
    onValueChange: (String) -> Unit,
) {
    TextField(
        modifier =
        Modifier
            .fillMaxWidth()
            .autofill(
                autofillTypes =
                listOf(
                    AutofillType.Username,
                    AutofillType.EmailAddress,
                ),
                onFill = onValueChange,
            ).focusRequester(focusRequester),
        label = { Text(text = stringResource(CoreRes.string.login_field_user_name)) },
        singleLine = true,
        value = value,
        isError = error != null,
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        keyboardOptions =
        KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        ),
        onValueChange = onValueChange,
        supportingText = {
            if (error != null) {
                Text(
                    text = error.toReadableMessage(),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
    )
}

@Composable
private fun LoginPasswordField(
    value: String,
    error: ValidationError?,
    focusRequester: FocusRequester,
    onNext: () -> Unit,
    onValueChange: (String) -> Unit,
) {
    var transformation: VisualTransformation by remember {
        mutableStateOf(PasswordVisualTransformation())
    }
    TextField(
        modifier =
        Modifier
            .fillMaxWidth()
            .autofill(
                autofillTypes = listOf(AutofillType.Password),
                onFill = onValueChange,
            ).focusRequester(focusRequester),
        label = { Text(text = stringResource(CoreRes.string.login_field_password)) },
        singleLine = true,
        value = value,
        isError = error != null,
        keyboardActions = KeyboardActions(onNext = { onNext() }),
        keyboardOptions =
        KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
        ),
        onValueChange = onValueChange,
        visualTransformation = transformation,
        trailingIcon = {
            IconButton(
                onClick = {
                    transformation =
                        if (transformation == VisualTransformation.None) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        }
                },
            ) {
                Icon(
                    imageVector =
                    if (transformation == VisualTransformation.None) {
                        vectorResource(CoreRes.drawable.visibility_off)
                    } else {
                        vectorResource(CoreRes.drawable.visibility)
                    },
                    contentDescription = stringResource(CoreRes.string.action_toggle_visibility),
                )
            }
        },
        supportingText = {
            if (error != null) {
                Text(
                    text = error.toReadableMessage(),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
    )
}

@Composable
private fun LoginTotpField(value: String, focusRequester: FocusRequester, onValueChange: (String) -> Unit) {
    TextField(
        modifier =
        Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        label = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(text = stringResource(CoreRes.string.login_field_token))
                Text(
                    text = stringResource(CoreRes.string.login_field_label_optional),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        },
        singleLine = true,
        value = value,
        keyboardOptions =
        KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        ),
        onValueChange = onValueChange,
        visualTransformation = PasswordVisualTransformation(),
    )
}

private const val HELP_URL = "https://join-lemmy.org/docs/users/01-getting-started.html"
