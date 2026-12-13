package com.livefast.eattrash.raccoonforlemmy.unit.postdetail

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.DefaultThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ColorSchemeProvider
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.DummyUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.ProvideAppCompositionLocals
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DefaultNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.SettingsModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.clipboard.ClipboardHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.DefaultFabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.utils.share.ShareHelper
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PostDetailScreenTest {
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
            override val colorSchemeProvider = this@PostDetailScreenTest.colorSchemeProvider
            override val navigationCoordinator =
                DefaultNavigationCoordinator(
                    navigationAdapterFactory = mock(MockMode.autoUnit),
                    bottomNavigationAdapterFactory = mock(MockMode.autoUnit),
                )
            override val fabNestedScrollConnection = DefaultFabNestedScrollConnection()
            override val settingsRepository = this@PostDetailScreenTest.settingsRepository
            override val mainRouter = mock<MainRouter>(MockMode.autoUnit)
            override val shareHelper = mock<ShareHelper>(MockMode.autoUnit)

            override fun getClipboardHelper(clipboard: Clipboard): ClipboardHelper = mock(MockMode.autoUnit)
        }

    @Test
    fun `given post and comments when displayed then title and comment are showing`() {
        val post = PostModel(id = 1L, title = "Detail post title", text = "Detail post body")
        val comment = CommentModel(id = 10L, text = "First comment body", path = "0.10")
        val model =
            mock<PostDetailMviModel>(MockMode.autoUnit) {
                every { uiState } returns
                    MutableStateFlow(
                        PostDetailMviModel.UiState(
                            post = post,
                            comments = listOf(comment),
                            initial = false,
                            loading = false,
                            canFetchMore = false,
                        ),
                    )
                every { effects } returns MutableSharedFlow()
            }

        composeTestRule.setContent {
            ProvideAppCompositionLocals(
                uiDeps = uiDeps,
                uriHandler = uriHandler,
            ) {
                PostDetailScreen(
                    postId = 1L,
                    model = model,
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Detail post title").fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onAllNodesWithText("First comment body").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onAllNodesWithText("Detail post title").onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("First comment body").assertIsDisplayed()
    }
}
