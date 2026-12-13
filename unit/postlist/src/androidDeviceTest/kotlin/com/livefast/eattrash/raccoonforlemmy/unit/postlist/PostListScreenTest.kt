package com.livefast.eattrash.raccoonforlemmy.unit.postlist

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.DefaultThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.DummyUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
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
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PostListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val uriHandler = mockk<UriHandler>(relaxUnitFun = true)

    private val settingsRepository =
        mockk<SettingsRepository>(relaxed = true) {
            every { currentSettings } returns MutableStateFlow(SettingsModel())
        }

    private val uiDeps =
        object : DummyUiDeps() {
            override val themeRepository = DefaultThemeRepository()
            override val navigationCoordinator =
                DefaultNavigationCoordinator(
                    navigationAdapterFactory = mockk(relaxed = true),
                    bottomNavigationAdapterFactory = mockk(relaxed = true),
                )
            override val drawerCoordinator = DefaultDrawerCoordinator()
            override val notificationCenter = DefaultNotificationCenter()
            override val fabNestedScrollConnection = DefaultFabNestedScrollConnection()
            override val settingsRepository = this@PostListScreenTest.settingsRepository
            override val mainRouter = mockk<MainRouter>(relaxUnitFun = true)
            override val shareHelper = mockk<ShareHelper>(relaxUnitFun = true)

            override fun getClipboardHelper(clipboard: Clipboard): ClipboardHelper = mockk(relaxUnitFun = true)
        }

    @Test
    fun givenPosts_whenDisplayed_thenContentsAreShowing() {
        val mockModel = mockk<PostListMviModel>(relaxed = true)
        val posts = listOf(
            PostModel(id = 1, title = "Test post 1"),
            PostModel(id = 2, title = "Test post 2"),
        )
        every { mockModel.uiState } returns MutableStateFlow(
            PostListMviModel.UiState(
                initial = false,
                loading = false,
                posts = posts,
                isLogged = false,
                currentUserId = 123L,
            ),
        )
        every { mockModel.effects } returns MutableSharedFlow()

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalUiDeps provides uiDeps,
                LocalUriHandler provides uriHandler,
            ) {
                PostListScreen(model = mockModel)
            }
        }

        composeTestRule.onNodeWithText("Test post 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test post 2").assertIsDisplayed()
    }
}
