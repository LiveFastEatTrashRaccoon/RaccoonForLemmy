package com.livefast.eattrash.raccoonforlemmy

import com.livefast.eattrash.raccoonforlemmy.di.RootGraph
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph

@DependencyGraph(scope = AppScope::class)
interface IosRootGraph : RootGraph
