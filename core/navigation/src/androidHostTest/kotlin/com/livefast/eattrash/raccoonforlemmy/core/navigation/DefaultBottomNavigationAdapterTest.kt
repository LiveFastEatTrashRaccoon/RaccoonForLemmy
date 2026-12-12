package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultBottomNavigationAdapterTest {
    @Test
    fun givenInitialSection_whenCreated_thenCurrentSectionMatchesBackStack() {
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)

        assertEquals(TabNavigationSection.Home, sut.currentSection.value)
    }

    @Test
    fun givenEmptyBackStack_whenCreated_thenCurrentSectionIsNull() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultBottomNavigationAdapter(backStack)

        assertNull(sut.currentSection.value)
    }

    @Test
    fun whenNavigate_thenBackStackAndCurrentSectionAreUpdated() {
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(TabNavigationSection.Explore)

        assertEquals(listOf<NavKey>(TabNavigationSection.Explore), backStack.toList())
        assertEquals(TabNavigationSection.Explore, sut.currentSection.value)
    }

    @Test
    fun givenEmptyBackStack_whenNavigate_thenSectionIsAdded() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(TabNavigationSection.Profile)

        assertEquals(listOf<NavKey>(TabNavigationSection.Profile), backStack.toList())
        assertEquals(TabNavigationSection.Profile, sut.currentSection.value)
    }
}
