package com.livefast.eattrash.raccoonforlemmy.unit.modlog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomizedContent
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.PostCardBody
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_option_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.creation_date
import com.livefast.eattrash.raccoonforlemmy.core.resources.more_horiz
import com.livefast.eattrash.raccoonforlemmy.core.resources.open_in_browser
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_reply_source_account
import com.livefast.eattrash.raccoonforlemmy.core.resources.schedule
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.datetime.prettifyDate
import com.livefast.eattrash.raccoonforlemmy.core.utils.toLocalDp
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableName
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun InnerModlogItem(
    modifier: Modifier = Modifier,
    reason: String? = null,
    autoLoadImages: Boolean = true,
    preferNicknames: Boolean = true,
    date: String? = null,
    creator: UserModel? = null,
    postLayout: PostLayout = PostLayout.Card,
    options: List<Option> = emptyList(),
    onOpenUser: ((UserModel) -> Unit)? = null,
    onOpen: (() -> Unit)? = null,
    innerContent: (@Composable () -> Unit)? = null,
    onSelectOption: ((OptionId) -> Unit)? = null,
) {
    var optionsMenuOpen by remember { mutableStateOf(false) }
    val optionsActionLabel = stringResource(CoreRes.string.action_open_option_menu)
    val openUserActionLabel =
        buildString {
            append(stringResource(CoreRes.string.post_reply_source_account))
            append(" ")
            append(creator?.name.orEmpty())
        }
    val openActionLabel =
        buildString {
            append(stringResource(CoreRes.string.action_open))
        }

    Box(
        modifier =
        modifier
            .then(
                if (postLayout == PostLayout.Card) {
                    Modifier
                        .padding(horizontal = Spacing.xs)
                        .shadow(
                            elevation = 5.dp,
                            shape = RoundedCornerShape(CornerSize.l),
                        ).clip(RoundedCornerShape(CornerSize.l))
                        .padding(horizontal = Spacing.xs)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp),
                            shape = RoundedCornerShape(CornerSize.l),
                        ).padding(vertical = Spacing.xs)
                } else {
                    Modifier.background(MaterialTheme.colorScheme.background)
                },
            ).semantics {
                val helperActions =
                    buildList {
                        if (creator != null && onOpenUser != null) {
                            this +=
                                CustomAccessibilityAction(openUserActionLabel) {
                                    onOpenUser(creator)
                                    true
                                }
                        }
                        if (onOpen != null) {
                            this +=
                                CustomAccessibilityAction(openActionLabel) {
                                    onOpen()
                                    true
                                }
                        }
                        if (options.isNotEmpty()) {
                            this +=
                                CustomAccessibilityAction(optionsActionLabel) {
                                    optionsMenuOpen = true
                                    true
                                }
                        }
                    }
                if (helperActions.isNotEmpty()) {
                    customActions = helperActions
                }
            },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            ModlogHeader(
                modifier = Modifier.padding(horizontal = Spacing.s),
                creator = creator,
                autoLoadImages = autoLoadImages,
                preferNicknames = preferNicknames,
                onOpenCreator = onOpenUser,
            )
            CustomizedContent(ContentFontClass.Body) {
                if (reason != null) {
                    PostCardBody(
                        modifier =
                        Modifier.padding(
                            horizontal = Spacing.xs,
                        ),
                        text = reason,
                    )
                }
                if (innerContent != null) {
                    Box(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Spacing.xs,
                                horizontal = Spacing.xs,
                            ),
                    ) {
                        innerContent()
                    }
                }
            }
            ModlogFooter(
                modifier =
                Modifier.padding(
                    vertical = Spacing.xs,
                    horizontal = Spacing.s,
                ),
                date = date,
                onOpen = onOpen,
                options = options,
                optionsMenuOpen = optionsMenuOpen,
                onToggleOptionsMenu = {
                    optionsMenuOpen = it
                },
                onSelectOption = onSelectOption,
            )
        }
    }
}

@Composable
private fun ModlogHeader(
    modifier: Modifier = Modifier,
    creator: UserModel? = null,
    autoLoadImages: Boolean = true,
    preferNicknames: Boolean = true,
    iconSize: Dp = IconSize.s,
    onOpenCreator: ((UserModel) -> Unit)? = null,
) {
    val creatorName = creator?.readableName(preferNicknames).orEmpty()
    val creatorAvatar = creator?.avatar.orEmpty()
    if (creatorName.isNotEmpty()) {
        Row(
            modifier =
            modifier
                .onClick(
                    onClick = {
                        if (creator != null) {
                            onOpenCreator?.invoke(creator)
                        }
                    },
                ).clearAndSetSemantics { },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            if (creatorAvatar.isNotEmpty() && autoLoadImages) {
                CustomImage(
                    modifier =
                    Modifier
                        .padding(Spacing.xxxs)
                        .size(iconSize)
                        .clip(RoundedCornerShape(iconSize / 2)),
                    url = creatorAvatar,
                    quality = FilterQuality.Low,
                    contentScale = ContentScale.FillBounds,
                    autoload = autoLoadImages,
                )
            }
            Text(
                modifier = Modifier.padding(vertical = Spacing.xs),
                text = creatorName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ModlogFooter(
    modifier: Modifier = Modifier,
    date: String? = null,
    optionsMenuOpen: Boolean = false,
    options: List<Option> = emptyList(),
    onOpen: (() -> Unit)? = null,
    onSelectOption: ((OptionId) -> Unit)? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
) {
    var optionsOffset by remember { mutableStateOf(Offset.Zero) }
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(alpha = ANCILLARY_TEXT_ALPHA)

    Box(
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier.size(IconSize.m).padding(1.5.dp),
                    imageVector = vectorResource(CoreRes.drawable.schedule),
                    contentDescription = stringResource(CoreRes.string.creation_date),
                    tint = ancillaryColor,
                )
                Text(
                    modifier = Modifier.padding(start = Spacing.xxs),
                    text = date?.prettifyDate().orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = ancillaryColor,
                )
            }
            if (options.isNotEmpty()) {
                IconButton(
                    modifier =
                    Modifier
                        .size(IconSize.m)
                        .padding(Spacing.xs)
                        .padding(top = Spacing.xxs)
                        .onGloballyPositioned {
                            optionsOffset = it.positionInParent()
                        }.clearAndSetSemantics { },
                    onClick = {
                        onToggleOptionsMenu?.invoke(true)
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.more_horiz),
                        contentDescription = stringResource(CoreRes.string.action_open_option_menu),
                        tint = ancillaryColor,
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            if (onOpen != null) {
                IconButton(
                    modifier = Modifier.clearAndSetSemantics { },
                    onClick = {
                        onOpen.invoke()
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.open_in_browser),
                        contentDescription = stringResource(CoreRes.string.action_open),
                    )
                }
            }
        }
        CustomDropDown(
            expanded = optionsMenuOpen,
            onDismiss = {
                onToggleOptionsMenu?.invoke(false)
            },
            offset =
            DpOffset(
                x = optionsOffset.x.toLocalDp(),
                y = optionsOffset.y.toLocalDp(),
            ),
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option.text)
                    },
                    onClick = {
                        onToggleOptionsMenu?.invoke(false)
                        onSelectOption?.invoke(option.id)
                    },
                )
            }
        }
    }
}
