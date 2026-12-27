package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class VoteFormatTest {
    @Test
    fun `given VoteFormat when toLong then returns expected long`() {
        assertEquals(-1L, VoteFormat.Hidden.toLong())
        assertEquals(0L, VoteFormat.Aggregated.toLong())
        assertEquals(1L, VoteFormat.Separated.toLong())
        assertEquals(2L, VoteFormat.Percentage.toLong())
    }

    @Test
    fun `given long when toVoteFormat then returns expected format`() {
        assertEquals(VoteFormat.Hidden, (-1L).toVoteFormat())
        assertEquals(VoteFormat.Aggregated, 0L.toVoteFormat())
        assertEquals(VoteFormat.Separated, 1L.toVoteFormat())
        assertEquals(VoteFormat.Percentage, 2L.toVoteFormat())
        assertEquals(VoteFormat.Aggregated, 99L.toVoteFormat())
    }

    @Test
    fun `given all formats when round trip via toLong then preserves value`() {
        val values =
            listOf(
                VoteFormat.Aggregated,
                VoteFormat.Separated,
                VoteFormat.Percentage,
                VoteFormat.Hidden,
            )

        values.forEach { format ->
            assertEquals(format, format.toLong().toVoteFormat())
        }
    }

    @Test
    fun `given formatToReadableValue then formats text and styles as expected`() {
        val aggregated =
            formatToReadableValue(
                voteFormat = VoteFormat.Aggregated,
                config =
                    VoteFormatConfig(
                        score = 42,
                        upVotes = 50,
                        downVotes = 8,
                        upVoteColor = Color.Green,
                        downVoteColor = Color.Red,
                        upVoted = true,
                    ),
            )
        assertEquals("42", aggregated.text)
        assertEquals(1, aggregated.spanStyles.size)
        assertEquals(Color.Green, aggregated.spanStyles.first().item.color)

        val separated =
            formatToReadableValue(
                voteFormat = VoteFormat.Separated,
                config =
                    VoteFormatConfig(
                        score = 42,
                        upVotes = 50,
                        downVotes = 8,
                        upVoteColor = Color.Green,
                        downVoteColor = Color.Red,
                        downVoted = true,
                    ),
            )
        assertEquals("50 / 8", separated.text)
        assertEquals(1, separated.spanStyles.size)
        assertEquals(Color.Red, separated.spanStyles.first().item.color)

        val percentage =
            formatToReadableValue(
                voteFormat = VoteFormat.Percentage,
                config =
                    VoteFormatConfig(
                        score = 3,
                        upVotes = 3,
                        downVotes = 1,
                        upVoteColor = Color.Green,
                        downVoteColor = Color.Red,
                    ),
            )
        assertEquals("75 %", percentage.text)
        assertEquals(0, percentage.spanStyles.size)

        val zeroPercentage =
            formatToReadableValue(
                voteFormat = VoteFormat.Percentage,
                config =
                    VoteFormatConfig(
                        score = 0,
                        upVotes = 0,
                        downVotes = 0,
                        upVoteColor = Color.Green,
                        downVoteColor = Color.Red,
                    ),
            )
        assertEquals("0 %", zeroPercentage.text)
    }
}
