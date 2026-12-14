package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class CommentBarThemeTest {
    @Test
    fun `given CommentBarTheme when toInt then returns expected integer`() {
        assertEquals(0, CommentBarTheme.Blue.toInt())
        assertEquals(1, CommentBarTheme.Green.toInt())
        assertEquals(2, CommentBarTheme.Red.toInt())
        assertEquals(3, CommentBarTheme.Rainbow.toInt())
    }

    @Test
    fun `given integer when toCommentBarTheme then returns expected theme`() {
        assertEquals(CommentBarTheme.Blue, 0.toCommentBarTheme())
        assertEquals(CommentBarTheme.Green, 1.toCommentBarTheme())
        assertEquals(CommentBarTheme.Red, 2.toCommentBarTheme())
        assertEquals(CommentBarTheme.Rainbow, 3.toCommentBarTheme())
        assertEquals(CommentBarTheme.Blue, (null as Int?).toCommentBarTheme())
        assertEquals(CommentBarTheme.Blue, 99.toCommentBarTheme())
    }

    @Test
    fun `given all themes when round trip via toInt then preserves value`() {
        val values =
            listOf(
                CommentBarTheme.Blue,
                CommentBarTheme.Green,
                CommentBarTheme.Red,
                CommentBarTheme.Rainbow,
            )

        values.forEach { theme ->
            assertEquals(theme, theme.toInt().toCommentBarTheme())
        }
    }

    @Test
    fun `given CommentBarTheme when action color extensions called then returns expected colors`() {
        assertEquals(Color(0xFF00FF00), CommentBarTheme.Rainbow.toUpVoteColor())
        assertEquals(Color(0xFFD00000), CommentBarTheme.Red.toUpVoteColor())
        assertEquals(Color(0xFF52B788), CommentBarTheme.Green.toUpVoteColor())
        assertEquals(Color(0xFF014F86), CommentBarTheme.Blue.toUpVoteColor())
        assertEquals(Color.Transparent, (null as CommentBarTheme?).toUpVoteColor())

        assertEquals(Color(0xFFFF0000), CommentBarTheme.Rainbow.toDownVoteColor())
        assertEquals(Color(0xFF2FFFFF), CommentBarTheme.Red.toDownVoteColor())
        assertEquals(Color(0xFFAD4877), CommentBarTheme.Green.toDownVoteColor())
        assertEquals(Color(0xFF9400D3), CommentBarTheme.Blue.toDownVoteColor())
        assertEquals(Color.Transparent, (null as CommentBarTheme?).toDownVoteColor())

        assertEquals(Color(0xFFFF5722), CommentBarTheme.Rainbow.toReplyColor())
        assertEquals(Color(0xFF8BC34A), CommentBarTheme.Red.toReplyColor())
        assertEquals(Color(0xFFFF9800), CommentBarTheme.Green.toReplyColor())
        assertEquals(Color(0xFF388E3C), CommentBarTheme.Blue.toReplyColor())
        assertEquals(Color.Transparent, (null as CommentBarTheme?).toReplyColor())

        assertEquals(Color(0xFFE040FB), CommentBarTheme.Rainbow.toSaveColor())
        assertEquals(Color(0xFFFFC107), CommentBarTheme.Red.toSaveColor())
        assertEquals(Color(0xFF388E3C), CommentBarTheme.Green.toSaveColor())
        assertEquals(Color(0xFF7C4DFF), CommentBarTheme.Blue.toSaveColor())
        assertEquals(Color.Transparent, (null as CommentBarTheme?).toSaveColor())
    }
}
