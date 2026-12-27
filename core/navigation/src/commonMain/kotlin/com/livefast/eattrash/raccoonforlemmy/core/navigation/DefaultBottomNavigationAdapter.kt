package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@AssistedInject
class DefaultBottomNavigationAdapter(@Assisted private val backStack: NavBackStack<NavKey>) : BottomNavigationAdapter {
    override val currentSection = MutableStateFlow(backStack.lastOrNull() as? TabNavigationSection)

    override fun navigate(section: TabNavigationSection) {
        if (backStack.size == 1) {
            backStack[0] = section
        } else {
            backStack.clear()
            backStack.add(section)
        }
        currentSection.update { section }
    }
}

@ContributesBinding(AppScope::class)
@AssistedFactory
fun interface DefaultBottomNavigationAdapterFactory : BottomNavigationAdapterFactory {
    override fun create(@Assisted backStack: NavBackStack<NavKey>): DefaultBottomNavigationAdapter
}
