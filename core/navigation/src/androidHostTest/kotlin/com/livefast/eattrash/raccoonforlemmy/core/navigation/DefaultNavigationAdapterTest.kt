package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultNavigationAdapterTest {
    @Test
    fun givenSingleEntry_whenCreated_thenCanPopIsFalse() {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        val sut = DefaultNavigationAdapter(backStack)

        assertFalse(sut.canPop.value)
    }

    @Test
    fun givenMultipleEntries_whenCreated_thenCanPopIsTrue() {
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)
        val sut = DefaultNavigationAdapter(backStack)

        assertTrue(sut.canPop.value)
    }

    @Test
    fun whenNavigate_thenDestinationIsAddedAndCanPopIsTrue() {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        val sut = DefaultNavigationAdapter(backStack)

        sut.navigate(Destination.Settings)

        assertEquals(listOf<NavKey>(Destination.Main, Destination.Settings), backStack.toList())
        assertTrue(sut.canPop.value)
    }

    @Test
    fun whenNavigateWithReplaceTop_thenTopEntryIsReplaced() {
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)
        val sut = DefaultNavigationAdapter(backStack)

        sut.navigate(Destination.Licences, replaceTop = true)

        assertEquals(listOf<NavKey>(Destination.Main, Destination.Licences), backStack.toList())
        assertTrue(sut.canPop.value)
    }

    @Test
    fun givenEmptyBackStack_whenNavigateWithReplaceTop_thenDestinationIsAdded() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultNavigationAdapter(backStack)

        sut.navigate(Destination.Main, replaceTop = true)

        assertEquals(listOf<NavKey>(Destination.Main), backStack.toList())
        assertFalse(sut.canPop.value)
    }

    @Test
    fun givenMultipleEntries_whenPop_thenTopEntryIsRemoved() {
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)
        val sut = DefaultNavigationAdapter(backStack)

        sut.pop()

        assertEquals(listOf<NavKey>(Destination.Main), backStack.toList())
        assertFalse(sut.canPop.value)
    }

    @Test
    fun givenSingleEntry_whenPop_thenRootEntryIsKept() {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        val sut = DefaultNavigationAdapter(backStack)

        sut.pop()

        assertEquals(listOf<NavKey>(Destination.Main), backStack.toList())
        assertFalse(sut.canPop.value)
    }

    @Test
    fun givenMultipleEntriesIncludingDuplicateRoot_whenPopUntilRoot_thenOnlyFirstEntryRemains() {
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
    fun givenEmptyBackStack_whenPopUntilRoot_thenDoesNotThrow() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultNavigationAdapter(backStack)

        sut.popUntilRoot()

        assertTrue(backStack.isEmpty())
        assertFalse(sut.canPop.value)
    }
}
