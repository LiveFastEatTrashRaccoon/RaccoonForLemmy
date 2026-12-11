package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.account_circle_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.bookmarks_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.inbox_fill
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_drawer_title_bookmarks
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_home
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_inbox
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_profile
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_search
import com.livefast.eattrash.raccoonforlemmy.core.resources.navigation_settings
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_fill
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface TabNavigationSection {
    @Serializable
    data object Home : TabNavigationSection

    @Serializable
    data object Explore : TabNavigationSection

    @Serializable
    data object Profile : TabNavigationSection

    @Serializable
    data object Inbox : TabNavigationSection

    @Serializable
    data object Settings : TabNavigationSection

    @Serializable
    data object Bookmarks : TabNavigationSection
}

@Composable
fun TabNavigationSection.toReadableName(): String = when (this) {
    TabNavigationSection.Bookmarks -> stringResource(CoreRes.string.navigation_drawer_title_bookmarks)
    TabNavigationSection.Explore -> stringResource(CoreRes.string.navigation_search)
    TabNavigationSection.Home -> stringResource(CoreRes.string.navigation_home)
    TabNavigationSection.Inbox -> stringResource(CoreRes.string.navigation_inbox)
    TabNavigationSection.Profile -> stringResource(CoreRes.string.navigation_profile)
    TabNavigationSection.Settings -> stringResource(CoreRes.string.navigation_settings)
}

@Composable
fun TabNavigationSection.toIcon(): ImageVector = when (this) {
    TabNavigationSection.Bookmarks -> vectorResource(CoreRes.drawable.bookmarks_fill)
    TabNavigationSection.Explore -> vectorResource(CoreRes.drawable.explore_fill)
    TabNavigationSection.Home -> vectorResource(CoreRes.drawable.home_fill)
    TabNavigationSection.Inbox -> vectorResource(CoreRes.drawable.inbox_fill)
    TabNavigationSection.Profile -> vectorResource(CoreRes.drawable.account_circle_fill)
    TabNavigationSection.Settings -> vectorResource(CoreRes.drawable.settings_fill)
}

fun Int.toTabNavigationSection(): TabNavigationSection? = when (this) {
    0 -> TabNavigationSection.Home
    1 -> TabNavigationSection.Explore
    2 -> TabNavigationSection.Inbox
    3 -> TabNavigationSection.Profile
    4 -> TabNavigationSection.Settings
    5 -> TabNavigationSection.Bookmarks
    else -> null
}

fun TabNavigationSection.toInt(): Int = when (this) {
    TabNavigationSection.Home -> 0
    TabNavigationSection.Explore -> 1
    TabNavigationSection.Inbox -> 2
    TabNavigationSection.Profile -> 3
    TabNavigationSection.Settings -> 4
    TabNavigationSection.Bookmarks -> 5
}

fun List<Int>.toTabNavigationSections(): List<TabNavigationSection> = mapNotNull { it.toTabNavigationSection() }

fun List<TabNavigationSection>.toInts(): List<Int> = map { it.toInt() }
