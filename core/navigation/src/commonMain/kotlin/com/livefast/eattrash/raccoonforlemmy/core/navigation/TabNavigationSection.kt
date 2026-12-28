package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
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
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val SECTION_ID_HOME = 0
private const val SECTION_ID_EXPLORE = 1
private const val SECTION_ID_INBOX = 2
private const val SECTION_ID_PROFILE = 3
private const val SECTION_ID_SETTINGS = 4
private const val SECTION_ID_BOOKMARKS = 5

@Serializable
sealed interface TabNavigationSection : NavKey {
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

    companion object {
        val SavedStateConfiguration =
            SavedStateConfiguration {
                serializersModule =
                    SerializersModule {
                        polymorphic(NavKey::class) {
                            subclass(Home::class, Home.serializer())
                            subclass(Explore::class, Explore.serializer())
                            subclass(Profile::class, Profile.serializer())
                            subclass(Inbox::class, Inbox.serializer())
                            subclass(Settings::class, Settings.serializer())
                            subclass(Bookmarks::class, Bookmarks.serializer())
                        }
                    }
            }

        val Saver =
            Saver<TabNavigationSection, String>(
                save = { Json.encodeToString(it) },
                restore = { Json.decodeFromString<TabNavigationSection>(it) },
            )
    }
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
    SECTION_ID_HOME -> TabNavigationSection.Home
    SECTION_ID_EXPLORE -> TabNavigationSection.Explore
    SECTION_ID_INBOX -> TabNavigationSection.Inbox
    SECTION_ID_PROFILE -> TabNavigationSection.Profile
    SECTION_ID_SETTINGS -> TabNavigationSection.Settings
    SECTION_ID_BOOKMARKS -> TabNavigationSection.Bookmarks
    else -> null
}

fun TabNavigationSection.toInt(): Int = when (this) {
    TabNavigationSection.Home -> SECTION_ID_HOME
    TabNavigationSection.Explore -> SECTION_ID_EXPLORE
    TabNavigationSection.Inbox -> SECTION_ID_INBOX
    TabNavigationSection.Profile -> SECTION_ID_PROFILE
    TabNavigationSection.Settings -> SECTION_ID_SETTINGS
    TabNavigationSection.Bookmarks -> SECTION_ID_BOOKMARKS
}

fun List<Int>.toTabNavigationSections(): List<TabNavigationSection> = mapNotNull { it.toTabNavigationSection() }

fun List<TabNavigationSection>.toInts(): List<Int> = map { it.toInt() }
