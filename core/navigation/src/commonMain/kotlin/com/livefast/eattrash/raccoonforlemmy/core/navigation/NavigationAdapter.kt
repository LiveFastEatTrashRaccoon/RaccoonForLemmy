package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.flow.StateFlow

interface NavigationAdapter {
    val canPop: StateFlow<Boolean>

    fun navigate(destination: Destination, replaceTop: Boolean = false)

    fun pop()

    fun popUntilRoot()
}

fun interface NavigationAdapterFactory {
    fun create(backStack: NavBackStack<NavKey>): NavigationAdapter
}
