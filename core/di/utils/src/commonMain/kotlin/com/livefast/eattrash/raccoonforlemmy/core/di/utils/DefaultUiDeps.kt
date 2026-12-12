package com.livefast.eattrash.raccoonforlemmy.core.di.utils

import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.UriHandler
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.AppColorRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.BarColorProvider
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ColorSchemeProvider
import com.livefast.eattrash.raccoonforlemmy.core.navigation.BottomNavItemsRepository
import com.livefast.eattrash.raccoonforlemmy.core.navigation.DrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.NavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.notifications.NotificationCenter
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig.AppConfigStore
import com.livefast.eattrash.raccoonforlemmy.core.resources.L10nManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.clipboard.ClipboardHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.clipboard.ClipboardHelperFactory
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.FabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.utils.fs.FileSystemManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.gallery.GalleryHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.imageload.ImageLoaderProvider
import com.livefast.eattrash.raccoonforlemmy.core.utils.share.ShareHelper
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler.CustomUriHandler
import com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler.CustomUriHandlerFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultUiDeps(
    override val accountRepository: AccountRepository,
    override val apiConfigurationRepository: ApiConfigurationRepository,
    override val appColorRepository: AppColorRepository,
    override val appConfigStore: AppConfigStore,
    override val barColorProvider: BarColorProvider,
    override val bottomNavItemsRepository: BottomNavItemsRepository,
    override val colorSchemeProvider: ColorSchemeProvider,
    override val drawerCoordinator: DrawerCoordinator,
    override val fabNestedScrollConnection: FabNestedScrollConnection,
    override val fileSystemManager: FileSystemManager,
    override val galleryHelper: GalleryHelper,
    override val imageLoaderProvider: ImageLoaderProvider,
    override val l10nManager: L10nManager,
    override val mainRouter: MainRouter,
    override val navigationCoordinator: NavigationCoordinator,
    override val notificationCenter: NotificationCenter,
    override val settingsRepository: SettingsRepository,
    override val shareHelper: ShareHelper,
    override val themeRepository: ThemeRepository,
    private val clipboardHelperFactory: ClipboardHelperFactory,
    private val customUriHandlerFactory: CustomUriHandlerFactory,
) : UiDeps {
    override fun getClipboardHelper(clipboard: Clipboard): ClipboardHelper = clipboardHelperFactory.create(clipboard)

    override fun getCustomUriHandler(fallbackUriHandler: UriHandler): CustomUriHandler =
        customUriHandlerFactory.create(fallbackUriHandler)
}
