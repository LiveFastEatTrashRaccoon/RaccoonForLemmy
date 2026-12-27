package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_aggregated
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_hidden
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_percentage
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_separated
import org.jetbrains.compose.resources.stringResource

private const val PERCENTAGE_FACTOR = 100
private const val SEPARATED_VOTES_SEPARATOR = " / "

data class VoteFormatConfig(
    val score: Int,
    val upVotes: Int,
    val downVotes: Int,
    val upVoteColor: Color,
    val downVoteColor: Color,
    val upVoted: Boolean = false,
    val downVoted: Boolean = false,
)

sealed interface VoteFormat {
    data object Aggregated : VoteFormat

    data object Separated : VoteFormat

    data object Percentage : VoteFormat

    data object Hidden : VoteFormat
}

fun VoteFormat.toLong(): Long =
    when (this) {
        VoteFormat.Percentage -> 2L
        VoteFormat.Separated -> 1L
        VoteFormat.Aggregated -> 0L
        VoteFormat.Hidden -> -1L
    }

fun Long.toVoteFormat(): VoteFormat =
    when (this) {
        2L -> VoteFormat.Percentage
        1L -> VoteFormat.Separated
        -1L -> VoteFormat.Hidden
        else -> VoteFormat.Aggregated
    }

@Composable
fun VoteFormat.toReadableName(): String =
    when (this) {
        VoteFormat.Percentage -> stringResource(CoreRes.string.settings_vote_format_percentage)
        VoteFormat.Separated -> stringResource(CoreRes.string.settings_vote_format_separated)
        VoteFormat.Hidden -> stringResource(CoreRes.string.settings_vote_format_hidden)
        else -> stringResource(CoreRes.string.settings_vote_format_aggregated)
    }

fun formatToReadableValue(
    voteFormat: VoteFormat,
    config: VoteFormatConfig,
): AnnotatedString =
    buildAnnotatedString {
        when (voteFormat) {
            VoteFormat.Percentage -> {
                val totalVotes = config.upVotes + config.downVotes
                val percVote = if (totalVotes == 0) 0.0 else config.upVotes.toDouble() / totalVotes
                val text = "${(percVote * PERCENTAGE_FACTOR).toInt()} %"
                append(text)
                if (config.upVoted) {
                    addStyle(
                        style = SpanStyle(color = config.upVoteColor),
                        start = 0,
                        end = text.length,
                    )
                } else if (config.downVoted) {
                    addStyle(
                        style = SpanStyle(color = config.downVoteColor),
                        start = 0,
                        end = length,
                    )
                }
            }

            VoteFormat.Separated -> {
                val upvoteText = config.upVotes.toString()
                append(upvoteText)
                if (config.upVoted) {
                    addStyle(
                        style = SpanStyle(color = config.upVoteColor),
                        start = 0,
                        end = upvoteText.length,
                    )
                }
                append(SEPARATED_VOTES_SEPARATOR)
                val downvoteText = config.downVotes.toString()
                append(downvoteText)
                if (config.downVoted) {
                    val start = upvoteText.length + SEPARATED_VOTES_SEPARATOR.length
                    addStyle(
                        style = SpanStyle(color = config.downVoteColor),
                        start = start,
                        end = start + downvoteText.length,
                    )
                }
            }

            else -> {
                val text = config.score.toString()
                append(text)
                if (config.upVoted) {
                    addStyle(
                        style = SpanStyle(color = config.upVoteColor),
                        start = 0,
                        end = text.length,
                    )
                } else if (config.downVoted) {
                    addStyle(
                        style = SpanStyle(color = config.downVoteColor),
                        start = 0,
                        end = length,
                    )
                }
            }
        }
    }
