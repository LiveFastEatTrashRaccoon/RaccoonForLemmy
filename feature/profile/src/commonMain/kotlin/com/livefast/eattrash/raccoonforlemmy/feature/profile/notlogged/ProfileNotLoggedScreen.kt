package com.livefast.eattrash.raccoonforlemmy.feature.profile.notlogged

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_switch_account
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_retry
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_auth_issue
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_button_login
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_not_logged_message
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileNotLoggedScreen(
    onManageAccounts: () -> Unit,
    modifier: Modifier = Modifier,
    model: ProfileNotLoggedMviModel = metroViewModel<ProfileNotLoggedViewModel>(),
) {
    val mainRouter = LocalUiDeps.current.mainRouter
    val uiState by model.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        val message =
            if (uiState.authError) {
                stringResource(CoreRes.string.message_auth_issue)
            } else {
                stringResource(CoreRes.string.profile_not_logged_message)
            }
        Text(text = message)

        Spacer(modifier = Modifier.height(Spacing.l))

        if (uiState.authError) {
            Button(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                onClick = {
                    model.reduce(ProfileNotLoggedMviModel.Intent.Retry)
                },
            ) {
                Text(stringResource(CoreRes.string.button_retry))
            }

            Button(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                onClick = onManageAccounts,
            ) {
                Text(stringResource(CoreRes.string.action_switch_account))
            }
        } else {
            Button(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                onClick = {
                    mainRouter.openLogin()
                },
            ) {
                Text(stringResource(CoreRes.string.profile_button_login))
            }
        }
    }
}
