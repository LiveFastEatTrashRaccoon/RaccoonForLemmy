package com.livefast.eattrash.raccoonforlemmy.unit.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_close
import com.livefast.eattrash.raccoonforlemmy.core.resources.chatFill
import com.livefast.eattrash.raccoonforlemmy.core.resources.gavel
import com.livefast.eattrash.raccoonforlemmy.core.resources.ic_github
import com.livefast.eattrash.raccoonforlemmy.core.resources.ic_lemmy
import com.livefast.eattrash.raccoonforlemmy.core.resources.open_in_browser
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_acknowledgements
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_app_version
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_changelog
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_licences
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_matrix
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_report_email
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_report_github
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_view_github
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_about_view_lemmy
import com.livefast.eattrash.raccoonforlemmy.core.resources.volunteer_activism
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCall
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.unit.about.components.AboutItem
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AboutDialogMviModel = metroViewModel<AboutDialogViewModel>(),
) {
    val uriHandler = LocalUriHandler.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val mainRouter = LocalUiDeps.current.mainRouter

    BasicAlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
    ) {
        Surface {
            Column(
                modifier =
                Modifier
                    .background(color = MaterialTheme.colorScheme.surface)
                    .padding(vertical = Spacing.s),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(CoreRes.string.settings_about),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(Spacing.s))
                LazyColumn(
                    modifier =
                    Modifier
                        .padding(vertical = Spacing.s, horizontal = Spacing.m)
                        .heightIn(max = 500.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    item {
                        AboutItem(
                            text = stringResource(CoreRes.string.settings_about_app_version),
                            value = uiState.version,
                        )
                    }
                    item {
                        AboutItem(
                            text = stringResource(CoreRes.string.settings_about_changelog),
                            vector = vectorResource(CoreRes.drawable.open_in_browser),
                            textDecoration = TextDecoration.Underline,
                            onClick = {
                                uriHandler.openUri(AboutConstants.CHANGELOG_URL)
                            },
                        )
                    }
                    item {
                        Button(
                            onClick = {
                                uriHandler.openUri(AboutConstants.REPORT_URL)
                            },
                        ) {
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = stringResource(CoreRes.string.settings_about_report_github),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        Button(
                            onClick = {
                                safeCall {
                                    uriHandler.openUri(AboutConstants.REPORT_EMAIL_ADDRESS)
                                }
                            },
                        ) {
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = stringResource(CoreRes.string.settings_about_report_email),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                    item {
                        AboutItem(
                            painter = painterResource(CoreRes.drawable.ic_github),
                            text = stringResource(CoreRes.string.settings_about_view_github),
                            textDecoration = TextDecoration.Underline,
                            onClick = {
                                uriHandler.openUri(AboutConstants.WEBSITE_URL)
                            },
                        )
                    }
                    item {
                        AboutItem(
                            painter = painterResource(CoreRes.drawable.ic_lemmy),
                            text = stringResource(CoreRes.string.settings_about_view_lemmy),
                            textDecoration = TextDecoration.Underline,
                            onClick = {
                                mainRouter.openCommunityDetail(
                                    community = CommunityModel(name = AboutConstants.LEMMY_COMMUNITY_NAME),
                                    otherInstance = AboutConstants.LEMMY_COMMUNITY_INSTANCE,
                                )
                            },
                        )
                    }
                    item {
                        AboutItem(
                            vector = vectorResource(CoreRes.drawable.chatFill),
                            text = stringResource(CoreRes.string.settings_about_matrix),
                            textDecoration = TextDecoration.Underline,
                            onClick = {
                                uriHandler.openUri(AboutConstants.MATRIX_URL)
                            },
                        )
                    }
                    item {
                        AboutItem(
                            text = stringResource(CoreRes.string.settings_about_licences),
                            vector = vectorResource(CoreRes.drawable.gavel),
                            textDecoration = TextDecoration.Underline,
                            onClick = {
                                mainRouter.openLicences()
                            },
                        )
                    }
                    item {
                        AboutItem(
                            text = stringResource(CoreRes.string.settings_about_acknowledgements),
                            vector = vectorResource(CoreRes.drawable.volunteer_activism),
                            textDecoration = TextDecoration.Underline,
                            onClick = {
                                mainRouter.openAcknowledgements()
                            },
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                ) {
                    Text(text = stringResource(CoreRes.string.button_close))
                }
            }
        }
    }
}
