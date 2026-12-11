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
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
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
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.autofill
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeImePadding
import com.livefast.eattrash.raccoonforlemmy.core.utils.toReadableMessage
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    val model: LoginMviModel = getViewModel<LoginViewModel>()
    val uiState by model.uiState.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val snackbarHostState = remember { SnackbarHostState() }
    val genericError = stringResource(CoreRes.string.message_generic_error)
    val navigationCoordinator = rememberNavigationCoordinator()
    val uriHandler = LocalUriHandler.current
    val instanceFocusRequester = remember { FocusRequester() }
    val usernameFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val tokenFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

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

    Scaffold(
        modifier = modifier.navigationBarsPadding(),
        topBar = {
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
                },
                actions = {
                    IconButton(
                        onClick = {
                            uriHandler.openUri(HELP_URL)
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.support),
                            contentDescription = stringResource(CoreRes.string.more_info),
                        )
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
            ) { data ->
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

                // instance name
                TextField(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .focusRequester(instanceFocusRequester),
                    label = {
                        Text(text = stringResource(CoreRes.string.login_field_instance_name))
                    },
                    singleLine = true,
                    value = uiState.instanceName,
                    isError = uiState.instanceNameError != null,
                    keyboardActions =
                    KeyboardActions(
                        onNext = {
                            usernameFocusRequester.requestFocus()
                        },
                    ),
                    keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    onValueChange = { value ->
                        model.reduce(LoginMviModel.Intent.SetInstanceName(value))
                    },
                    supportingText = {
                        val error = uiState.instanceNameError
                        if (error != null) {
                            Text(
                                text = error.toReadableMessage(),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    },
                    trailingIcon = {
                        if (uiState.instanceName.isNotEmpty()) {
                            Icon(
                                modifier =
                                Modifier.onClick(
                                    onClick = {
                                        model.reduce(
                                            LoginMviModel.Intent.SetInstanceName(""),
                                        )
                                    },
                                ),
                                imageVector = vectorResource(CoreRes.drawable.cancel),
                                contentDescription = stringResource(CoreRes.string.action_clear),
                            )
                        }
                    },
                )

                // user name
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
                            onFill = { value ->
                                model.reduce(LoginMviModel.Intent.SetUsername(value))
                            },
                        ).focusRequester(usernameFocusRequester),
                    label = {
                        Text(text = stringResource(CoreRes.string.login_field_user_name))
                    },
                    singleLine = true,
                    value = uiState.username,
                    isError = uiState.usernameError != null,
                    keyboardActions =
                    KeyboardActions(
                        onNext = {
                            passwordFocusRequester.requestFocus()
                        },
                    ),
                    keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    onValueChange = { value ->
                        model.reduce(LoginMviModel.Intent.SetUsername(value))
                    },
                    supportingText = {
                        val error = uiState.usernameError
                        if (error != null) {
                            Text(
                                text = error.toReadableMessage(),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    },
                )

                // password
                var transformation: VisualTransformation by remember {
                    mutableStateOf(PasswordVisualTransformation())
                }
                TextField(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .autofill(
                            autofillTypes = listOf(AutofillType.Password),
                            onFill = { value ->
                                model.reduce(LoginMviModel.Intent.SetPassword(value))
                            },
                        ).focusRequester(passwordFocusRequester),
                    label = {
                        Text(text = stringResource(CoreRes.string.login_field_password))
                    },
                    singleLine = true,
                    value = uiState.password,
                    isError = uiState.passwordError != null,
                    keyboardActions =
                    KeyboardActions(
                        onNext = {
                            tokenFocusRequester.requestFocus()
                        },
                    ),
                    keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    onValueChange = { value ->
                        model.reduce(LoginMviModel.Intent.SetPassword(value))
                    },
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
                        val error = uiState.passwordError
                        if (error != null) {
                            Text(
                                text = error.toReadableMessage(),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    },
                )

                // TOTP 2FA token
                TextField(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .focusRequester(tokenFocusRequester),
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
                    value = uiState.totp2faToken,
                    keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    onValueChange = { value ->
                        model.reduce(LoginMviModel.Intent.SetTotp2faToken(value))
                    },
                    visualTransformation = PasswordVisualTransformation(),
                )

                Spacer(modifier = Modifier.height(Spacing.m))

                Button(
                    modifier = Modifier.padding(top = Spacing.l),
                    onClick = {
                        focusManager.clearFocus()
                        model.reduce(LoginMviModel.Intent.Confirm)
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

private const val HELP_URL = "https://join-lemmy.org/docs/users/01-getting-started.html"
