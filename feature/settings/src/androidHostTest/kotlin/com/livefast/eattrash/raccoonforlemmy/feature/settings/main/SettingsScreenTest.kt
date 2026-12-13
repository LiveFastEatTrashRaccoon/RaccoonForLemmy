package com.livefast.eattrash.raccoonforlemmy.feature.settings.main

import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.DummyUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.ProvideAppCompositionLocals
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.NavigationCoordinator
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val uriHandler = mock<UriHandler>(MockMode.autoUnit)
    private val navigationCoordinator =
        mock<NavigationCoordinator>(MockMode.autoUnit) {
            every { canPop } returns MutableStateFlow(true)
        }
    private val drawerCoordinator = mock<DrawerCoordinator>(MockMode.autoUnit)
    private val mainRouter = mock<MainRouter>(MockMode.autoUnit)
    private val uiDeps =
        object : DummyUiDeps() {
            override val navigationCoordinator = this@SettingsScreenTest.navigationCoordinator
            override val drawerCoordinator = this@SettingsScreenTest.drawerCoordinator
            override val mainRouter = this@SettingsScreenTest.mainRouter
        }

    @Test
    fun `given logged out when displayed then sections are shown and account settings hidden`() {
        val model =
            mock<SettingsMviModel>(MockMode.autoUnit) {
                every { uiState } returns MutableStateFlow(SettingsMviModel.UiState(isLogged = false))
                every { effects } returns MutableSharedFlow()
            }

        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                SettingsScreen(model = model)
            }
        }

        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("General").assertIsDisplayed()
        composeTestRule.onNodeWithText("Look and feel").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Account settings").assertDoesNotExist()
    }

    @Test
    fun `given logged in when appearance clicked then opens color and font`() {
        val model =
            mock<SettingsMviModel>(MockMode.autoUnit) {
                every { uiState } returns MutableStateFlow(SettingsMviModel.UiState(isLogged = true))
                every { effects } returns MutableSharedFlow()
            }

        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                SettingsScreen(model = model)
            }
        }

        composeTestRule.onNodeWithText("Account settings").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Application appearance").performScrollTo().performClick()

        verify {
            mainRouter.openColorAndFont()
        }
    }
}
