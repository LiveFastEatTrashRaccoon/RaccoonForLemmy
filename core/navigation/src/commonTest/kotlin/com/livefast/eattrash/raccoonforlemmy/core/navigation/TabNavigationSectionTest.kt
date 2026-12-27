package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.saveable.SaverScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class TabNavigationSectionTest {
    private val json =
        Json {
            serializersModule = TabNavigationSection.SavedStateConfiguration.serializersModule
        }

    private val allSections =
        listOf(
            TabNavigationSection.Home,
            TabNavigationSection.Explore,
            TabNavigationSection.Profile,
            TabNavigationSection.Inbox,
            TabNavigationSection.Settings,
            TabNavigationSection.Bookmarks,
        )

    @Test
    fun `given all sections when serialized as NavKey then round trip succeeds`() {
        val serializer = PolymorphicSerializer(NavKey::class)
        allSections.forEach { section ->
            val encoded = json.encodeToString(serializer, section)
            val decoded = json.decodeFromString(serializer, encoded)
            assertEquals(section, decoded)
        }
    }

    @Test
    fun `given all sections when saved and restored then round trip succeeds`() {
        val scope = SaverScope { true }
        allSections.forEach { section ->
            val saved = with(TabNavigationSection.Saver) { scope.save(section) }
            assertNotNull(saved)
            val restored = TabNavigationSection.Saver.restore(saved)
            assertEquals(section, restored)
        }
    }

    @Test
    fun `given all sections when mapped to int and back then preserves value`() {
        assertEquals(0, TabNavigationSection.Home.toInt())
        assertEquals(1, TabNavigationSection.Explore.toInt())
        assertEquals(2, TabNavigationSection.Inbox.toInt())
        assertEquals(3, TabNavigationSection.Profile.toInt())
        assertEquals(4, TabNavigationSection.Settings.toInt())
        assertEquals(5, TabNavigationSection.Bookmarks.toInt())
        assertNull((-1).toTabNavigationSection())
        assertNull(99.toTabNavigationSection())
        assertEquals(allSections, allSections.toInts().toTabNavigationSections())
    }
}
