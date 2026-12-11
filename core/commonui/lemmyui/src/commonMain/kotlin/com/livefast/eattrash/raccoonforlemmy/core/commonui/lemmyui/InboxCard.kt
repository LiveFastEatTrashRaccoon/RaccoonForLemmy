package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ancillaryTextAlpha
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomizedContent
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_option_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_reply
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_communities
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_content_removed
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_share
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_reply_source_account
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.utils.di.rememberClipboardHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.di.rememberShareHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.texttoolbar.getCustomTextToolbar
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PersonMentionModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

sealed interface InboxCardType {
    data object Mention : InboxCardType

    data object Reply : InboxCardType
}

@Composable
fun InboxCard(
    mention: PersonMentionModel,
    type: InboxCardType,
    onImageClick: (String) -> Unit,
    onClick: (PostModel) -> Unit,
    onOpenCreator: (UserModel, String) -> Unit,
    onOpenCommunity: (CommunityModel) -> Unit,
    modifier: Modifier = Modifier,
    autoLoadImages: Boolean = true,
    preferNicknames: Boolean = true,
    showScores: Boolean = true,
    downVoteEnabled: Boolean = true,
    previewMaxLines: Int? = 1,
    voteFormat: VoteFormat = VoteFormat.Aggregated,
    postLayout: PostLayout = PostLayout.Card,
    options: List<Option> = emptyList(),
    onUpVote: (() -> Unit)? = null,
    onDownVote: (() -> Unit)? = null,
    onSelectOption: ((OptionId) -> Unit)? = null,
    onReply: (() -> Unit)? = null,
) {
    var textSelection by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val onClickPost = {
        onClick.invoke(mention.post)
    }
    val shareHelper = rememberShareHelper()
    val clipboard = LocalClipboard.current
    val clipboardHelper = rememberClipboardHelper(clipboard)
    val scope = rememberCoroutineScope()
    val onShareLambda: () -> Unit = {
        scope.launch {
            val query = clipboardHelper.getText().orEmpty()
            shareHelper.share(query)
        }
    }
    val shareActionLabel = stringResource(CoreRes.string.post_action_share)
    val cancelActionLabel = stringResource(CoreRes.string.button_cancel)
    var optionsMenuOpen by remember { mutableStateOf(false) }
    val optionsActionLabel = stringResource(CoreRes.string.action_open_option_menu)
    val openCommunityActionLabel =
        buildString {
            append(stringResource(CoreRes.string.explore_result_type_communities))
            append(": ")
            append(mention.community.name)
        }
    val openUserActionLabel =
        buildString {
            append(stringResource(CoreRes.string.post_reply_source_account))
            append(" ")
            append(mention.creator.name)
        }
    val upVoteActionLabel =
        buildString {
            append(stringResource(CoreRes.string.action_upvote))
            append(": ")
            append(mention.upvotes)
        }
    val downVoteActionLabel =
        buildString {
            append(stringResource(CoreRes.string.action_downvote))
            append(": ")
            append(mention.downvotes)
        }
    val replyActionLabel =
        buildString {
            append(stringResource(CoreRes.string.action_reply))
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
                        .background(
                            color = MaterialTheme.colorScheme.surfaceColorAtElevation(5.dp),
                        ).padding(vertical = Spacing.s)
                } else {
                    Modifier.background(MaterialTheme.colorScheme.background)
                },
            ).onClick(
                onClick = {
                    if (textSelection) {
                        focusManager.clearFocus()
                        textSelection = false
                    } else {
                        onClickPost()
                    }
                },
            ).semantics(mergeDescendants = true) {
                val helperActions =
                    buildList {
                        this +=
                            CustomAccessibilityAction(openCommunityActionLabel) {
                                onOpenCommunity(mention.community)
                                true
                            }
                        this +=
                            CustomAccessibilityAction(openUserActionLabel) {
                                onOpenCreator(mention.creator, "")
                                true
                            }
                        if (onUpVote != null) {
                            this +=
                                CustomAccessibilityAction(upVoteActionLabel) {
                                    onUpVote()
                                    true
                                }
                        }
                        if (onDownVote != null) {
                            this +=
                                CustomAccessibilityAction(downVoteActionLabel) {
                                    onDownVote()
                                    true
                                }
                        }
                        if (onReply != null) {
                            this +=
                                CustomAccessibilityAction(replyActionLabel) {
                                    onReply()
                                    true
                                }
                        }
                        if (options.isNotEmpty()) {
                            this +=
                                CustomAccessibilityAction(
                                    label = optionsActionLabel,
                                    action = {
                                        optionsMenuOpen = true
                                        true
                                    },
                                )
                        }
                    }
                if (helperActions.isNotEmpty()) {
                    customActions = helperActions
                }
            },
    ) {
        CompositionLocalProvider(
            LocalTextToolbar provides
                getCustomTextToolbar(
                    shareActionLabel = shareActionLabel,
                    cancelActionLabel = cancelActionLabel,
                    onShare = onShareLambda,
                    onCancel = {
                        focusManager.clearFocus(true)
                    },
                ),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                InboxCardHeader(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .onClick(
                            onClick = onClickPost,
                        ).padding(horizontal = Spacing.s),
                    mention = mention,
                    type = type,
                )
                if (mention.comment.removed) {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.message_content_removed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = ancillaryTextAlpha),
                    )
                } else {
                    val previewText =
                        if (previewMaxLines == null || previewMaxLines < 0) {
                            mention.comment.text.orEmpty()
                        } else {
                            mention.comment.text
                                .orEmpty()
                                .split("\n")
                                .take(previewMaxLines)
                                .joinToString("\n")
                        }
                    CustomizedContent(ContentFontClass.Body) {
                        PostCardBody(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = Spacing.s,
                                ),
                            text = previewText,
                            autoLoadImages = autoLoadImages,
                            onOpenImage = onImageClick,
                            onClick = {
                                if (textSelection) {
                                    focusManager.clearFocus(true)
                                    textSelection = false
                                } else {
                                    onClickPost.invoke()
                                }
                            },
                            onLongClick = {
                                textSelection = true
                            },
                        )
                    }
                }
                InboxReplySubtitle(
                    modifier =
                    Modifier
                        .onClick(onClick = onClickPost)
                        .padding(
                            start = Spacing.s,
                            end = Spacing.s,
                            top = Spacing.s,
                        ),
                    creator = mention.creator,
                    community = mention.community,
                    autoLoadImages = autoLoadImages,
                    preferNicknames = preferNicknames,
                    date = mention.publishDate,
                    score = mention.score,
                    showScores = showScores,
                    upVotes = mention.upvotes,
                    downVotes = mention.downvotes,
                    voteFormat = voteFormat,
                    upVoted = mention.myVote > 0,
                    downVoted = mention.myVote < 0,
                    downVoteEnabled = downVoteEnabled,
                    optionsMenuOpen = optionsMenuOpen,
                    options = options,
                    onOpenCommunity = onOpenCommunity,
                    onOpenCreator = { user ->
                        onOpenCreator(user, "")
                    },
                    onUpVote = onUpVote,
                    onDownVote = onDownVote,
                    onToggleOptionsMenu = {
                        optionsMenuOpen = it
                    },
                    onSelectOption = onSelectOption,
                    onReply = onReply,
                )
            }
        }
    }
}
