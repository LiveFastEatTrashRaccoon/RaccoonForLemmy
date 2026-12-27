package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultBottomNavigationAdapterTest {
    @Test
    fun `given initial section when created then current section matches back stack`() {
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)

        assertEquals(TabNavigationSection.Home, sut.currentSection.value)
    }

    @Test
    fun `given empty back stack when created then current section is null`() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultBottomNavigationAdapter(backStack)

        assertNull(sut.currentSection.value)
    }

    @Test
    fun `when navigate then back stack and current section are updated`() {
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(TabNavigationSection.Explore)

        assertEquals(listOf<NavKey>(TabNavigationSection.Explore), backStack.toList())
        assertEquals(TabNavigationSection.Explore, sut.currentSection.value)
    }

    @Test
    fun `given empty back stack when navigate then section is added`() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(TabNavigationSection.Profile)

        assertEquals(listOf<NavKey>(TabNavigationSection.Profile), backStack.toList())
        assertEquals(TabNavigationSection.Profile, sut.currentSection.value)
    }

    @Test
    fun `given multi-entry back stack when navigate then back stack is replaced with single section`() {
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home, TabNavigationSection.Explore)
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(TabNavigationSection.Inbox)

        assertEquals(listOf<NavKey>(TabNavigationSection.Inbox), backStack.toList())
        assertEquals(TabNavigationSection.Inbox, sut.currentSection.value)
    }
}
