package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormatConfig
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.formatToReadableValue
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.READ_CONTENT_ALPHA
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomizedContent
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FeedbackButton
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_add_to_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_option_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmark_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.chatFill
import com.livefast.eattrash.raccoonforlemmy.core.resources.creation_date
import com.livefast.eattrash.raccoonforlemmy.core.resources.more_vert
import com.livefast.eattrash.raccoonforlemmy.core.resources.schedule
import com.livefast.eattrash.raccoonforlemmy.core.resources.update
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.datetime.prettifyDate
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toLocalDp
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun PostCardFooter(
    modifier: Modifier = Modifier,
    voteFormat: VoteFormat = VoteFormat.Aggregated,
    comments: Int? = null,
    publishDate: String? = null,
    updateDate: String? = null,
    score: Int = 0,
    showScores: Boolean = true,
    unreadComments: Int? = null,
    upVotes: Int = 0,
    downVotes: Int = 0,
    saved: Boolean = false,
    upVoted: Boolean = false,
    downVoted: Boolean = false,
    actionButtonsActive: Boolean = true,
    markRead: Boolean = false,
    downVoteEnabled: Boolean = true,
    optionsMenuOpen: Boolean = false,
    options: List<Option> = emptyList(),
    onClick: (() -> Unit)? = null,
    onUpVote: (() -> Unit)? = null,
    onDownVote: (() -> Unit)? = null,
    onSave: (() -> Unit)? = null,
    onReply: (() -> Unit)? = null,
    onToggleOptionsMenu: ((Boolean) -> Unit)? = null,
    onSelectOption: ((OptionId) -> Unit)? = null,
) {
    var optionsOffset by remember { mutableStateOf(Offset.Zero) }
    val themeRepository = LocalUiDeps.current.themeRepository
    val upVoteColor by themeRepository.upVoteColor.collectAsStateWithLifecycle()
    val downVoteColor by themeRepository.downVoteColor.collectAsStateWithLifecycle()
    val defaultUpvoteColor = MaterialTheme.colorScheme.primary
    val additionalAlphaFactor = if (markRead) READ_CONTENT_ALPHA else 1f
    val defaultDownVoteColor = MaterialTheme.colorScheme.tertiary
    val ancillaryColor =
        MaterialTheme.colorScheme.onBackground.copy(alpha = ANCILLARY_TEXT_ALPHA * additionalAlphaFactor)

    CustomizedContent(ContentFontClass.AncillaryText) {
        Box(
            modifier =
            modifier.onClick(
                indication = null,
                onClick = {
                    onClick?.invoke()
                },
                onLongClick = {
                    if (!optionsMenuOpen) {
                        onToggleOptionsMenu?.invoke(true)
                    }
                },
            ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                val buttonModifier = Modifier.size(IconSize.l).clearAndSetSemantics { }
                if (comments != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            modifier =
                            buttonModifier
                                .padding(
                                    top = 3.5.dp,
                                    end = 3.5.dp,
                                    bottom = 3.5.dp,
                                ),
                            enabled = actionButtonsActive,
                            onClick = {
                                onReply?.invoke()
                            },
                        ) {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.chatFill),
                                contentDescription = stringResource(CoreRes.string.action_reply),
                                tint = ancillaryColor,
                            )
                        }

                        Text(
                            text = "$comments",
                            style = MaterialTheme.typography.labelMedium,
                            color = ancillaryColor,
                        )
                    }
                }
                if (unreadComments != null) {
                    Text(
                        modifier =
                        Modifier
                            .padding(start = Spacing.xxs)
                            .background(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(CornerSize.s),
                            ).padding(horizontal = Spacing.xxs),
                        text = "+$unreadComments",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondary,
                    )
                }
                listOf(
                    updateDate.orEmpty(),
                    publishDate.orEmpty(),
                ).firstOrNull {
                    it.isNotBlank()
                }?.also { date ->
                    Row(
                        modifier = Modifier.padding(start = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val isShowingUpdateDate = !updateDate.isNullOrBlank()
                        Icon(
                            modifier =
                            Modifier.size(IconSize.m).then(
                                if (!isShowingUpdateDate) {
                                    Modifier.padding(1.5.dp)
                                } else {
                                    Modifier.padding(0.25.dp)
                                },
                            ),
                            imageVector =
                            if (isShowingUpdateDate) {
                                vectorResource(CoreRes.drawable.update)
                            } else {
                                vectorResource(CoreRes.drawable.schedule)
                            },
                            contentDescription = stringResource(CoreRes.string.creation_date),
                            tint = ancillaryColor,
                        )
                        Text(
                            modifier = Modifier.padding(start = Spacing.xxs),
                            text = date.prettifyDate(),
                            style = MaterialTheme.typography.labelMedium,
                            color = ancillaryColor,
                        )
                    }
                }
                if (options.isNotEmpty()) {
                    IconButton(
                        modifier =
                        Modifier
                            .size(IconSize.m)
                            .padding(Spacing.xs)
                            .onGloballyPositioned {
                                optionsOffset = it.positionInParent()
                            }.clearAndSetSemantics { },
                        onClick = {
                            onToggleOptionsMenu?.invoke(true)
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.more_vert),
                            contentDescription = stringResource(CoreRes.string.action_open_option_menu),
                            tint = ancillaryColor,
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (actionButtonsActive) {
                    FeedbackButton(
                        modifier =
                        buttonModifier.padding(
                            top = 2.5.dp,
                            bottom = 2.5.dp,
                            end = 2.5.dp,
                        ),
                        imageVector =
                        if (!saved) {
                            vectorResource(CoreRes.drawable.bookmark)
                        } else {
                            vectorResource(CoreRes.drawable.bookmark_fill)
                        },
                        tintColor =
                        if (saved) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            ancillaryColor
                        },
                        enabled = actionButtonsActive,
                        contentDescription = stringResource(CoreRes.string.action_add_to_bookmarks),
                        onClick = {
                            onSave?.invoke()
                        },
                    )
                }
                FeedbackButton(
                    modifier =
                    buttonModifier
                        .padding(all = 2.5.dp)
                        .then(VoteAction.UpVote.toModifier()),
                    imageVector = VoteAction.UpVote.toIcon(),
                    tintColor =
                    if (upVoted) {
                        upVoteColor ?: defaultUpvoteColor
                    } else {
                        ancillaryColor
                    },
                    enabled = actionButtonsActive,
                    contentDescription = stringResource(CoreRes.string.action_upvote),
                    onClick = {
                        onUpVote?.invoke()
                    },
                )
                if (showScores) {
                    Text(
                        text =
                        formatToReadableValue(
                            voteFormat = voteFormat,
                            config =
                            VoteFormatConfig(
                                score = score,
                                upVotes = upVotes,
                                downVotes = downVotes,
                                upVoteColor = upVoteColor ?: defaultUpvoteColor,
                                downVoteColor = downVoteColor ?: defaultDownVoteColor,
                                upVoted = upVoted,
                                downVoted = downVoted,
                            ),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = ancillaryColor,
                    )
                }
                if (downVoteEnabled) {
                    FeedbackButton(
                        modifier =
                        buttonModifier
                            .padding(
                                top = 2.5.dp,
                                bottom = 2.5.dp,
                                end = 2.5.dp,
                            ).then(VoteAction.DownVote.toModifier()),
                        imageVector = VoteAction.DownVote.toIcon(),
                        tintColor =
                        if (downVoted) {
                            downVoteColor ?: defaultDownVoteColor
                        } else {
                            ancillaryColor
                        },
                        enabled = actionButtonsActive,
                        contentDescription = stringResource(CoreRes.string.action_downvote),
                        onClick = {
                            onDownVote?.invoke()
                        },
                    )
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
}
