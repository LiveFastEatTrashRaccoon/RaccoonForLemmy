package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.calendar_month_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_monthly_active_users
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_info_subscribers
import com.livefast.eattrash.raccoonforlemmy.core.resources.group
import com.livefast.eattrash.raccoonforlemmy.core.resources.info
import com.livefast.eattrash.raccoonforlemmy.core.resources.more_info
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_million_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_thousand_short
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.getPrettyNumber
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableName
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val ASPECT_RATIO = 3.5f

@Composable
fun CommunityHeader(
    community: CommunityModel,
    modifier: Modifier = Modifier,
    autoLoadImages: Boolean = true,
    preferNicknames: Boolean = true,
    onOpenImage: ((String) -> Unit)? = null,
    onInfo: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        // banner
        val banner = community.banner.orEmpty()
        if (banner.isNotEmpty() && autoLoadImages) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(ASPECT_RATIO),
            ) {
                CustomImage(
                    modifier = Modifier.fillMaxSize(),
                    url = banner,
                    autoload = autoLoadImages,
                    contentScale = ContentScale.Crop,
                    contentDescription = null,
                )
                Box(
                    modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            brush =
                            Brush.horizontalGradient(
                                colors =
                                listOf(
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.95f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                                ),
                            ),
                        ),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(Spacing.s).align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            val communityIcon = community.icon.orEmpty()

            // avatar
            if (communityIcon.isNotEmpty() && autoLoadImages) {
                CustomImage(
                    modifier =
                    Modifier
                        .padding(Spacing.xxxs)
                        .size(IconSize.xxl)
                        .clip(RoundedCornerShape(IconSize.xxl / 2))
                        .onClick(
                            onClick = {
                                onOpenImage?.invoke(communityIcon)
                            },
                        ),
                    url = communityIcon,
                    autoload = autoLoadImages,
                    quality = FilterQuality.Low,
                    contentScale = ContentScale.FillBounds,
                )
            } else {
                PlaceholderImage(
                    size = IconSize.xxl,
                    title = community.readableName(preferNicknames),
                )
            }

            // textual data
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                Text(
                    text = community.readableName(preferNicknames),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (community.readableHandle != community.readableName(preferNicknames)) {
                    Text(
                        text = community.readableHandle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                // stats and age
                val iconSize = 22.dp
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (community.subscribers >= 0) {
                        Icon(
                            modifier = Modifier.size(iconSize),
                            imageVector = vectorResource(CoreRes.drawable.group),
                            contentDescription = stringResource(CoreRes.string.community_info_subscribers),
                        )
                        Text(
                            text =
                            community.subscribers.getPrettyNumber(
                                thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                                millionLabel = stringResource(CoreRes.string.profile_million_short),
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    if (community.monthlyActiveUsers >= 0) {
                        Icon(
                            modifier = Modifier.size(iconSize),
                            imageVector = vectorResource(CoreRes.drawable.calendar_month_fill),
                            contentDescription = stringResource(CoreRes.string.community_info_monthly_active_users),
                        )
                        Text(
                            text =
                            community.monthlyActiveUsers.getPrettyNumber(
                                thousandLabel = stringResource(CoreRes.string.profile_thousand_short),
                                millionLabel = stringResource(CoreRes.string.profile_million_short),
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (onInfo != null) {
                        IconButton(
                            modifier = Modifier.padding(end = Spacing.s).size(iconSize),
                            onClick = {
                                onInfo.invoke()
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.info),
                                contentDescription = stringResource(CoreRes.string.more_info),
                            )
                        }
                    }
                }
            }
        }
    }
}
