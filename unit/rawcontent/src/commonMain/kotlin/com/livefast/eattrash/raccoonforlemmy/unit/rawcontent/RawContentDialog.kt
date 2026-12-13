package com.livefast.eattrash.raccoonforlemmy.unit.rawcontent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_downvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_quote
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_upvote
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_close
import com.livefast.eattrash.raccoonforlemmy.core.resources.creation_date
import com.livefast.eattrash.raccoonforlemmy.core.resources.dialog_raw_content_text
import com.livefast.eattrash.raccoonforlemmy.core.resources.dialog_raw_content_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.dialog_raw_content_url
import com.livefast.eattrash.raccoonforlemmy.core.resources.dialog_title_raw_content
import com.livefast.eattrash.raccoonforlemmy.core.resources.percent
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_share
import com.livefast.eattrash.raccoonforlemmy.core.resources.schedule
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_percentage
import com.livefast.eattrash.raccoonforlemmy.core.resources.update
import com.livefast.eattrash.raccoonforlemmy.core.resources.update_date
import com.livefast.eattrash.raccoonforlemmy.core.utils.VoteAction
import com.livefast.eattrash.raccoonforlemmy.core.utils.texttoolbar.getCustomTextToolbar
import com.livefast.eattrash.raccoonforlemmy.core.utils.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.utils.toModifier
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RawContentDialog(
    modifier: Modifier = Modifier,
    publishDate: String? = null,
    updateDate: String? = null,
    title: String? = null,
    url: String? = null,
    text: String? = null,
    isLogged: Boolean = true,
    onDismiss: (() -> Unit)? = null,
    onQuote: ((String?) -> Unit)? = null,
    upVotes: Int? = null,
    downVotes: Int? = null,
) {
    val uiDeps = LocalUiDeps.current
    val clipboard = LocalClipboard.current
    val clipboardHelper = remember(uiDeps, clipboard) { uiDeps.getClipboardHelper(clipboard) }
    val shareHelper = uiDeps.shareHelper
    val scope = rememberCoroutineScope()
    val onShareLambda: () -> Unit = {
        scope.launch {
            val query = clipboardHelper.getText().orEmpty()
            shareHelper.share(query)
        }
    }
    val onQuoteLambda: () -> Unit = {
        scope.launch {
            val query = clipboardHelper.getText().orEmpty()
            onQuote?.invoke(query)
        }
    }
    val quoteActionLabel =
        if (isLogged) {
            stringResource(CoreRes.string.action_quote)
        } else {
            null
        }
    val shareActionLabel = stringResource(CoreRes.string.post_action_share)
    val cancelActionLabel = stringResource(CoreRes.string.button_cancel)
    val fullColor = MaterialTheme.colorScheme.onBackground
    val focusManager = LocalFocusManager.current

    BasicAlertDialog(
        modifier = modifier,
        onDismissRequest = { onDismiss?.invoke() },
    ) {
        CompositionLocalProvider(
            LocalTextToolbar provides
                getCustomTextToolbar(
                    quoteActionLabel = quoteActionLabel,
                    shareActionLabel = shareActionLabel,
                    cancelActionLabel = cancelActionLabel,
                    onShare = onShareLambda,
                    onQuote = onQuoteLambda,
                    onCancel = {
                        focusManager.clearFocus(true)
                    },
                ),
        ) {
            Column(
                modifier =
                Modifier
                    .background(color = MaterialTheme.colorScheme.surface)
                    .padding(vertical = Spacing.s),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(CoreRes.string.dialog_title_raw_content),
                    style = MaterialTheme.typography.titleMedium,
                    color = fullColor,
                )
                Spacer(modifier = Modifier.height(Spacing.s))
                LazyColumn(
                    modifier =
                    Modifier
                        .padding(vertical = Spacing.s, horizontal = Spacing.m)
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    title?.takeIf { it.trim().isNotEmpty() }?.also {
                        item {
                            Column {
                                Text(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = stringResource(CoreRes.string.dialog_raw_content_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = fullColor,
                                )
                                SelectionContainer {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = it,
                                        style =
                                        MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                        color = fullColor,
                                    )
                                }
                            }
                        }
                    }
                    url?.takeIf { it.trim().isNotEmpty() }?.also {
                        item {
                            Column {
                                Text(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = stringResource(CoreRes.string.dialog_raw_content_url),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = fullColor,
                                )
                                SelectionContainer {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = it,
                                        style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                        color = fullColor,
                                    )
                                }
                            }
                        }
                    }
                    text?.takeIf { it.trim().isNotEmpty() }?.also {
                        item {
                            Column {
                                Text(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = stringResource(CoreRes.string.dialog_raw_content_text),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = fullColor,
                                )
                                SelectionContainer {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = it,
                                        style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                        color = fullColor,
                                    )
                                }
                            }
                        }
                    }

                    publishDate?.takeIf { it.trim().isNotEmpty() }?.also {
                        item {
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
                                        tint = fullColor,
                                    )
                                    Text(
                                        modifier = Modifier.weight(1f).padding(start = Spacing.xxs),
                                        text = it,
                                        style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = FontFamily.Monospace,
                                        ),
                                        color = fullColor,
                                    )
                                }
                            }
                        }
                    }
                    updateDate?.takeIf { it.trim().isNotEmpty() }?.also {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
                            ) {
                                Icon(
                                    modifier = Modifier.size(IconSize.m).padding(0.25.dp),
                                    imageVector = vectorResource(CoreRes.drawable.update),
                                    contentDescription = stringResource(CoreRes.string.update_date),
                                    tint = fullColor,
                                )
                                Text(
                                    modifier = Modifier.weight(1f),
                                    text = it,
                                    style =
                                    MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                    color = fullColor,
                                )
                            }
                        }
                    }
                    if (upVotes != null && downVotes != null) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                            ) {
                                Icon(
                                    modifier =
                                    Modifier
                                        .size(IconSize.m)
                                        .padding(end = 3.5.dp)
                                        .then(VoteAction.UpVote.toModifier()),
                                    imageVector = VoteAction.UpVote.toIcon(),
                                    contentDescription = stringResource(CoreRes.string.action_upvote),
                                    tint = fullColor,
                                )
                                Text(
                                    text = "$upVotes",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fullColor,
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                Icon(
                                    modifier =
                                    Modifier
                                        .size(IconSize.m)
                                        .padding(end = 3.5.dp)
                                        .then(VoteAction.DownVote.toModifier()),
                                    imageVector = VoteAction.DownVote.toIcon(),
                                    contentDescription = stringResource(CoreRes.string.action_downvote),
                                    tint = fullColor,
                                )
                                Text(
                                    text = "$downVotes",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fullColor,
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                val totalVotes = upVotes + downVotes
                                val percVote =
                                    if (totalVotes == 0) 0.0 else upVotes.toDouble() / totalVotes
                                val percentage = "${(percVote * 100).toInt()}"
                                Icon(
                                    modifier = Modifier.size(IconSize.m).padding(end = 3.5.dp),
                                    imageVector = vectorResource(CoreRes.drawable.percent),
                                    contentDescription = stringResource(CoreRes.string.settings_vote_format_percentage),
                                    tint = fullColor,
                                )
                                Text(
                                    text = percentage,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fullColor,
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        onDismiss?.invoke()
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_close))
                }
            }
        }
    }
}
