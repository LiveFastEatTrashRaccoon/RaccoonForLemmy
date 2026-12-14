package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.bar_theme_opaque
import com.livefast.eattrash.raccoonforlemmy.core.resources.bar_theme_solid
import com.livefast.eattrash.raccoonforlemmy.core.resources.bar_theme_transparent
import com.livefast.eattrash.raccoonforlemmy.core.resources.computer
import com.livefast.eattrash.raccoonforlemmy.core.resources.dark_mode
import com.livefast.eattrash.raccoonforlemmy.core.resources.dark_mode_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.light_mode
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_aquamarine
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_banana
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_blue
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_custom
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_gray
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_green
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_orange
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_pink
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_purple
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_red
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_white
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_bar_theme_blue
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_bar_theme_green
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_bar_theme_multi
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_bar_theme_red
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_larger
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_largest
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_normal
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_smaller
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_smallest
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_font_family_default
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_layout_card
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_layout_compact
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_layout_full
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_theme_black
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_theme_dark
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_theme_light
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_aggregated
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_hidden
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_percentage
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format_separated
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppearanceComposableExtensionsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `given comment bar themes when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<CommentBarTheme?, String>()
        val expected = mutableMapOf<CommentBarTheme?, String>()

        composeTestRule.setContent {
            expected[CommentBarTheme.Red] = stringResource(CoreRes.string.settings_comment_bar_theme_red)
            expected[CommentBarTheme.Green] = stringResource(CoreRes.string.settings_comment_bar_theme_green)
            expected[CommentBarTheme.Blue] = stringResource(CoreRes.string.settings_comment_bar_theme_blue)
            expected[CommentBarTheme.Rainbow] = stringResource(CoreRes.string.settings_comment_bar_theme_multi)
            expected[null] = stringResource(CoreRes.string.settings_color_custom)

            actual[CommentBarTheme.Red] = CommentBarTheme.Red.toReadableName()
            actual[CommentBarTheme.Green] = CommentBarTheme.Green.toReadableName()
            actual[CommentBarTheme.Blue] = CommentBarTheme.Blue.toReadableName()
            actual[CommentBarTheme.Rainbow] = CommentBarTheme.Rainbow.toReadableName()
            actual[null] = (null as CommentBarTheme?).toReadableName()
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given app colors when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<AppColor, String>()
        val expected = mutableMapOf<AppColor, String>()

        composeTestRule.setContent {
            expected[AppColor.Blue] = stringResource(CoreRes.string.settings_color_blue)
            expected[AppColor.LightBlue] = stringResource(CoreRes.string.settings_color_aquamarine)
            expected[AppColor.Purple] = stringResource(CoreRes.string.settings_color_purple)
            expected[AppColor.Green] = stringResource(CoreRes.string.settings_color_green)
            expected[AppColor.Red] = stringResource(CoreRes.string.settings_color_red)
            expected[AppColor.Orange] = stringResource(CoreRes.string.settings_color_orange)
            expected[AppColor.Yellow] = stringResource(CoreRes.string.settings_color_banana)
            expected[AppColor.Gray] = stringResource(CoreRes.string.settings_color_gray)
            expected[AppColor.Pink] = stringResource(CoreRes.string.settings_color_pink)
            expected[AppColor.White] = stringResource(CoreRes.string.settings_color_white)

            expected.keys.forEach { color ->
                actual[color] = color.toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given post layouts when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<PostLayout, String>()
        val expected = mutableMapOf<PostLayout, String>()

        composeTestRule.setContent {
            expected[PostLayout.Full] = stringResource(CoreRes.string.settings_post_layout_full)
            expected[PostLayout.Compact] = stringResource(CoreRes.string.settings_post_layout_compact)
            expected[PostLayout.Card] = stringResource(CoreRes.string.settings_post_layout_card)

            expected.keys.forEach { layout ->
                actual[layout] = layout.toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given vote formats when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<VoteFormat, String>()
        val expected = mutableMapOf<VoteFormat, String>()

        composeTestRule.setContent {
            expected[VoteFormat.Aggregated] = stringResource(CoreRes.string.settings_vote_format_aggregated)
            expected[VoteFormat.Separated] = stringResource(CoreRes.string.settings_vote_format_separated)
            expected[VoteFormat.Percentage] = stringResource(CoreRes.string.settings_vote_format_percentage)
            expected[VoteFormat.Hidden] = stringResource(CoreRes.string.settings_vote_format_hidden)

            expected.keys.forEach { format ->
                actual[format] = format.toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given bar themes when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<UiBarTheme?, String>()
        val expected = mutableMapOf<UiBarTheme?, String>()

        composeTestRule.setContent {
            expected[UiBarTheme.Transparent] = stringResource(CoreRes.string.bar_theme_transparent)
            expected[UiBarTheme.Opaque] = stringResource(CoreRes.string.bar_theme_opaque)
            expected[UiBarTheme.Solid] = stringResource(CoreRes.string.bar_theme_solid)
            expected[null] = ""

            actual[UiBarTheme.Transparent] = UiBarTheme.Transparent.toReadableName()
            actual[UiBarTheme.Opaque] = UiBarTheme.Opaque.toReadableName()
            actual[UiBarTheme.Solid] = UiBarTheme.Solid.toReadableName()
            actual[null] = (null as UiBarTheme?).toReadableName()
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
    }

    @Test
    fun `given font families when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<UiFontFamily, String>()
        var expectedDefault = ""

        composeTestRule.setContent {
            expectedDefault = stringResource(CoreRes.string.settings_font_family_default)
            actual[UiFontFamily.AtkinsonHyperlegible] = UiFontFamily.AtkinsonHyperlegible.toReadableName()
            actual[UiFontFamily.Poppins] = UiFontFamily.Poppins.toReadableName()
            actual[UiFontFamily.NotoSans] = UiFontFamily.NotoSans.toReadableName()
            actual[UiFontFamily.Default] = UiFontFamily.Default.toReadableName()
        }
        composeTestRule.waitForIdle()

        assertEquals("Atkinson Hyperlegible", actual[UiFontFamily.AtkinsonHyperlegible])
        assertEquals("Poppins", actual[UiFontFamily.Poppins])
        assertEquals("Noto Sans", actual[UiFontFamily.NotoSans])
        assertEquals(expectedDefault, actual[UiFontFamily.Default])
        assertTrue(expectedDefault.isNotBlank())
    }

    @Test
    fun `given font scales when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<FontScale, String>()
        val expected = mutableMapOf<FontScale, String>()

        composeTestRule.setContent {
            expected[FontScale.Largest] = stringResource(CoreRes.string.settings_content_font_largest)
            expected[FontScale.Larger] = stringResource(CoreRes.string.settings_content_font_larger)
            expected[FontScale.Normal] = stringResource(CoreRes.string.settings_content_font_normal)
            expected[FontScale.Smaller] = stringResource(CoreRes.string.settings_content_font_smaller)
            expected[FontScale.Smallest] = stringResource(CoreRes.string.settings_content_font_smallest)

            expected.keys.forEach { scale ->
                actual[scale] = scale.toReadableName()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given themes when toReadableName then returns expected strings`() {
        val actual = mutableMapOf<UiTheme?, String>()
        val expected = mutableMapOf<UiTheme?, String>()

        composeTestRule.setContent {
            expected[UiTheme.Black] = stringResource(CoreRes.string.settings_theme_black)
            expected[UiTheme.Dark] = stringResource(CoreRes.string.settings_theme_dark)
            expected[UiTheme.Light] = stringResource(CoreRes.string.settings_theme_light)
            expected[UiTheme.Default] = stringResource(CoreRes.string.settings_font_family_default)
            expected[null] = stringResource(CoreRes.string.settings_font_family_default)

            actual[UiTheme.Black] = UiTheme.Black.toReadableName()
            actual[UiTheme.Dark] = UiTheme.Dark.toReadableName()
            actual[UiTheme.Light] = UiTheme.Light.toReadableName()
            actual[UiTheme.Default] = UiTheme.Default.toReadableName()
            actual[null] = (null as UiTheme?).toReadableName()
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
        actual.values.forEach { value ->
            assertTrue(value.isNotBlank())
        }
    }

    @Test
    fun `given themes when toIcon then returns expected icons`() {
        val actual = mutableMapOf<UiTheme, ImageVector>()
        val expected = mutableMapOf<UiTheme, ImageVector>()

        composeTestRule.setContent {
            expected[UiTheme.Black] = vectorResource(CoreRes.drawable.dark_mode_fill)
            expected[UiTheme.Dark] = vectorResource(CoreRes.drawable.dark_mode)
            expected[UiTheme.Light] = vectorResource(CoreRes.drawable.light_mode)
            expected[UiTheme.Default] = vectorResource(CoreRes.drawable.computer)

            expected.keys.forEach { theme ->
                actual[theme] = theme.toIcon()
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(expected, actual)
    }
}
