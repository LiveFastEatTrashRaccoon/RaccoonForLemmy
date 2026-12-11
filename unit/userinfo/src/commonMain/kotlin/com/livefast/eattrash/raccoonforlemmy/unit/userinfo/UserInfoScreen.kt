package com.livefast.eattrash.raccoonforlemmy.unit.userinfo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ancillaryTextAlpha
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toTypography
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomizedContent
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.DetailInfoItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardBody
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_close_side_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.alternate_email
import com.livefast.eattrash.raccoonforlemmy.core.resources.article
import com.livefast.eattrash.raccoonforlemmy.core.resources.cake
import com.livefast.eattrash.raccoonforlemmy.core.resources.close
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_million_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_thousand_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_bio
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_web_matrix
import com.livefast.eattrash.raccoonforlemmy.core.resources.shield
import com.livefast.eattrash.raccoonforlemmy.core.resources.user_info_admin
import com.livefast.eattrash.raccoonforlemmy.core.resources.user_info_moderates
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.datetime.prettifyDate
import com.livefast.eattrash.raccoonforlemmy.core.utils.getPrettyNumber
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableName
import com.livefast.eattrash.raccoonforlemmy.unit.userinfo.components.ModeratedCommunityCell
import com.livefast.eattrash.raccoonforlemmy.unit.userinfo.di.UserInfoMMviModelParams
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserInfoScreen(userId: Long, username: String, otherInstance: String, modifier: Modifier = Modifier) {
    val model: UserInfoMviModel =
        getViewModel<UserInfoViewModel>(
            UserInfoMMviModelParams(
                userId = userId,
                username = username,
                otherInstance = otherInstance,
            ),
        )
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val scope = rememberCoroutineScope()
    val mainRouter = rememberMainRouter()
    val themeRepository = rememberThemeRepository()
    val family by themeRepository.contentFontFamily.collectAsState()
    val typography = family.toTypography()

    Scaffold(
        modifier = modifier,
        contentColor = MaterialTheme.colorScheme.onBackground,
        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
        topBar = {
            val title = uiState.user.readableName(uiState.preferNicknames)
            TopAppBar(
                colors =
                TopAppBarDefaults.topAppBarColors().copy(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                ),
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                },
                actions = {
                    Icon(
                        modifier =
                        Modifier.padding(end = Spacing.s).onClick(
                            onClick = {
                                navigationCoordinator.closeSideMenu()
                            },
                        ),
                        imageVector = vectorResource(CoreRes.drawable.close),
                        contentDescription = stringResource(CoreRes.string.action_close_side_menu),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier =
            Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    start = Spacing.m,
                    end = Spacing.m,
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    SelectionContainer {
                        DetailInfoItem(
                            modifier = Modifier.fillMaxWidth(),
                            icon = vectorResource(CoreRes.drawable.alternate_email),
                            title = uiState.user.readableHandle,
                        )
                    }
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.cake),
                        title = uiState.user.accountAge.prettifyDate(),
                    )
                    uiState.user.score?.also { score ->
                        DetailInfoItem(
                            modifier = Modifier.fillMaxWidth(),
                            icon = vectorResource(CoreRes.drawable.article),
                            title = stringResource(CoreRes.string.community_info_posts),
                            value =
                            score.postScore.getPrettyNumber(
                                thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                                millionLabel = stringResource(CoreRes.string.profile_million_short),
                            ),
                        )
                        DetailInfoItem(
                            modifier = Modifier.fillMaxWidth(),
                            icon = vectorResource(CoreRes.drawable.reply),
                            title = stringResource(CoreRes.string.community_info_comments),
                            value =
                            score.commentScore.getPrettyNumber(
                                thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                                millionLabel = stringResource(CoreRes.string.profile_million_short),
                            ),
                        )
                    }
                    if (uiState.isAdmin) {
                        DetailInfoItem(
                            modifier = Modifier.fillMaxWidth(),
                            icon = vectorResource(CoreRes.drawable.shield),
                            title = stringResource(CoreRes.string.user_info_admin),
                        )
                    }
                }
            }
            uiState.user.displayName.takeIf { it.isNotEmpty() }?.also { name ->
                item {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = name,
                        textAlign = TextAlign.Center,
                        style = typography.titleMedium,
                    )
                }
            }
            uiState.user.bio?.takeIf { it.isNotEmpty() }?.also { biography ->
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.settings_web_bio),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = ancillaryTextAlpha),
                        )
                        CustomizedContent(ContentFontClass.Body) {
                            PostCardBody(
                                modifier = Modifier.fillMaxWidth(),
                                text = biography,
                                onOpenImage = { url ->
                                    scope.launch {
                                        mainRouter.openImage(
                                            url = url,
                                            source = uiState.user.readableHandle,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            uiState.user.matrixUserId?.also { matrixUserId ->
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                    ) {
                        Text(
                            text = stringResource(CoreRes.string.settings_web_matrix),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = ancillaryTextAlpha),
                        )
                        CustomizedContent(ContentFontClass.AncillaryText) {
                            SelectionContainer {
                                Text(
                                    text = matrixUserId,
                                    style =
                                    MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.moderatedCommunities.isNotEmpty()) {
                item {
                    Text(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = Spacing.s,
                                bottom = Spacing.xs,
                            ),
                        text = stringResource(CoreRes.string.user_info_moderates),
                    )
                    LazyRow(
                        modifier = Modifier.padding(top = Spacing.xxs),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    ) {
                        items(
                            count = uiState.moderatedCommunities.size,
                        ) { idx ->
                            val community = uiState.moderatedCommunities[idx]
                            ModeratedCommunityCell(
                                autoLoadImages = uiState.autoLoadImages,
                                community = community,
                                onOpenCommunity = { _ ->
                                    mainRouter.openCommunityDetail(community)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
