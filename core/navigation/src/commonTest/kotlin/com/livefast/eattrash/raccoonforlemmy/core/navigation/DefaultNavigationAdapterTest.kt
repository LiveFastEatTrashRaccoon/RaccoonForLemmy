package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultNavigationAdapterTest {
    @Test
    fun `given single entry when created then can pop is false`() {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        val sut = DefaultNavigationAdapter(backStack)

        assertFalse(sut.canPop.value)
    }

    @Test
    fun `given multiple entries when created then can pop is true`() {
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)
        val sut = DefaultNavigationAdapter(backStack)

        assertTrue(sut.canPop.value)
    }

    @Test
    fun `when navigate then destination is added and can pop is true`() {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        val sut = DefaultNavigationAdapter(backStack)

        sut.navigate(Destination.Settings)

        assertEquals(listOf<NavKey>(Destination.Main, Destination.Settings), backStack.toList())
        assertTrue(sut.canPop.value)
    }

    @Test
    fun `when navigate with replace top then top entry is replaced`() {
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)
        val sut = DefaultNavigationAdapter(backStack)

        sut.navigate(Destination.Licences, replaceTop = true)

        assertEquals(listOf<NavKey>(Destination.Main, Destination.Licences), backStack.toList())
        assertTrue(sut.canPop.value)
    }

    @Test
    fun `given empty back stack when navigate with replace top then destination is added`() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultNavigationAdapter(backStack)

        sut.navigate(Destination.Main, replaceTop = true)

        assertEquals(listOf<NavKey>(Destination.Main), backStack.toList())
        assertFalse(sut.canPop.value)
    }

    @Test
    fun `given multiple entries when pop then top entry is removed`() {
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)
        val sut = DefaultNavigationAdapter(backStack)

        sut.pop()

        assertEquals(listOf<NavKey>(Destination.Main), backStack.toList())
        assertFalse(sut.canPop.value)
    }

    @Test
    fun `given single entry when pop then root entry is kept`() {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        val sut = DefaultNavigationAdapter(backStack)

        sut.pop()

        assertEquals(listOf<NavKey>(Destination.Main), backStack.toList())
        assertFalse(sut.canPop.value)
    }

    @Test
    fun `given multiple entries including duplicate root when pop until root then only first entry remains`() {
        val backStack =
            NavBackStack<NavKey>(
                Destination.Main,
                Destination.Settings,
                Destination.Main,
                Destination.Licences,
            )
        val sut = DefaultNavigationAdapter(backStack)

        sut.popUntilRoot()

        assertEquals(listOf<NavKey>(Destination.Main), backStack.toList())
        assertFalse(sut.canPop.value)
    }

    @Test
    fun `given empty back stack when pop until root then does not throw`() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultNavigationAdapter(backStack)

        sut.popUntilRoot()

        assertTrue(backStack.isEmpty())
        assertFalse(sut.canPop.value)
    }
}
