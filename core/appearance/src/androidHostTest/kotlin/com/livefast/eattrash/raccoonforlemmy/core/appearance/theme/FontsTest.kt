package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiFontFamily
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FontsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `given Default font family when toTypography then applies default font family and base scale`() {
        var typography: Typography? = null

        composeTestRule.setContent {
            typography = UiFontFamily.Default.toTypography()
        }
        composeTestRule.waitForIdle()

        val result = assertNotNull(typography)
        assertAllStylesHaveFontFamily(result, FontFamily.Default)
        assertEquals(57.sp, result.displayLarge.fontSize)
        assertEquals(64.sp, result.displayLarge.lineHeight)
        assertEquals((-0.25).sp, result.displayLarge.letterSpacing)
        assertEquals(FontWeight.Normal, result.displayLarge.fontWeight)
        assertEquals(16.sp, result.titleMedium.fontSize)
        assertEquals(FontWeight.Medium, result.titleMedium.fontWeight)
        assertEquals(16.sp, result.bodyLarge.fontSize)
        assertEquals(14.sp, result.bodyMedium.fontSize)
        assertEquals(12.sp, result.bodySmall.fontSize)
        assertEquals(14.sp, result.labelLarge.fontSize)
        assertEquals(12.sp, result.labelMedium.fontSize)
        assertEquals(11.sp, result.labelSmall.fontSize)
    }

    @Test
    fun `given custom font families when toTypography then applies matching resource font family to all styles`() {
        val actual = mutableMapOf<UiFontFamily, Typography>()
        val expectedFamilies = mutableMapOf<UiFontFamily, FontFamily>()

        composeTestRule.setContent {
            expectedFamilies[UiFontFamily.AtkinsonHyperlegible] =
                UiFontFamily.AtkinsonHyperlegible.toComposeFontFamily()
            expectedFamilies[UiFontFamily.Poppins] = UiFontFamily.Poppins.toComposeFontFamily()
            expectedFamilies[UiFontFamily.NotoSans] = UiFontFamily.NotoSans.toComposeFontFamily()

            expectedFamilies.keys.forEach { family ->
                actual[family] = family.toTypography()
            }
        }
        composeTestRule.waitForIdle()

        expectedFamilies.forEach { entry ->
            val typography = assertNotNull(actual[entry.key])
            assertAllStylesHaveFontFamily(typography, entry.value)
        }
    }

    private fun assertAllStylesHaveFontFamily(typography: Typography, expected: FontFamily) {
        val styles =
            listOf(
                typography.displayLarge,
                typography.displayMedium,
                typography.displaySmall,
                typography.headlineLarge,
                typography.headlineMedium,
                typography.headlineSmall,
                typography.titleLarge,
                typography.titleMedium,
                typography.titleSmall,
                typography.bodyLarge,
                typography.bodyMedium,
                typography.bodySmall,
                typography.labelLarge,
                typography.labelMedium,
                typography.labelSmall,
            )
        styles.forEach { style ->
            assertEquals(expected, style.fontFamily)
        }
    }
}
