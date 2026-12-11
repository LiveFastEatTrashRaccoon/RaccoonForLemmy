package com.livefast.eattrash.raccoonforlemmy.unit.communityinfo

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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomizedContent
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.DetailInfoItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardBody
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.alternate_email
import com.livefast.eattrash.raccoonforlemmy.core.resources.article
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_close
import com.livefast.eattrash.raccoonforlemmy.core.resources.cake
import com.livefast.eattrash.raccoonforlemmy.core.resources.calendar_month_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.calendar_view_day_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.close
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_daily_active_users
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_moderators
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_monthly_active_users
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_subscribers
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_weekly_active_users
import com.livefast.eattrash.raccoonforlemmy.core.resources.group
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_million_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_thousand_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.view_week_fill
import com.livefast.eattrash.raccoonforlemmy.core.utils.datetime.prettifyDate
import com.livefast.eattrash.raccoonforlemmy.core.utils.getPrettyNumber
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableName
import com.livefast.eattrash.raccoonforlemmy.unit.communityinfo.components.ModeratorCell
import com.livefast.eattrash.raccoonforlemmy.unit.communityinfo.di.CommunityInfoMviModelParams
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityInfoScreen(
    communityId: Long,
    modifier: Modifier = Modifier,
    communityName: String = "",
    otherInstance: String = "",
) {
    val model: CommunityInfoMviModel =
        getViewModel<CommunityInfoViewModel>(
            CommunityInfoMviModelParams(
                communityId = communityId,
                communityName = communityName,
                otherInstance = otherInstance,
            ),
        )
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val mainRouter = rememberMainRouter()

    Scaffold(
        modifier = modifier,
        contentColor = MaterialTheme.colorScheme.onBackground,
        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
        topBar = {
            val title = uiState.community.readableName(uiState.preferNicknames)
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
                    IconButton(
                        onClick = {
                            navigationCoordinator.closeSideMenu()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.close),
                            contentDescription = stringResource(CoreRes.string.button_close),
                        )
                    }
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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    SelectionContainer {
                        DetailInfoItem(
                            modifier = Modifier.fillMaxWidth(),
                            icon = vectorResource(CoreRes.drawable.alternate_email),
                            title = uiState.community.readableHandle,
                        )
                    }
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.cake),
                        title =
                        uiState.community.creationDate
                            ?.prettifyDate()
                            .orEmpty(),
                    )
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.article),
                        title = stringResource(CoreRes.string.community_info_posts),
                        value =
                        uiState.community.posts.getPrettyNumber(
                            thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                            millionLabel = stringResource(CoreRes.string.profile_million_short),
                        ),
                    )
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.reply),
                        title = stringResource(CoreRes.string.community_info_comments),
                        value =
                        uiState.community.comments.getPrettyNumber(
                            thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                            millionLabel = stringResource(CoreRes.string.profile_million_short),
                        ),
                    )
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.group),
                        title = stringResource(CoreRes.string.community_info_subscribers),
                        value =
                        uiState.community.subscribers.getPrettyNumber(
                            thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                            millionLabel = stringResource(CoreRes.string.profile_million_short),
                        ),
                    )
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.calendar_month_fill),
                        title = stringResource(CoreRes.string.community_info_monthly_active_users),
                        value =
                        uiState.community.monthlyActiveUsers.getPrettyNumber(
                            thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                            millionLabel = stringResource(CoreRes.string.profile_million_short),
                        ),
                    )
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.view_week_fill),
                        title = stringResource(CoreRes.string.community_info_weekly_active_users),
                        value =
                        uiState.community.weeklyActiveUsers.getPrettyNumber(
                            thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                            millionLabel = stringResource(CoreRes.string.profile_million_short),
                        ),
                    )
                    DetailInfoItem(
                        modifier = Modifier.fillMaxWidth(),
                        icon = vectorResource(CoreRes.drawable.calendar_view_day_fill),
                        title = stringResource(CoreRes.string.community_info_daily_active_users),
                        value =
                        uiState.community.dailyActiveUsers.getPrettyNumber(
                            thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                            millionLabel = stringResource(CoreRes.string.profile_million_short),
                        ),
                    )
                }
            }
            if (uiState.moderators.isNotEmpty()) {
                item {
                    Text(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = Spacing.s,
                                bottom = Spacing.xs,
                            ),
                        text = stringResource(CoreRes.string.community_info_moderators),
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    ) {
                        items(
                            count = uiState.moderators.size,
                        ) { idx ->
                            val user = uiState.moderators[idx]
                            ModeratorCell(
                                autoLoadImages = uiState.autoLoadImages,
                                user = user,
                                onOpenUser = { _ ->
                                    mainRouter.openUserDetail(user, "")
                                },
                            )
                        }
                    }
                }
            }
            item {
                CustomizedContent(ContentFontClass.Body) {
                    PostCardBody(
                        modifier = Modifier.fillMaxWidth().padding(top = Spacing.m),
                        text = uiState.community.description,
                        onOpenImage = { url ->
                            mainRouter.openImage(
                                url = url,
                                source = uiState.community.readableHandle,
                            )
                        },
                    )
                }
            }
        }
    }
}
