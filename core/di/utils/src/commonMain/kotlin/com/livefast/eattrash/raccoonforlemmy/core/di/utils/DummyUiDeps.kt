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
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.FabNestedScrollConnection
import com.livefast.eattrash.raccoonforlemmy.core.utils.fs.FileSystemManager
import com.livefast.eattrash.raccoonforlemmy.core.utils.gallery.GalleryHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.imageload.ImageLoaderProvider
import com.livefast.eattrash.raccoonforlemmy.core.utils.share.ShareHelper
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler.CustomUriHandler

open class DummyUiDeps : UiDeps {
    override val accountRepository: AccountRepository get() = TODO("Stub!")
    override val apiConfigurationRepository: ApiConfigurationRepository get() = TODO("Stub!")
    override val appColorRepository: AppColorRepository get() = TODO("Stub!")
    override val appConfigStore: AppConfigStore get() = TODO("Stub!")
    override val barColorProvider: BarColorProvider get() = TODO("Stub!")
    override val bottomNavItemsRepository: BottomNavItemsRepository get() = TODO("Stub!")
    override val colorSchemeProvider: ColorSchemeProvider get() = TODO("Stub!")
    override val drawerCoordinator: DrawerCoordinator get() = TODO("Stub!")
    override val fabNestedScrollConnection: FabNestedScrollConnection get() = TODO("Stub!")
    override val fileSystemManager: FileSystemManager get() = TODO("Stub!")
    override val galleryHelper: GalleryHelper get() = TODO("Stub!")
    override val imageLoaderProvider: ImageLoaderProvider get() = TODO("Stub!")
    override val l10nManager: L10nManager get() = TODO("Stub!")
    override val mainRouter: MainRouter get() = TODO("Stub!")
    override val navigationCoordinator: NavigationCoordinator get() = TODO("Stub!")
    override val notificationCenter: NotificationCenter get() = TODO("Stub!")
    override val settingsRepository: SettingsRepository get() = TODO("Stub!")
    override val shareHelper: ShareHelper get() = TODO("Stub!")
    override val themeRepository: ThemeRepository get() = TODO("Stub!")

    override fun getClipboardHelper(clipboard: Clipboard): ClipboardHelper = TODO("Stub!")

    override fun getCustomUriHandler(fallbackUriHandler: UriHandler): CustomUriHandler = TODO("Stub!")
}
