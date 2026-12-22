package com.livefast.eattrash.raccoonforlemmy.unit.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.DummyUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.ProvideAppCompositionLocals
import com.livefast.eattrash.raccoonforlemmy.core.navigation.NavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import dev.mokkery.MockMode
import dev.mokkery.mock
import dev.mokkery.verify
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LoginScreenContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val uriHandler = mock<UriHandler>(MockMode.autoUnit)
    private val navigationCoordinator = mock<NavigationCoordinator>(MockMode.autoUnit)
    private val uiDeps =
        object : DummyUiDeps() {
            override val navigationCoordinator = this@LoginScreenContentTest.navigationCoordinator
        }

    @Test
    fun `given initial state when displayed then form fields and confirm button are showing`() {
        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                LoginScreenContent(uiState = LoginMviModel.UiState())
            }
        }

        composeTestRule.onNodeWithText("Login").assertIsDisplayed()
        composeTestRule.onNodeWithText("Instance name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Username (or email)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Password").assertIsDisplayed()
        composeTestRule.onNodeWithText("TOTP 2FA token").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirm").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `given validation errors when displayed then error messages are showing`() {
        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                LoginScreenContent(
                    uiState =
                    LoginMviModel.UiState(
                        instanceNameError = ValidationError.MissingField,
                    ),
                )
            }
        }

        composeTestRule.onNodeWithText("Missing field").assertIsDisplayed()
    }

    @Test
    fun `when user inputs and confirms then expected intents are dispatched`() {
        val intents = mutableListOf<LoginMviModel.Intent>()
        composeTestRule.setContent {
            var uiState by remember { mutableStateOf(LoginMviModel.UiState()) }
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                LoginScreenContent(
                    uiState = uiState,
                    onIntent = { intent ->
                        intents += intent
                        if (intent is LoginMviModel.Intent.SetInstanceName) {
                            uiState = uiState.copy(instanceName = intent.value)
                        }
                    },
                )
            }
        }

        composeTestRule.onNodeWithText("Instance name").performTextInput("lemmy.world")
        composeTestRule.onNodeWithText("Confirm").performScrollTo().performClick()

        assertEquals(
            listOf(
                LoginMviModel.Intent.SetInstanceName("lemmy.world"),
                LoginMviModel.Intent.Confirm,
            ),
            intents,
        )
    }

    @Test
    fun `when back clicked then navigation coordinator pops`() {
        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                LoginScreenContent(uiState = LoginMviModel.UiState())
            }
        }

        composeTestRule.onNodeWithContentDescription("Go back").performClick()

        verify {
            navigationCoordinator.pop()
        }
    }

    @Test
    fun `given initial state when displayed then username and password fields expose autofill content types`() {
        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                LoginScreenContent(uiState = LoginMviModel.UiState())
            }
        }

        composeTestRule
            .onNodeWithText("Username (or email)")
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.ContentType,
                    USERNAME_CONTENT_TYPE,
                ),
            )
        composeTestRule
            .onNodeWithText("Password")
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.ContentType,
                    ContentType.Password,
                ),
            )
    }
}
