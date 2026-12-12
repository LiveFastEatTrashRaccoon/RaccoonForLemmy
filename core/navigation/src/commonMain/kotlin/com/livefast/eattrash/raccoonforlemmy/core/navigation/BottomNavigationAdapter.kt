package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.flow.StateFlow

interface BottomNavigationAdapter {
    val currentSection: StateFlow<TabNavigationSection?>
    fun navigate(section: TabNavigationSection)
}

fun interface BottomNavigationAdapterFactory {
    fun create(backStack: NavBackStack<NavKey>): BottomNavigationAdapter
}
