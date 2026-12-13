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

interface UiDeps {
    val accountRepository: AccountRepository
    val apiConfigurationRepository: ApiConfigurationRepository
    val appColorRepository: AppColorRepository
    val appConfigStore: AppConfigStore
    val barColorProvider: BarColorProvider
    val bottomNavItemsRepository: BottomNavItemsRepository
    val colorSchemeProvider: ColorSchemeProvider
    val drawerCoordinator: DrawerCoordinator
    val fabNestedScrollConnection: FabNestedScrollConnection
    val fileSystemManager: FileSystemManager
    val galleryHelper: GalleryHelper
    val imageLoaderProvider: ImageLoaderProvider
    val l10nManager: L10nManager
    val mainRouter: MainRouter
    val navigationCoordinator: NavigationCoordinator
    val notificationCenter: NotificationCenter
    val settingsRepository: SettingsRepository
    val shareHelper: ShareHelper
    val themeRepository: ThemeRepository

    fun getClipboardHelper(clipboard: Clipboard): ClipboardHelper

    fun getCustomUriHandler(fallbackUriHandler: UriHandler): CustomUriHandler
}
