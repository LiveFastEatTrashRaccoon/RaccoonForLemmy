package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.activity.ComponentActivity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.DefaultThemeRepository
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppThemeTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `given theme repository state when AppTheme composed then applies color scheme typography and bar theme`() {
        val repository =
            DefaultThemeRepository().apply {
                changeUiTheme(UiTheme.Dark)
                changeCustomSeedColor(Color.Red)
                changeUiFontFamily(UiFontFamily.NotoSans)
            }
        val colorSchemeProvider =
            mock<ColorSchemeProvider> {
                every {
                    getColorScheme(
                        theme = UiTheme.Dark,
                        dynamic = true,
                        customSeed = Color.Red,
                        isSystemInDarkTheme = any(),
                    )
                } returns DarkColors
            }
        val barColorProvider = DefaultBarColorProvider()
        var actualColorScheme: ColorScheme? = null
        var actualTypography: Typography? = null
        var expectedFontFamily: FontFamily? = null

        composeTestRule.setContent {
            expectedFontFamily = UiFontFamily.NotoSans.toComposeFontFamily()
            AppTheme(
                repository = repository,
                barColorProvider = barColorProvider,
                colorSchemeProvider = colorSchemeProvider,
                useDynamicColors = true,
                barTheme = UiBarTheme.Solid,
            ) {
                actualColorScheme = MaterialTheme.colorScheme
                actualTypography = MaterialTheme.typography
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(DarkColors, actualColorScheme)
        assertEquals(expectedFontFamily, assertNotNull(actualTypography).bodyLarge.fontFamily)
        verify {
            colorSchemeProvider.getColorScheme(
                theme = UiTheme.Dark,
                dynamic = true,
                customSeed = Color.Red,
                isSystemInDarkTheme = any(),
            )
        }
        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(insetsController.isAppearanceLightStatusBars)
        assertFalse(insetsController.isAppearanceLightNavigationBars)
    }

    @Test
    fun `given repository updates when AppTheme recomposes then updates MaterialTheme and bar colors`() {
        val repository =
            DefaultThemeRepository().apply {
                changeUiTheme(UiTheme.Light)
                changeUiFontFamily(UiFontFamily.Default)
            }
        val colorSchemeProvider =
            mock<ColorSchemeProvider> {
                every {
                    getColorScheme(
                        theme = UiTheme.Light,
                        dynamic = false,
                        customSeed = null,
                        isSystemInDarkTheme = any(),
                    )
                } returns LightColors
                every {
                    getColorScheme(
                        theme = UiTheme.Black,
                        dynamic = false,
                        customSeed = null,
                        isSystemInDarkTheme = any(),
                    )
                } returns BlackColors
            }
        val barColorProvider = DefaultBarColorProvider()
        var actualColorScheme: ColorScheme? = null
        var actualTypography: Typography? = null
        var expectedPoppins: FontFamily? = null

        composeTestRule.setContent {
            expectedPoppins = UiFontFamily.Poppins.toComposeFontFamily()
            AppTheme(
                repository = repository,
                barColorProvider = barColorProvider,
                colorSchemeProvider = colorSchemeProvider,
                useDynamicColors = false,
                barTheme = UiBarTheme.Transparent,
            ) {
                actualColorScheme = MaterialTheme.colorScheme
                actualTypography = MaterialTheme.typography
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(LightColors, actualColorScheme)
        assertEquals(FontFamily.Default, assertNotNull(actualTypography).bodyLarge.fontFamily)
        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertTrue(insetsController.isAppearanceLightStatusBars)

        composeTestRule.runOnIdle {
            repository.changeUiTheme(UiTheme.Black)
            repository.changeUiFontFamily(UiFontFamily.Poppins)
        }
        composeTestRule.waitForIdle()

        assertEquals(BlackColors, actualColorScheme)
        assertEquals(expectedPoppins, assertNotNull(actualTypography).bodyLarge.fontFamily)
        assertFalse(insetsController.isAppearanceLightStatusBars)
    }
}
