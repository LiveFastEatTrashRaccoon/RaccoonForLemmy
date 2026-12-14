package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.view.WindowCompat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DefaultBarColorProviderTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `given Android API 36 when isBarThemeSupported then returns false`() {
        val sut = DefaultBarColorProvider()

        assertFalse(sut.isBarThemeSupported)
        assertFalse(sut.isOpaqueThemeSupported)
    }

    @Test
    fun `given Light theme on API 36 when setBarColorAccordingToTheme then configures light bar appearance`() {
        val sut = DefaultBarColorProvider()

        composeTestRule.setContent {
            sut.setBarColorAccordingToTheme(
                theme = UiTheme.Light,
                barTheme = UiBarTheme.Solid,
            )
        }
        composeTestRule.waitForIdle()

        val window = composeTestRule.activity.window
        assertTrue(window.isNavigationBarContrastEnforced)

        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertTrue(insetsController.isAppearanceLightStatusBars)
        assertTrue(insetsController.isAppearanceLightNavigationBars)
    }

    @Test
    fun `given Dark theme and Opaque bar on API 36 when setBarColorAccordingToTheme then configures dark bars`() {
        val sut = DefaultBarColorProvider()

        composeTestRule.setContent {
            sut.setBarColorAccordingToTheme(
                theme = UiTheme.Dark,
                barTheme = UiBarTheme.Opaque,
            )
        }
        composeTestRule.waitForIdle()

        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(insetsController.isAppearanceLightStatusBars)
        assertFalse(insetsController.isAppearanceLightNavigationBars)
        assertTrue(window.isNavigationBarContrastEnforced)
    }

    @Test
    fun `given Black theme and Transparent bar on API 36 when setBarColorAccordingToTheme then configures dark bars`() {
        val sut = DefaultBarColorProvider()

        composeTestRule.setContent {
            sut.setBarColorAccordingToTheme(
                theme = UiTheme.Black,
                barTheme = UiBarTheme.Transparent,
            )
        }
        composeTestRule.waitForIdle()

        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(insetsController.isAppearanceLightStatusBars)
        assertFalse(insetsController.isAppearanceLightNavigationBars)
    }

    @Test
    fun `given Default theme on light system when setBarColorAccordingToTheme then configures light bar appearance`() {
        val sut = DefaultBarColorProvider()

        composeTestRule.setContent {
            sut.setBarColorAccordingToTheme(
                theme = UiTheme.Default,
                barTheme = UiBarTheme.Solid,
            )
        }
        composeTestRule.waitForIdle()

        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertTrue(insetsController.isAppearanceLightStatusBars)
        assertTrue(insetsController.isAppearanceLightNavigationBars)
    }

    @Test
    @Config(sdk = [36], qualifiers = "night")
    fun `given Default theme on dark system when setBarColorAccordingToTheme then configures dark bar appearance`() {
        val sut = DefaultBarColorProvider()

        composeTestRule.setContent {
            sut.setBarColorAccordingToTheme(
                theme = UiTheme.Default,
                barTheme = UiBarTheme.Solid,
            )
        }
        composeTestRule.waitForIdle()

        val window = composeTestRule.activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(insetsController.isAppearanceLightStatusBars)
        assertFalse(insetsController.isAppearanceLightNavigationBars)
    }
}
