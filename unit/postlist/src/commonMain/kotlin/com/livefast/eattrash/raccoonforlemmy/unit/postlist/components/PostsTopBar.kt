package com.livefast.eattrash.raccoonforlemmy.unit.postlist.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_side_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_instance_via
import com.livefast.eattrash.raccoonforlemmy.core.resources.menu
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.getAdditionalLabel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.toReadableName
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PostsTopBar(
    topAppBarState: TopAppBarState,
    currentInstance: String,
    listingType: ListingType?,
    sortType: SortType?,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    onSelectListingType: (() -> Unit)? = null,
    onSelectInstance: (() -> Unit)? = null,
    onSelectSortType: (() -> Unit)? = null,
    onTapHamburger: (() -> Unit)? = null,
) {
    TopAppBar(
        modifier = modifier,
        windowInsets = topAppBarState.toWindowInsets(),
        scrollBehavior = scrollBehavior,
        navigationIcon = {
            when {
                onTapHamburger != null -> {
                    IconButton(
                        onClick = {
                            onTapHamburger()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.menu),
                            contentDescription = stringResource(CoreRes.string.action_open_side_menu),
                        )
                    }
                }

                listingType != null -> {
                    IconButton(
                        onClick = {
                            onSelectListingType?.invoke()
                        },
                    ) {
                        Icon(
                            imageVector = listingType.toIcon(),
                            contentDescription = null,
                        )
                    }
                }

                else -> {
                    Box(modifier = Modifier.size(IconSize.m))
                }
            }
        },
        title = {
            Column {
                Text(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(CornerSize.xl))
                        .clickable {
                            onSelectListingType?.invoke()
                        }.padding(horizontal = Spacing.s),
                    text = listingType?.toReadableName().orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(CornerSize.xl))
                        .clickable {
                            if (onSelectInstance != null) {
                                onSelectInstance.invoke()
                            } else {
                                onSelectListingType?.invoke()
                            }
                        }.padding(horizontal = Spacing.s),
                    text =
                    buildString {
                        append(stringResource(CoreRes.string.home_instance_via))
                        append(" ")
                        append(currentInstance)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        },
        actions = {
            val additionalLabel = sortType.getAdditionalLabel()
            if (additionalLabel.isNotEmpty()) {
                Text(
                    text =
                    buildString {
                        append("(")
                        append(additionalLabel)
                        append(")")
                    },
                )
                Spacer(modifier = Modifier.width(Spacing.xs))
            }
            if (sortType != null) {
                IconButton(
                    onClick = {
                        onSelectSortType?.invoke()
                    },
                ) {
                    Icon(
                        imageVector = sortType.toIcon(),
                        contentDescription = sortType.toReadableName(),
                    )
                }
            }
        },
    )
}
