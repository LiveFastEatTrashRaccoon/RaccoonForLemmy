package com.livefast.eattrash.raccoonforlemmy.unit.postlist

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.DefaultThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ColorSchemeProvider
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.DummyUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.ProvideAppCompositionLocals
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DefaultDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DefaultNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.notifications.DefaultNotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.clipboard.ClipboardHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.DefaultFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.utils.share.ShareHelper
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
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
class PostListScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val uriHandler = mock<UriHandler>(MockMode.autoUnit)

    private val settingsRepository =
        mock<SettingsRepository>(MockMode.autoUnit) {
            every { currentSettings } returns MutableStateFlow(SettingsModel())
        }

    private val colorSchemeProvider =
        mock<ColorSchemeProvider> {
            every { supportsDynamicColors } returns false
            every { getColorScheme(any(), any(), any(), any()) } returns lightColorScheme()
        }

    private val uiDeps =
        object : DummyUiDeps() {
            override val themeRepository = DefaultThemeRepository()
            override val colorSchemeProvider = this@PostListScreenTest.colorSchemeProvider
            override val navigationCoordinator =
                DefaultNavigationCoordinator(
                    navigationAdapterFactory = mock(MockMode.autoUnit),
                    bottomNavigationAdapterFactory = mock(MockMode.autoUnit),
                )
            override val drawerCoordinator = DefaultDrawerCoordinator()
            override val notificationCenter = DefaultNotificationCenter()
            override val fabNestedScrollConnection = DefaultFabNestedScrollConnection()
            override val settingsRepository = this@PostListScreenTest.settingsRepository
            override val mainRouter = mock<MainRouter>(MockMode.autoUnit)
            override val shareHelper = mock<ShareHelper>(MockMode.autoUnit)

            override fun getClipboardHelper(clipboard: Clipboard): ClipboardHelper = mock(MockMode.autoUnit)
        }

    @Test
    fun `given posts when displayed then contents are showing`() {
        val posts =
            listOf(
                PostModel(id = 1, title = "Test post 1"),
                PostModel(id = 2, title = "Test post 2"),
            )
        val mockModel =
            mock<PostListMviModel>(MockMode.autoUnit) {
                every { uiState } returns
                    MutableStateFlow(
                        PostListMviModel.UiState(
                            initial = false,
                            loading = false,
                            posts = posts,
                            isLogged = false,
                            currentUserId = 123L,
                        ),
                    )
                every { effects } returns MutableSharedFlow()
            }

        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                PostListScreen(model = mockModel)
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Test post 1").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Test post 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test post 2").assertIsDisplayed()

        composeTestRule.onNodeWithText("Test post 1").performClick()
        composeTestRule.mainClock.advanceTimeBy(500L)
        composeTestRule.waitForIdle()
        verify {
            mockModel.reduce(PostListMviModel.Intent.WillOpenDetail(1))
        }
    }

    @Test
    fun `given empty posts when displayed then empty message is showing`() {
        val mockModel =
            mock<PostListMviModel>(MockMode.autoUnit) {
                every { uiState } returns
                    MutableStateFlow(
                        PostListMviModel.UiState(
                            initial = false,
                            loading = false,
                            posts = emptyList(),
                            isLogged = false,
                            currentUserId = 123L,
                        ),
                    )
                every { effects } returns MutableSharedFlow()
            }

        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                PostListScreen(model = mockModel)
            }
        }

        composeTestRule.onNodeWithText("No items to display").assertIsDisplayed()
    }

    @Test
    fun `given no current user when displayed then retry button is showing and dispatches refresh`() {
        val mockModel =
            mock<PostListMviModel>(MockMode.autoUnit) {
                every { uiState } returns
                    MutableStateFlow(
                        PostListMviModel.UiState(
                            initial = false,
                            loading = false,
                            posts = emptyList(),
                            isLogged = false,
                            currentUserId = null,
                        ),
                    )
                every { effects } returns MutableSharedFlow()
            }

        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                PostListScreen(model = mockModel)
            }
        }

        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").performClick()

        verify {
            mockModel.reduce(PostListMviModel.Intent.Refresh(hardReset = true))
        }
    }
}
