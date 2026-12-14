package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@OptIn(ExperimentalMaterial3Api::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TopAppBarWindowInsetsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `when rememberMaxTopBarInset then returns at least maxTopBarInset dimension`() {
        var inset: Dp? = null

        composeTestRule.setContent {
            inset = rememberMaxTopBarInset()
        }
        composeTestRule.waitForIdle()

        assertEquals(Dimensions.maxTopBarInset, inset)
    }

    @Test
    fun `given expanded top app bar when toWindowInsets then top inset equals max inset`() {
        val state =
            TopAppBarState(
                initialHeightOffsetLimit = -100f,
                initialHeightOffset = 0f,
                initialContentOffset = 0f,
            )
        var insets: WindowInsets? = null
        var density: Density? = null

        composeTestRule.setContent {
            density = LocalDensity.current
            insets = state.toWindowInsets()
        }
        composeTestRule.waitForIdle()

        val resolvedDensity = assertNotNull(density)
        val resolvedInsets = assertNotNull(insets)
        val expectedTopPx = with(resolvedDensity) { Dimensions.maxTopBarInset.roundToPx() }
        assertEquals(expectedTopPx, resolvedInsets.getTop(resolvedDensity))
        assertEquals(0, resolvedInsets.getBottom(resolvedDensity))
        assertEquals(0, resolvedInsets.getLeft(resolvedDensity, LayoutDirection.Ltr))
        assertEquals(0, resolvedInsets.getRight(resolvedDensity, LayoutDirection.Ltr))
    }

    @Test
    fun `given half collapsed top app bar when toWindowInsets then top inset is halved`() {
        val state =
            TopAppBarState(
                initialHeightOffsetLimit = -100f,
                initialHeightOffset = -50f,
                initialContentOffset = 0f,
            )
        var insets: WindowInsets? = null
        var density: Density? = null

        composeTestRule.setContent {
            density = LocalDensity.current
            insets = state.toWindowInsets()
        }
        composeTestRule.waitForIdle()

        val resolvedDensity = assertNotNull(density)
        val resolvedInsets = assertNotNull(insets)
        val expectedTopPx = with(resolvedDensity) { (Dimensions.maxTopBarInset * 0.5f).roundToPx() }
        assertEquals(expectedTopPx, resolvedInsets.getTop(resolvedDensity))
    }

    @Test
    fun `given top app bar collapses dynamically when toWindowInsets then top inset updates to zero`() {
        val state =
            TopAppBarState(
                initialHeightOffsetLimit = -100f,
                initialHeightOffset = 0f,
                initialContentOffset = 0f,
            )
        var insets: WindowInsets? = null
        var density: Density? = null

        composeTestRule.setContent {
            density = LocalDensity.current
            insets = state.toWindowInsets()
        }
        composeTestRule.waitForIdle()

        val resolvedDensity = assertNotNull(density)
        assertEquals(
            with(resolvedDensity) { Dimensions.maxTopBarInset.roundToPx() },
            assertNotNull(insets).getTop(resolvedDensity),
        )

        composeTestRule.runOnIdle {
            state.heightOffset = -100f
        }
        composeTestRule.waitForIdle()

        assertEquals(0, assertNotNull(insets).getTop(resolvedDensity))
    }
}
